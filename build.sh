#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME and put Android build tools 35 and JDK 17 on PATH}"
JAR="$ANDROID_HOME/platforms/android-35/android.jar"
if [[ ! -f "$JAR" ]]; then JAR="$ANDROID_HOME/android-35/android.jar"; fi
OUT="${OUT:-build}"
KEY="${SIGN_DIR:-signing}"
mkdir -p "$OUT" "$KEY"
if [[ ! -f "$KEY/key.p12" ]]; then
    (umask 077
     openssl rand -hex 28 > "$KEY/pass"
     keytool -genkeypair -keystore "$KEY/key.p12" -storepass:file "$KEY/pass" -alias mackey -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=MacKey Personal Build' )
fi
D="$(mktemp -d "$OUT/compilation.XXXXXX")"
mkdir -p "$D/classes"
aapt2 compile --dir res -o "$D/res.zip"
aapt2 link --manifest AndroidManifest.xml -I "$JAR" -o "$D/app.apk" "$D/res.zip"
javac -encoding UTF-8 --release 11 -cp "$JAR" -d "$D/classes" src/kr/mackey/jump/*.java
jar cf "$D/program.jar" -C "$D/classes" .
d8 --min-api 33 --lib "$JAR" --output "$D" "$D/program.jar"
zip -0 -X -jq "$D/app.apk" "$D/classes.dex"
zipalign -f 4 "$D/app.apk" "$D/aligned.apk"
apksigner sign --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true --v4-signing-enabled false --ks "$KEY/key.p12" --ks-pass "file:$KEY/pass" --out "$OUT/MacKey.apk" "$D/aligned.apk"
apksigner verify --verbose "$OUT/MacKey.apk"
zipalign -c 4 "$OUT/MacKey.apk"
