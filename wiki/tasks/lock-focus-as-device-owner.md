---
title: "Lock Focus as device owner after the test week"
type: task
status: planned
tags: [lock]
vertical: lock
priority: medium
depends_on: ["[[delay-rule-loosening]]", "[[block-sites-in-phone-browsers]]"]
github_issue: 11
implements: []
sources: [raw/2026-12-25-first-version-rules.md, raw/2026-12-25-grill-technical.md]
related: ["[[2026-12-25-lock-after-test-week]]", "[[change-delay]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Lock Focus as device owner after the test week

## Context and Goal
Make Focus very hard to remove or stop. Starts only after one week of real use and a new confirmation from the user.
See [[2026-12-25-lock-after-test-week]], [[change-delay]].

## Acceptance Criteria
- [ ] One week of real use finished and blocking bugs fixed
- [ ] Backup made and banking apps checked before activation
- [ ] Uninstall, force stop, safe mode and reset from Settings are blocked
- [ ] Installing other browsers and social apps is blocked
- [ ] Turning Focus off needs 72 h and the code of the chosen person
- [ ] USB debugging stays available, and Focus can be updated by cable while locked

## Edge Cases and Errors (TDD Targets)
- [ ] Recovery path if Focus crashes or blocks something essential
- [ ] Calls and emergency calls are never affected
- [ ] What a computer with USB debugging can still undo is tested and documented
- [ ] Phone reset by recovery mode is documented as a remaining route
- [ ] Code is not stored in plain text

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `change-delay/T6` |  | pending |  |
