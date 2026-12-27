---
title: "Show the installed version in Settings"
type: task
status: completed
tags: [ui]
vertical: ui
priority: medium
depends_on: []
github_issue: 41
implements: []
sources: [raw/2026-12-26-app-choice.md]
related: ["[[build-settings-and-charts]]", "[[development-setup]]"]
created: 2026-12-26
updated: 2026-12-27
---

# Show the installed version in Settings

## Context and Goal
Requested by the user: a discreet line at the end of Ajustes with the version of Focus on the phone, to know whether it is the latest one.

Screen 9 of the proposal: https://claude.ai/artifact/HCo9urcHH7VzQDoF4Wj4Qx

## Acceptance Criteria
- [x] Ajustes ends with a small line such as "Versão 0.6.1 (9)"
- [x] The version name and code come from the build, never written by hand

## Edge Cases and Errors (TDD Targets)
- [x] Large system font and a 320 dp phone

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T15` | `app/src/test/kotlin/dev/focus/app/VersionLineTest.kt` | green |  |
