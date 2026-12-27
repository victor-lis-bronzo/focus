---
title: "Open the YouTube home in the Firefox extension"
type: task
status: in_progress
tags: [blocking]
vertical: desktop
priority: medium
depends_on: ["[[add-basic-firefox-blocking]]"]
github_issue: 25
implements: []
sources: []
related: ["[[blocking-rules]]", "[[screen-detection]]", "[[2026-12-25-allow-home-screens]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Open the YouTube home in the Firefox extension

## Context and Goal
The extension blocks the address of the YouTube home by rule, so YouTube closes as soon as it opens. The user expects it to close only when a Short is opened. The Instagram feed is blocked the same way; the user agreed to open both.

## Acceptance Criteria
- [x] The YouTube home and the Instagram feed open in Firefox outside sleep hours
- [x] Opening a Short is still blocked
- [x] Instagram Reels and Explore are still blocked
- [x] Sleep hours still block everything

## Edge Cases and Errors (TDD Targets)
- [x] Short opened without a page reload

## Progress
2026-12-25: Done in the extension 0.2.0. Checked in a separate Firefox 158, headless and signed out, with the real sites: both home pages and a long video open; Shorts, Reels, Explore and TikTok are blocked; a Short opened without a reload is blocked; at 02:35 everything is blocked. Not checked in the user's own Firefox.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `blocking-rules/T11` | `firefox/rules.test.js` | green |  |
