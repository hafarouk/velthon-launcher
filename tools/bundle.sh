#!/usr/bin/env bash
# Builds an Android App Bundle (.aab, unsigned) from an apktool project, for Google Play.
#   tools/bundle.sh <project dir> <dex dir or -> <out.aab> <minSdk> <targetSdk> <versionCode> <versionName>
# Needs: aapt2 on PATH, ANDROID_JAR (the platform to link against), BUNDLETOOL (bundletool-all.jar).
set -e
P=$(realpath "$1"); DEX="$2"; [ "$DEX" != "-" ] && DEX=$(realpath "$DEX"); OUT=$(realpath -m "$3"); MIN=$4; TGT=$5; VC=$6; VN=$7
T=$(mktemp -d)
aapt2 compile --dir "$P/res" -o "$T/res.zip"
aapt2 link --proto-format -o "$T/base.apk" -I "$ANDROID_JAR" --manifest "$P/AndroidManifest.xml" \
  --min-sdk-version "$MIN" --target-sdk-version "$TGT" --version-code "$VC" --version-name "$VN" --auto-add-overlay "$T/res.zip"
mkdir "$T/base" && cd "$T/base" && unzip -q ../base.apk && mkdir manifest && mv AndroidManifest.xml manifest/
[ -d "$P/assets" ] && cp -r "$P/assets" assets
if [ "$DEX" != "-" ]; then mkdir dex && cp "$DEX"/*.dex dex/; fi
zip -qr ../base.zip .
java -jar "$BUNDLETOOL" build-bundle --modules="$T/base.zip" --output="$OUT" --overwrite
java -jar "$BUNDLETOOL" validate --bundle="$OUT" | head -5
ls -la "$OUT"
