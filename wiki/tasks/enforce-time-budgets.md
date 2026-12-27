---
title: "Enforce daily, per-time and reserved limits"
type: task
status: completed
tags: [limits]
vertical: limits
priority: high
depends_on: ["[[block-short-videos-and-feeds]]", "[[show-attempt-screen]]"]
github_issue: 5
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[time-budget]]", "[[2026-12-25-cold-cut-and-taper]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Enforce daily, per-time and reserved limits

## Context and Goal
Limits that cannot be spent in one go.
See [[time-budget]], [[2026-12-25-cold-cut-and-taper]].

## Acceptance Criteria
- [x] YouTube: 90 min per day, 20 min per time, then a 60 min pause
- [x] One third of the YouTube day stays reserved until 18:00
- [x] YouTube daily limit falls 15 min per week down to 30
- [x] Stories and sent Reels share 10 min per day, 5 min per time
- [x] A warning appears 2 min before a block ends, then the video pauses
- [x] Direct does not spend any budget

## Edge Cases and Errors (TDD Targets)
- [x] Clock or time zone changes do not grant time
- [x] Unused time does not carry over
- [x] Reboot keeps the usage of the day

## Progress
2026-12-25: The rules are covered by tests with a fake clock. The warning and the stop were seen on the emulator; pausing a real video was not. Details in [[first-version]].

2026-12-27: confirmed by the user in real use on the phone. A real video pauses after the notice.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `time-budget/T1` | `core/src/test/kotlin/dev/focus/core/BudgetTest.kt` | green |  |
| `time-budget/T2` | `core/src/test/kotlin/dev/focus/core/BudgetTest.kt` | green |  |
| `time-budget/T3` | `core/src/test/kotlin/dev/focus/core/BudgetTest.kt` | green |  |
| `time-budget/T4` | `core/src/test/kotlin/dev/focus/core/RuleSetTest.kt` | green |  |
| `time-budget/T5` | `core/src/test/kotlin/dev/focus/core/BudgetTest.kt` | green |  |
| `time-budget/T5` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `time-budget/T6` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `time-budget/T7` | `core/src/test/kotlin/dev/focus/core/TrustedClockTest.kt` | green |  |
| `time-budget/T8` | `core/src/test/kotlin/dev/focus/core/FocusEngineTest.kt` | green |  |
| `local-database/T3` | `app/src/test/kotlin/dev/focus/app/RoomStoreTest.kt` | green |  |
| `time-budget/T11` | `core/src/test/kotlin/dev/focus/core/BudgetTest.kt` | green | |
