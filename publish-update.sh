#!/bin/bash
set -e
cd "$(dirname "$0")"

VERSION_CODE=$(sed -nE 's/^[[:space:]]*versionCode = ([0-9]+).*/\1/p' app/build.gradle.kts | head -1)
VERSION_NAME=$(sed -nE 's/^[[:space:]]*versionName = "([^"]+)".*/\1/p' app/build.gradle.kts | head -1)

if [ -z "$VERSION_CODE" ] || [ -z "$VERSION_NAME" ]; then
    echo "Could not detect software version"
    exit 1
fi

if [ -z "$JAVA_HOME" ] && [ -x "/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin/java" ]; then
    export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
fi

./gradlew assembleDebug

mkdir -p ~/Desktop/Subaru-Updates

cp app/build/outputs/apk/debug/app-debug.apk \
~/Desktop/Subaru-Updates/update.apk

cat > ~/Desktop/Subaru-Updates/version.json <<JSON
{
    "versionCode": $VERSION_CODE,
    "versionName": "$VERSION_NAME",
    "notes": "Latest Subaru Connect software update."
}
JSON

echo "Subaru Connect $VERSION_NAME published."
if UPDATE_IP=$(ipconfig getifaddr en0); then
    echo "Update server: http://$UPDATE_IP:8080"
fi
