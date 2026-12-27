---
title: "Sleep window"
type: concept
status: active
tags: [rules]
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]"]
created: 2026-12-25
updated: 2026-12-26
---

# Sleep window

Social media and YouTube are fully blocked from 23:00 to 08:00 and for one hour after waking ([source](../../raw/2026-12-25-first-version-rules.md)).

- Waking is the first unlock after at least 4 hours without use. A look of less than 2 minutes during the hours of sleep does not count as use ([[detect-waking-reliably]]).
- The later of the two ends wins: waking at 06:30 ends at 08:00, waking at 10:30 ends at 11:30.
- Instagram direct is inside Instagram, so it is blocked too.
- Each chosen app closes too, unless its sleep option is off ([[choose-apps-to-limit]]).
- Alarms, calls, WhatsApp, maps, music, banking and browsing keep working.

## Tasks
- [[enforce-sleep-window]]
- [[detect-waking-reliably]]
- [[add-basic-firefox-blocking]]
- [[choose-apps-to-limit]]
