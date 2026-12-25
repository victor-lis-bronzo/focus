---
title: "Block Reels and Shorts only when one is really open"
type: task
status: in_progress
tags: [blocking]
vertical: detection
priority: high
depends_on: ["[[recognise-instagram-and-youtube-screens]]"]
github_issue: 24
implements: ["[[2026-12-25-allow-home-screens]]"]
sources: []
related: ["[[blocking-rules]]", "[[screen-detection]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Block Reels and Shorts only when one is really open

## Context and Goal
Scrolling down under a long video ended in the Shorts block. The detector accepted any element with a Shorts or Reels name, whatever its size.

## Acceptance Criteria
- [ ] A row of Shorts under a long video, in the search or on the home does not block
- [ ] A Reel playing inside the feed or a conversation does not block
- [ ] Shorts and Reels are blocked when they take up the screen

## Edge Cases and Errors (TDD Targets)
- [x] Grid of Shorts almost as tall as the screen
- [x] Shorts opened from the home, with the home tab still selected

## Progress
@@2
