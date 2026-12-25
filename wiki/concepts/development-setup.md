---
title: "Development setup"
type: concept
status: active
tags: [setup]
sources: [raw/2026-12-25-grill-updates-and-setup.md, raw/2026-12-25-grill-technical.md]
related: ["[[architecture]]", "[[create-android-app-base]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Development setup

How to prepare a Linux computer to build Focus and install it by cable.

## Proven versions
A throwaway app with Compose, Room and one unit test was built with this set on 2026-12-25. It was not installed on the phone.

| Tool | Version | Place |
|---|---|---|
| JDK (Eclipse Temurin) | 21.0.13.1 | `~/.local/opt/jdk-21` |
| Gradle | 9.9.4 | `~/.local/opt/gradle-9.9.4`; the project will carry its own wrapper |
| Android SDK platform | 37.2 | `~/Android/Sdk` |
| Android build tools | 36.0.0 (fetched by the plugin) and 37.0.0 | `~/Android/Sdk` |
| Android Gradle Plugin | 9.5.3 | project |
| Kotlin Compose plugin | 2.5.0 | project |
| KSP | 2.3.16 | project |
| Compose BOM | 2026.12.00 | project |
| Activity Compose | 1.13.1 | project |
| Room | 2.8.5 | project |

- The current Compose needs SDK 37.1 or later; 37.0 fails. Set `compileSdk { version = release(37) { minorApiLevel = 2 } }`.
- The system Java (25) has no compiler, so builds must use the JDK above.
- Android Studio is not needed.

## Prepare another computer
1. Download the JDK, Gradle and the Android command-line tools from their official sites and check the checksums.
2. Install the SDK packages and accept the licences:

```bash
~/Android/Sdk/cmdline-tools/latest/bin/sdkmanager "platform-tools" "platforms;android-37.2" "build-tools;37.0.0"
```

3. In the project, create `local.properties` with `sdk.dir` pointing to the SDK. It stays out of git.

## Build and install
Valid once [[create-android-app-base]] exists:

```bash
JAVA_HOME=~/.local/opt/jdk-21 ./gradlew installDebug
```

Installing over the previous version keeps the data, as long as the signing key is the same.

## Signing key
- Created outside the repository, never committed, with a copy kept by the user.
- Losing it means uninstalling Focus to install a new build. Under the lock, that would need the 72 h exit.
- The application id is also permanent; it is chosen in [[create-android-app-base]].

## Phone
- USB debugging on and the computer authorised.
- Focus excluded from Samsung battery saving.
- Accessibility permission given by the user on the phone.
- Android Advanced Protection off, since it blocks this kind of service ([[src-initial-research]]).
