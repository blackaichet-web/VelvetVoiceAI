# VelvetVoiceAI

Android starter for recording voice and previewing the recording.

## Build
Pushes to `main` trigger GitHub Actions. The workflow builds a debug APK and uploads it as an artifact.

## Current scope
This first build is a recording/playback prototype only. It does **not** yet perform AI voice conversion, encode Telegram voice-note Opus, or send messages to Telegram. Those features require a separately implemented and tested conversion backend and Telegram integration.

## Requirements
Android 7.0+ (API 24+), microphone permission.
