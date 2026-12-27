#!/usr/bin/env bash
# Build APK RELEASE Qiblatku Jam (Wear OS) TANPA Gradle
# (kotlinc + aapt2 + d8 + apksigner), meniru tools/build-manual.sh.
#
# Aplikasi jam adalah modul terpisah di wear/ dengan paket
# id.qiblatku.wear; skrip ini tidak menyentuh berkas aplikasi HP.
# Framework Android murni tanpa AndroidX/pustaka Wearable (tidak
# tersedia offline), jadi tidak ada sinkronisasi data dari HP.
# Lihat wear/README.md untuk keterbatasannya.
set -euo pipefail
cd "$(dirname "$0")/.."
ROOT="$PWD"

export JAVA_HOME="${JAVA_HOME:-$HOME/.toolchains/jdk-17}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/.toolchains/android-sdk}"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$ANDROID_HOME/build-tools/34.0.0"
ANDROID_JAR="$ANDROID_HOME/platforms/android-34/android.jar"
KOTLINC_HOME="${KOTLINC_HOME:-$HOME/.toolchains/kotlinc}"
WORK="$ROOT/wear/build"
OUT="dist/Qiblatku-Wear-v2.0.0-release.apk"
# Sidik jari SHA-256 sertifikat kunci rilis Qiblatku yang diharapkan.
EXPECTED_FINGERPRINT="79f0bbba970050774934410b5cea9c3508e5d91557f99665e15b93d0cf9143de"
rm -rf "$WORK"
mkdir -p "$WORK/gen" "$WORK/classes" "$WORK/dex" "$WORK/test-classes" dist

echo "== Unit test Kotlin (perhitungan jadwal/kiblat jam) =="
"$KOTLINC_HOME/bin/kotlinc" -J-Xmx512m \
  wear/src/main/java/id/qiblatku/wear/PrayerCalc.kt \
  wear/src/test/java/id/qiblatku/wear/PrayerCalcTest.kt \
  -cp "$HOME/.toolchains/junit.jar:$HOME/.toolchains/hamcrest.jar" \
  -d "$WORK/test-classes"
java -Xmx256m -cp "$WORK/test-classes:$KOTLINC_HOME/lib/kotlin-stdlib.jar:$HOME/.toolchains/junit.jar:$HOME/.toolchains/hamcrest.jar" \
  org.junit.runner.JUnitCore id.qiblatku.wear.PrayerCalcTest

echo "== Kompilasi sumber daya (aapt2) =="
"$BT/aapt2" compile --dir wear/src/main/res -o "$WORK/compiled-res.zip"
"$BT/aapt2" link \
  -o "$WORK/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest wear/src/main/AndroidManifest.xml \
  --java "$WORK/gen" \
  --min-sdk-version 26 \
  --target-sdk-version 34 \
  --version-code 1 \
  --version-name "2.0.0" \
  "$WORK/compiled-res.zip"

echo "== Kompilasi Kotlin + R.java =="
javac -cp "$ANDROID_JAR" -d "$WORK/classes" $(find "$WORK/gen" -name '*.java')
"$KOTLINC_HOME/bin/kotlinc" -J-Xmx768m \
  -cp "$ANDROID_JAR:$WORK/classes" \
  -jvm-target 17 \
  -d "$WORK/classes" \
  wear/src/main/java/id/qiblatku/wear/*.kt

echo "== Dex (d8) =="
(cd "$WORK/classes" && jar cf "$WORK/classes.jar" .)
"$BT/d8" --release --lib "$ANDROID_JAR" --min-api 26 --output "$WORK/dex" \
  "$WORK/classes.jar" "$KOTLINC_HOME/lib/kotlin-stdlib.jar"

echo "== Kemas APK =="
python3 - <<'PY'
import zipfile, shutil, os
work = os.path.join(os.getcwd(), "wear", "build")
shutil.copy(os.path.join(work, "unsigned.apk"), os.path.join(work, "packaged.apk"))
with zipfile.ZipFile(os.path.join(work, "packaged.apk"), "a") as apk:
    apk.write(os.path.join(work, "dex/classes.dex"), "classes.dex",
              compress_type=zipfile.ZIP_DEFLATED)
print("terkemas")
PY
"$BT/zipalign" -p -f 4 "$WORK/packaged.apk" "$WORK/aligned.apk"

echo "== Tanda tangan RELEASE =="
# Kunci rilis khusus Qiblatku di luar repo (sama dengan aplikasi HP);
# kredensial dibaca dari berkas di luar repo dan tidak dicetak.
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
  --out "$OUT" "$WORK/aligned.apk"
unset STOREPASS KEYPASS

echo "== Verifikasi =="
"$BT/apksigner" verify --verbose --print-certs "$OUT" > "$WORK/verify.txt"
cat "$WORK/verify.txt"
FINGERPRINT="$(sed -n 's/.*certificate SHA-256 digest: //p' "$WORK/verify.txt" | head -n 1 | tr -d ': ' | tr 'A-F' 'a-f')"
if [ "$FINGERPRINT" != "$EXPECTED_FINGERPRINT" ]; then
  echo "Sidik jari sertifikat tidak cocok: $FINGERPRINT" >&2
  echo "Diharapkan: $EXPECTED_FINGERPRINT" >&2
  exit 1
fi
echo "Sidik jari sertifikat cocok: $FINGERPRINT"
"$BT/zipalign" -c -p 4 "$OUT"
"$BT/aapt2" dump badging "$OUT" > "$WORK/badging.txt"
grep -E "^package:|^sdkVersion:|^targetSdkVersion:|^application-label:|uses-feature:" "$WORK/badging.txt"
if grep -q "^application-debuggable" "$WORK/badging.txt"; then
  echo "APK masih debuggable, seharusnya release." >&2
  exit 1
fi
echo "debuggable=false terkonfirmasi (tidak ada application-debuggable)."
echo "== Selesai =="
ls -lh "$OUT"
sha256sum "$OUT"
