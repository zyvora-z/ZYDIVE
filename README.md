# ZYDIVE
Offline-first voice assistant by ZYVORA.

## Android MVP
- Kotlin Android application
- SpeechRecognizer integration (device/service dependent; not guaranteed offline)
- Android TextToSpeech
- Basic app-launch command
- GitHub Actions debug APK build

## Build
GitHub Actions runs `gradle assembleDebug` on pushes to `main` and manual dispatches.

This is the initial MVP scaffold. Fully offline multilingual STT/TTS and local NLU models are planned for later versions.
