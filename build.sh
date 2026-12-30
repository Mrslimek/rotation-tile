#!/usr/bin/env bash
# Minimal build without Gradle: aapt2 + javac + d8 + zipalign + apksigner.
# Requires Android SDK with platform android-37 and build-tools 37.
set -euo pipefail
cd "$(dirname "$0")"

SDK="${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}"
BUILD_TOOLS="$SDK/build-tools/37.0.0"
ANDROID_JAR="$SDK/platforms/android-37.0/android.jar"
OUT="build"
API=37
MIN_API=34

rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"

"$BUILD_TOOLS/aapt2" compile --dir res -o "$OUT/res.zip"

"$BUILD_TOOLS/aapt2" link \
    -o "$OUT/app-unsigned.apk" \
    -I "$ANDROID_JAR" \
    --manifest AndroidManifest.xml \
    --java "$OUT/gen" \
    --min-sdk-version "$MIN_API" \
    --target-sdk-version "$API" \
    --version-code 1 \
    --version-name 1.0 \
    "$OUT/res.zip"

find src "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -source 17 -target 17 -classpath "$ANDROID_JAR" \
    -d "$OUT/classes" @"$OUT/sources.txt"

# shellcheck disable=SC2046
"$BUILD_TOOLS/d8" --release --lib "$ANDROID_JAR" \
    --output "$OUT/dex" $(find "$OUT/classes" -name '*.class')

python3 -c "import zipfile,sys; zipfile.ZipFile(sys.argv[1],'a').write(sys.argv[2], sys.argv[3])" \
    "$OUT/app-unsigned.apk" "$OUT/dex/classes.dex" classes.dex

"$BUILD_TOOLS/zipalign" -f 4 "$OUT/app-unsigned.apk" "$OUT/app-aligned.apk"

if [ ! -f debug.keystore ]; then
    keytool -genkeypair \
        -keystore debug.keystore \
        -alias androiddebugkey \
        -keyalg RSA -keysize 2048 -validity 10000 \
        -storepass android -keypass android \
        -dname "CN=Android Debug,O=Android,C=US"
fi

"$BUILD_TOOLS/apksigner" sign \
    --ks debug.keystore --ks-pass pass:android --key-pass pass:android \
    --out rotation-tile.apk "$OUT/app-aligned.apk"

"$BUILD_TOOLS/apksigner" verify --verbose rotation-tile.apk
"$BUILD_TOOLS/aapt2" dump badging rotation-tile.apk | head -5
echo "Built: $(pwd)/rotation-tile.apk"
