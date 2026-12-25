---
title: "Show the attempt screen before and instead of blocked apps"
type: task
status: planned
tags: [blocking]
vertical: blocking
priority: high
depends_on: ["[[create-android-app-base]]", "[[build-blocking-screens]]"]
github_issue: 4
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[focus-screens]]", "[[blocking-rules]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Show the attempt screen before and instead of blocked apps

## Context and Goal
Full-screen interruption with the number of attempts today. The wait and an easy exit have supporting evidence.
See [[blocking-rules]].

## Acceptance Criteria
- [ ] Opening Instagram or YouTube shows attempts today and time already spent
- [ ] It cannot be dismissed during the wait
- [ ] Wait starts at 5 s and grows with each attempt up to 60 s
- [ ] After the wait, Leave is prominent and Enter anyway is small
- [ ] For blocked targets only Leave exists
- [ ] Text is dry, without insults

## Edge Cases and Errors (TDD Targets)
- [ ] Returning from a call or a permission dialog does not count as a new attempt
- [ ] Incoming calls and alarms appear above it
- [ ] Counter resets at midnight and survives a reboot
