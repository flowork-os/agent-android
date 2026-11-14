#!/usr/bin/env python3
import os

DOMAINS = [
    # Google Ad & Telemetry
    "googleads.g.doubleclick.net",
    "pagead2.googlesyndication.com",
    "adservice.google.com",
    "app-measurement.com",
    "firebase-settings.crashlytics.com",
    "crashlytics.com",
    "google-analytics.com",
    "ssl.google-analytics.com",
    "www.google-analytics.com",
    "analytics.google.com",
    "admob.com",
    "ads.google.com",
    "mobileads.google.com",
    
    # Xiaomi / MIUI / HyperOS Adware & Telemetry
    "data.mistat.xiaomi.com",
    "tracking.miui.com",
    "sa.api.intl.miui.com",
    "adv.sec.miui.com",
    "ad.xiaomi.com",
    "ad1.xiaomi.com",
    "notice.game.xiaomi.com",
    "api.ad.xiaomi.com",
    "sdkconfig.ad.xiaomi.com",
    "globalapi.ad.xiaomi.com",
    "api.ad.intl.xiaomi.com",
    "data.mistat.intl.xiaomi.com",
    "o2o.api.xiaomi.com",
    "feedback.miui.com",
    "log.ad.xiaomi.com",
    "analytics.ad.xiaomi.com",
    
    # Common Ad & Tracking Networks
    "ads.inmobi.com",
    "ad.unity3d.com",
    "unityads.unity3d.com",
    "ads.facebook.com",
    "an.facebook.com",
    "graph.facebook.com",
    "pixel.facebook.com",
    "ads.tiktok.com",
    "analytics.tiktok.com",
    "log.byteoversea.com",
    "mon.byteoversea.com",
    "ads.ironsrc.com",
    "supersonicads.com",
    "applovin.com",
    "a.applovin.com",
    "d.applovin.com",
    "vungle.com",
    "ads.mopub.com",
    "taboola.com",
    "outbrain.com",
    "adcolony.com",
    "flurry.com",
    "chartboost.com"
]

hosts_path = "/home/awenkaudico/Downloads/flowos-mobile/build/adshield_hosts"

with open(hosts_path, "w") as f:
    f.write("# FlowOS Mobile Sovereign AdShield Hosts\n")
    f.write("# 100% De-Googled & De-Bloated Protection\n")
    f.write("127.0.0.1 localhost\n")
    f.write("::1 localhost ip6-localhost ip6-loopback\n")
    f.write("10.0.2.2 flowork-host\n\n")
    f.write("# Sovereign Ad & Telemetry Null Routing\n")
    for d in DOMAINS:
        f.write(f"0.0.0.0 {d}\n")
        f.write(f"0.0.0.0 www.{d}\n")

print(f"Generated AdShield hosts at: {hosts_path} with {len(DOMAINS)} blocked root domains.")
