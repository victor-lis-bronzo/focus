---
title: "Limit all apps together"
type: task
status: cancelled
tags: [limits]
vertical: limits
priority: low
depends_on: ["[[choose-apps-to-limit]]"]
github_issue: 42
implements: []
sources: [raw/2026-12-26-app-choice.md]
related: ["[[2026-12-26-limit-chosen-apps]]"]
created: 2026-12-26
updated: 2026-12-27
---

# Limit all apps together

## Context and Goal
Proposal B of the approved screens. With one limit per app, each new app adds time to the day. A ceiling, for example 2 h, covers Instagram, YouTube and the chosen apps together. For later; the user has not chosen it yet.

## Acceptance Criteria
- [ ] A daily ceiling can be set, and each app keeps its own limit
- [ ] When the ceiling is reached, every limited app is blocked until the next day
- [ ] Today shows how much of the ceiling each app used
- [ ] Raising or removing the ceiling waits 24 h

## Edge Cases and Open Points
- [ ] An app still has time of its own but the ceiling is over
- [ ] Instagram direct, which has no limit today: does it close with the ceiling?

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `time-budget/T10` |  | pending |  |
