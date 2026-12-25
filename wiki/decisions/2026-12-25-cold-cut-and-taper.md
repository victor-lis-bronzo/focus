---
title: "Cut short videos at once and taper long videos"
type: decision
status: active
tags: [architecture]
sources: [raw/2026-12-25-first-version-rules.md, raw/2026-12-25-research-cold-turkey-and-lock.md]
related: ["[[time-budget]]", "[[src-cold-turkey-and-lock]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Cut short videos at once and taper long videos

## Context
Evidence on abrupt or gradual change is mixed and none tests short videos alone.

## Decision
Block Reels, Shorts and feeds from day one. Reduce long videos by 15 min per week from 90 to 30 min per day.

Changed later the same day: feeds are allowed, see [[2026-12-25-allow-home-screens]].

## Alternatives considered
| Alternative | Why not |
|---|---|
| Cut everything at once | Higher risk of abandoning the app, in our judgement |
| Taper short videos | No use the user wants to keep |

## Consequences
- ✅ Clear rule for the worst trigger
- ⚠️ Compare with the baseline after a month

## Origin
- `/grill` session of 2026-12-25, approved by the user

## Tasks
- [[enforce-time-budgets]]
