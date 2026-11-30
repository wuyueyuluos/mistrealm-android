# 雾境 · MistRealm

A native Android AI roleplay application designed for mobile-first use, with a long-term compatibility target for the SillyTavern ecosystem.

## Product decisions

- Native Android application using Kotlin and Jetpack Compose.
- Immersive chat experience.
- Persistent top navigation: Presets, API, World Info, Extensions, User Profile, Characters, Settings.
- Compatibility-first data model for character cards, presets, world books, chat histories and custom CSS.
- Extensible architecture with a plugin API/runtime boundary from the first release.

## Architecture

- `:app`: application entry point and navigation.
- `:core:model`: shared domain models.
- `:core:plugin-api`: stable contracts exposed to extensions.
- `:core:plugin-runtime`: plugin registration and lifecycle management.
- `:core:renderer`: message rendering contracts and document models.
- `:design-system`: shared Compose theme and components.

The first milestone focuses on the buildable project skeleton and foundational UI. Network, persistence, full SillyTavern format compatibility and third-party script execution will be implemented in later milestones.

## Build

Open the project in Android Studio, or run the GitHub Actions workflow **Android Debug APK**.

The workflow builds a debug APK and uploads it as an artifact.

## Security

Imported CSS/HTML and third-party extensions are untrusted input. Extension capabilities must be explicitly permissioned. API credentials must never be exposed to renderer content or plugin code by default.
