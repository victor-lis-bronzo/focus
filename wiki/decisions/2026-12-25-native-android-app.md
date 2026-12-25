---
title: "Build Focus as a native Android app over the official apps"
type: decision
status: active
tags: [architecture]
sources: [raw/2026-12-25-first-version-rules.md, raw/2026-12-25-initial-research.md]
related: ["[[blocking-rules]]", "[[intervention-options]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Build Focus as a native Android app over the official apps

## Context
Existing paid apps did not cover everything, and the rules need to act inside other apps.

## Decision
Write it in Kotlin. Use an accessibility service to recognise screens and cover or leave them. Keep all data on the phone, with no account and no internet permission.

## Alternatives considered
| Alternative | Why not |
|---|---|
| Modified Instagram app | Not pursued; the approved approach keeps the official app |
| Only Opal and Shortstop | Paid and did not cover everything |

## Consequences
- ✅ Direct keeps working in the official app
- ⚠️ App updates can break recognition
- ⚠️ Android 17 Advanced Protection would block the service

## Origin
- `/grill` session of 2026-12-25, approved by the user

## Tasks
- [[recognise-instagram-and-youtube-screens]]
- [[create-android-app-base]]
