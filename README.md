# ChatGPT Skin Overlay

<p align="center">
  <a href="https://shiva-technologies-group.vercel.app/"><img src="https://img.shields.io/badge/Explore%20STG-Official%20Website-C9A96E?style=for-the-badge&labelColor=111111" alt="Explore Shiva Technologies Group" /></a>
</p>

An unofficial Android companion UI with a ChatGPT-inspired dark chat layout. It can display incoming WhatsApp notification previews from a contact selected by display name.

## Features
- Kotlin + Jetpack Compose Android app
- ChatGPT-inspired chat interface
- Optional sender-name filter for one WhatsApp contact
- Reads incoming WhatsApp notification previews through Android Notification Listener permission
- Stores captured preview text locally on the device
- No ChatGPT API, AI backend, or analytics

## Setup
1. Install the app.
2. Open it and tap **Enable** beside WhatsApp message sync.
3. In Android Notification Access settings, enable **ChatGPT Overlay**.
4. Return to the app and enter the contact's WhatsApp display name in **Contact filter**.
5. Make sure WhatsApp message notifications and message previews are enabled. Incoming previews from the matching contact can then appear in this app.

## Important limitations
- This is an unofficial companion app, not an OpenAI product and not affiliated with OpenAI.
- It does not replace or reskin WhatsApp's own screen and is not a floating overlay above WhatsApp.
- It only receives message text Android exposes in WhatsApp notifications. It cannot read full chat history, guarantee every message, or access messages when notification previews are hidden/disabled.
- It does not send WhatsApp messages. Replies must be sent in WhatsApp itself.
- Contact filtering uses the sender name shown in the notification; group notifications and some notification formats may not be captured.
- Captured notification previews are stored locally in the app's SharedPreferences. Clear the app's data to erase them.

## Build
A GitHub Actions workflow builds a debug APK on pushes to main and uploads it as the `ChatGPT-Overlay-debug-APK` artifact.

Package: `com.chatgpt.overlay`

---

<div align="center">
  <img src="STG-logo.svg" alt="Shiva Technologies Group (STG) official wordmark" width="240" />
  <p><strong>Developed &amp; Maintained by Shiva Technologies Group (STG)</strong></p>
  <p>This project is part of the STG product portfolio. Its product identity, technical scope, licence, and third-party attributions remain as documented above.</p>
</div>


## Repository standards
[Contributing guidelines](CONTRIBUTING.md) · [Security policy](SECURITY.md)
