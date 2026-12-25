---
title: "Block social media during sleep and after waking"
type: task
status: planned
tags: [limits]
vertical: limits
priority: high
depends_on: ["[[show-attempt-screen]]", "[[build-blocking-screens]]"]
github_issue: 6
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[sleep-window]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Block social media during sleep and after waking

## Context and Goal
Social media and YouTube blocked from 23:00 to 08:00 and for one hour after waking.
See [[sleep-window]].

## Acceptance Criteria
- [ ] Instagram, YouTube, TikTok and Threads are blocked from 23:00 to 08:00
- [ ] First unlock after 4 h without use starts one more hour
- [ ] The later end wins: 06:30 ends at 08:00, 10:30 ends at 11:30
- [ ] Alarms, calls, WhatsApp, maps, music, banking and browsing keep working

## Edge Cases and Errors (TDD Targets)
- [ ] Alarm dismissal alone is not counted as use
- [ ] An app already open at 23:00 is closed
- [ ] Clock changes do not end the window
