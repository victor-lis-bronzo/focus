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
updated: 2026-12-25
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
