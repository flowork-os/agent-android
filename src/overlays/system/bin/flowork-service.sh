#!/system/bin/sh
export FLOWORK_PORTABLE_ROOT=/data/floworkos
export FLOWORK_OS_ROOT=/data/floworkos
export HOME=/data/floworkos
export PATH=/system/bin:/system/xbin:$PATH

umask 000
setenforce 0 2>/dev/null || true

if [ ! -f /system/etc/resolv.conf ]; then
    echo "nameserver 1.1.1.1" > /system/etc/resolv.conf
    echo "nameserver 8.8.8.8" >> /system/etc/resolv.conf
    chmod 644 /system/etc/resolv.conf
fi

exec /system/bin/flowork-connector > /data/floworkos/connector.log 2>&1
