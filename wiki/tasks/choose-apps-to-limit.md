---
title: "Choose which apps to limit"
type: task
status: planned
tags: [limits]
vertical: limits
priority: high
depends_on: ["[[delay-rule-loosening]]"]
github_issue: 35
implements: []
sources: [raw/2026-12-26-app-choice.md]
related: ["[[time-budget]]", "[[change-delay]]", "[[blocking-rules]]", "[[build-app-choice-screens]]", "[[count-chosen-apps-in-statistics]]"]
created: 2026-12-26
updated: 2026-12-26
---

# Choose which apps to limit

## Context and Goal
Suggested by the user: pick any installed app and give it a daily limit, for example 30 minutes of Amazon Prime Video or 45 of a game. Raising the limit or removing the app has to wait until the next day, as the other rules already do (#8).

Only Instagram and YouTube are measured today. TikTok and Threads are always blocked, and are not measured even when released. Priority raised on 2026-12-26: use is moving to apps that Focus does not see.

This task is the engine, the storage and the detection. The screens and the statistics have their own tasks.

Proposal, with screens (approved on 2026-12-26): https://claude.ai/artifact/HCo9urcHH7VzQDoF4Wj4Qx

## Acceptance Criteria
- [ ] Any app with a launcher icon can get its own daily limit, from 15 min to 2 h, or be always blocked
- [ ] A chosen app has only a daily limit: no limit per time, pause or part reserved for the evening
- [ ] The wait before opening applies to it as to Instagram and YouTube
- [ ] The app is blocked when its limit ends, and opens again the next day
- [ ] Each chosen app has an option to also close during sleep (23:00 to 08:00) and after waking, on by default
- [ ] Adding an app, lowering its limit or turning the sleep option on applies at once
- [ ] Raising a limit, turning the sleep option off or removing an app waits 24 h and needs a second confirmation
- [ ] Notices 10 and 2 minutes before the limit ends
- [ ] Limits, requests and time of chosen apps are in the backup, and restoring one never loosens a rule
- [ ] Existing history and rules survive the update

## Edge Cases and Errors (TDD Targets)
- [ ] App uninstalled and installed again: the limit and the time of today are kept
- [ ] Phone, Settings, clock, launcher and Focus itself cannot be added
- [ ] Video playing in a floating window counts and stops at the limit
- [ ] Full-screen game: it is seen and counted on the real phone. A window without a readable root is taken as an interruption today, so its time would not count
- [ ] The limit ends in the middle of a match: the app closes anyway
- [ ] TikTok or Threads moved from always blocked to a limit: this is loosening, so it waits 24 h

## Technical notes
- `TargetApp`, `Screen`, `UsageKind` and `RuleKey` are fixed enums, used as keys in the database and the backup. Chosen apps need a stable key made from the package name, and Room a migration if the schema changes.
- `FocusEngine.appUsage()` counts every app other than YouTube as Instagram.
- The list of apps needs a launcher intent in `<queries>`, not access to every package.

## Known gap
The same service opened in the browser, on a TV or on a computer is not limited.
