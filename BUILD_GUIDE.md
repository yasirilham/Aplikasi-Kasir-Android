# Build & Deployment Guide

## Panduan Build dan Deploy Aplikasi POS

### Prerequisites

Pastikan Anda sudah menginstall:
- [x] Android Studio Arctic Fox atau lebih baru
- [x] JDK 11 atau lebih baru
- [x] Android SDK (API 24 - API 36)
- [x] Git

### Project Setup

1. **Clone Repository**
```bash
git clone https://github.com/yourusername/AplikasiPOS.git
cd AplikasiPOS
```

2. **Setup Firebase**
   - Ikuti panduan di [FIREBASE_SETUP.md](FIREBASE_SETUP.md)
   - Download `google-services.json` dan letakkan di folder `app/`

3. **Open di Android Studio**
   - Open Project → Pilih folder AplikasiPOS
   - Wait for Gradle sync to complete

## Development Build

### Build Debug APK

```bash
# Via Terminal
./gradlew assembleDebug

# Output location
app/build/outputs/apk/debug/app-debug.apk
```

### Install Debug APK ke Device

```bash
# Via Terminal
./gradlew installDebug

# Atau via ADB
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Run from Android Studio

1. Pilih device/emulator
2. Klik Run button (▶️) atau Shift+F10
3. Aplikasi akan ter-install dan running

## Production Build

### 1. Generate Signing Key

```bash
keytool -genkey -v -keystore aplikasi-pos.jks -keyalg RSA -keysize 2048 -validity 10000 -alias pos-key
```

Simpan file `aplikasi-pos.jks` di tempat yang aman.

### 2. Configure Signing di build.gradle

Edit `app/build.gradle.kts`:

```kotlin
android {
    ...
    
    signingConfigs {
        create("release") {
            storeFile = file("../keystore/aplikasi-pos.jks")
            storePassword = System.getenv("KEYSTORE_PASSWORD")
            keyAlias = "pos-key"
            keyPassword = System.getenv("KEY_PASSWORD")
        }
    }
    
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
```

### 3. Set Environment Variables

```bash
# Linux/Mac
export KEYSTORE_PASSWORD="your_keystore_password"
export KEY_PASSWORD="your_key_password"

# Windows (PowerShell)
$env:KEYSTORE_PASSWORD="your_keystore_password"
$env:KEY_PASSWORD="your_key_password"

# Windows (CMD)
set KEYSTORE_PASSWORD=your_keystore_password
set KEY_PASSWORD=your_key_password
```

### 4. Build Release APK

```bash
./gradlew assembleRelease

# Output
app/build/outputs/apk/release/app-release.apk
```

### 5. Build AAB (Android App Bundle) untuk Play Store

```bash
./gradlew bundleRelease

# Output
app/build/outputs/bundle/release/app-release.aab
```

## Code Optimization

### ProGuard Rules

File `proguard-rules.pro` sudah include rules untuk:
- Firebase
- Kotlin
- Compose
- Coroutines

Tambahan rules jika diperlukan:

```proguard
# Keep data models
-keep class com.example.aplikasipos.data.model.** { *; }

# Keep Firebase classes
-keepclassmembers class com.example.aplikasipos.data.model.** {
  @com.google.firebase.firestore.PropertyName <fields>;
}
```

### Build Optimization

```kotlin
android {
    buildTypes {
        release {
            // Minify code
            isMinifyEnabled = true
            
            // Remove unused resources
            isShrinkResources = true
            
            // Enable R8 full mode
            isMinifyEnabled = true
        }
    }
    
    // Enable build cache
    buildFeatures {
        buildConfig = true
    }
}
```

## Testing

### Unit Tests

```bash
./gradlew test
```

### Instrumented Tests

```bash
./gradlew connectedAndroidTest
```

### Lint Checks

```bash
./gradlew lint

# Generate report
app/build/reports/lint-results.html
```

## Version Management

### Update Version

Edit `app/build.gradle.kts`:

```kotlin
defaultConfig {
    versionCode = 2      // Increment setiap release
    versionName = "1.1"  // Semantic versioning
}
```

### Version Naming Convention

- **Major.Minor.Patch** (1.0.0)
- Major: Breaking changes
- Minor: New features
- Patch: Bug fixes

## Deployment

### Google Play Store

1. **Prepare Store Listing**
   - App name: Aplikasi POS
   - Short description
   - Full description
   - Screenshots (min 2)
   - Feature graphic
   - App icon

2. **Upload AAB**
   - Google Play Console
   - Create Release
   - Upload app-release.aab
   - Add release notes

3. **Review & Publish**
   - Review all information
   - Submit for review
   - Wait for approval (1-3 days)

### Internal Testing

```bash
# Create internal testing track
./gradlew bundleRelease

# Upload to internal testing
# Via Play Console or API
```

### Beta Testing

- Use Firebase App Distribution
- Or Google Play Beta track

## CI/CD Setup (GitHub Actions)

Create `.github/workflows/android.yml`:

```yaml
name: Android CI

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  build:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 11
      uses: actions/setup-java@v3
      with:
        java-version: '11'
        distribution: 'adopt'
        
    - name: Grant execute permission for gradlew
      run: chmod +x gradlew
      
    - name: Build with Gradle
      run: ./gradlew build
      
    - name: Run Tests
      run: ./gradlew test
      
    - name: Build Release APK
      run: ./gradlew assembleRelease
      env:
        KEYSTORE_PASSWORD: ${{ secrets.KEYSTORE_PASSWORD }}
        KEY_PASSWORD: ${{ secrets.KEY_PASSWORD }}
```

## Monitoring & Analytics

### Firebase Crashlytics

Add to `app/build.gradle.kts`:

```kotlin
plugins {
    id("com.google.firebase.crashlytics")
}

dependencies {
    implementation("com.google.firebase:firebase-crashlytics-ktx")
}
```

### Google Analytics

```kotlin
dependencies {
    implementation("com.google.firebase:firebase-analytics-ktx")
}
```

## Performance Optimization

### 1. Enable R8

Already enabled in release build.

### 2. Reduce APK Size

```kotlin
android {
    buildTypes {
        release {
            // Split APKs by ABI
            ndk {
                abiFilters += listOf("armeabi-v7a", "arm64-v8a")
            }
        }
    }
}
```

### 3. Use App Bundle

Reduces download size by 35% on average.

## Troubleshooting

### Build Fails

```bash
# Clean build
./gradlew clean

# Invalidate cache (Android Studio)
File → Invalidate Caches → Invalidate and Restart
```

### Signing Issues

- Verify keystore password
- Check alias name
- Ensure keystore file exists

### Missing Dependencies

```bash
./gradlew dependencies
```

## Checklist Before Release

- [ ] All features tested
- [ ] No critical bugs
- [ ] Version updated
- [ ] ProGuard rules verified
- [ ] Signed with release key
- [ ] Tested on multiple devices
- [ ] Privacy policy updated
- [ ] Store listing prepared
- [ ] Screenshots updated
- [ ] Release notes written

## Resources

- [Android Developer Guide](https://developer.android.com/studio/build)
- [ProGuard Manual](https://www.guardsquare.com/manual/home)
- [Play Console Help](https://support.google.com/googleplay/android-developer)

---

**Happy Building! 🚀**

