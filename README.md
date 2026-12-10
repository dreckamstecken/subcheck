<p align="center">
  <img src="app/src/main/res/drawable/ic_launcher_foreground.xml" width="120" alt="SubCheck logo" />
</p>

<h1 align="center">SubCheck</h1>

<p align="center">
  <em>Substance interaction checker for Android — select substances, see how they interact. Built for harm reduction, fully offline, open source.</em>
</p>

## Features

- 🔍 **Multi-substance comparison** – evaluate several substances at once, not just pairs
- 📚 **Comprehensive knowledge base** – psychopharmaceuticals, other medicines, legal & recreational drugs, healing herbs/plants
- 🚦 **Three warning levels** – dangerous / caution / minor, color-coded
- 🌗 **Dark & Light mode** – follows the system, Material 3 with dynamic color
- 🌍 **Bilingual** – German & English, switchable in settings

## Tech

- Kotlin + Jetpack Compose (Material 3)
- minSdk 26 (Android 8.0), targetSdk 35
- No external dependencies – fully offline

## Build

```bash
JAVA_HOME=<jdk-21> ANDROID_HOME=<sdk> gradle :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## License

MIT