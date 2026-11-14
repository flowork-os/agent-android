#!/usr/bin/env bash
set -euo pipefail

SDK_ROOT="/opt/floworkos/android-sdk"
BUILD_TOOLS="$SDK_ROOT/build-tools/34.0.0"
PLATFORM="$SDK_ROOT/platforms/android-34/android.jar"
PROJECT_DIR="/home/awenkaudico/Downloads/flowos-mobile"
SRC_DIR="$PROJECT_DIR/src/companion"
BUILD_DIR="$PROJECT_DIR/build/companion"
OUT_DIR="$PROJECT_DIR/output"
KEYSTORE="$PROJECT_DIR/build/debug.keystore"

echo "=== [1/6] Initializing Build Workspace ==="
rm -rf "$BUILD_DIR"
mkdir -p "$BUILD_DIR/gen" "$BUILD_DIR/obj" "$BUILD_DIR/compiled_res" "$OUT_DIR"

if [ ! -f "$KEYSTORE" ]; then
    echo "Generating debug signing keystore..."
    keytool -genkey -v -keystore "$KEYSTORE" -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Flowork, OU=Mobile, O=FloworkOS, C=US"
fi

echo "=== [2/6] Compiling Android Resources (aapt2 compile) ==="
"$BUILD_TOOLS/aapt2" compile --dir "$SRC_DIR/res" -o "$BUILD_DIR/compiled_res.zip"

echo "=== [3/6] Linking Resources & Manifest (aapt2 link) ==="
"$BUILD_TOOLS/aapt2" link \
    -I "$PLATFORM" \
    --manifest "$SRC_DIR/AndroidManifest.xml" \
    -A "$SRC_DIR/assets" \
    -o "$BUILD_DIR/app-unaligned.apk" \
    --java "$BUILD_DIR/gen" \
    "$BUILD_DIR/compiled_res.zip" \
    --auto-add-overlay

echo "=== [4/6] Compiling Java Sources (javac) ==="
javac -encoding UTF-8 \
    -cp "$PLATFORM" \
    -d "$BUILD_DIR/obj" \
    "$BUILD_DIR/gen/com/flowork/companion/R.java" \
    "$SRC_DIR/src/com/flowork/companion/MainActivity.java"

echo "=== [5/6] Converting Bytecode to Dalvik Executable (d8) ==="
"$BUILD_TOOLS/d8" --lib "$PLATFORM" --output "$BUILD_DIR" $(find "$BUILD_DIR/obj" -name "*.class")

(cd "$BUILD_DIR" && zip -u app-unaligned.apk classes.dex)

echo "=== [6/6] Zipalign & Apksigner ==="
"$BUILD_TOOLS/zipalign" -f 4 "$BUILD_DIR/app-unaligned.apk" "$BUILD_DIR/app-aligned.apk"

"$BUILD_TOOLS/apksigner" sign \
    --ks "$KEYSTORE" \
    --ks-pass pass:android \
    --key-pass pass:android \
    --out "$OUT_DIR/MrFlowCompanion.apk" \
    "$BUILD_DIR/app-aligned.apk"

echo "=== BUILD SUCCESSFUL ==="
ls -lh "$OUT_DIR/MrFlowCompanion.apk"
