---
title: "Choose which apps to limit"
type: task
status: planned
tags: [limits]
vertical: limits
priority: low
depends_on: ["[[delay-rule-loosening]]"]
github_issue: 35
implements: []
sources: []
related: ["[[time-budget]]", "[[change-delay]]", "[[blocking-rules]]"]
created: 2026-12-26
updated: 2026-12-26
---

# Choose which apps to limit

## Context and Goal
Suggested by the user for later: pick any installed app and give it a daily limit, for example one hour of Amazon Prime Video. Making the limit looser has to wait until the next day, as the other rules already do (#8).

This is larger than the other requests: apps and limits are fixed in the code today.

## Acceptance Criteria
- [ ] Installed apps are listed and can be added
- [ ] Each added app has its own daily limit
- [ ] The app is blocked when its limit ends, and opens again the next day
- [ ] Lowering a limit applies at once
- [ ] Raising a limit or removing an app waits 24 h and needs a second confirmation
- [ ] Added apps appear in the usage history and in the backup

## Edge Cases and Errors (TDD Targets)
- [ ] App uninstalled and installed again
- [ ] Phone, Settings, alarm and Focus itself cannot be added
- [ ] Video playing in a floating window

## Open question
Whether these apps also close from 23:00 to 08:00 and after waking.
