---
title: "Show how long the current visit has lasted"
type: task
status: completed
tags: [ui]
vertical: ui
priority: medium
depends_on: ["[[show-attempt-screen]]"]
github_issue: 18
implements: []
sources: []
related: ["[[focus-screens]]", "[[time-budget]]", "[[first-version]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Show how long the current visit has lasted

## Context and Goal
Requested by the user after the first day of use: seeing the time already lost also discourages. After "Entrar mesmo assim", a small timer stays above Instagram or YouTube with the time of this visit and the total of today, such as "12:05 hoje 48 min".

## Acceptance Criteria
- [x] After entering, a timer counts the time of this visit, second by second, on every allowed screen of the app
- [x] The total of today in that app is next to it
- [x] It is small, below the status bar, and lets touches through
- [x] It disappears on the attempt, blocked, limit and sleep screens, and outside the app

## Edge Cases and Errors (TDD Targets)
- [x] A quick look at another app (up to 60 s) continues the same visit, without counting the time away
- [x] A new entry starts from zero, and the total of today does not
- [x] More than one hour
- [x] A visit across midnight
- [x] The end-of-block warning does not cover it
- [ ] Screen capture does not include it

## Progress
2026-12-25: Built in 0.2.0. Counting is covered by `FocusEngineTest`, the strip by `VisitTimerTest`. Checked on the emulator with fake apps: YouTube search and video, Instagram direct and story, landscape, warning below the timer, another app and back, blocked screen, phone home and screen off. The timer took 0.35% of the processor. Capture reads only application windows and hides the timer, but was not run again. Not seen yet over the real Instagram and YouTube, including whether it covers something useful there.

2026-12-27: confirmed by the user in real use on the phone. Screen capture was not checked again.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T11` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `focus-screens/T12` | `app/src/test/kotlin/dev/focus/app/VisitTimerTest.kt` | green |  |
| `focus-screens/T19` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green | |
| `focus-screens/T20` | `core/src/test/kotlin/dev/focus/core/ChosenAppTest.kt` | green | |
