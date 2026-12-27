---
title: "Add basic blocking to Firefox on the notebook"
type: task
status: completed
tags: [desktop]
vertical: desktop
priority: medium
depends_on: []
github_issue: 10
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]", "[[sleep-window]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Add basic blocking to Firefox on the notebook

## Context and Goal
Stop the use from moving from the phone to the notebook. Basic only; limits and charts come later.
See [[blocking-rules]], [[sleep-window]].

## Acceptance Criteria
- [x] Shorts, Reels and Explore are blocked in Firefox; the home pages open since 0.2.0 ([[allow-youtube-home-in-firefox]])
- [x] Instagram and YouTube are blocked from 23:00 to 08:00
- [x] Direct and YouTube search work outside those hours
- [x] Setup and removal are documented

## Edge Cases and Errors (TDD Targets)
- [x] In-page navigation without a reload
- [x] Private windows

## Progress
2026-12-25: The rules pass in Node. The extension was not loaded in Firefox. A permanent install needs signing by Mozilla with an account of the user. Details in [[first-version]].

2026-12-25, extension 0.2.0: Loaded in a separate Firefox 158 with the real sites, signed out. Results in [[allow-youtube-home-in-firefox]]. Direct, search and private windows were not opened there.

2026-12-26, extension 0.2.1: installed by the user in their Firefox. The screens without a button showed an empty red bar; fixed.

2026-12-27: confirmed by the user on the notebook.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `blocking-rules/T10` | `firefox/rules.test.js` | green |  |
