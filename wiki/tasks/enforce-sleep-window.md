---
title: "Block social media during sleep and after waking"
type: task
status: completed
tags: [limits]
vertical: limits
priority: high
depends_on: ["[[show-attempt-screen]]", "[[build-blocking-screens]]"]
github_issue: 6
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[sleep-window]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Block social media during sleep and after waking

## Context and Goal
Social media and YouTube blocked from 23:00 to 08:00 and for one hour after waking.
See [[sleep-window]].

## Acceptance Criteria
- [x] Instagram, YouTube, TikTok and Threads are blocked from 23:00 to 08:00
- [x] First unlock after 4 h without use starts one more hour
- [x] The later end wins: 06:30 ends at 08:00, 10:30 ends at 11:30
- [x] Alarms, calls, WhatsApp, maps, music, banking and browsing keep working

## Edge Cases and Errors (TDD Targets)
- [ ] Alarm dismissal alone is not counted as use
- [x] An app already open at 23:00 is closed
- [x] Clock changes do not end the window

## Progress
2026-12-25: Covered by tests with a fake clock; the block was seen on the emulator. A real alarm and a real night are missing. Details in [[first-version]].

2026-12-27: confirmed by the user in real use on the phone. A real night was seen. Alarm dismissal alone was not checked.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `sleep-window/T1` | `core/src/test/kotlin/dev/focus/core/SleepWindowTest.kt` | green |  |
| `sleep-window/T1` | `firefox/rules.test.js` | green |  |
| `sleep-window/T2` | `core/src/test/kotlin/dev/focus/core/SleepWindowTest.kt` | green |  |
| `sleep-window/T3` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `sleep-window/T4` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `sleep-window/T8` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
