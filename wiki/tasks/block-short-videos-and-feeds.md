---
title: "Block Reels, Shorts, feeds, TikTok and Threads"
type: task
status: completed
tags: [blocking]
vertical: blocking
priority: high
depends_on: ["[[create-android-app-base]]"]
github_issue: 3
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Block Reels, Shorts, feeds, TikTok and Threads

## Context and Goal
Apply the always-blocked column of the blocking rules inside the official apps.
See [[blocking-rules]].

## Acceptance Criteria
- [x] Reels tab and Explore cannot be used
- [x] Shorts cannot be used; home and search work
- [x] A Reel sent by a friend opens, and moving to the next is stopped
- [ ] YouTube does not keep playing in the background
- [x] TikTok and Threads cannot be opened
- [x] Direct and profiles keep working

The feed and the YouTube home left this list with [[2026-12-25-allow-home-screens]].

## Edge Cases and Errors (TDD Targets)
- [x] Unknown screen after an app update is reported to the user, not silently ignored
- [ ] Picture-in-picture and split screen
- [ ] DeX

## Progress
2026-12-25: The rules and the blocking work with a fake app. No box about the real apps can be ticked before [[recognise-instagram-and-youtube-screens]]. Details in [[first-version]].

2026-12-27: confirmed by the user in real use on the phone. Background playback, picture-in-picture, split screen and DeX were not checked there.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `blocking-rules/T1` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `blocking-rules/T4` | `core/src/test/kotlin/dev/focus/core/DetectorTest.kt` | green |  |
| `blocking-rules/T5` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `blocking-rules/T14` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green | |
| `screen-detection/T1` | `core/src/test/kotlin/dev/focus/core/DetectorTest.kt` | green |  |
| `screen-detection/T2` | `core/src/test/kotlin/dev/focus/core/DetectorTest.kt` | green |  |
| `screen-detection/T4` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
