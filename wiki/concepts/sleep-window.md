---
title: "Sleep window"
type: concept
status: active
tags: [rules]
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Sleep window

Social media and YouTube are fully blocked from 23:00 to 08:00 and for one hour after waking ([source](../../raw/2026-12-25-first-version-rules.md)).

- Waking is the first unlock after at least 4 hours without use. A look of less than 2 minutes during the hours of sleep does not count as use ([[detect-waking-reliably]]).
- The later of the two ends wins: waking at 06:30 ends at 08:00, waking at 10:30 ends at 11:30.
- Instagram direct is inside Instagram, so it is blocked too.
- Each chosen app closes too, unless its sleep option is off ([[choose-apps-to-limit]]).
- Alarms, calls, WhatsApp, maps, music, banking and browsing keep working.

## Expected tests
- T1: Given the clock is between 23:00 and 08:00 When social media is asked for Then it is blocked
- T2: Given waking at 06:30 or 10:30 When the block is computed Then the later of 08:00 and one hour after waking wins
- T3: Given an app already open When the night begins Then it is closed, direct included
- T4: Given the hour after waking When anything social is opened Then the sleep screen appears
- T5: Given a short look at the phone during the night When waking is decided Then it does not count as use
- T6: Given the service starts again after the unlock When waking is decided Then it is still noticed
- T7: Given chosen apps with the sleep option on and off When the night comes Then only the first closes
- T8: Given the night When an app outside the list is opened Then it is never covered
- T9: Given 4 hours without use When the phone is unlocked Then that first unlock is the waking

## Tasks
- [[enforce-sleep-window]]
- [[detect-waking-reliably]]
- [[add-basic-firefox-blocking]]
- [[choose-apps-to-limit]]
