---
title: "Focus — Overview"
type: overview
status: active
tags: [overview]
sources: [raw/2026-12-25-problem-statement.md, raw/2026-12-25-initial-research.md]
related: ["[[intervention-options]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Focus

A tool for Android and Linux that blocks, interrupts and measures compulsive use of short videos and social media ([problem statement](../raw/2026-12-25-problem-statement.md)).

## Initial goals and scope
- Keep Instagram direct messages and stories; stop Reels and the feed.
- Stop YouTube Shorts and reduce all-day YouTube use on phone and computer.
- Actually block and get in the way, not only report.
- Configure what is blocked and see usage and blocked attempts over time.
- Reduce gradually where a sudden cut would fail.

## Architecture and core modules
A native Android app acts over the official apps ([[2026-12-25-native-android-app]]). Parts and order of work: [[architecture]]. Data: [[local-database]]. Computer: [[development-setup]]. Rules: [[blocking-rules]], [[time-budget]], [[sleep-window]], [[change-delay]].

User guides, in Portuguese: [installation](../docs/instalacao.md) and [privacy](../docs/privacidade.md).

## Next steps
- The [[first-version]] is built. Next is [[recognise-instagram-and-youtube-screens]], with the user and the phone.
