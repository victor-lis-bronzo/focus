---
title: "Change delay"
type: concept
status: active
tags: [rules, lock]
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]", "[[2026-12-25-lock-after-test-week]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Change delay

Rules can be loosened, but never on impulse ([source](../../raw/2026-12-25-first-version-rules.md)).

- Tightening a rule applies at once.
- Loosening waits 24 h and then needs a second confirmation; it can be cancelled at any time.
- Turning Focus off waits 72 h and needs a code held by someone else.

## Expected tests
- T1: Given a rule When it is tightened Then it applies at once
- T2: Given a loosening request When 24 h pass and it is confirmed Then the rule changes, and not before
- T3: Given a waiting request When the user cancels it Then the rule stays
- T4: Given a request never confirmed When its time passes Then it lapses
- T5: Given a waiting request When the phone date is changed Then the wait is not shortened
- T6: Given Focus is locked When the user turns it off Then it waits 72 h and needs the code held by someone else
- T7: Given a waiting request When it is changed Then the 24 h start again

## Uncertainties
- Who holds the code is open; needed for the lock task.

## Tasks
- [[delay-rule-loosening]]
- [[lock-focus-as-device-owner]]
- [[export-and-restore-backup]]
- [[choose-apps-to-limit]]
