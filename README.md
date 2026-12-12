# JAI – Personal AI

Android-first starter project for JAI. The app ID is `com.personal.jai`, the UI is Jetpack Compose, and the minimum supported Android version is API 26 (Android 8.0).

## What works in this starter

- Futuristic dark JAI home screen and chat.
- Simple local replies for greetings, time, date, and identity; other questions clearly say that online AI is not connected.
- Voice input through an installed Android speech-recognition service and spoken replies through Android Text-to-Speech.
- Chat history saved locally and restored on the next launch.

Voice recognition and speech output use Android services and depend on the language packs/services available on the phone. This is not owner voice authentication, a wake-word listener, or a full AI model. No network access or API key is used.

## Build an APK

On a computer, open the `JAI-Personal-AI` folder in Android Studio, allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

On an Android phone, copy this whole folder onto the device, open it in an Android IDE that supports Gradle and Jetpack Compose (for example AndroidIDE), install the requested Android SDK components, and run the `:app:assembleDebug` Gradle task. IDE setup and compatibility can vary by phone.

The project targets Android SDK 35 and uses Android Gradle Plugin 8.7.3. This development workspace does not have the Android SDK, so the APK is built in GitHub Actions.

## Installable debug APK

The current debug APK is available at [JAI v0.1.0 APK](https://github.com/shubhamkushwahasonam-tech/Jai-/raw/refs/heads/main/builds/JAI-v0.1.0.apk). This is a debug-signed APK; Android may ask you to allow installs from your browser.
