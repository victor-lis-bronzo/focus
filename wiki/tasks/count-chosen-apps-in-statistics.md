---
title: "Count the chosen apps in Today and the history"
type: task
status: planned
tags: [ui]
vertical: ui
priority: high
depends_on: ["[[choose-apps-to-limit]]"]
github_issue: 40
implements: []
sources: [raw/2026-12-26-app-choice.md]
related: ["[[show-time-per-app-by-day]]", "[[build-today-screen]]", "[[focus-screens]]"]
created: 2026-12-26
updated: 2026-12-26
---

# Count the chosen apps in Today and the history

## Context and Goal
Today, the history and the pie chart are made for exactly two apps. With #35 they have to include every chosen app.

The comparison with the time before Focus only knows Instagram and YouTube. If the new apps entered it, adding an app would look like getting worse, so it stays with those two and says so.

Proposal, screens 6 and 8 (approved on 2026-12-26): https://claude.ai/artifact/HCo9urcHH7VzQDoF4Wj4Qx

## Acceptance Criteria
- [ ] The total of the day includes every chosen app
- [ ] Today shows the time spent and the limit of each chosen app
- [ ] The comparison with before Focus uses only Instagram and YouTube, and says so
- [ ] The history, the pie chart and the attempts include every chosen app
- [ ] Each slice has the name, the share and the time in text, not only a colour

## Edge Cases and Errors (TDD Targets)
- [ ] More apps than colours: the smallest ones are joined as others
- [ ] App added in the middle of the day: earlier use is not known
- [ ] App removed from the list: its past days stay in the history
- [ ] Shares add up to 100% with any number of apps
- [ ] Days stored before the update
