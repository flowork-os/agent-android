package com.flowork.launcher;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.json.JSONArray;
import org.json.JSONObject;

public class LauncherActivity extends Activity {

    private WebView webView;
    private static Process connectorProcess = null;
    private static final String FLOWORK_ROOT = "/data/floworkos";
    private static final String HISTORY_CHATS_DIR = "/data/floworkos/history/chats";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_launcher);

        webView = findViewById(R.id.webview);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setDatabaseEnabled(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new android.webkit.WebChromeClient() {
            @Override
            public boolean onJsConfirm(WebView view, String url, String message, android.webkit.JsResult result) {
                new android.app.AlertDialog.Builder(LauncherActivity.this)
                    .setTitle("Konfirmasi Sovereign")
                    .setMessage(message)
                    .setPositiveButton("Ya / Hapus", (dialog, which) -> result.confirm())
                    .setNegativeButton("Batal", (dialog, which) -> result.cancel())
                    .setCancelable(false)
                    .create()
                    .show();
                return true;
            }

            @Override
            public boolean onJsAlert(WebView view, String url, String message, android.webkit.JsResult result) {
                new android.app.AlertDialog.Builder(LauncherActivity.this)
                    .setTitle("FlowOS System")
                    .setMessage(message)
                    .setPositiveButton("OK", (dialog, which) -> result.confirm())
                    .setCancelable(false)
                    .create()
                    .show();
                return true;
            }
        });
        webView.addJavascriptInterface(new LauncherInterface(this), "Android");

        // Ensure directories exist
        new File(HISTORY_CHATS_DIR).mkdirs();

        // Auto-ensure connector daemon is active
        ensureConnectorDaemon();

        // Auto-apply FlowOS wallpaper
        applyFlowOSWallpaper();

        webView.loadUrl("file:///android_asset/index.html");
    }

    private void ensureConnectorDaemon() {
        new Thread(() -> {
            if (!isPortOpen(9099)) {
                try {
                    File logFile = new File("/data/floworkos/connector.log");
                    if (logFile.getParentFile() != null && !logFile.getParentFile().exists()) {
                        logFile.getParentFile().mkdirs();
                    }

                    ProcessBuilder pb;
                    if (new File("/system/xbin/su").exists() || new File("/system/bin/su").exists()) {
                        pb = new ProcessBuilder("su", "0", "/system/bin/sh", "-c",
                            "export FLOWORK_PORTABLE_ROOT=/data/floworkos FLOWORK_OS_ROOT=/data/floworkos HOME=/data/floworkos; exec /system/bin/flowork-connector >> /data/floworkos/connector.log 2>&1");
                    } else if (new File("/data/floworkos/run-connector.sh").exists()) {
                        pb = new ProcessBuilder("/system/bin/sh", "/data/floworkos/run-connector.sh");
                    } else {
                        pb = new ProcessBuilder("/system/bin/flowork-connector");
                        pb.environment().put("FLOWORK_PORTABLE_ROOT", FLOWORK_ROOT);
                        pb.environment().put("FLOWORK_OS_ROOT", FLOWORK_ROOT);
                        pb.environment().put("HOME", FLOWORK_ROOT);
                    }
                    pb.redirectOutput(ProcessBuilder.Redirect.appendTo(logFile));
                    pb.redirectError(ProcessBuilder.Redirect.appendTo(logFile));
                    connectorProcess = pb.start();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private boolean isPortOpen(int port) {
        try (Socket socket = new Socket("127.0.0.1", port)) {
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void applyFlowOSWallpaper() {
        new Thread(() -> {
            try {
                InputStream is = getAssets().open("flowos_wallpaper.png");
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                WallpaperManager wm = WallpaperManager.getInstance(getApplicationContext());
                wm.setBitmap(bitmap);
            } catch (Exception ignored) {}
        }).start();
    }

    public class LauncherInterface {
        Context mContext;

        LauncherInterface(Context c) {
            mContext = c;
        }

        // ==========================================
        // 1. APPLICATION DRAWER MANAGEMENT
        // ==========================================
        @JavascriptInterface
        public String getInstalledApps() {
            try {
                PackageManager pm = mContext.getPackageManager();
                Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
                mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

                List<ResolveInfo> apps = pm.queryIntentActivities(mainIntent, 0);
                Collections.sort(apps, (a, b) -> a.loadLabel(pm).toString().compareToIgnoreCase(b.loadLabel(pm).toString()));

                JSONArray array = new JSONArray();
                for (ResolveInfo ri : apps) {
                    String pkg = ri.activityInfo.packageName;
                    if (pkg.equals(mContext.getPackageName())) continue; // omit self

                    JSONObject obj = new JSONObject();
                    String label = ri.loadLabel(pm).toString();
                    obj.put("name", label);
                    obj.put("label", label);
                    obj.put("package", pkg);
                    obj.put("packageName", pkg);

                    try {
                        Drawable iconDrawable = ri.loadIcon(pm);
                        if (iconDrawable != null) {
                            Bitmap bitmap;
                            if (iconDrawable instanceof BitmapDrawable) {
                                bitmap = ((BitmapDrawable) iconDrawable).getBitmap();
                            } else {
                                int w = iconDrawable.getIntrinsicWidth() > 0 ? iconDrawable.getIntrinsicWidth() : 96;
                                int h = iconDrawable.getIntrinsicHeight() > 0 ? iconDrawable.getIntrinsicHeight() : 96;
                                bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                                Canvas canvas = new Canvas(bitmap);
                                iconDrawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
                                iconDrawable.draw(canvas);
                            }
                            if (bitmap != null) {
                                Bitmap scaled = Bitmap.createScaledBitmap(bitmap, 72, 72, true);
                                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                scaled.compress(Bitmap.CompressFormat.PNG, 90, baos);
                                String b64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
                                obj.put("iconBase64", b64);
                            }
                        }
                    } catch (Throwable t) {
                        // fallback if icon decode fails
                    }

                    array.put(obj);
                }
                return array.toString();
            } catch (Exception e) {
                return "[]";
            }
        }

        @JavascriptInterface
        public void launchApp(String packageName) {
            try {
                if (packageName == null || packageName.trim().isEmpty() || packageName.equals("undefined")) {
                    toast("Package name tidak valid");
                    return;
                }
                PackageManager pm = mContext.getPackageManager();
                Intent launch = pm.getLaunchIntentForPackage(packageName);
                if (launch == null) {
                    Intent query = new Intent(Intent.ACTION_MAIN, null);
                    query.addCategory(Intent.CATEGORY_LAUNCHER);
                    query.setPackage(packageName);
                    List<ResolveInfo> list = pm.queryIntentActivities(query, 0);
                    if (list != null && !list.isEmpty()) {
                        ActivityInfo ai = list.get(0).activityInfo;
                        launch = new Intent(Intent.ACTION_MAIN);
                        launch.addCategory(Intent.CATEGORY_LAUNCHER);
                        launch.setComponent(new ComponentName(ai.packageName, ai.name));
                    }
                }
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                    mContext.startActivity(launch);
                } else {
                    toast("Cannot open package: " + packageName);
                }
            } catch (Exception e) {
                toast("Error launching app: " + e.getMessage());
            }
        }

        @JavascriptInterface
        public void openBrowser(String url) {
            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                browserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                mContext.startActivity(browserIntent);
            } catch (Exception e) {
                toast("Error opening browser: " + e.getMessage());
            }
        }

        // ==========================================
        // 2. ROUTER & AUTH MANAGEMENT
        // ==========================================
        @JavascriptInterface
        public boolean isRouterActive() {
            return isPortOpen(9099);
        }

        @JavascriptInterface
        public void restartRouter() {
            new Thread(() -> {
                try {
                    if (new File("/system/xbin/su").exists() || new File("/system/bin/su").exists()) {
                        new ProcessBuilder("su", "0", "/system/bin/sh", "-c", "killall flowork-connector 2>/dev/null || pkill -f flowork-connector 2>/dev/null").start().waitFor();
                    } else {
                        new ProcessBuilder("pkill", "-f", "flowork-connector").start().waitFor();
                    }
                    Thread.sleep(1000);
                    ensureConnectorDaemon();
                    toast("Router restarted on 127.0.0.1:9099");
                } catch (Exception e) {
                    toast("Failed restarting router: " + e.getMessage());
                }
            }).start();
        }

        // ==========================================
        // 3. CHAT HISTORY & SESSION DRAWER
        // ==========================================
        @JavascriptInterface
        public String getHistoryList() {
            try {
                String[] candidateDirs = new String[]{
                    "/data/floworkos/.flowork/history/chats",
                    "/data/floworkos/history/chats"
                };

                List<File> files = new ArrayList<>();
                java.util.HashSet<String> seen = new java.util.HashSet<>();

                for (String dirPath : candidateDirs) {
                    File dir = new File(dirPath);
                    if (dir.exists()) {
                        List<File> found = new ArrayList<>();
                        findJsonlFiles(dir, found);
                        for (File f : found) {
                            try {
                                String canon = f.getCanonicalPath();
                                if (seen.add(canon)) {
                                    files.add(f);
                                }
                            } catch (Exception ignored) {
                                if (seen.add(f.getAbsolutePath())) {
                                    files.add(f);
                                }
                            }
                        }
                    }
                }

                // Sort newest first
                Collections.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));

                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());
                JSONArray arr = new JSONArray();

                for (File f : files) {
                    try {
                        JSONObject info = parseSessionHeader(f, sdf);
                        if (info != null) {
                            arr.put(info);
                        }
                    } catch (Exception ignored) {}
                }
                return arr.toString();
            } catch (Exception e) {
                return "[]";
            }
        }

        private void findJsonlFiles(File root, List<File> out) {
            File[] list = root.listFiles();
            if (list == null) return;
            for (File f : list) {
                if (f.isDirectory()) {
                    findJsonlFiles(f, out);
                } else if (f.getName().endsWith(".jsonl") || (f.getName().endsWith(".json") && !f.getName().endsWith(".url.json"))) {
                    out.add(f);
                }
            }
        }

        private JSONObject parseSessionHeader(File f, SimpleDateFormat sdf) {
            try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                String line1 = br.readLine();
                if (line1 == null) return null;

                JSONObject h = null;
                try {
                    h = new JSONObject(line1);
                } catch (Exception e) {
                    return null;
                }

                String sessionId = h.optString("sessionId", f.getName().replace(".jsonl", "").replace(".json", ""));
                String title = "";
                int count = 0;

                String line;
                int linesRead = 0;
                while ((line = br.readLine()) != null) {
                    linesRead++;
                    if (linesRead > 60 && !title.isEmpty()) break;
                    try {
                        JSONObject obj = new JSONObject(line);
                        String type = obj.optString("type", "");
                        String role = obj.optString("role", "");
                        String src = obj.optString("source", "");

                        boolean isUser = "user".equalsIgnoreCase(type)
                                || "user".equalsIgnoreCase(role)
                                || "USER_INPUT".equalsIgnoreCase(type)
                                || "USER_EXPLICIT".equalsIgnoreCase(src);

                        boolean isBot = "gemini".equalsIgnoreCase(type)
                                || "assistant".equalsIgnoreCase(type)
                                || "assistant".equalsIgnoreCase(role)
                                || "MODEL".equalsIgnoreCase(src);

                        if (isUser) {
                            count++;
                            if (title.isEmpty()) {
                                String txt = "";
                                Object c = obj.opt("content");
                                if (c instanceof String) {
                                    txt = (String) c;
                                } else if (c instanceof JSONArray) {
                                    JSONArray arr = (JSONArray) c;
                                    if (arr.length() > 0) {
                                        JSONObject p0 = arr.optJSONObject(0);
                                        if (p0 != null) txt = p0.optString("text", "");
                                    }
                                }
                                if (txt.isEmpty()) {
                                    JSONArray parts = obj.optJSONArray("parts");
                                    if (parts != null && parts.length() > 0) {
                                        txt = parts.getJSONObject(0).optString("text", "");
                                    }
                                }
                                txt = txt.replaceAll("<[^>]+>", "").trim();
                                if (!txt.isEmpty()) {
                                    title = txt;
                                    if (title.length() > 45) title = title.substring(0, 42) + "...";
                                }
                            }
                        } else if (isBot) {
                            count++;
                        }
                    } catch (Exception ignored) {}
                }

                if (title.isEmpty()) {
                    title = "Session " + (sessionId.length() > 8 ? sessionId.substring(0, 8) : sessionId);
                }

                JSONObject res = new JSONObject();
                res.put("sessionId", sessionId);
                res.put("title", title);
                res.put("summary", title);
                res.put("filename", f.getAbsolutePath());
                res.put("date", sdf.format(new Date(f.lastModified())));
                res.put("dateFormatted", sdf.format(new Date(f.lastModified())));
                res.put("mtime", f.lastModified());
                res.put("messageCount", count);
                return res;
            } catch (Exception e) {
                return null;
            }
        }

        @JavascriptInterface
        public String getSessionData(String target) {
            return loadSessionData(target);
        }

        @JavascriptInterface
        public String loadSessionData(String target) {
            try {
                File f = resolveSessionFile(target);
                if (f == null || !f.exists()) return "[]";

                JSONArray turns = new JSONArray();
                try (BufferedReader br = new BufferedReader(new FileReader(f))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        try {
                            JSONObject obj = new JSONObject(line);
                            String type = obj.optString("type", "");
                            String role = obj.optString("role", "");
                            String src = obj.optString("source", "");

                            boolean isUser = "user".equalsIgnoreCase(type)
                                    || "user".equalsIgnoreCase(role)
                                    || "USER_INPUT".equalsIgnoreCase(type)
                                    || "USER_EXPLICIT".equalsIgnoreCase(src);

                            boolean isBot = "gemini".equalsIgnoreCase(type)
                                    || "assistant".equalsIgnoreCase(type)
                                    || "assistant".equalsIgnoreCase(role)
                                    || "MODEL".equalsIgnoreCase(src);

                            if (!isUser && !isBot) continue;

                            String content = "";
                            Object c = obj.opt("content");
                            if (c instanceof String) {
                                content = (String) c;
                            } else if (c instanceof JSONArray) {
                                JSONArray arr = (JSONArray) c;
                                if (arr.length() > 0) {
                                    JSONObject p0 = arr.optJSONObject(0);
                                    if (p0 != null) content = p0.optString("text", "");
                                }
                            }

                            if (content.isEmpty()) {
                                JSONArray rawParts = obj.optJSONArray("rawParts");
                                if (rawParts != null && rawParts.length() > 0) {
                                    JSONObject p0 = rawParts.optJSONObject(0);
                                    if (p0 != null) content = p0.optString("text", "");
                                }
                            }

                            if (!content.isEmpty()) {
                                JSONObject turn = new JSONObject();
                                turn.put("role", isUser ? "user" : "assistant");
                                turn.put("content", content);
                                turns.put(turn);
                            }
                        } catch (Exception ignored) {}
                    }
                }
                return turns.toString();
            } catch (Exception e) {
                return "[]";
            }
        }

        private File resolveSessionFile(String target) {
            if (target == null || target.trim().isEmpty()) return null;
            File direct = new File(target);
            if (direct.exists()) return direct;

            String[] candidateDirs = new String[]{
                "/data/floworkos/.flowork/history/chats",
                "/data/floworkos/history/chats"
            };
            for (String dirPath : candidateDirs) {
                File dir = new File(dirPath);
                if (dir.exists()) {
                    List<File> found = new ArrayList<>();
                    findJsonlFiles(dir, found);
                    for (File candidate : found) {
                        if (candidate.getName().contains(target)) {
                            return candidate;
                        }
                    }
                }
            }
            return direct;
        }

        @JavascriptInterface
        public boolean deleteSession(String target) {
            try {
                File f = resolveSessionFile(target);
                boolean deleted = f != null && f.exists() && f.delete();
                toast(deleted ? "Sesi percakapan berhasil dihapus." : "Gagal menghapus file sesi.");
                return deleted;
            } catch (Exception e) {
                toast("Error deleting session: " + e.getMessage());
                return false;
            }
        }

        @JavascriptInterface
        public boolean clearAllHistory() {
            try {
                String[] candidateDirs = new String[]{
                    "/data/floworkos/.flowork/history/chats",
                    "/data/floworkos/history/chats"
                };
                for (String p : candidateDirs) {
                    File dir = new File(p);
                    if (dir.exists()) {
                        deleteRecursive(dir);
                        dir.mkdirs();
                    }
                }
                toast("All chat history cleared.");
                return true;
            } catch (Exception e) {
                toast("Error clearing history: " + e.getMessage());
                return false;
            }
        }

        private void deleteRecursive(File f) {
            if (f.isDirectory()) {
                File[] children = f.listFiles();
                if (children != null) {
                    for (File c : children) deleteRecursive(c);
                }
            }
            f.delete();
        }

        // ==========================================
        // 4. MR. FLOW AGENT EXECUTION (ASYNC & SYNC)
        // ==========================================
        private Process launchMrFlowProcess(String prompt, String sessionId) throws Exception {
            StringBuilder script = new StringBuilder();
            script.append("export FLOWORK_PORTABLE_ROOT=/data/floworkos FLOWORK_OS_ROOT=/data/floworkos HOME=/data/floworkos ");
            script.append("FLOWORK_CONNECTOR_URL=http://127.0.0.1:9099 GOOGLE_GEMINI_BASE_URL=http://127.0.0.1:9099 ");
            script.append("FLOWORK_API_KEY=flowork-sovereign-token GEMINI_API_KEY=flowork-sovereign-token && ");
            script.append("cd /data/floworkos && /system/bin/mrflow -p ");
            script.append("'").append(prompt.replace("'", "'\\''")).append("' ");
            script.append("-o text ");
            if (sessionId != null && !sessionId.trim().isEmpty()) {
                script.append("--resume ").append(sessionId.trim());
            }

            if (new File("/system/xbin/su").exists() || new File("/system/bin/su").exists()) {
                try {
                    ProcessBuilder pb = new ProcessBuilder("su", "0", "/system/bin/sh", "-c", script.toString());
                    pb.directory(new File(FLOWORK_ROOT));
                    pb.redirectErrorStream(true);
                    return pb.start();
                } catch (Exception ignored) {}
            }

            ProcessBuilder pb = new ProcessBuilder("/system/bin/sh", "-c", script.toString());
            pb.directory(new File(FLOWORK_ROOT));
            pb.redirectErrorStream(true);
            return pb.start();
        }

        @JavascriptInterface
        public void executeMrFlowTurn(String prompt, String sessionId) {
            new Thread(() -> {
                try {
                    Process p = launchMrFlowProcess(prompt, sessionId);

                    BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        sb.append(line).append("\n");
                    }
                    int exitCode = p.waitFor();

                    String reply = sb.toString().trim();
                    if (reply.isEmpty()) {
                        reply = "Perintah selesai tanpa respons teks (exit " + exitCode + ").";
                    }

                    final String finalReply = reply;
                    runOnUiThread(() -> {
                        String js = String.format("if (window.onMrFlowResponse) window.onMrFlowResponse(%s);", JSONObject.quote(finalReply));
                        webView.evaluateJavascript(js, null);
                    });
                } catch (Exception e) {
                    final String err = "Error executing mrflow: " + e.getMessage();
                    runOnUiThread(() -> {
                        String js = String.format("if (window.onMrFlowResponse) window.onMrFlowResponse(%s);", JSONObject.quote(err));
                        webView.evaluateJavascript(js, null);
                    });
                }
            }).start();
        }

        @JavascriptInterface
        public String runMrFlowTurn(String prompt, String sessionId) {
            try {
                Process p = launchMrFlowProcess(prompt, sessionId);

                BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream(), java.nio.charset.StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
                int exitCode = p.waitFor();
                String res = sb.toString().trim();
                return res.isEmpty() ? "Perintah selesai tanpa respons teks (exit " + exitCode + ")." : res;
            } catch (Exception e) {
                return "Error executing mrflow: " + e.getMessage();
            }
        }

        @JavascriptInterface
        public void toast(String message) {
            runOnUiThread(() -> Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show());
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) {
            webView.evaluateJavascript("if (typeof loadInstalledApps === 'function') { loadInstalledApps(); }", null);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (webView != null) {
            webView.evaluateJavascript("if (window.onHomePressed) { window.onHomePressed(); }", null);
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null) {
            webView.evaluateJavascript("if (window.onBackPressed) { window.onBackPressed(); }", null);
        }
    }
}
