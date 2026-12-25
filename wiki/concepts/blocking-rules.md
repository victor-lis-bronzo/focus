---
title: "Blocking rules"
type: concept
status: active
tags: [rules]
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[time-budget]]", "[[sleep-window]]", "[[change-delay]]", "[[overview]]"]
created: 2026-12-25
updated: 2026-12-25
---

# Blocking rules

What stays reachable and what never opens, as approved in the grill ([source](../../raw/2026-12-25-first-version-rules.md)).

| Target | Allowed | Always blocked |
|---|---|---|
| Instagram | Direct, feed and profiles (no limit), stories and Reels sent by friends (see [[time-budget]]) | Reels, Explore, moving on from a sent Reel to the next |
| YouTube | Home, search and long videos (videos: see [[time-budget]]) | Shorts, background playback |
| TikTok, Threads | Nothing | Whole app |
| Chrome, Samsung Internet | Everything else | Instagram, YouTube, TikTok and Threads sites |

Feed and home were blocked until 0.2.1; see [[2026-12-25-allow-home-screens]]. The Firefox extension follows the same rule since its 0.2.0 ([[allow-youtube-home-in-firefox]]).

## Uncertainties
- Telling these screens apart is unproven, stories above all; FeedLock could not keep them ([[src-initial-research]]).
- DeX must follow the same rules.

## Tasks
- [[recognise-instagram-and-youtube-screens]]
- [[block-short-videos-and-feeds]]
- [[show-attempt-screen]]
- [[block-sites-in-phone-browsers]]
- [[build-settings-and-charts]]
- [[add-basic-firefox-blocking]]
