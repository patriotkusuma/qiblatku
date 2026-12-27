#!/usr/bin/env bash
# Build APK RELEASE Qiblatku: inti Rust (arm64 + armeabi-v7a) + Kotlin.
# Prasyarat toolchain di ~/.toolchains (lihat README bagian Build).
set -euo pipefail
cd "$(dirname "$0")"

export RUSTUP_HOME="${RUSTUP_HOME:-$HOME/.toolchains/rustup}"
export CARGO_HOME="${CARGO_HOME:-$HOME/.toolchains/cargo}"
export JAVA_HOME="${JAVA_HOME:-$HOME/.toolchains/jdk-17}"
export ANDROID_HOME="${ANDROID_HOME:-$HOME/.toolchains/android-sdk}"
export ANDROID_NDK_HOME="${ANDROID_NDK_HOME:-$ANDROID_HOME/ndk/26.3.11579264}"
export PATH="$CARGO_HOME/bin:$JAVA_HOME/bin:$PATH"

echo "== Unit test inti Rust =="
(cd rust-core && cargo test --release)

echo "== Kompilasi inti Rust untuk Android arm64 + armeabi-v7a =="
(cd rust-core && cargo ndk -t arm64-v8a -t armeabi-v7a --platform 26 build --release)
mkdir -p app/src/main/jniLibs/arm64-v8a app/src/main/jniLibs/armeabi-v7a
cp rust-core/target/aarch64-linux-android/release/libqiblat_core.so \
   app/src/main/jniLibs/arm64-v8a/
cp rust-core/target/armv7-linux-androideabi/release/libqiblat_core.so \
   app/src/main/jniLibs/armeabi-v7a/

echo "sdk.dir=$ANDROID_HOME" > local.properties

GRADLE="${GRADLE:-$HOME/.toolchains/gradle-8.7/bin/gradle}"
if [ -x ./gradlew ]; then GRADLE=./gradlew; fi

# Kunci rilis dari luar repo (tidak dicetak).
CRED_FILE="${QIBLATKU_CREDENTIALS:-$HOME/.toolchains/qiblatku-release-credentials.txt}"
export QIBLATKU_KEYSTORE="${QIBLATKU_KEYSTORE:-$HOME/.toolchains/qiblatku-release.keystore}"
if [ -f "$CRED_FILE" ]; then
  export QIBLATKU_STORE_PASSWORD="$(sed -n 's/^storepass=//p' "$CRED_FILE")"
  export QIBLATKU_KEY_PASSWORD="$(sed -n 's/^keypass=//p' "$CRED_FILE")"
  export QIBLATKU_KEY_ALIAS="$(sed -n 's/^alias=//p' "$CRED_FILE")"
fi

echo "== Unit test Kotlin + build APK release =="
# Teruskan proxy lingkungan (bila ada) ke Gradle tanpa menulis kredensial ke berkas.
PROXY_ARGS=()
if [ -n "${https_proxy:-}" ]; then
  while IFS= read -r arg; do PROXY_ARGS+=("$arg"); done < <(python3 - <<'PY'
import os, urllib.parse
u = urllib.parse.urlparse(os.environ["https_proxy"])
for scheme in ("http", "https"):
    print(f"-D{scheme}.proxyHost={u.hostname}")
    print(f"-D{scheme}.proxyPort={u.port}")
    if u.username:
        print(f"-D{scheme}.proxyUser={urllib.parse.unquote(u.username)}")
    if u.password:
        print(f"-D{scheme}.proxyPassword={urllib.parse.unquote(u.password)}")
PY
)
fi
"$GRADLE" --no-daemon "${PROXY_ARGS[@]}" :app:testReleaseUnitTest :app:assembleRelease

mkdir -p dist
cp app/build/outputs/apk/release/app-release.apk dist/Qiblatku-v1.0.0-release.apk
echo "== Selesai: dist/Qiblatku-v1.0.0-release.apk =="
ls -lh dist/Qiblatku-v1.0.0-release.apk
