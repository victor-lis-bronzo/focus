---
title: "Block social media after waking on the real phone"
type: task
status: planned
tags: [limits]
vertical: limits
priority: high
depends_on: ["[[enforce-sleep-window]]"]
github_issue: 33
implements: []
sources: []
related: ["[[sleep-window]]"]
created: 2026-12-26
updated: 2026-12-26
---

# Block social media after waking on the real phone

## Context and Goal
Reported by the user on the real phone, with 0.4.0: just after waking, Instagram and YouTube open normally. The rule asks for one more hour of block after waking (#6).

**Probable cause, from reading the code and not reproduced yet:** waking is the first unlock after 4 h without use, but `FocusService.evaluate` also records use as soon as the screen is on and unlocked. If a screen event arrives before Android announces the unlock, the last use becomes "now", the 4 h gap disappears and waking is never recorded.

Two other cases also lose it:
- The service restarts during the night, in the same boot, and the start is recorded as use.
- The phone is unlocked for a moment during the night, which restarts the 4 h count.

## Acceptance Criteria
- [ ] The first unlock after 4 h without use starts the hour, whatever the order of the events
- [ ] A test reproduces the events in the wrong order and fails before the fix
- [ ] A restart of the service during the night does not lose the waking
- [ ] Waking at 06:30 still ends at 08:00, and at 10:30 ends at 11:30
- [ ] Confirmed on the real phone after a night

## Edge Cases and Errors (TDD Targets)
- [ ] Alarm dismissed without unlocking
- [ ] Phone restarted during the night
- [ ] Clock or time zone changed during the night

## Open question
Whether a quick unlock during the night, such as checking the time, should restart the 4 h count.
