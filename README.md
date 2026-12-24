# VelveyAI

A native Android character-chat client prototype built with Kotlin and Jetpack Compose.

## Current scope
- AMOLED-first dark UI with violet accents
- Home, Discover, Chats and Profile navigation
- Character cards and local prototype conversations
- GitHub Actions debug APK build

## Build
Requires JDK 17 and Android SDK 35.

```bash
gradle :app:assembleDebug
```

The APK is produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Integration status
The current chat is a local UI prototype. No CrushOn.AI credentials, private endpoints, or reverse-engineered APIs are included. A production connection requires an official API/SDK or another explicitly authorized integration method. Keep any future secrets on a trusted backend; never embed API keys in the APK.

## License
Choose and add a license before distributing.
