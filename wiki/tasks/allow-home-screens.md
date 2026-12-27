---
title: "Allow the Instagram and YouTube home screens"
type: task
status: completed
tags: [blocking]
vertical: blocking
priority: high
depends_on: ["[[block-short-videos-and-feeds]]"]
github_issue: 23
implements: []
sources: []
related: ["[[blocking-rules]]", "[[screen-detection]]", "[[2026-12-25-allow-home-screens]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Allow the Instagram and YouTube home screens

## Context and Goal
The user could not stay on the first screen of either app, and friends' stories are opened from there. See [[2026-12-25-allow-home-screens]].

## Acceptance Criteria
- [x] After "Entrar mesmo assim", the Instagram feed and the YouTube home stay open
- [x] Friends' stories can be opened from the feed, within their time limit
- [x] Opening Reels or Shorts from there is blocked at once
- [x] Reels tab, Shorts tab and Explore stay blocked
- [x] Time on these screens counts in the visit timer and in the total of the app

## Edge Cases and Errors (TDD Targets)
- [x] App that reopens on Reels or Shorts still leads to direct or search

## Progress
2026-12-25: Built in 0.4.0. On the emulator with fake apps, both home screens stay open after entering, a story opens from the feed, and Reels and Shorts are blocked from there. The boxes wait for the real apps.

2026-12-27: confirmed by the user in real use on the phone.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `blocking-rules/T2` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `blocking-rules/T3` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
