# NOVA — Android browser with Yuki

NOVA is a native Android application built with Kotlin, Jetpack Compose, Material 3 and Android WebView. It is not a PWA and does not wrap a remote website.

## Included in this starter release

- Native Compose interface with a dark violet theme, accent colors, adjustable panels, corner radius, UI scale and gallery wallpaper.
- Real Android WebView with address/search input, direct URL opening, Google/DuckDuckGo/Bing search, quick links, multiple tabs, back/home/reload actions, history and bookmarks.
- Yuki chat with persistent local chat history.
- DeepSeek, Groq and Google Gemini API connections with editable model names.
- Provider API keys encrypted with AES-GCM using Android Keystore.
- User-created assistant profiles with editable name, personality, style, avatar color and gallery avatar image.
- GitHub Actions workflow that runs unit tests and publishes the debug APK as an Actions artifact.

## Requirements

- Android Studio version that supports Android Gradle Plugin 9.6.0.
- JDK 17 or newer (the CI workflow uses JDK 21).
- Android SDK Platform 36 and Android Build Tools 37.0.0.
- Gradle 9.9.3 (the GitHub workflow installs it and generates the Gradle wrapper automatically).
- Minimum device OS: Android 8.0 / API 26. Target SDK: Android 16 / API 36.

## Open and build in Android Studio

1. Extract the project and open the `nova-android` folder in Android Studio.
2. Install Android SDK Platform 36 and Build Tools 37.0.0 in **Tools → SDK Manager**.
3. Set Gradle JDK to JDK 17 or 21 in **Settings → Build, Execution, Deployment → Build Tools → Gradle**.
4. The included `gradlew` bootstrap script downloads Gradle 9.9.3 and verifies its SHA-256 checksum on first use. Android Studio can use the project wrapper configuration.
5. Run the `app` configuration or execute `assembleDebug` from the Gradle tool window.

The debug APK is written to:

`app/build/outputs/apk/debug/app-debug.apk`

## GitHub Actions build

1. Create a new empty GitHub repository named `NOVA` (or any name you prefer).
2. Upload the contents of this folder to the repository's `main` branch.
3. Open the **Actions** tab. The `Android APK` workflow starts on push; it can also be started manually with **Run workflow**.
4. Open the successful workflow run and download the `NOVA-debug-apk` artifact.
5. Extract the artifact ZIP; it contains `app-debug.apk`.

No API key is required to build the APK. To use Yuki with a provider, add that provider's API key in **NOVA → Настройки → API-ключи**. Keys are encrypted on the device and are not included in the repository or APK.

## Notes and limitations

- API model identifiers can change. NOVA lets you edit the selected provider's model name in settings.
- The first version keeps one shared chat timeline for the selected assistant profiles.
- WebView uses the Android System WebView installed on the device. It follows Android Safe Browsing behavior and does not apply an application-level site blocklist. HTTP sites are allowed for compatibility; AI provider requests use HTTPS.
- Before public release, add a release signing configuration and test on physical Android 8, 13, 15 and 16 devices. The included workflow creates an unsigned debug APK for installation/testing.
- This project does not contain API keys or a remote proxy. Direct provider requests are made from the device over HTTPS.
