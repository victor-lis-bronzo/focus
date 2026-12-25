---
title: "Enforce daily, per-time and reserved limits"
type: task
status: planned
tags: [limits]
vertical: limits
priority: high
depends_on: ["[[block-short-videos-and-feeds]]", "[[show-attempt-screen]]"]
github_issue: 5
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[time-budget]]", "[[2026-12-25-cold-cut-and-taper]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Enforce daily, per-time and reserved limits

## Context and Goal
Limits that cannot be spent in one go.
See [[time-budget]], [[2026-12-25-cold-cut-and-taper]].

## Acceptance Criteria
- [ ] YouTube: 90 min per day, 20 min per time, then a 60 min pause
- [ ] One third of the YouTube day stays reserved until 18:00
- [ ] YouTube daily limit falls 15 min per week down to 30
- [ ] Stories and sent Reels share 10 min per day, 5 min per time
- [ ] A warning appears 2 min before a block ends, then the video pauses
- [ ] Direct does not spend any budget

## Edge Cases and Errors (TDD Targets)
- [ ] Clock or time zone changes do not grant time
- [ ] Unused time does not carry over
- [ ] Reboot keeps the usage of the day
