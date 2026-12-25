---
title: "Build the settings and usage charts"
type: task
status: planned
tags: [ui]
vertical: ui
priority: medium
depends_on: ["[[delay-rule-loosening]]", "[[build-today-screen]]", "[[build-rules-and-request-screens]]"]
github_issue: 9
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[focus-screens]]", "[[time-budget]]", "[[blocking-rules]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Build the settings and usage charts

## Context and Goal
One place to see use and attempts over time and to configure the rules.
See [[time-budget]], [[blocking-rules]].

## Acceptance Criteria
- [ ] Shows time and attempts per app for today, week and month
- [ ] Compares with the reference time without Focus
- [ ] Shows remaining time, next block and reserve
- [ ] Blocked apps, limits and hours can be configured, respecting the change delay
- [ ] Attempts abandoned and entered are shown separately

## Edge Cases and Errors (TDD Targets)
- [ ] No data yet
- [ ] Days with the service off are marked as incomplete
