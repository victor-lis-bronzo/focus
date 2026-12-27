---
title: "Choose which apps to limit"
type: task
status: completed
tags: [limits]
vertical: limits
priority: high
depends_on: ["[[delay-rule-loosening]]"]
github_issue: 35
implements: []
sources: [raw/2026-12-26-app-choice.md]
related: ["[[time-budget]]", "[[change-delay]]", "[[blocking-rules]]", "[[build-app-choice-screens]]", "[[count-chosen-apps-in-statistics]]"]
created: 2026-12-26
updated: 2026-12-27
---

# Choose which apps to limit

## Context and Goal
Suggested by the user: pick any installed app and give it a daily limit, for example 30 minutes of Amazon Prime Video or 45 of a game. Raising the limit or removing the app has to wait until the next day, as the other rules already do (#8).

Only Instagram and YouTube are measured today. TikTok and Threads are always blocked, and are not measured even when released. Priority raised on 2026-12-26, to cover apps that Focus does not see.

This task is the engine, the storage and the detection. The screens and the statistics have their own tasks.

Proposal, with screens (approved on 2026-12-26): https://claude.ai/artifact/HCo9urcHH7VzQDoF4Wj4Qx

## Acceptance Criteria
- [x] Any app with a launcher icon can get its own daily limit, from 15 min to 2 h, or be always blocked
- [x] A chosen app has only a daily limit: no limit per time, pause or part reserved for the evening
- [x] The wait before opening applies to it as to Instagram and YouTube
- [x] The app is blocked when its limit ends, and opens again the next day
- [x] Each chosen app has an option to also close during sleep (23:00 to 08:00) and after waking, on by default
- [x] Adding an app, lowering its limit or turning the sleep option on applies at once
- [x] Raising a limit, turning the sleep option off or removing an app waits 24 h and needs a second confirmation
- [x] Notices 10 and 2 minutes before the limit ends
- [x] Limits, requests and time of chosen apps are in the backup, and restoring one never loosens a rule
- [x] Existing history and rules survive the update

## Edge Cases and Errors (TDD Targets)
- [ ] App uninstalled and installed again: the limit and the time of today are kept
- [x] Phone, Settings, clock, launcher and Focus itself cannot be added
- [x] Video playing in a floating window is paused, as with YouTube
- [x] Full-screen game: it is seen and counted on the real phone (2026-12-26)
- [x] The limit ends in the middle of a match: the app closes anyway
- [x] TikTok or Threads moved from always blocked to a limit: releasing it waits 24 h, and only then a limit can be given

## Technical notes
- Built in 0.7.0, in `core/src/main/kotlin/dev/focus/core/ChosenApp.kt`. Keys are made from the package name (`APP:`, `APP_LIMIT:`, `APP_SLEEP:`), so the database schema did not change. The backup is now format 2; format 1 is still read.
- A removed app keeps its rule with the value -1.
- A window without a readable root is recognised by the event that opened it, only for chosen apps.
- The visit timer stays out of chosen apps: it would cover a film or a game.
- The list of apps uses a launcher intent in `<queries>`, with no new permission.

## Known gap
The same service opened in the browser, on a TV or on a computer is not limited.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `blocking-rules/T6` | `core/src/test/kotlin/dev/focus/core/ChosenAppTest.kt` | green |  |
| `blocking-rules/T7` | `core/src/test/kotlin/dev/focus/core/ChosenAppTest.kt` | green |  |
| `sleep-window/T7` | `core/src/test/kotlin/dev/focus/core/ChosenAppTest.kt` | green |  |
| `time-budget/T9` | `core/src/test/kotlin/dev/focus/core/ChosenAppTest.kt` | green |  |
