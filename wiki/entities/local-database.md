---
title: "Local database"
type: entity
status: active
tags: [data]
sources: [raw/2026-12-25-first-version-rules.md, raw/2026-12-25-grill-technical.md]
related: ["[[architecture]]", "[[time-budget]]", "[[change-delay]]", "[[export-and-restore-backup]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Local database

Room database on the phone. Planned model; adjusted when the first version is built.

```mermaid
erDiagram
    ATTEMPT {
        long id
        instant at
        string target
        string outcome
        int waitedSeconds
    }
    USAGE_BLOCK {
        long id
        string budget
        instant startedAt
        int seconds
    }
    RULE ||--o{ CHANGE_REQUEST : "is changed by"
    RULE {
        string key
        string value
    }
    CHANGE_REQUEST {
        long id
        string ruleKey
        string newValue
        instant requestedAt
        instant confirmableAt
        string status
    }
```

| Record | Notes |
|---|---|
| Attempt | `outcome` is left, entered or blocked. Feeds the counter and the weekly chart |
| Usage block | `budget` is YouTube, or stories and sent Reels. Daily totals are calculated, not stored twice |
| Rule | Current limits, hours and blocked targets |
| Change request | Only loosening creates one. Status is waiting, confirmed, cancelled or expired |

## Rules of the data
- Time is also measured with the phone's internal running clock, so changing the date gives no extra time.
- No message, video title, web address or contact is stored.
- Database changes between versions need a migration; history is never dropped.
