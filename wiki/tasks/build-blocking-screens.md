---
title: "Build the attempt, blocked and sleep screens"
type: task
status: planned
tags: [ui]
vertical: ui
priority: high
depends_on: ["[[build-brasa-theme-and-components]]"]
github_issue: 13
implements: []
sources: [raw/2026-12-25-brasa-theme.md]
related: ["[[focus-screens]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Build the attempt, blocked and sleep screens

## Context and Goal
Look of the four full-screen interruptions, fed with sample data. Counting, waiting and sleep logic stay in their own issues.
See [[focus-screens]].

## Design
![attempt-waiting](../../raw/assets/2026-12-25-brasa-theme/screens/attempt-waiting.png)
![attempt-after](../../raw/assets/2026-12-25-brasa-theme/screens/attempt-after.png)
![blocked](../../raw/assets/2026-12-25-brasa-theme/screens/blocked.png)
![sleep](../../raw/assets/2026-12-25-brasa-theme/screens/sleep.png)

## Acceptance Criteria
- [ ] The four screens match the images
- [ ] The surface level falls as the wait runs down
- [ ] During the wait there is no way out on the screen
- [ ] After the wait, Sair is large and Entrar mesmo assim is small
- [ ] Blocked and sleep offer only Sair

## Edge Cases and Errors (TDD Targets)
- [ ] Attempt numbers with three digits fit
- [ ] Landscape and DeX window sizes
- [ ] Reduced motion removes the falling animation
- [ ] Screen reader announces the attempt and the wait
