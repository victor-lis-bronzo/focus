---
title: "Build the Rules and loosening request screens"
type: task
status: in_progress
tags: [ui]
vertical: ui
priority: medium
depends_on: ["[[build-brasa-theme-and-components]]"]
github_issue: 15
implements: []
sources: [raw/2026-12-25-brasa-theme.md]
related: ["[[focus-screens]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Build the Rules and loosening request screens

## Context and Goal
Look of the rules list and the pending request, fed with sample data. The 24 h logic stays in its own issue.
See [[focus-screens]].

## Design
![rules](../../raw/assets/2026-12-25-brasa-theme/screens/rules.png)
![loosening-request](../../raw/assets/2026-12-25-brasa-theme/screens/loosening-request.png)

## Acceptance Criteria
- [x] Both screens match the images
- [x] A pending request appears at the top of Rules and opens its screen
- [x] Cancelar o pedido is the main button

## Edge Cases and Errors (TDD Targets)
- [x] No pending request
- [x] More than one pending request
- [x] Request ready to be confirmed

## Progress
2026-12-25: Compared by `ScreensTest`. An "Ajustes" link was added beside the title. Details in [[first-version]].

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T4` | `app/src/test/kotlin/dev/focus/app/ScreensTest.kt` | green |  |
