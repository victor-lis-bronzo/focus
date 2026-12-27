---
title: "Build the attempt, blocked and sleep screens"
type: task
status: completed
tags: [ui]
vertical: ui
priority: high
depends_on: ["[[build-brasa-theme-and-components]]"]
github_issue: 13
implements: []
sources: [raw/2026-12-25-brasa-theme.md]
related: ["[[focus-screens]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Build the attempt, blocked and sleep screens

## Context and Goal
Look of the four full-screen interruptions, fed with sample data. Counting, waiting and sleep logic stay in their own issues.
See [[focus-screens]].

## Design
![attempt-waiting](../../raw/assets/2026-12-25-brasa-theme/screens/attempt-waiting.png)
![attempt-after](../../raw/assets/2026-12-25-brasa-theme/screens/attempt-after.png)
![blocked](../../raw/assets/2026-12-25-brasa-theme/screens/blocked.png)
![sleep](../../raw/assets/2026-12-25-brasa-theme/screens/sleep.png)

## Acceptance Criteria
- [x] The four screens match the images
- [x] The surface level falls as the wait runs down
- [x] During the wait there is no way out on the screen
- [x] After the wait, Sair is large and Entrar mesmo assim is small
- [x] Blocked and sleep offer only Sair

## Edge Cases and Errors (TDD Targets)
- [x] Attempt numbers with three digits fit
- [ ] Landscape and DeX window sizes
- [x] Reduced motion removes the falling animation
- [ ] Screen reader announces the attempt and the wait

## Progress
2026-12-25: Compared by `ScreensTest`; three digits, landscape and large font seen on the emulator. Reduced motion relies on Compose following the system setting. DeX and a real screen reader are missing. Details in [[first-version]].

2026-12-27: confirmed by the user in real use on the phone. Closed without checking DeX or a screen reader.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T1` | `app/src/test/kotlin/dev/focus/app/ScreensTest.kt` | green |  |
| `focus-screens/T2` | `app/src/test/kotlin/dev/focus/app/BlockingFlowTest.kt` | green |  |
