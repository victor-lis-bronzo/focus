---
title: "Build the Rules and loosening request screens"
type: task
status: planned
tags: [ui]
vertical: ui
priority: medium
depends_on: ["[[build-brasa-theme-and-components]]"]
github_issue: 15
implements: []
sources: [raw/2026-12-25-brasa-theme.md]
related: ["[[focus-screens]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Build the Rules and loosening request screens

## Context and Goal
Look of the rules list and the pending request, fed with sample data. The 24 h logic stays in its own issue.
See [[focus-screens]].

## Design
![rules](../../raw/assets/2026-12-25-brasa-theme/screens/rules.png)
![loosening-request](../../raw/assets/2026-12-25-brasa-theme/screens/loosening-request.png)

## Acceptance Criteria
- [ ] Both screens match the images
- [ ] A pending request appears at the top of Rules and opens its screen
- [ ] Cancelar o pedido is the main button

## Edge Cases and Errors (TDD Targets)
- [ ] No pending request
- [ ] More than one pending request
- [ ] Request ready to be confirmed
