---
title: "Create the Android app base and permission setup"
type: task
status: in_progress
tags: [core]
vertical: core
priority: high
depends_on: ["[[recognise-instagram-and-youtube-screens]]"]
github_issue: 2
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[2026-12-25-native-android-app]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Create the Android app base and permission setup

## Context and Goal
Kotlin project that installs on the phone, runs the service, and guides the user through the permissions.
See [[2026-12-25-native-android-app]].

## Acceptance Criteria
- [x] Installs and runs on Android 17
- [x] Guides the user through each needed permission and shows which are missing
- [x] Service resumes after a reboot
- [x] No internet permission in the manifest
- [x] Tests run with one command

## Edge Cases and Errors (TDD Targets)
- [x] Permission revoked later is shown clearly
- [x] Service stopped by battery management is detected

## Progress
2026-12-25: Runs on the Android 17 emulator. The service resumes after a reboot there. How Samsung treats it over days is not known. Details in [[first-version]].

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `architecture/T1` | `app/src/test/kotlin/dev/focus/app/ManifestTest.kt` | green |  |
| `architecture/T2` | `app/src/test/kotlin/dev/focus/app/ManifestTest.kt` | green |  |
| `architecture/T3` | `core/src/test/kotlin/dev/focus/core/CoverWatchTest.kt` | green |  |
| `screen-detection/T5` | `core/src/test/kotlin/dev/focus/core/UnknownWatchTest.kt` | green |  |
| `screen-detection/T6` | `app/src/test/kotlin/dev/focus/app/RoomStoreTest.kt` | green |  |
| `screen-detection/T7` | `app/src/test/kotlin/dev/focus/app/CaptureModeTest.kt` | green |  |
| `local-database/T1` | `app/src/test/kotlin/dev/focus/app/DatabaseContractTest.kt` | green |  |
| `local-database/T2` | `app/src/test/kotlin/dev/focus/app/RoomStoreTest.kt` | green |  |
