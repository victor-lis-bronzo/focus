---
title: "Create the Android app base and permission setup"
type: task
status: planned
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
- [ ] Installs and runs on Android 17
- [ ] Guides the user through each needed permission and shows which are missing
- [ ] Service resumes after a reboot
- [ ] No internet permission in the manifest
- [ ] Tests run with one command

## Edge Cases and Errors (TDD Targets)
- [ ] Permission revoked later is shown clearly
- [ ] Service stopped by battery management is detected
