# SERVI AI — Android starter

Native Kotlin Android starter containing an animated launcher screen, a floating bubble, Android speech recognition, text-to-speech, and basic local commands.

## Upload this project
1. Extract the ZIP on your computer.
2. Open your GitHub repository: https://github.com/vishalsharma7667795-blip/servi-ai-android
3. Choose **Add file → Upload files**.
4. Upload the *contents* of this extracted folder (including `.github`, `app`, and the Gradle files) to the repository root.
5. Commit the upload to the `main` branch.
6. Open **Actions → Build SERVI AI APK**. After the run succeeds, open it and download `servi-ai-debug-apk` under Artifacts.

## Notes
- This is a starter, not a verified production build. The APK is not included; GitHub Actions builds it.
- Wake-word recognition uses Android speech recognition in a foreground microphone service. It is not a dedicated always-on hotword engine and may be restricted by Android/iQOO power management.
- Floating bubble requires “Display over other apps” permission.
- Call and SMS intents open system apps. WhatsApp does not provide a general public API for arbitrary silent sending. Do not expect unrestricted silent messages.
- No backend/API key is required in this starter.
