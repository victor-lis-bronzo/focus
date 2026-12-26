---
title: "Stop the Instagram feed at the stories"
type: task
status: in_progress
tags: [blocking]
vertical: blocking
priority: high
depends_on: ["[[allow-home-screens]]"]
github_issue: 32
implements: []
sources: []
related: ["[[blocking-rules]]", "[[screen-detection]]", "[[2026-12-25-allow-home-screens]]"]
created: 2026-12-26
updated: 2026-12-26
---

# Stop the Instagram feed at the stories

## Context and Goal
Reported by the user after using 0.4.0 on the real Instagram: the home screen stays open now, but the whole feed can be scrolled. The user wants it to stop at the row of stories.

This narrows #23, which freed the whole feed. YouTube needs no change: the user confirmed that its home works and that Shorts stay blocked.

## Acceptance Criteria
- [x] The Instagram home opens and the row of stories can be used
- [x] Posts below the stories cannot be scrolled through
- [x] Stories still open within their time limit
- [ ] Direct, search of people, profiles and the bottom bar keep working
- [x] YouTube home stays as it is
- [ ] Confirmed on the real Instagram

## Edge Cases and Errors (TDD Targets)
- [x] Row of stories scrolled sideways does not count as scrolling the feed
- [x] Instagram opens with the feed already scrolled down
- [ ] Pull to refresh at the top

## Progress
2026-12-26: Built in 0.5.0. A panel covers the posts from the stories to the bottom bar and takes their touches; if the stories are scrolled away, the list goes back to the top. Seen on the emulator with a fake feed, also with the row of stories under another name and with the feed opened already scrolled down.

If the parts of the feed are not recognised, nothing is covered. The name of the row (`reels_tray_container`) and its shape are guesses until the real screen is captured ([[recognise-instagram-and-youtube-screens]]).
