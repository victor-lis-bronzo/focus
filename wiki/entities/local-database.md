---
title: "Local database"
type: entity
status: active
tags: [data]
sources: [raw/2026-12-25-first-version-rules.md, raw/2026-12-25-grill-technical.md]
related: ["[[architecture]]", "[[time-budget]]", "[[change-delay]]", "[[export-and-restore-backup]]"]
created: 2026-12-25
updated: 2026-12-26
---

# Local database

Room database on the phone. Built in `app/src/main/kotlin/dev/focus/app/data/`; the schema of each version is kept in `app/schemas/`.

```mermaid
erDiagram
    ATTEMPT {
        long id
        instant at
        string screen
        string outcome
        int waitedSeconds
    }
    USAGE_BLOCK {
        long id
        string kind
        instant startedAt
        int seconds
    }
    RULE ||--o{ CHANGE_REQUEST : "is changed by"
    RULE {
        string key
        int value
    }
    CHANGE_REQUEST {
        long id
        string ruleKey
        int oldValue
        int newValue
        instant requestedAt
        string status
    }
```

| Record | Notes |
|---|---|
| Attempt | `outcome` is pending, left, entered or blocked. Feeds the counter and the weekly chart |
| Usage block | `kind` is YouTube video, stories and sent Reels, or time in each app. Daily totals are calculated, not stored twice |
| Rule | Current limits, hours and blocked targets |
| Change request | Only loosening creates one. Status is waiting, confirmed, cancelled or expired. The time to confirm is calculated |
| Chosen apps | No table of their own: keys are made from the package name (`APP:`, `APP_LIMIT:`, `APP_SLEEP:`), and the name shown is a single value (`app_label:`) |
| Other tables | Incomplete days, unknown screens by app version, and single values such as the trusted clock and the last waking |

## Rules of the data
- Time is also measured with the phone's internal running clock, so changing the date gives no extra time.
- No message, video title, web address or contact is stored.
- Database changes between versions need a migration; history is never dropped.
