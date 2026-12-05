# Endzr Launcher

Android-Starterprojekt für einen Minecraft-Java-Launcher mit Kotlin-Oberfläche und Rust-Kern.

## Bereits enthalten
- Native Android-App (Kotlin, ohne zusätzliches UI-Framework)
- Rust-Bibliothek mit JNI-Anbindung
- Abruf des offiziellen Minecraft-Versionsmanifests von Mojang
- Anzeige verfügbarer Release-Versionen
- GitHub Actions Workflow für einen ARM64-Debug-APK-Build

## Entwicklungsstand
Dies ist noch kein spielbarer Minecraft-Launcher. Die Versionsliste wird geladen und Rust wird aus Kotlin aufgerufen. Der Startknopf ist noch nicht mit einem Minecraft-Prozess verbunden.

Für einen echten Start fehlen unter anderem Microsoft-/Minecraft-Anmeldung, sichere Token-Verwaltung, Download und Integritätsprüfung von Client/JARs, Libraries und Assets, Java-Runtime für Android, Android-kompatible native Bibliotheken, korrekte Startparameter sowie Grafik-, Audio- und Eingabeintegration. Ein beliebiger Minecraft-Release lässt sich nicht allein durch einen Versionsnamen starten.

## Build
Der Workflow unter Actions > Android Debug APK baut die App für arm64-v8a. Nach erfolgreichem Lauf liegt app-debug.apk als Actions-Artefakt bereit.

Lokaler Build (Android SDK, JDK 17, Gradle 8.9 und Rust erforderlich):
1. rustup target add aarch64-linux-android
2. cargo install cargo-ndk
3. cargo ndk -t arm64-v8a -o app/src/main/jniLibs build --manifest-path rust/Cargo.toml --release
4. gradle assembleDebug

Dieses Projekt enthält keine Minecraft-Spielinhalte und fordert keine Zugangsdaten an.