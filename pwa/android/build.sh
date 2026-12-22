#!/usr/bin/env bash
# Required: Android SDK 35, JDK 17+ (or ECJ_JAR), NOVA_KEYSTORE, NOVA_PASS.
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?}" "${NOVA_KEYSTORE:?}" "${NOVA_PASS:?}"
bt=${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}
jar=${ANDROID_JAR:-$ANDROID_HOME/platforms/android-35/android.jar}
out=${APK_OUTPUT:-$PWD/NOVA-Yuki-1.1.1.apk}
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
mkdir -p "$tmp"/{classes,res/drawable-nodpi}
cp -r res/* "$tmp/res/"
cp ../dist/maskable.png "$tmp/res/drawable-nodpi/mark.png"
"$bt/aapt2" compile --dir "$tmp/res" -o "$tmp/res.zip"
"$bt/aapt2" link -I "$jar" --manifest AndroidManifest.xml -A ../dist -o "$tmp/app.apk" "$tmp/res.zip"
if [[ -n ${ECJ_JAR:-} ]]; then
  java -jar "$ECJ_JAR" -1.8 -proc:none -classpath "$jar" -d "$tmp/classes" YukiActivity.java
else
  javac --release 8 -classpath "$jar" -d "$tmp/classes" YukiActivity.java
fi
"$bt/d8" --min-api 26 --lib "$jar" --output "$tmp" "$tmp"/classes/com/nova/yuki/*.class
(cd "$tmp" && zip -q app.apk classes.dex)
"$bt/zipalign" -f 4 "$tmp/app.apk" "$tmp/aligned.apk"
"$bt/apksigner" sign --ks "$NOVA_KEYSTORE" --ks-pass env:NOVA_PASS --v4-signing-enabled false --out "$out" "$tmp/aligned.apk"
"$bt/apksigner" verify --verbose "$out"
"$bt/zipalign" -c 4 "$out"
