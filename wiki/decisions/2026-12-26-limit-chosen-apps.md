---
title: "Let the user choose which apps have a daily limit"
type: decision
status: active
tags: [rules]
sources: [raw/2026-12-26-app-choice.md]
related: ["[[blocking-rules]]", "[[time-budget]]", "[[change-delay]]", "[[sleep-window]]"]
created: 2026-12-26
updated: 2026-12-26
---

# Let the user choose which apps have a daily limit

## Context
Focus only saw Instagram and YouTube. Use moved to other apps, such as films and games, and was neither counted nor limited.

## Decision
Any installed app can get a daily limit, or be always blocked. Adding or tightening applies at once; raising the limit, turning the sleep option off or removing the app waits 24 h and a second confirmation. Each app also closes during sleep and after waking unless the user chooses otherwise.

## Alternatives considered
| Alternative | Why not |
|---|---|
| Limit per time, pause and evening reserve, as in YouTube | They would cut a film in the middle |
| One ceiling for all apps | Useful on top of this, not instead; kept as [[limit-all-apps-together]] |
| Only add TikTok and a fixed list | The next substitute would again be missing |

## Consequences
- ✅ Time that moves to another app is counted, once the app is chosen
- ⚠️ An app nobody chose stays unseen; see [[notice-substitute-apps]]
- ⚠️ A game closes even in the middle of a match, with notices 10 and 2 minutes before
- ⚠️ The same service in a browser, on a TV or on a computer is not limited
- The comparison with before Focus keeps to Instagram and YouTube, the only apps with a known past

## Origin
- Request and approval of the user, 2026-12-26

## Tasks
- [[choose-apps-to-limit]]
- [[build-app-choice-screens]]
- [[count-chosen-apps-in-statistics]]
- [[show-app-version]]
- [[limit-all-apps-together]]
- [[notice-substitute-apps]]
