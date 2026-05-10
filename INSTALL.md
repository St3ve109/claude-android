# Claude Android — Installation Guide

## Quick Install (from GitHub Releases)

Every time a commit is pushed to `main`, GitHub Actions automatically builds a new APK and creates a GitHub Release.

### Phone APK

1. On your Android phone, go to **Settings → Security → Install unknown apps** and enable it for your browser or Files app.
2. Open GitHub → Releases → download the latest `claude-phone-*.apk`.
3. Open the downloaded APK and tap **Install**.
4. Launch **Claude** from your app drawer.

> The app will check for new versions on startup and prompt you to download when one is available.

### Wear OS APK (Galaxy Watch / Wear OS 3+)

Install via ADB (your watch must have Developer Mode enabled):

```bash
# Enable developer mode: watch Settings → About → tap Software version 7 times
# Connect watch via Bluetooth ADB (from companion phone) or Wi-Fi ADB:
adb connect <watch-ip>:5555

# Install
adb -s <watch-ip>:5555 install claude-watch-*.apk
```

---

## Building from Source

### Prerequisites

| Tool | Version |
|------|---------|
| Android Studio | Ladybug (2024.2+) or newer |
| JDK | 17 |
| Android SDK | API 35 (Android 15) |
| Wear OS SDK | API 35 |

### Steps

```bash
# 1. Clone the repository
git clone https://github.com/YOUR_USERNAME/claude-android.git
cd claude-android

# 2. Generate the Gradle wrapper (first time only)
gradle wrapper --gradle-version 8.9

# 3. Build debug APKs
./gradlew :app:assembleDebug       # Phone
./gradlew :wear:assembleDebug      # Watch

# 4. APK locations
#   Phone: app/build/outputs/apk/debug/app-debug.apk
#   Watch: wear/build/outputs/apk/debug/wear-debug.apk
```

### Install to device via ADB

```bash
# Phone
adb install app/build/outputs/apk/debug/app-debug.apk

# Watch
adb -s <watch-ip>:5555 install wear/build/outputs/apk/debug/wear-debug.apk
```

---

## GitHub Actions (Auto CI/CD)

The workflow at `.github/workflows/build.yml`:

- **Triggers** on every push to `main` / `master`
- **Builds** both phone and watch APKs
- **Creates** a GitHub Release with both APKs attached
- **Debug** builds are always produced; **release** builds need a keystore

### Setting up release signing (optional)

1. Generate a keystore:
   ```bash
   keytool -genkey -v -keystore release.jks -alias claude \
     -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Base64-encode it:
   ```bash
   base64 -i release.jks | pbcopy    # macOS
   base64 -w 0 release.jks           # Linux
   ```

3. Add these **GitHub Secrets** (Settings → Secrets → Actions):

   | Secret | Value |
   |--------|-------|
   | `KEYSTORE_BASE64` | Base64 output from step 2 |
   | `KEYSTORE_PASSWORD` | Your keystore password |
   | `KEY_ALIAS` | `claude` (or your key alias) |
   | `KEY_PASSWORD` | Your key password |

### Updating the GitHub repo URL

The app checks `https://api.github.com/repos/YOUR_USERNAME/claude-android/releases/latest` for updates.

1. Open `gradle.properties`
2. Change `GITHUB_REPO=YOUR_USERNAME/claude-android` to your actual repo

---

## Auto-update Mechanism

When the app launches, it silently calls the GitHub Releases API. If a newer `tag_name` is found, a dialog appears with a **Download** button that opens the APK in your browser. After downloading, open it to install the update.

No Play Store required.

---

## Customising the App

### Adding your Anthropic API key

To connect Claude AI responses (currently the app shows demo data):

1. Open `app/src/main/java/com/claude/android/data/repository/` (create if needed)
2. Add a `ClaudeApiService.kt` with your API endpoint calls
3. Store the key in `local.properties` (never commit it):
   ```
   ANTHROPIC_API_KEY=sk-ant-...
   ```
4. Read it in `app/build.gradle.kts`:
   ```kotlin
   buildConfigField("String", "ANTHROPIC_API_KEY", "\"${localProps["ANTHROPIC_API_KEY"]}\"")
   ```

### Adding a new screen

1. Create `app/src/main/java/com/claude/android/ui/screens/MyScreen.kt`
2. Add a route to `ui/navigation/NavGraph.kt`
3. Link to it from wherever makes sense (home, settings, etc.)

### Changing theme colors

All colors live in `app/src/main/java/com/claude/android/ui/theme/Color.kt`. Edit the top-level `val` declarations — they cascade automatically through `ClaudeTheme`.

---

## Project Structure

```
claude-android/
├── app/                    # Phone app
│   └── src/main/
│       ├── java/com/claude/android/
│       │   ├── MainActivity.kt        # Entry point
│       │   ├── ui/
│       │   │   ├── theme/             # Colors, typography, shapes
│       │   │   ├── navigation/        # Nav graph + routes
│       │   │   ├── screens/           # One file per screen
│       │   │   └── components/        # Shared composables
│       │   ├── data/model/            # Data classes + sample data
│       │   └── util/UpdateChecker.kt  # GitHub release checker
│       └── res/                       # Resources, icons
├── wear/                   # Watch app
│   └── src/main/
│       └── java/com/claude/wear/
├── .github/workflows/      # CI/CD pipeline
│   └── build.yml
└── gradle/libs.versions.toml  # Dependency versions
```
