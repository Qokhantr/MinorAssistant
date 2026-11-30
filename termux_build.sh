#!/data/data/com.termux/files/usr/bin/bash
set -euo pipefail
cd "$(dirname "$0")"

if [[ "$PWD" == /storage/* || "$PWD" == "$HOME/storage"* ]]; then
  echo "HATA: Proje ortak depolamada görünüyor. Önce ~/MinorAssistant içine kopyalayın."
  exit 1
fi

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/android-sdk}}"
export ANDROID_HOME="$SDK"
export ANDROID_SDK_ROOT="$SDK"

if [[ ! -f "$SDK/platforms/android-35/android.jar" ]]; then
  echo "HATA: $SDK/platforms/android-35/android.jar bulunamadı."
  echo "Önce android-35 platform paketini kurup android.jar dosyasını bu konuma yerleştirin."
  exit 1
fi

# Termux yerel aapt2 varsa Gradle'a bildir (ARM64 uyumluluğu için kritik)
AAPT2_ARG=""
if command -v aapt2 >/dev/null 2>&1; then
  AAPT2_PATH="$(command -v aapt2)"
  AAPT2_ARG="-Pandroid.aapt2FromMavenOverride=$AAPT2_PATH"
  echo "Termux yerel aapt2 kullanılacak: $AAPT2_PATH"
fi

if command -v gradle >/dev/null 2>&1; then
  GRADLE_CMD="gradle"
else
  GRADLE_VERSION="8.9"
  GRADLE_HOME_DIR="$HOME/.local/gradle/gradle-$GRADLE_VERSION"
  GRADLE_CMD="$GRADLE_HOME_DIR/bin/gradle"
  if [[ ! -x "$GRADLE_CMD" ]]; then
    mkdir -p "$HOME/.local/gradle"
    TMP_ZIP="$TMPDIR/gradle-$GRADLE_VERSION-bin.zip"
    echo "Gradle $GRADLE_VERSION indiriliyor..."
    curl -fL "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip" -o "$TMP_ZIP"
    unzip -q -o "$TMP_ZIP" -d "$HOME/.local/gradle"
    rm -f "$TMP_ZIP"
  fi
fi

"$GRADLE_CMD" --no-daemon $AAPT2_ARG :app:assembleDebug

mkdir -p "$HOME/storage/shared/Download" 2>/dev/null || true
cp -f app/build/outputs/apk/debug/app-debug.apk "$HOME/storage/shared/Download/MinorAssistant.apk" 2>/dev/null || true

echo ""
echo "BAŞARILI! APK hazır: app/build/outputs/apk/debug/app-debug.apk"
echo "Ayrıca Downloads klasörüne MinorAssistant.apk olarak kopyalandı."
