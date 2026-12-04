#!/bin/bash

set -e

ADB="$HOME/Android/Sdk/platform-tools/adb"
EMULATOR="emulator-5554"
PACKAGE="com.example.idlefactory"

echo "🔨 Compilation..."
./gradlew assembleDebug

echo "📱 Vérification de l'émulateur..."
if ! "$ADB" devices | grep -q "$EMULATOR.*device"; then
    echo "❌ L'émulateur $EMULATOR n'est pas connecté."
    echo "Lance d'abord ton émulateur avec :"
    echo ""
    echo "~/Android/Sdk/emulator/emulator -avd \"Medium_Phone_API_36.0\" -gpu auto -no-snapshot"
    exit 1
fi

APK="app/build/outputs/apk/debug/app-debug.apk"

echo "📦 Installation de l'APK..."
"$ADB" -s "$EMULATOR" install -r "$APK"

echo "🚀 Lancement de l'application..."
"$ADB" -s "$EMULATOR" shell monkey -p "$PACKAGE" 1

echo ""
echo "✅ Application lancée !"
