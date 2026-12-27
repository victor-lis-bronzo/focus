---
title: "Time budget"
type: concept
status: active
tags: [rules]
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]", "[[change-delay]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Time budget

Limits that cannot be spent in one go ([source](../../raw/2026-12-25-first-version-rules.md)).

| Rule | YouTube long videos | Stories and Reels sent by friends |
|---|---|---|
| Per day | 90 min, minus 15 each week, down to 30 | 10 min |
| Per time | 20 min | 5 min |
| Pause after a full block | 60 min | 60 min |
| Reserved until 18:00 | One third of the day | None |

Apps chosen by the user have only a limit per day, from 15 min to 2 h, or none at all when always blocked. No pause and no reserve, so a film is not cut in the middle. Notices come 10 and 2 minutes before the end. See [[2026-12-26-limit-chosen-apps]].

## Edge cases
| Case | Expected behaviour |
|---|---|
| Video longer than the block | Warn 2 min before, then pause; continue in the next block |
| Unused time | Does not carry over |
| Reserve before 18:00 | Only two thirds of the day can be spent (60 of 90 min) |
| Clock or time zone changed | Must not grant extra time |
| Reboot | Usage so far today is kept |

## Expected tests
- T1: Given 20 minutes of video in a row When the time ends Then a 60 minute pause starts
- T2: Given it is before 18:00 When YouTube is used Then one third of the day stays reserved
- T3: Given 90 minutes were spent When more is asked for Then the day is over, and nothing unused carries over
- T4: Given weeks passing When the YouTube day is computed Then it loses 15 minutes a week down to 30
- T5: Given stories and sent Reels When they are used Then 5 minutes per time and 10 per day are allowed, and direct spends none
- T6: Given a video When its block is about to end Then a notice comes 2 minutes before and the video stops at the end
- T7: Given a changed date or time zone When time is computed Then no extra time is granted
- T8: Given the service restarts When time is computed Then the use of today is kept
- T9: Given a chosen app with a limit When it is used Then notices come 10 and 2 minutes before, no pause cuts it and it opens again the next day
- T10: Given a daily ceiling for all apps When it is reached Then every limited app is blocked until the next day
- T11: Given a video time in progress When the user leaves for a few minutes Then the time does not start over

## Tasks
- [[enforce-time-budgets]]
- [[build-settings-and-charts]]
- [[choose-apps-to-limit]]
