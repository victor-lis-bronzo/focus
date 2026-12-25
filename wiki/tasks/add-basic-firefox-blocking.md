---
title: "Add basic blocking to Firefox on the notebook"
type: task
status: in_progress
tags: [desktop]
vertical: desktop
priority: medium
depends_on: []
github_issue: 10
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]", "[[sleep-window]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Add basic blocking to Firefox on the notebook

## Context and Goal
Stop the use from moving from the phone to the notebook. Basic only; limits and charts come later.
See [[blocking-rules]], [[sleep-window]].

## Acceptance Criteria
- [ ] Shorts, Reels, the Instagram feed and the YouTube home are blocked in Firefox
- [ ] Instagram and YouTube are blocked from 23:00 to 08:00
- [ ] Direct and YouTube search work outside those hours
- [x] Setup and removal are documented

## Edge Cases and Errors (TDD Targets)
- [ ] In-page navigation without a reload
- [ ] Private windows

## Progress
2026-12-25: The rules pass in Node. The extension was not loaded in Firefox. A permanent install needs signing by Mozilla with an account of the user. Details in [[first-version]].
