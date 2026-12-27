---
title: "Build the settings and usage charts"
type: task
status: in_progress
tags: [ui]
vertical: ui
priority: medium
depends_on: ["[[delay-rule-loosening]]", "[[build-today-screen]]", "[[build-rules-and-request-screens]]"]
github_issue: 9
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[focus-screens]]", "[[time-budget]]", "[[blocking-rules]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Build the settings and usage charts

## Context and Goal
One place to see use and attempts over time and to configure the rules.
See [[time-budget]], [[blocking-rules]].

## Acceptance Criteria
- [x] Shows time and attempts per app for today, week and month
- [x] Compares with the reference time without Focus
- [x] Shows remaining time, next block and reserve
- [x] Blocked apps, limits and hours can be configured, respecting the change delay
- [x] Attempts abandoned and entered are shown separately

## Edge Cases and Errors (TDD Targets)
- [x] No data yet
- [x] Days with the service off are marked as incomplete

## Progress
2026-12-25: Built and compiled; the calculations are tested. The history page has no approved image and was not compared with one. Details in [[first-version]].

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T8` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
