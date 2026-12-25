---
title: "Open the YouTube home in the Firefox extension"
type: task
status: planned
tags: [blocking]
vertical: desktop
priority: medium
depends_on: ["[[add-basic-firefox-blocking]]"]
github_issue: 25
implements: ["[[2026-12-25-allow-home-screens]]"]
sources: []
related: ["[[blocking-rules]]", "[[screen-detection]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Open the YouTube home in the Firefox extension

## Context and Goal
The extension blocks the address of the YouTube home by rule, so YouTube closes as soon as it opens. The user expects it to close only when a Short is opened. The Instagram feed is blocked the same way; whether it opens too is still to be decided.

## Acceptance Criteria
- [ ] The YouTube home opens in Firefox outside sleep hours
- [ ] Opening a Short is still blocked
- [ ] Instagram Reels and Explore are still blocked
- [ ] Sleep hours still block everything

## Edge Cases and Errors (TDD Targets)
- [ ] Short opened without a page reload

## Progress
Not started.
