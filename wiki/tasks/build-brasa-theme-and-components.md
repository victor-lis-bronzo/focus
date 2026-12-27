---
title: "Build the Brasa theme and shared UI components"
type: task
status: in_progress
tags: [ui]
vertical: ui
priority: high
depends_on: ["[[create-android-app-base]]"]
github_issue: 12
implements: []
sources: [raw/2026-12-25-brasa-theme.md]
related: ["[[focus-screens]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Build the Brasa theme and shared UI components

## Context and Goal
Theme and reusable parts in Jetpack Compose, so every screen looks like the approved design.
See [[focus-screens]].

## Design
![overview](../../raw/assets/2026-12-25-brasa-theme/overview.png)

## Acceptance Criteria
- [x] Colours match the token table in the UI spec
- [x] Archivo is bundled in the app, since Focus has no internet access
- [x] Main button, card, bottom tabs, divider rows and the giant number exist as components
- [x] The YouTube token row shows spent, free and reserved, including a partly spent token
- [x] Each component has a preview

## Edge Cases and Errors (TDD Targets)
- [x] Large system font size does not cut text
- [x] A daily limit that is not a multiple of 10 min (75, 45) shows a half token
- [x] Android light mode does not change the theme

## Progress
2026-12-25: Compared with the approved images by `ScreensTest`. Details in [[first-version]].

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T6` | `app/src/test/kotlin/dev/focus/app/ScreenSizesTest.kt` | green |  |
| `focus-screens/T7` | `app/src/test/kotlin/dev/focus/app/IconTest.kt` | green |  |
