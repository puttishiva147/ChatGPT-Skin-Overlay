# ChatGPT Skin Overlay

An unofficial offline Android UI prototype with a ChatGPT-inspired dark chat layout and local-only mock conversations.

## Features
- Kotlin + Jetpack Compose Android app
- Chat-style screen, composer, and new-chat action
- Locally persists demo messages using SharedPreferences
- No network permission, AI backend, API keys, or analytics

## Limitations
- Not an official OpenAI app and not affiliated with OpenAI.
- Does not connect to ChatGPT or WhatsApp.
- Cannot send or receive WhatsApp messages, read WhatsApp, or display over WhatsApp.
- Standalone visual demo, not a system overlay.

## Build
Open in Android Studio, sync Gradle, then run the app configuration on an Android device.

A GitHub Actions workflow builds a debug APK on pushes to main and uploads it as the `ChatGPT-Overlay-debug-APK` artifact.

Package: com.chatgpt.overlay
