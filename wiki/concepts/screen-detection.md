---
title: "Screen detection"
type: concept
status: active
tags: [detection]
sources: [raw/2026-12-25-grill-updates-and-setup.md, raw/2026-12-25-initial-research.md]
related: ["[[architecture]]", "[[blocking-rules]]", "[[recognise-instagram-and-youtube-screens]]"]
created: 2026-12-25
updated: 2026-12-26
---

# Screen detection

How Focus knows which part of Instagram or YouTube is open. Feasibility is still to be proven by [[recognise-instagram-and-youtube-screens]].

## How it works
1. Android notifies the accessibility service when a window or its content changes.
2. The detector looks for internal element names, not visible text, so language does not matter.
3. It answers with one known screen, or "unknown".

Screens to tell apart: Instagram feed, Reels tab, Explore, direct, profile, story, Reel opened from direct; YouTube Shorts, home, search results, long video.

## When a screen is unknown
- Focus allows it, warns the user once and records the app version.
- Focus is then updated by cable. The user accepts this cost ([source](../../raw/2026-12-25-grill-updates-and-setup.md)).
- Sleep hours do not depend on detection: the whole app is blocked, so an update cannot open that gap.

## Privacy
- Message, story and video content is never stored or logged.
- Test captures keep only element names and structure, and are checked before entering the repository.

## In the code
- Element names are only in `core/src/main/kotlin/dev/focus/core/ElementNames.kt`, each one a hypothesis.
- `NodeReader` copies names, classes and selection. It has no place for text, and a test proves it.
- On the feed, the row of stories is found by name, or as a row near the top that scrolls sideways; posts are covered from there to the end of the screen, except a floating bar ([[stop-instagram-feed-at-stories]]).
- Reels and Shorts count only when they take up the window: 90% of its width and 75% of its height, by one page and not by a grid. A row of Shorts or a Reel inside the feed is ignored.
- A screen is reported as unknown after 5 s, once per app version.
- In browsers the address bar is read, compared with the blocked sites and forgotten.

## Uncertainties
- Element names are not public and can change in any app update.
- Allowing unknown screens is the reading of the user's answer; revisit it if gaps are abused.
