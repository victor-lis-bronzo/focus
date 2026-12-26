---
title: "Allow the home screens and block short videos only when opened"
type: decision
status: active
tags: [rules]
sources: []
related: ["[[blocking-rules]]", "[[2026-12-25-cold-cut-and-taper]]", "[[screen-detection]]"]
created: 2026-12-25
updated: 2026-12-26
---

# Allow the home screens and block short videos only when opened

## Context
With 0.2.1 on the real apps, the user could not stay on the first screen of Instagram or YouTube, could not reach friends' stories, and was sent away as if on Shorts while on a long video.

## Decision
The Instagram feed and the YouTube home are allowed after the wait. Reels and Shorts are blocked when one is really open, that is, when it takes up the screen. Explore and the Reels and Shorts tabs stay blocked.

## Alternatives considered
| Alternative | Why not |
|---|---|
| Keep the feed blocked and only fix the false Shorts | Stories stay out of reach, which the user asked for since the first brief |
| Give the feed its own time limit | Not asked for; can be added if the feed becomes the new way to lose time |

## Consequences
- ✅ Stories are reached the usual way
- Narrowed on 2026-12-26: the user could scroll the whole feed, so it now stops at the stories ([[stop-instagram-feed-at-stories]])
- ⚠️ The feed has no limit of its own; it only counts in the visit timer and in the total of the day
- ⚠️ Muted previews on the YouTube home do not spend the long video limit
- Replaces the part about feeds in [[2026-12-25-cold-cut-and-taper]]

## Origin
- Request of the user after using 0.2.1, 2026-12-25

## Tasks
- [[allow-home-screens]]
- [[avoid-false-short-video-blocks]]
- [[allow-youtube-home-in-firefox]]
