#!/bin/bash
# SF版打包：以SF原 APK 为基础，只替换 classes.dex
set -e
BASE="/tmp/sfbase/#U7387#U571f#U52a9#U624b_0.2-M2.apk"
WORK="/sdcard/DSH P1/live/app"
OUT="${1:-/tmp/out_sf.apk}"

cd "$WORK"
CP=$(ls /usr/share/apktool/*.jar | tr '\n' ':')
echo "[1/4] smali assemble"
rm -f /tmp/_build.dex
java -Xmx2g -cp "$CP" org.jf.smali.Main assemble -o /tmp/_build.dex smali

echo "[2/4] d8"
rm -rf /tmp/_build_d8 && mkdir -p /tmp/_build_d8
java -cp /opt/d8/r8.jar com.android.tools.r8.D8 --min-api 24 \
     --lib /opt/d8/p/android-34/android.jar \
     --output /tmp/_build_d8 /tmp/_build.dex 2>&1 | grep -viE "^Warning|^Info" || true

echo "[3/4] repack"
rm -f /tmp/_build_raw.apk /tmp/_build_al.apk
python3 - "$BASE" /tmp/_build_d8/classes.dex /tmp/_build_raw.apk <<'PY'
import zipfile, sys
base, dex, out = sys.argv[1], sys.argv[2], sys.argv[3]
with zipfile.ZipFile(base) as zi, zipfile.ZipFile(out,'w',zipfile.ZIP_DEFLATED) as zo:
    for it in zi.infolist():
        if it.filename == 'classes.dex':
            continue
        zo.writestr(it, zi.read(it.filename))
    zo.write(dex, 'classes.dex', zipfile.ZIP_DEFLATED)
print(f"  {os.path.getsize(out)/1024/1024:.2f} MB" if False else "  ok")
PY

zipalign -f 4 /tmp/_build_raw.apk /tmp/_build_al.apk

echo "[4/4] sign"
apksigner sign --ks "/sdcard/DSH P1/ga/ga.jks" --ks-key-alias ga \
    --ks-pass pass:123456 --key-pass pass:123456 \
    --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true \
    --out "$OUT" /tmp/_build_al.apk
apksigner verify "$OUT" >/dev/null && echo "  签名 OK"
ls -lh "$OUT"
md5sum "$OUT" | cut -d' ' -f1
