---
title: "Time budget"
type: concept
status: active
tags: [rules]
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]", "[[change-delay]]"]
created: 2026-12-25
updated: 2026-12-26
---

# Time budget

Limits that cannot be spent in one go ([source](../../raw/2026-12-25-first-version-rules.md)).

| Rule | YouTube long videos | Stories and Reels sent by friends |
|---|---|---|
| Per day | 90 min, minus 15 each week, down to 30 | 10 min |
| Per time | 20 min | 5 min |
| Pause after a full block | 60 min | 60 min |
| Reserved until 18:00 | One third of the day | None |

## Edge cases
| Case | Expected behaviour |
|---|---|
| Video longer than the block | Warn 2 min before, then pause; continue in the next block |
| Unused time | Does not carry over |
| Reserve before 18:00 | Only two thirds of the day can be spent (60 of 90 min) |
| Clock or time zone changed | Must not grant extra time |
| Reboot | Usage so far today is kept |

## Tasks
- [[enforce-time-budgets]]
- [[build-settings-and-charts]]
- [[choose-apps-to-limit]]
