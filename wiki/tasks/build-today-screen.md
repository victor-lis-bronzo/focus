---
title: "Build the Today screen"
type: task
status: planned
tags: [ui]
vertical: ui
priority: medium
depends_on: ["[[build-brasa-theme-and-components]]"]
github_issue: 14
implements: []
sources: [raw/2026-12-25-brasa-theme.md]
related: ["[[focus-screens]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Build the Today screen

## Context and Goal
Look of the main screen, fed with sample data. Real usage data stays in the settings and charts issue.
See [[focus-screens]].

## Design
![today](../../raw/assets/2026-12-25-brasa-theme/screens/today.png)

## Acceptance Criteria
- [ ] Shows, in order: total time and difference from the baseline, YouTube card, stories left and attempts given up, attempts per day
- [ ] YouTube card shows tokens, next block and reserved time
- [ ] Chart separates given up from entered for seven days

## Edge Cases and Errors (TDD Targets)
- [ ] First day with no data
- [ ] More time than the baseline is worded correctly
- [ ] A day with no attempts
- [ ] Small screens scroll
