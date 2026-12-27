---
title: "Focus screens and Brasa theme"
type: ui-spec
status: active
tags: [ui, theme]
sources: [raw/2026-12-25-first-version-rules.md, raw/2026-12-25-brasa-theme.md, raw/2026-12-25-bored-eye.md, raw/2026-12-26-app-choice.md]
related: ["[[blocking-rules]]", "[[time-budget]]", "[[sleep-window]]", "[[change-delay]]", "[[show-attempt-screen]]", "[[build-settings-and-charts]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Focus screens and Brasa theme

Approved by the user on 2026-12-25. Visual reference: [Telas do Focus](https://claude.ai/artifact/HTnsmkCYZv7N3JbTNVFxwC), section "Tema Brasa". Numbers shown there are samples.

![All screens](../../raw/assets/2026-12-25-brasa-theme/overview.png)

Images, HTML and source: [[src-brasa-theme]]. The attempt and sleep screens follow the later design in [[src-bored-eye]].

Images of the built app, with sample data, are in `docs/imagens/`. They come from the emulator at 384 × 832 dp, without the status bar.

The screens to choose and limit apps, and their effect on Today and the history, were approved on 2026-12-26: [[src-app-choice]].

## Theme
60/30/10: black ground, graphite surfaces, red only where it matters. Blocking screens may exceed the 10% on purpose.

| Token | Value | Use |
|---|---|---|
| ground | `#100e0e` | Background |
| surface | `#292323` | Cards, active tab, falling wait level |
| line | `#4a4040` | Dividers, free tokens |
| ink | `#f6f1ef` | Text |
| muted | `#c4b8b4` | Secondary text, outline of reserved tokens |
| accent | `#e2402f` | Spent tokens, entries, key number, main button (dark text on it) |
| accent text | `#f27a5c` | Small red text |
| given up | `#7a6d6a` | Attempts abandoned |
| instagram, youtube | `#e2402f`, `#4f8fd9` | These apps in the pie chart |
| chosen | `#f0c04a`, `#d9efe4`, `#9c7be0` | Chosen apps in the pie chart, by use; beyond three, the least used become "Outros" |

Type: Archivo, weight 900 and slightly condensed for large numbers.

## Screens
| Screen | Content, in order | Rules |
|---|---|---|
| Today | Total time and difference from the baseline; YouTube card; chosen apps; stories left; attempts given up; attempts per day | [[time-budget]] |
| Rules | Pending request; always blocked; limits; chosen apps; sleep | [[blocking-rules]], [[change-delay]] |
| Loosening request | Time when it can be confirmed; Cancel is the main button | [[change-delay]] |
| Attempt, waiting | Open eye, "15ª vez hoje", time spent, seconds left; the surface level falls with the wait; no way to close | [[show-attempt-screen]] |
| Attempt, after | Same top; large "Sair", small "Entrar mesmo assim" | [[show-attempt-screen]] |
| Blocked | "Aqui não tem entrada.", only "Sair" | [[blocking-rules]] |
| Sleep | Closed eye, "Só depois das 8h", "Nem o logo está acordado.", what keeps working, only "Sair" | [[sleep-window]] |
| Day | Total, pie chart of the time per app, attempts. Opened from a day in the history | [[show-time-per-app-by-day]]. Not in the approved images |
| Choose app | Search, installed apps without a rule, apps that already have one | [[build-app-choice-screens]] |
| Limit of an app | Daily limit, always blocked, sleep option, what applies now and what waits | [[build-app-choice-screens]] |
| Change of an app | Each option marked as at once or 24 h; sleep; removing the app | [[change-delay]] |
| Visit timer | Small strip above Instagram and YouTube after entering: time of this visit, then today | [[show-visit-timer]]. Not in the approved images |

## Icon
The bored eye, chosen by the user on 2026-12-25 from their own design: a heavy red lid over half an eye. "Ele viu você pegar o celular. E não ficou impressionado." It replaces the three bars.
- Ground background, ink eye, accent lid. The drawing is 75% of the original, to fit the 66 dp circle that no launcher cuts.
- The one-colour version has a gap below the lid, and the pupil is a hole.
- In the README cover, the eye is the "o" of "Focus".
- On the attempt screen it is open, and on the sleep screen closed. The design has no waiting screen: the wait keeps the level and countdown approved before. The sleep screen also keeps the note on what still works and on waking later, which the design leaves out.
- The design also has a "noticed" state, with the pupil to the side. Not used.

## YouTube tokens
One square per 10 minutes. Filled red is spent, grey is free, outlined is reserved until 18:00. The count follows the daily limit, from 9 down to 3.

## Accessibility
- Colour is never the only sign: spent, free and reserved also differ by fill and outline, and minutes are written.
- With reduced motion, the wait level changes without animation.

## Expected tests
- T1: Given the attempt, blocked and sleep screens When rendered Then they match the approved images
- T2: Given the attempt wait When it is running Then there is no way out, and afterwards the user chooses
- T3: Given the Today screen When rendered Then it matches the approved image
- T4: Given the Rules and request screens When rendered Then they match the approved images
- T5: Given the screens that choose and limit apps When rendered Then they match the approved images
- T6: Given phones from 320 to 412 dp with large font When screens are laid out Then nothing is cut or overlaps
- T7: Given any launcher shape When the icon is drawn Then the eye is not cut and one colour still shows the pupil
- T8: Given what happened in a day When statistics are read Then time and attempts add up
- T9: Given a day in the history When it is tapped Then the time per app opens
- T10: Given chosen apps with use When the day is read Then total, attempts and chart include each one
- T11: Given an entry When time passes Then the visit counts from it and shows only over the app
- T12: Given the visit strip When it is shown Then it takes no touches
- T13: Given attempts in a day When another begins Then the wait is 5 s longer, up to 60 s
- T14: Given midnight passes or the service restarts When attempts are counted Then the count is right
- T15: Given the build When Ajustes is shown Then the version name and code are written
- T16: Given an app without a rule grew a lot When Today is shown Then a card suggests a limit
- T17: Given an entry When a call comes or another app is looked at quickly, or given a wait When a call comes Then it is not a new attempt
- T18: Given the app reopened on Reels, Shorts or Explore When the user enters Then it leads to direct or search
- T19: Given the visit timer When the user looks away quickly or enters anew Then it continues, or starts from zero
- T20: Given a chosen app was entered When it is in use Then there is no visit timer

## Open questions
- A daily limit that is not a multiple of 10 (75, 45) needs a half token.
- Other explored themes (Original, Breu, Noite, Azul, Vinho) are not planned.

## Tasks
- [[build-brasa-theme-and-components]]
- [[build-blocking-screens]]
- [[build-today-screen]]
- [[build-rules-and-request-screens]]
- [[build-app-choice-screens]]
- [[count-chosen-apps-in-statistics]]
- [[show-app-version]]
