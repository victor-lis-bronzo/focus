---
title: "Notice an app that takes over the time"
type: task
status: cancelled
tags: [limits]
vertical: limits
priority: medium
depends_on: ["[[choose-apps-to-limit]]"]
github_issue: 43
implements: []
sources: [raw/2026-12-26-app-choice.md]
related: ["[[2026-12-26-limit-chosen-apps]]"]
created: 2026-12-26
updated: 2026-12-27
---

# Notice an app that takes over the time

## Context and Goal
Proposal C of the approved screens. When Instagram and YouTube go down, the time can move to an app that has no rule. Focus would notice an app that grew and suggest a limit. For later; the user has not chosen it yet.

## Acceptance Criteria
- [ ] Today shows a card when an app without a rule grew a lot, with its time and the usual one
- [ ] The card leads to the limit screen, and can be dismissed
- [ ] Work apps, maps or messages can be ignored for good

## Edge Cases and Open Points
- [ ] Measuring every app: from the screen events Focus already receives, or from Android's usage access permission
- [ ] What is kept about apps without a rule, and for how long

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T16` |  | pending |  |
