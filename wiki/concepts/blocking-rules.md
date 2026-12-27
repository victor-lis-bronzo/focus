---
title: "Blocking rules"
type: concept
status: active
tags: [rules]
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[time-budget]]", "[[sleep-window]]", "[[change-delay]]", "[[overview]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Blocking rules

What stays reachable and what never opens, as approved in the grill ([source](../../raw/2026-12-25-first-version-rules.md)).

| Target | Allowed | Always blocked |
|---|---|---|
| Instagram | Direct and profiles (no limit), the feed down to the row of stories, stories and Reels sent by friends (see [[time-budget]]) | Reels, Explore, moving on from a sent Reel to the next |
| YouTube | Home, search and long videos (videos: see [[time-budget]]) | Shorts, background playback |
| TikTok, Threads | Nothing | Whole app |
| Any app the user chooses | Up to its daily limit (see [[time-budget]]) | Whole app, when set so |
| Chrome, Samsung Internet | Everything else | Instagram, YouTube, TikTok and Threads sites |

Since 0.5.0 the feed stops at the stories ([[stop-instagram-feed-at-stories]]); the Firefox extension still shows it whole. Feed and home were blocked until 0.2.1; see [[2026-12-25-allow-home-screens]]. The Firefox extension follows the same rule since its 0.2.0 ([[allow-youtube-home-in-firefox]]).

## Expected tests
- T1: Given the Reels tab or Explore is open When the rules are applied Then only leaving is offered
- T2: Given the user entered Instagram or YouTube When the home screen stays open Then it is allowed and counts as time in the app
- T3: Given a home screen is open When Reels or Shorts is opened from it Then it is blocked at once
- T4: Given a Reel opened from direct When the user moves to the next one Then it counts as Reels
- T5: Given TikTok, Threads or a blocked site When it is opened Then it never opens
- T6: Given a chosen app set to always blocked When it is opened Then it never opens
- T7: Given TikTok or Threads is blocked by its own rule When a limit is set for it Then the block stays
- T8: Given the Instagram feed When the stories are on screen Then everything from them to the bottom bar is covered
- T9: Given the feed scrolled past the stories When it is read Then it goes back to them
- T10: Given Firefox by day When Reels, Shorts, Explore, TikTok or Threads is visited Then it is blocked
- T11: Given Firefox by day When a home page, direct, profile, search or long video is visited Then it opens
- T12: Given a phone browser When a blocked address is read in any form Then the site is recognised
- T13: Given a phone browser When another address is read Then it is left alone
- T14: Given a video is playing When the user leaves it or the screen turns off Then it is paused
- T15: Given blocked screens were hit When the next attempt starts Then they did not make its wait longer
- T16: Given a browser screen without an address bar, or with the address being typed When it is read Then no site is judged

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
- [[choose-apps-to-limit]]
