---
title: "Prove that Instagram and YouTube screens can be recognised"
type: task
status: completed
tags: [detection]
vertical: detection
priority: high
depends_on: []
github_issue: 1
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]", "[[2026-12-25-native-android-app]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Prove that Instagram and YouTube screens can be recognised

## Context and Goal
Throwaway prototype on the real phone. It answers whether the accessibility service can tell apart the screens the rules depend on. Every blocking task depends on the answer.
See [[blocking-rules]], [[2026-12-25-native-android-app]].

## Acceptance Criteria
- [x] Recognises in Instagram: feed, Reels tab, Explore, direct, profile, story, and a Reel opened from direct
- [x] Recognises in YouTube: Shorts, home, search results, and a long video
- [x] Detects moving from a sent Reel to the next one
- [ ] Result per screen (reliable, unreliable, impossible) is recorded in the wiki with the app versions tested
- [ ] If stories cannot be kept, options are brought to the user before other blocking work starts

## Edge Cases and Errors (TDD Targets)
- [ ] Same checks in DeX
- [ ] Portuguese interface; no dependence on visible text where avoidable
- [ ] No message or story content is stored in logs

## Progress
2026-12-25: Not started; it needs the user and the phone. The capture mode in Ajustes saves the structure of each screen without texts, so the names in `ElementNames.kt` can be checked. Details in [[first-version]].

2026-12-27: confirmed by the user in real use on the phone. Not recorded: a result per screen with app versions. DeX not checked.

## Test Traceability
No automated test: this task is checked on the real phone. The detector tests, on simulated structures, are in [[block-short-videos-and-feeds]].

