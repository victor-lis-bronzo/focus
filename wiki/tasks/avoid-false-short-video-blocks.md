---
title: "Block Reels and Shorts only when one is really open"
type: task
status: completed
tags: [blocking]
vertical: detection
priority: high
depends_on: ["[[recognise-instagram-and-youtube-screens]]"]
github_issue: 24
implements: []
sources: []
related: ["[[blocking-rules]]", "[[screen-detection]]", "[[2026-12-25-allow-home-screens]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Block Reels and Shorts only when one is really open

## Context and Goal
Scrolling down under a long video ended in the Shorts block. The detector accepted any element with a Shorts or Reels name, whatever its size.

## Acceptance Criteria
- [x] A row of Shorts under a long video, in the search or on the home does not block
- [x] A Reel playing inside the feed or a conversation does not block
- [x] Shorts and Reels are blocked when they take up the screen

## Edge Cases and Errors (TDD Targets)
- [x] Grid of Shorts almost as tall as the screen
- [x] Shorts opened from the home, with the home tab still selected

## Progress
2026-12-25: On the emulator with fake apps, 0.2.1 blocked a long video with a row of Shorts under it, as the user reported; 0.4.0 does not, nor the same row on the home or a Reel inside the feed. An open Short and an open Reel are still blocked. The size limits and the names are guesses until the real screens are captured in [[recognise-instagram-and-youtube-screens]]; captures now include sizes. The boxes wait for the real apps.

2026-12-27: confirmed by the user in real use on the phone.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `screen-detection/T3` | `core/src/test/kotlin/dev/focus/core/DetectorTest.kt` | green |  |
