---
title: "Show the time per app when a day is opened"
type: task
status: completed
tags: [ui]
vertical: ui
priority: medium
depends_on: ["[[build-settings-and-charts]]"]
github_issue: 34
implements: []
sources: []
related: ["[[focus-screens]]", "[[local-database]]"]
created: 2026-12-26
updated: 2026-12-27
---

# Show the time per app when a day is opened

## Context and Goal
Suggested by the user: the history shows the total time of each day, but not how it was split between the apps. Tapping a day should show a small pie chart with the time in each app.

Focus already stores the time in Instagram and YouTube separately, so past days can be shown too.

## Acceptance Criteria
- [x] Tapping a day in the history opens its details
- [x] The details show the total and a pie chart with the time per app
- [x] Each slice has the name of the app and its time in text, not only a colour
- [x] Past days already stored are shown

## Edge Cases and Errors (TDD Targets)
- [x] Day with no use
- [x] Day with only one app
- [x] Day marked as incomplete
- [x] Very small slice

## Progress
2026-12-26: Built in 0.6.0. A day in the history opens a page with the total, the pie chart and the attempts; "Hoje" shows the chart at once. Instagram is red and YouTube is blue, checked for colour-blind people on the card colour. A very small slice is drawn with at least 6 degrees; the text keeps the exact value.

Only Instagram and YouTube are measured. Every app on the phone would need Android's usage access permission.

2026-12-26: Confirmed on the real phone with 0.6.0. The attempts broke in the middle of a line with larger numbers; since 0.6.1, given up and entered have a line each.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T9` | `app/src/test/kotlin/dev/focus/app/HistoryScreenTest.kt` | green |  |
