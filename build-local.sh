#!/bin/bash
# Local build script for AndraxAI
# Usage: ./build-local.sh [debug|release]

set -e

BUILD_TYPE="${1:-debug}"
PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

echo "🔨 Building AndraxAI (${BUILD_TYPE})..."

# Check prerequisites
check_command() {
    if ! command -v "$1" &> /dev/null; then
        echo "❌ $1 not found. Please install it first."
        exit 1
    fi
}

check_command java
check_command ./gradlew

# Check Android SDK
if [ -z "$ANDROID_HOME" ] && [ -z "$ANDROID_SDK_ROOT" ]; then
    echo "⚠️  ANDROID_HOME not set. Trying default locations..."
    export ANDROID_HOME="$HOME/Android/Sdk"
    export ANDROID_SDK_ROOT="$HOME/Android/Sdk"
fi

if [ ! -d "$ANDROID_HOME" ]; then
    echo "❌ Android SDK not found at $ANDROID_HOME"
    echo "   Install Android Studio or command line tools"
    exit 1
fi

echo "✅ Android SDK: $ANDROID_HOME"

# Build
cd "$PROJECT_DIR"

echo "📦 Building ${BUILD_TYPE} APK..."
if [ "$BUILD_TYPE" = "release" ]; then
    if [ -z "$KEYSTORE_PATH" ] || [ -z "$KEYSTORE_PASSWORD" ] || [ -z "$KEY_ALIAS" ] || [ -z "$KEY_PASSWORD" ]; then
        echo "⚠️  Release signing not configured. Building unsigned release APK."
        ./gradlew assembleRelease -Pandroid.injected.signing.store.file="" \
                                  -Pandroid.injected.signing.store.password="" \
                                  -Pandroid.injected.signing.key.alias="" \
                                  -Pandroid.injected.signing.key.password=""
    else
        ./gradlew assembleRelease
    fi
    APK_PATH="app/build/outputs/apk/release/app-release.apk"
else
    ./gradlew assembleDebug
    APK_PATH="app/build/outputs/apk/debug/app-debug.apk"
fi

# Verify APK
if [ -f "$APK_PATH" ]; then
    APK_SIZE=$(du -h "$APK_PATH" | cut -f1)
    echo "✅ Build successful!"
    echo "📱 APK: $APK_PATH"
    echo "📦 Size: $APK_SIZE"
    
    # Show APK info
    if command -v aapt &> /dev/null; then
        echo ""
        echo "📋 APK Info:"
        aapt dump badging "$APK_PATH" | head -20
    fi
else
    echo "❌ APK not found at $APK_PATH"
    exit 1
fi

# Optional: Install to connected device
if [ "$2" = "install" ] && command -v adb &> /dev/null; then
    echo "📲 Installing to device..."
    adb install -r "$APK_PATH"
    echo "✅ Installed!"
fi