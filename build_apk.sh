#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
cd ~/MinorAssistant

JAR="$HOME/android-sdk/platforms/android-34/android.jar"
[ -f "$JAR" ] || JAR="$HOME/android-sdk/platforms/android-35/android.jar"
[ -f "$JAR" ] || { echo "HATA: android.jar bulunamadi"; exit 1; }

OUT="build_direct"
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/obj" "$OUT/dex"

aapt2 compile --dir app/src/main/res -o "$OUT/obj"
aapt2 link -o "$OUT/unsigned.apk" \
  -I "$JAR" \
  --manifest app/src/main/AndroidManifest.xml \
  --java "$OUT/gen" \
  "$OUT/obj"/*.flat

SRCS=$(find app/src/main/java "$OUT/gen" -name "*.java")
javac -source 1.8 -target 1.8 -encoding UTF-8 -cp "$JAR" -d "$OUT/obj" $SRCS

d8 --min-api 26 --lib "$JAR" --output "$OUT/dex" $(find "$OUT/obj" -name "*.class")

cp "$OUT/unsigned.apk" "$OUT/aligned_ready.apk"
zip -j "$OUT/aligned_ready.apk" "$OUT/dex/classes.dex" >/dev/null

KEY="$HOME/.android/debug.keystore"
mkdir -p "$HOME/.android"
if [ ! -f "$KEY" ]; then
  keytool -genkeypair -v -keystore "$KEY" -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi

apksigner sign --ks "$KEY" --ks-pass pass:android --key-pass pass:android --out "$OUT/MinorAssistant.apk" "$OUT/aligned_ready.apk"
mkdir -p "$HOME/storage/shared/Download" 2>/dev/null || true
cp -f "$OUT/MinorAssistant.apk" "$HOME/storage/shared/Download/MinorAssistant.apk" 2>/dev/null || true
echo "TAMAM: $HOME/storage/shared/Download/MinorAssistant.apk"
