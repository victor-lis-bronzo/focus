---
title: "Delay loosening a rule by 24 hours"
type: task
status: planned
tags: [lock]
vertical: lock
priority: high
depends_on: ["[[enforce-time-budgets]]", "[[enforce-sleep-window]]", "[[build-rules-and-request-screens]]"]
github_issue: 8
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[change-delay]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Delay loosening a rule by 24 hours

## Context and Goal
Rules may be loosened, but not on impulse.
See [[change-delay]].

## Acceptance Criteria
- [ ] Tightening applies at once
- [ ] Loosening is scheduled 24 h ahead and needs a second confirmation
- [ ] A pending change is visible and can be cancelled at any time
- [ ] An unconfirmed change does not apply

## Edge Cases and Errors (TDD Targets)
- [ ] Clock changes do not shorten the wait
- [ ] Changing a pending request restarts the wait
- [ ] Reboot keeps pending requests
