# SubCheck – Wechselwirkungs-Checker

**EN:** Select substances (medicines, legal & recreational drugs, herbs/plants) and instantly see how they interact with each other. Built for harm reduction, fully offline, open source.

**DE:** Substanzen auswählen (Medikamente, legale & legale Drogen, Kräuter/Pflanzen) und sofort sehen, wie sie miteinander interagieren. Gebaut für Harm Reduction, komplett offline, Open Source.

## Features

- 🔍 **Multi-Substanz-Vergleich** – werte mehrere Substanzen gleichzeitig aus, nicht nur Paare
- 📚 **Umfassende Wissensdatenbank** – Psychopharmaka, andere Medikamente, legale & legale Drogen, Heilkräuter/Pflanzen
- 🚦 **Drei Warnstufen** – gefährlich / Vorsicht / geringe Beachtung, farbcodiert
- 🌗 **Dark & Light Mode** – folgt dem System, Material 3 mit Dynamic Color
- 🌍 **Zweisprachig** – Deutsch & Englisch, umschaltbar in den Einstellungen
- 📜 **Haftungsausschluss** – wird beim ersten Start angezeigt

## Tech

- Kotlin + Jetpack Compose (Material 3)
- minSdk 26 (Android 8.0), targetSdk 35
- Keine externen Dependencies – komplett offline

## Bauen

```bash
JAVA_HOME=<jdk-21> ANDROID_HOME=<sdk> gradle :app:assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Lizenz

MIT