---
title: "Build the Today screen"
type: task
status: in_progress
tags: [ui]
vertical: ui
priority: medium
depends_on: ["[[build-brasa-theme-and-components]]"]
github_issue: 14
implements: []
sources: [raw/2026-12-25-brasa-theme.md]
related: ["[[focus-screens]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Build the Today screen

## Context and Goal
Look of the main screen, fed with sample data. Real usage data stays in the settings and charts issue.
See [[focus-screens]].

## Design
![today](../../raw/assets/2026-12-25-brasa-theme/screens/today.png)

## Acceptance Criteria
- [x] Shows, in order: total time and difference from the baseline, YouTube card, stories left and attempts given up, attempts per day
- [x] YouTube card shows tokens, next block and reserved time
- [x] Chart separates given up from entered for seven days

## Edge Cases and Errors (TDD Targets)
- [x] First day with no data
- [x] More time than the baseline is worded correctly
- [x] A day with no attempts
- [x] Small screens scroll

## Progress
2026-12-25: Compared by `ScreensTest`. Details in [[first-version]].

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T3` | `app/src/test/kotlin/dev/focus/app/ScreensTest.kt` | green |  |
