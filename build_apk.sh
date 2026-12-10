#!/bin/bash
# Build script for Hero Adventure Android APK

set -e

PROJECT_DIR="/tmp/hero-adventure"
BUILD_DIR="$PROJECT_DIR/build_output"

echo "======================================"
echo "Building Hero Adventure APK"
echo "======================================"

cd "$PROJECT_DIR"

# Check if gradle is available
if ! command -v gradle &> /dev/null; then
    echo "Gradle not found. Installing via SDKMAN or using wrapper..."
    # Try to use gradle wrapper if available
    if [ -f "./gradlew" ]; then
        GRADLE_CMD="./gradlew"
    else
        echo "Please install Gradle 8.5+ or Android Studio"
        echo "You can also build this project by opening it in Android Studio"
        exit 1
    fi
else
    GRADLE_CMD="gradle"
fi

echo "Cleaning previous builds..."
$GRADLE_CMD clean

echo "Building debug APK..."
$GRADLE_CMD :android:assembleDebug

echo "Building release APK..."
$GRADLE_CMD :android:assembleRelease

# Copy APKs to output directory
mkdir -p "$BUILD_DIR"

DEBUG_APK=$(find "$PROJECT_DIR/android/build/outputs/apk" -name "*.apk" -path "*debug*" 2>/dev/null | head -1)
RELEASE_APK=$(find "$PROJECT_DIR/android/build/outputs/apk" -name "*.apk" -path "*release*" 2>/dev/null | head -1)

if [ -f "$DEBUG_APK" ]; then
    cp "$DEBUG_APK" "$BUILD_DIR/hero-adventure-debug.apk"
    echo "Debug APK: $BUILD_DIR/hero-adventure-debug.apk"
    ls -lh "$BUILD_DIR/hero-adventure-debug.apk"
fi

if [ -f "$RELEASE_APK" ]; then
    cp "$RELEASE_APK" "$BUILD_DIR/hero-adventure-release.apk"
    echo "Release APK: $BUILD_DIR/hero-adventure-release.apk"
    ls -lh "$BUILD_DIR/hero-adventure-release.apk"
fi

echo ""
echo "======================================"
echo "Build complete!"
echo "======================================"
echo ""
echo "To install on device:"
echo "  adb install $BUILD_DIR/hero-adventure-debug.apk"
echo ""
echo "Or open project in Android Studio for more options."