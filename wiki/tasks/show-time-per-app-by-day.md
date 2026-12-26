---
title: "Show the time per app when a day is opened"
type: task
status: planned
tags: [ui]
vertical: ui
priority: medium
depends_on: ["[[build-settings-and-charts]]"]
github_issue: 34
implements: []
sources: []
related: ["[[focus-screens]]", "[[local-database]]"]
created: 2026-12-26
updated: 2026-12-26
---

# Show the time per app when a day is opened

## Context and Goal
Suggested by the user: the history shows the total time of each day, but not how it was split between the apps. Tapping a day should show a small pie chart with the time in each app.

Focus already stores the time in Instagram and YouTube separately, so past days can be shown too.

## Acceptance Criteria
- [ ] Tapping a day in the history opens its details
- [ ] The details show the total and a pie chart with the time per app
- [ ] Each slice has the name of the app and its time in text, not only a colour
- [ ] Past days already stored are shown

## Edge Cases and Errors (TDD Targets)
- [ ] Day with no use
- [ ] Day with only one app
- [ ] Day marked as incomplete
- [ ] Very small slice

## Open question
Only Instagram and YouTube are measured today. Showing every app on the phone would need Android's usage access permission.
