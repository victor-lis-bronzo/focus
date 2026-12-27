---
title: "Build the screens to choose and limit apps"
type: task
status: completed
tags: [ui]
vertical: ui
priority: high
depends_on: ["[[choose-apps-to-limit]]"]
github_issue: 39
implements: []
sources: [raw/2026-12-26-app-choice.md]
related: ["[[focus-screens]]", "[[change-delay]]"]
created: 2026-12-26
updated: 2026-12-27
---

# Build the screens to choose and limit apps

## Context and Goal
The screens for #35: a list of chosen apps in Rules, the choice of an installed app, its daily limit, and the change or removal of that limit.

Proposal, screens 1 to 5 and 7 (approved on 2026-12-26): https://claude.ai/artifact/HCo9urcHH7VzQDoF4Wj4Qx

## Acceptance Criteria
- [x] Rules shows the chosen apps with their daily limit and a button to add one
- [x] The choice lists the installed apps, can be searched, and shows which ones already have a rule
- [x] The limit screen says, before confirming, that it applies now and that undoing it takes 24 h
- [x] The limit screen has a switch to also close the app during sleep and after waking, on by default
- [x] The change screen marks each option as at once or 24 h, and includes the sleep option and removing the app
- [x] A waiting request for a chosen app appears in Rules and can be cancelled
- [x] The limit screen that covers the app names it

## Edge Cases and Errors (TDD Targets)
- [x] No app chosen yet
- [x] Search with no result
- [x] Two apps with the same name
- [x] Very long app name, large system font and a 320 dp phone
- [ ] Chosen app no longer installed

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `focus-screens/T5` | `app/src/test/kotlin/dev/focus/app/ScreensTest.kt` | green |  |
