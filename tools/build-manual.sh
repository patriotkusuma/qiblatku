#!/usr/bin/env bash
# Build APK RELEASE Qiblatku TANPA Gradle (kotlinc + aapt2 + d8 + apksigner).
#
# Kenapa ada: di VM pengembangan ini daemon Gradle tidak bisa berkomunikasi
# dengan kliennya ("Could not receive a message from the daemon") dan RAM
# sangat terbatas, jadi APK prototipe dibangun manual. Proyek tetap proyek
# Gradle standar (lihat build-apk.sh) untuk Android Studio / mesin normal.
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"

export JAVA_HOME="${JAVA_HOME:-$HOME/.toolchains/jdk-17}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/.toolchains/android-sdk}"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_HOME/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_HOME/platforms/android-34/android.jar"
KOTLINC_HOME="${KOTLINC_HOME:-$HOME/.toolchains/kotlinc}"
WORK="$ROOT/build-manual"
rm -rf "$WORK"
mkdir -p "$WORK/gen" "$WORK/classes" "$WORK/dex" dist

echo "== Unit test Kotlin (logika penjadwalan) =="
"$KOTLINC_HOME/bin/kotlinc" -J-Xmx512m \
  app/src/main/java/id/qiblatku/app/ScheduleLogic.kt \
  app/src/main/java/id/qiblatku/app/TrackerLogic.kt \
  app/src/main/java/id/qiblatku/app/DuaData.kt \
  app/src/main/java/id/qiblatku/app/DzikirLogic.kt \
  app/src/main/java/id/qiblatku/app/StoreSchema.kt \
  app/src/main/java/id/qiblatku/app/V03Logic.kt \
  app/src/main/java/id/qiblatku/app/QuranData.kt \
  app/src/main/java/id/qiblatku/app/BelajarData.kt \
  app/src/main/java/id/qiblatku/app/BelajarLogic.kt \
  app/src/main/java/id/qiblatku/app/TrackerStore.kt \
  app/src/main/java/id/qiblatku/app/Personalization.kt \
  app/src/main/java/id/qiblatku/app/BackupLogic.kt \
  app/src/main/java/id/qiblatku/app/V10Logic.kt \
  app/src/main/java/id/qiblatku/app/V11Logic.kt \
  app/src/main/java/id/qiblatku/app/MurottalLogic.kt \
  app/src/main/java/id/qiblatku/app/MosqueLogic.kt \
  app/src/main/java/id/qiblatku/app/HabitLogic.kt \
  app/src/main/java/id/qiblatku/app/I18n.kt \
  app/src/main/java/id/qiblatku/app/I18nExact.kt \
  app/src/main/java/id/qiblatku/app/I18nPhrases.kt \
  app/src/main/java/id/qiblatku/app/EncryptedBackup.kt \
  app/src/main/java/id/qiblatku/app/OnboardingLogic.kt \
  app/src/main/java/id/qiblatku/app/TajwidData.kt \
  app/src/main/java/id/qiblatku/app/TajwidLessons.kt \
  app/src/main/java/id/qiblatku/app/TajwidLessonsLanjutan.kt \
  app/src/main/java/id/qiblatku/app/TajwidQuizData.kt \
  app/src/main/java/id/qiblatku/app/QuranReadingLogic.kt \
  app/src/main/java/id/qiblatku/app/NavigationLogic.kt \
  app/src/main/java/id/qiblatku/app/DeveloperLogic.kt \
  app/src/main/java/id/qiblatku/app/RouteLogic.kt \
  app/src/main/java/id/qiblatku/app/PenetapanLogic.kt \
  app/src/main/java/id/qiblatku/app/HafalanLogic.kt \
  app/src/main/java/id/qiblatku/app/QuranDeepLogic.kt \
  app/src/main/java/id/qiblatku/app/HalalLogic.kt \
  app/src/main/java/id/qiblatku/app/AnimationLogic.kt \
  app/src/test/java/id/qiblatku/app/ScheduleLogicTest.kt \
  app/src/test/java/id/qiblatku/app/V02LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V03LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V04LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V05CalcTest.kt \
  app/src/test/java/id/qiblatku/app/V05BackupTest.kt \
  app/src/test/java/id/qiblatku/app/V10LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V101LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V11V12LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V13LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V14LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V141LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V20LogicTest.kt \
  app/src/test/java/id/qiblatku/app/V20CryptoTest.kt \
  app/src/test/java/id/qiblatku/app/V20TajwidTest.kt \
  app/src/test/java/id/qiblatku/app/V203TajwidTest.kt \
  app/src/test/java/id/qiblatku/app/V204TajwidReadingTest.kt \
  app/src/test/java/id/qiblatku/app/V210ReadingTest.kt \
  app/src/test/java/id/qiblatku/app/V211RevisionTest.kt \
  app/src/test/java/id/qiblatku/app/V212AlertTest.kt \
  app/src/test/java/id/qiblatku/app/V213WordHighlightTest.kt \
  app/src/test/java/id/qiblatku/app/V214ReciterTest.kt \
  app/src/test/java/id/qiblatku/app/V220RedesignTest.kt \
  app/src/test/java/id/qiblatku/app/V221ReciterDropdownTest.kt \
  app/src/test/java/id/qiblatku/app/V222DeveloperTest.kt \
  app/src/test/java/id/qiblatku/app/V230GuideTest.kt \
  app/src/test/java/id/qiblatku/app/V231HomeQuranTest.kt \
  app/src/test/java/id/qiblatku/app/V240PenetapanTest.kt \
  app/src/test/java/id/qiblatku/app/V250HafalanTest.kt \
  app/src/test/java/id/qiblatku/app/V260QuranDeepTest.kt \
  app/src/test/java/id/qiblatku/app/V270HalalTest.kt \
  app/src/test/java/id/qiblatku/app/V271AutoLocationTest.kt \
  app/src/test/java/id/qiblatku/app/V273AnimationTest.kt \
  -cp "$ANDROID_JAR:$HOME/.toolchains/junit.jar:$HOME/.toolchains/hamcrest.jar" \
  -d "$WORK/test-classes"
java -Xmx256m -cp "$WORK/test-classes:$KOTLINC_HOME/lib/kotlin-stdlib.jar:$HOME/.toolchains/junit.jar:$HOME/.toolchains/hamcrest.jar" \
  org.junit.runner.JUnitCore id.qiblatku.app.ScheduleLogicTest id.qiblatku.app.V02LogicTest id.qiblatku.app.V03LogicTest id.qiblatku.app.V04LogicTest id.qiblatku.app.V05CalcTest id.qiblatku.app.V05BackupTest id.qiblatku.app.V10LogicTest id.qiblatku.app.V101LogicTest id.qiblatku.app.V11V12LogicTest id.qiblatku.app.V13LogicTest id.qiblatku.app.V14LogicTest id.qiblatku.app.V141LogicTest id.qiblatku.app.V20LogicTest id.qiblatku.app.V20CryptoTest id.qiblatku.app.V20TajwidTest id.qiblatku.app.V203TajwidTest id.qiblatku.app.V204TajwidReadingTest id.qiblatku.app.V210ReadingTest id.qiblatku.app.V211RevisionTest id.qiblatku.app.V212AlertTest id.qiblatku.app.V213WordHighlightTest id.qiblatku.app.V214ReciterTest id.qiblatku.app.V220RedesignTest id.qiblatku.app.V221ReciterDropdownTest id.qiblatku.app.V222DeveloperTest id.qiblatku.app.V230GuideTest id.qiblatku.app.V231HomeQuranTest id.qiblatku.app.V240PenetapanTest id.qiblatku.app.V250HafalanTest id.qiblatku.app.V260QuranDeepTest id.qiblatku.app.V270HalalTest id.qiblatku.app.V271AutoLocationTest id.qiblatku.app.V273AnimationTest

VERSION_CODE="$(sed -n 's/.*versionCode = \([0-9]*\).*/\1/p' app/build.gradle.kts | head -1)"
VERSION_NAME="$(sed -n 's/.*versionName = "\([^"]*\)".*/\1/p' app/build.gradle.kts | head -1)"
echo "== Kompilasi sumber daya (aapt2) =="
# aapt2 manual butuh atribut package (Gradle menyuntikkannya dari namespace).
sed 's|<manifest |<manifest package="id.qiblatku.app" |' \
  app/src/main/AndroidManifest.xml > "$WORK/AndroidManifest.xml"
"$BT/aapt2" compile --dir app/src/main/res -o "$WORK/compiled-res.zip"
"$BT/aapt2" link \
  -o "$WORK/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$WORK/AndroidManifest.xml" \
  --java "$WORK/gen" \
  --min-sdk-version 26 \
  --target-sdk-version 34 \
  --version-code "$VERSION_CODE" \
  --version-name "$VERSION_NAME" \
  "$WORK/compiled-res.zip"

echo "== Kompilasi Kotlin + R.java =="
javac -cp "$ANDROID_JAR" -d "$WORK/classes" $(find "$WORK/gen" -name '*.java')
"$KOTLINC_HOME/bin/kotlinc" -J-Xmx768m \
  -cp "$ANDROID_JAR:$WORK/classes" \
  -jvm-target 17 \
  -d "$WORK/classes" \
  $(find app/src/main/java -name '*.kt' | sort)

echo "== Dex (d8) =="
(cd "$WORK/classes" && jar cf "$WORK/classes.jar" .)
"$BT/d8" --release --lib "$ANDROID_JAR" --min-api 26 --output "$WORK/dex" \
  "$WORK/classes.jar" "$KOTLINC_HOME/lib/kotlin-stdlib.jar"

echo "== Kemas APK (dex + pustaka Rust) =="
python3 - <<'PY'
import zipfile, shutil, os
work = os.path.join(os.getcwd(), "build-manual")
shutil.copy(os.path.join(work, "unsigned.apk"), os.path.join(work, "packaged.apk"))
with zipfile.ZipFile(os.path.join(work, "packaged.apk"), "a") as apk:
    apk.write(os.path.join(work, "dex/classes.dex"), "classes.dex",
              compress_type=zipfile.ZIP_DEFLATED)
    # .so disimpan tanpa kompresi agar bisa dimuat langsung & disejajarkan halaman.
    # Aset Al-Qur'an (Tanzil, verbatim) dikemas terkompresi di APK.
    for asset in ("quran_uthmani.txt", "quran_id.txt",
                  "fonts/amiri_quran.ttf", "fonts/OFL.txt"):
        apk.write(os.path.join("app/src/main/assets", asset),
                  os.path.join("assets", asset),
                  compress_type=zipfile.ZIP_DEFLATED)
    for abi in ("arm64-v8a", "armeabi-v7a"):
        apk.write(f"app/src/main/jniLibs/{abi}/libqiblat_core.so",
                  f"lib/{abi}/libqiblat_core.so",
                  compress_type=zipfile.ZIP_STORED)
print("terkemas")
PY
"$BT/zipalign" -p -f 4 "$WORK/packaged.apk" "$WORK/aligned.apk"

VERSION_NAME="$(sed -n 's/.*versionName = "\([^"]*\)".*/\1/p' app/build.gradle.kts | head -1)"
OUT_APK="dist/Qiblatku-v${VERSION_NAME}-release.apk"
echo "== Tanda tangan RELEASE =="
# Kunci rilis khusus Qiblatku di luar repo; kredensial tidak dicetak.
KEYSTORE="${QIBLATKU_KEYSTORE:-$HOME/.toolchains/qiblatku-release.keystore}"
CRED_FILE="${QIBLATKU_CREDENTIALS:-$HOME/.toolchains/qiblatku-release-credentials.txt}"
if [ ! -f "$KEYSTORE" ] || [ ! -f "$CRED_FILE" ]; then
  echo "Keystore/kredensial rilis tidak ditemukan di luar repo." >&2
  echo "Lihat docs/PLAY_STORE.md bagian kunci rilis." >&2
  exit 1
fi
STOREPASS="$(sed -n 's/^storepass=//p' "$CRED_FILE")"
KEYPASS="$(sed -n 's/^keypass=//p' "$CRED_FILE")"
KEY_ALIAS="$(sed -n 's/^alias=//p' "$CRED_FILE")"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$STOREPASS" --key-pass "pass:$KEYPASS" \
  --out "$OUT_APK" "$WORK/aligned.apk"
unset STOREPASS KEYPASS
"$BT/apksigner" verify "$OUT_APK"
echo "== Selesai =="
ls -lh "$OUT_APK"
