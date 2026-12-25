---
title: "Lock the phone only after one week of real use"
type: decision
status: active
tags: [architecture]
sources: [raw/2026-12-25-first-version-rules.md, raw/2026-12-25-research-cold-turkey-and-lock.md]
related: ["[[change-delay]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Lock the phone only after one week of real use

## Context
The user wants Focus to be nearly impossible to close, but a bug in a locked app could block something important.

## Decision
Ship without the lock, use it for a week, then make Focus device owner after a backup, removing accounts, and checking banking apps.

## Alternatives considered
| Alternative | Why not |
|---|---|
| Lock from the start | Too risky while screens are misrecognised |
| Never lock | Android settings would remain an easy way out |

## Consequences
- ✅ Bugs appear while they can still be undone
- ⚠️ Until then, Android settings can bypass Focus
- ⚠️ Debugging is blocked under the lock, so updates need another path
- ⚠️ Reset from recovery mode may remain possible

## Origin
- `/grill` session of 2026-12-25, approved by the user

## Tasks
- [[lock-focus-as-device-owner]]
