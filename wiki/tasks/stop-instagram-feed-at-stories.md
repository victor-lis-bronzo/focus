---
title: "Stop the Instagram feed at the stories"
type: task
status: planned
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
- [ ] The Instagram home opens and the row of stories can be used
- [ ] Posts below the stories cannot be scrolled through
- [ ] Stories still open within their time limit
- [ ] Direct, search of people, profiles and the bottom bar keep working
- [ ] YouTube home stays as it is
- [ ] Confirmed on the real Instagram

## Edge Cases and Errors (TDD Targets)
- [ ] Row of stories scrolled sideways does not count as scrolling the feed
- [ ] Instagram opens with the feed already scrolled down
- [ ] Pull to refresh at the top

## Open question
An accessibility service cannot switch off scrolling in another app. Options to try: cover the posts below the stories, or return to the top when the feed scrolls. The names and positions on the real Instagram are still unknown (#1).
