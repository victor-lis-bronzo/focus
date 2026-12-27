---
title: "Block social media after waking on the real phone"
type: task
status: completed
tags: [limits]
vertical: limits
priority: high
depends_on: ["[[enforce-sleep-window]]"]
github_issue: 33
implements: []
sources: []
related: ["[[sleep-window]]"]
created: 2026-12-26
updated: 2026-12-27
---

# Block social media after waking on the real phone

## Context and Goal
Reported by the user on the real phone, with 0.4.0: just after waking, Instagram and YouTube open normally. The rule asks for one more hour of block after waking (#6).

**Cause found in the code and reproduced in a test, but not observed on the real phone:** waking is the first unlock after 4 h without use, but `FocusService.evaluate` also recorded use as soon as the screen is on and unlocked. If a screen event arrives before Android announces the unlock, the last use became "now", the 4 h gap disappeared and waking was never recorded.

Two other cases also lose it:
- The service restarts during the night, in the same boot, and the start is recorded as use.
- The phone is unlocked for a moment during the night, which restarts the 4 h count.

## Acceptance Criteria
- [x] The first unlock after 4 h without use starts the hour, whatever the order of the events
- [x] A test reproduces the events in the wrong order and fails before the fix
- [x] A restart of the service during the night does not lose the waking
- [x] Waking at 06:30 still ends at 08:00, and at 10:30 ends at 11:30
- [x] Confirmed on the real phone after a night

## Edge Cases and Errors (TDD Targets)
- [ ] Alarm dismissed without unlocking
- [ ] Phone restarted during the night
- [ ] Clock or time zone changed during the night

## Progress
2026-12-26: Built in 0.5.0. Whichever comes first, the screen in use or the unlock, begins the use and notices waking. The tests failed with the old logic and pass now; on the emulator, 5 h without use blocked Instagram for one hour and 3 h 20 min did not.

Decided without the user: a look at the phone of less than 2 minutes during the hours of sleep does not count as use. A service that was off for 4 h while the phone was in use also starts the hour, because the two cases look the same.

2026-12-27: confirmed by the user in real use on the phone. Alarm without unlock, restart and time zone change at night were not checked.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `sleep-window/T5` | `core/src/test/kotlin/dev/focus/core/WakeWatchTest.kt` | green |  |
| `sleep-window/T6` | `core/src/test/kotlin/dev/focus/core/WakeWatchTest.kt` | green |  |
| `sleep-window/T9` | `core/src/test/kotlin/dev/focus/core/SleepWindowTest.kt` | green | |
