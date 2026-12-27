---
title: "Export and restore a backup of Focus data"
type: task
status: completed
tags: [core]
vertical: core
priority: low
depends_on: ["[[delay-rule-loosening]]"]
github_issue: 16
implements: []
sources: [raw/2026-12-25-grill-technical.md]
related: ["[[change-delay]]", "[[2026-12-25-native-android-app]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Export and restore a backup of Focus data

## Context and Goal
Lets the user change phone or reinstall Focus without losing history. Requested by the user as an optional feature.
See [[change-delay]].

## Acceptance Criteria
- [x] A button exports usage, attempts, rules and pending requests to one file, in a place the user picks
- [x] The file can be restored on a new installation or another phone
- [x] The file records its format version
- [x] Export and restore work without internet

## Edge Cases and Errors (TDD Targets)
- [x] Restoring never loosens current rules, clears time spent today or skips a 24 h wait
- [x] Damaged file or one from a newer version is refused without changing data
- [x] The code that turns Focus off is not in the file
- [x] The user is told that the file contains personal usage data

## Progress
2026-12-25: File and restore rules are tested. The system file picker was not exercised. Details in [[first-version]].

2026-12-27: confirmed by the user in real use on the phone. The system file picker works.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `local-database/T4` | `app/src/test/kotlin/dev/focus/app/BackupTest.kt` | green |  |
| `local-database/T5` | `app/src/test/kotlin/dev/focus/app/BackupTest.kt` | green |  |
| `local-database/T6` | `app/src/test/kotlin/dev/focus/app/BackupTest.kt` | green |  |
