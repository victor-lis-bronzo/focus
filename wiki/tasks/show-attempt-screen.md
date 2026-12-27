---
title: "Show the attempt screen before and instead of blocked apps"
type: task
status: completed
tags: [blocking]
vertical: blocking
priority: high
depends_on: ["[[create-android-app-base]]", "[[build-blocking-screens]]"]
github_issue: 4
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[focus-screens]]", "[[blocking-rules]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Show the attempt screen before and instead of blocked apps

## Context and Goal
Full-screen interruption with the number of attempts today. The wait and an easy exit have supporting evidence.
See [[blocking-rules]].

## Acceptance Criteria
- [x] Opening Instagram or YouTube shows attempts today and time already spent
- [x] It cannot be dismissed during the wait
- [x] Wait starts at 5 s and grows with each attempt up to 60 s
- [x] After the wait, Leave is prominent and Enter anyway is small
- [x] For blocked targets only Leave exists
- [x] Text is dry, without insults

## Edge Cases and Errors (TDD Targets)
- [x] Returning from a call or a permission dialog does not count as a new attempt
- [x] Incoming calls and alarms appear above it
- [x] Counter resets at midnight and survives a reboot
- [x] An instant without the app in front, while the screen closes, still leads to direct or search

## Progress
2026-12-25: Checked on the emulator with a fake app. An alarm above the screen was not tried; an incoming call was. Details in [[first-version]].

2026-12-25, 0.2.1: "Entrar mesmo assim" sometimes ended in the blocked screen. While the attempt screen closed, Android could report no app window for an instant; Focus took that as leaving and stopped heading to direct or search, and the 5 s ran out on the feed. `LandingSkip` now waits out the whole 5 s and gives up sooner only on the phone home, an allowed screen, another limited app or a block. On the emulator with fake apps, 0.2.0 failed in 3 of 6 entries from the feed; 0.2.1 in none of 18 from the feed, none of 8 from the YouTube home and none of 10 with another app shown for an instant. Going home right after entering does not bring the app back. Not checked on the real apps.

2026-12-27: confirmed by the user in real use on the phone. An alarm appears above the screen.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T13` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `focus-screens/T14` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `blocking-rules/T15` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green | |
| `focus-screens/T17` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green | |
| `focus-screens/T18` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green | |
