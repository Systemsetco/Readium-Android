# Readium - Android WebView App

![Readium Icon](app/src/main/res/mipmap-anydpi-v26/ic_launcher.png)

A production-ready Android application that wraps the Readium web app (http://readiumss.netlify.app/) into a native Android APK.

## Features

✨ **Modern Android Development**
- Built with Kotlin
- Material Design 3 UI components
- Targets Android SDK 24+ (Nougat and above)
- Optimized with ProGuard for release builds

🌐 **WebView Capabilities**
- Full JavaScript support
- DOM storage enabled
- Responsive layout support
- Hardware acceleration
- Mixed content support (HTTP/HTTPS)

🎨 **User Experience**
- Beautiful splash screen with app branding
- Pull-to-refresh functionality
- Loading progress indicator
- Smooth animations and transitions
- Zoom controls support

🔌 **Connectivity Features**
- Internet connectivity detection
- Offline error handling with custom error page
- Network state monitoring
- Graceful fallback for connection issues

📱 **Native Android Features**
- Deep linking support for readiumss.netlify.app
- Back button navigation through WebView history
- Proper lifecycle management
- File download support (ready to implement)

🎯 **Production Ready**
- Comprehensive error handling
- ProGuard configuration for code optimization
- Proper permissions management
- Release signing configuration

## Project Structure

```
ReadiumApp/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/systemset/readium/
│   │       │   └── MainActivity.kt          # Main WebView activity
│   │       ├── res/
│   │       │   ├── layout/
│   │       │   │   └── activity_main.xml    # Main layout with WebView
│   │       │   ├── values/
│   │       │   │   ├── strings.xml          # String resources
│   │       │   │   ├── colors.xml           # Color palette
│   │       │   │   └── themes.xml           # App themes
│   │       │   ├── mipmap-*/                # App icons
│   │       │   └── xml/
│   │       │       ├── backup_rules.xml     # Backup configuration
│   │       │       └── data_extraction_rules.xml
│   │       └── AndroidManifest.xml          # App manifest
│   ├── build.gradle                         # App-level Gradle config
│   └── proguard-rules.pro                   # ProGuard rules
├── gradle/
│   └── wrapper/
│       └── gradle-wrapper.properties        # Gradle wrapper config
├── build.gradle                             # Project-level Gradle config
├── settings.gradle                          # Project settings
├── gradle.properties                        # Gradle properties
├── .gitignore                              # Git ignore rules
└── README.md                               # This file
```

## Prerequisites

Before building the app, ensure you have:

- **Android Studio** (Arctic Fox or newer recommended)
- **JDK 8 or higher**
- **Android SDK** with the following components:
  - Android SDK Platform 34
  - Android SDK Build-Tools 34.0.0
  - Android SDK Platform-Tools
- **Gradle 8.0+** (included via wrapper)

## Getting Started

### 1. Clone or Download the Project

```bash
git clone <your-repository-url>
cd ReadiumApp
```

Or simply copy all the project files to your desired directory.

### 2. Open in Android Studio

1. Launch Android Studio
2. Click **File → Open**
3. Navigate to the `ReadiumApp` folder
4. Click **OK**
5. Wait for Gradle sync to complete

### 3. Build the Project

#### Debug Build (for testing)

```bash
# Using Gradle wrapper (recommended)
./gradlew assembleDebug

# On Windows
gradlew.bat assembleDebug
```

The debug APK will be generated at:
```
app/build/outputs/apk/debug/app-debug.apk
```

#### Release Build (for distribution)

```bash
# Using Gradle wrapper
./gradlew assembleRelease

# On Windows
gradlew.bat assembleRelease
```

The release APK will be generated at:
```
app/build/outputs/apk/release/app-release.apk
```

### 4. Install on Device

#### Via Android Studio
1. Connect your Android device via USB (with USB debugging enabled)
2. Click the **Run** button (green play icon) in Android Studio
3. Select your device from the list
4. The app will be installed and launched automatically

#### Via ADB (Android Debug Bridge)
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Signing the APK for Release

For production distribution, you need to sign your APK with a release keystore.

### Step 1: Generate a Keystore

```bash
keytool -genkey -v -keystore readium-release-key.keystore -alias readium -keyalg RSA -keysize 2048 -validity 10000
```

You'll be prompted to enter:
- Keystore password (remember this!)
- Key password (remember this!)
- Your name and organization details

**⚠️ IMPORTANT:** Keep your keystore file and passwords secure! You'll need them for all future updates.

### Step 2: Configure Signing in build.gradle

Add the following to `app/build.gradle` inside the `android` block:

```gradle
android {
    ...
    
    signingConfigs {
        release {
            storeFile file("../readium-release-key.keystore")
            storePassword "YOUR_KEYSTORE_PASSWORD"
            keyAlias "readium"
            keyPassword "YOUR_KEY_PASSWORD"
        }
    }
    
    buildTypes {
        release {
            signingConfig signingConfigs.release
            minifyEnabled true
            shrinkResources true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

**Security Note:** For better security, use environment variables or a separate `keystore.properties` file instead of hardcoding passwords.

### Step 3: Build Signed APK

```bash
./gradlew assembleRelease
```

The signed APK will be at:
```
app/build/outputs/apk/release/app-release.apk
```

### Step 4: Verify the Signature

```bash
jarsigner -verify -verbose -certs app/build/outputs/apk/release/app-release.apk
```

## Building an Android App Bundle (AAB)

For Google Play Store distribution, use Android App Bundle format:

```bash
./gradlew bundleRelease
```

The AAB file will be at:
```
app/build/outputs/bundle/release/app-release.aab
```

## Uploading to GitHub

### 1. Initialize Git Repository

```bash
cd ReadiumApp
git init
```

### 2. Add Files

```bash
git add .
git commit -m "Initial commit: Readium Android WebView App"
```

### 3. Create GitHub Repository

1. Go to [GitHub](https://github.com)
2. Click **New Repository**
3. Name it (e.g., "readium-android")
4. Don't initialize with README (we already have one)
5. Click **Create Repository**

### 4. Push to GitHub

```bash
git remote add origin https://github.com/YOUR_USERNAME/readium-android.git
git branch -M main
git push -u origin main
```

### 5. Add Release APK (Optional)

You can create a GitHub Release to share the APK:

1. Go to your repository on GitHub
2. Click **Releases** → **Create a new release**
3. Tag version (e.g., `v1.0.0`)
4. Upload your `app-release.apk`
5. Add release notes
6. Click **Publish release**

## Customization

### Change App Name
Edit `app/src/main/res/values/strings.xml`:
```xml
<string name="app_name">Your App Name</string>
```

### Change App Colors
Edit `app/src/main/res/values/colors.xml`:
```xml
<color name="primary">#YourColor</color>
<color name="secondary">#YourColor</color>
```

### Change Web App URL
Edit `MainActivity.kt`:
```kotlin
private val webAppUrl = "https://your-webapp-url.com/"
```

### Change Package Name
1. In Android Studio: Right-click package → **Refactor** → **Rename**
2. Update `applicationId` in `app/build.gradle`
3. Update `namespace` in `app/build.gradle`
4. Update package name in `AndroidManifest.xml`

## Troubleshooting

### Gradle Sync Failed
- Ensure you have a stable internet connection
- Try **File → Invalidate Caches / Restart**
- Check that you have the correct Android SDK installed

### App Crashes on Launch
- Check Logcat in Android Studio for error messages
- Ensure internet permission is granted
- Verify the web app URL is accessible

### WebView Shows Blank Page
- Check internet connectivity
- Verify JavaScript is enabled in WebView settings
- Check Logcat for WebView errors

### Build Failed
- Clean the project: `./gradlew clean`
- Rebuild: `./gradlew build`
- Check for Gradle version compatibility

## Permissions

The app requires the following permissions:

- **INTERNET** - Required to load the web app
- **ACCESS_NETWORK_STATE** - To check internet connectivity
- **ACCESS_WIFI_STATE** - To monitor WiFi connection
- **WRITE_EXTERNAL_STORAGE** (SDK ≤ 28) - For file downloads
- **READ_EXTERNAL_STORAGE** (SDK ≤ 32) - For file access

## Technical Details

- **Minimum SDK:** 24 (Android 7.0 Nougat)
- **Target SDK:** 34 (Android 14)
- **Compile SDK:** 34
- **Language:** Kotlin 1.9.0
- **Gradle:** 8.0
- **Android Gradle Plugin:** 8.1.0

## Dependencies

- AndroidX Core KTX: 1.12.0
- AppCompat: 1.6.1
- Material Components: 1.11.0
- ConstraintLayout: 2.1.4
- SwipeRefreshLayout: 1.1.0
- Core SplashScreen: 1.0.1

## License

This project is provided as-is for educational and commercial purposes.

## Support

For issues, questions, or contributions:
- Create an issue on GitHub
- Contact: [Your Contact Information]

## Changelog

### Version 1.0.0 (Initial Release)
- ✅ WebView implementation with full JavaScript support
- ✅ Pull-to-refresh functionality
- ✅ Splash screen
- ✅ Offline detection and error handling
- ✅ Deep linking support
- ✅ Back button navigation
- ✅ Loading progress indicator
- ✅ Material Design 3 UI

---

**Built with ❤️ for Readium**
