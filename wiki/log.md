---
title: Log
type: log
---

# Log

> Append-only. Format: `## [YYYY-MM-DD] <operation> | <title>`

## [2026-12-25] setup | Greenfield initialization (setup-green-space)
- Created: [[overview]], wiki/index.md, wiki/log.md, schema/schema.md, CLAUDE.md

## [2026-12-25] raw-source:add | Problem statement and initial research
- Files: raw/2026-12-25-problem-statement.md, raw/2026-12-25-initial-research.md
- Pages created: [[src-problem-statement]], [[src-initial-research]], [[intervention-options]]

## [2026-12-25] raw-source:add | Research addendum
- Files: raw/2026-12-25-research-cold-turkey-and-lock.md
- Pages created: [[src-cold-turkey-and-lock]]
- Pages updated: [[overview]], [[intervention-options]]

## [2026-12-25] grill | Focus first version
- Source: raw/2026-12-25-first-version-rules.md
- Created: [[blocking-rules]], [[time-budget]], [[sleep-window]], [[change-delay]], [[2026-12-25-native-android-app]], [[2026-12-25-cold-cut-and-taper]], [[2026-12-25-lock-after-test-week]]
- Updated: [[overview]]

## [2026-12-25] ticket:new | Prove that Instagram and YouTube screens can be recognised
- Created: [[recognise-instagram-and-youtube-screens]] (issue #1, vertical: detection)

## [2026-12-25] ticket:new | Create the Android app base and permission setup
- Created: [[create-android-app-base]] (issue #2, vertical: core)

## [2026-12-25] ticket:new | Block Reels, Shorts, feeds, TikTok and Threads
- Created: [[block-short-videos-and-feeds]] (issue #3, vertical: blocking)

## [2026-12-25] ticket:new | Show the attempt screen before and instead of blocked apps
- Created: [[show-attempt-screen]] (issue #4, vertical: blocking)

## [2026-12-25] ticket:new | Enforce daily, per-time and reserved limits
- Created: [[enforce-time-budgets]] (issue #5, vertical: limits)

## [2026-12-25] ticket:new | Block social media during sleep and after waking
- Created: [[enforce-sleep-window]] (issue #6, vertical: limits)

## [2026-12-25] ticket:new | Block the same sites in the phone browsers
- Created: [[block-sites-in-phone-browsers]] (issue #7, vertical: blocking)

## [2026-12-25] ticket:new | Delay loosening a rule by 24 hours
- Created: [[delay-rule-loosening]] (issue #8, vertical: lock)

## [2026-12-25] ticket:new | Build the settings and usage charts
- Created: [[build-settings-and-charts]] (issue #9, vertical: ui)

## [2026-12-25] ticket:new | Add basic blocking to Firefox on the notebook
- Created: [[add-basic-firefox-blocking]] (issue #10, vertical: desktop)

## [2026-12-25] ticket:new | Lock Focus as device owner after the test week
- Created: [[lock-focus-as-device-owner]] (issue #11, vertical: lock)

## [2026-12-25] grill-design | Focus screens and Brasa theme
- Created: [[focus-screens]]
- Updated: [[show-attempt-screen]], [[build-settings-and-charts]], [[overview]]

## [2026-12-25] raw-source:add | Brasa theme export
- File: raw/2026-12-25-brasa-theme.md
- Created: [[src-brasa-theme]]
- Updated: [[focus-screens]], [[show-attempt-screen]], [[enforce-sleep-window]], [[delay-rule-loosening]], [[build-settings-and-charts]]

## [2026-12-25] ticket:new | Build the Brasa theme and shared UI components
- Created: [[build-brasa-theme-and-components]] (issue #12, vertical: ui)

## [2026-12-25] ticket:new | Build the attempt, blocked and sleep screens
- Created: [[build-blocking-screens]] (issue #13, vertical: ui)

## [2026-12-25] ticket:new | Build the Today screen
- Created: [[build-today-screen]] (issue #14, vertical: ui)

## [2026-12-25] ticket:new | Build the Rules and loosening request screens
- Created: [[build-rules-and-request-screens]] (issue #15, vertical: ui)

## [2026-12-25] grill | Technical follow-up
- Source: raw/2026-12-25-grill-technical.md
- Updated: [[2026-12-25-lock-after-test-week]], [[lock-focus-as-device-owner]], [[change-delay]]

## [2026-12-25] ticket:new | Export and restore a backup of Focus data
- Created: [[export-and-restore-backup]] (issue #16, vertical: core)

## [2026-12-25] wiki:add | Technical documentation and setup
- Source: raw/2026-12-25-grill-updates-and-setup.md
- Created: [[architecture]], [[screen-detection]], [[local-database]], [[development-setup]]
- Updated: [[overview]], README.md

## [2026-12-25] implement | First version of the app
- Created: [[first-version]]
- Updated: [[architecture]], [[screen-detection]], [[local-database]], [[development-setup]], [[overview]], README.md and every task page except [[lock-focus-as-device-owner]]
- Not validated on the real Instagram and YouTube

## [2026-12-25] fix | Layout on the phone, denied access and cover loop
- Updated: [[first-version]], [[development-setup]]
- Reported on an S25 Ultra, version 0.1.0; fixed in 0.1.1

## [2026-12-25] ticket:new | Show how long the current visit has lasted
- Created: [[show-visit-timer]] (issue #18, vertical: ui)
- Updated: [[focus-screens]], [[first-version]]
- Requested by the user after trying 0.1.1; built in 0.2.0

## [2026-12-25] docs | Public README, guides and screenshots
- Created outside the wiki: docs/instalacao.md, docs/privacidade.md, docs/imagens/
- Updated: [[overview]], [[focus-screens]], [[development-setup]], README.md
- Matches version 0.2.0

## [2026-12-25] ui | Bored eye as the app icon
- Updated: [[focus-screens]]
- Checked by `IconTest`; not yet seen on a real launcher

## [2026-12-25] docs | The eye in the README cover
- Updated: [[focus-screens]], docs/imagens/capa.png

## [2026-12-25] fix | Entering sometimes ended in the blocked screen
- Updated: [[show-attempt-screen]], [[first-version]]
- Present in 0.1.1 and 0.2.0, seen on the emulator; fixed in 0.2.1
- The icon was seen on the emulator launcher in this version; not yet on the phone

## [2026-12-25] raw-source:add | Bored eye export
- Created: [[src-bored-eye]]
- Updated: [[focus-screens]]
- The attempt and sleep screens now show the eye; seen on the emulator with fake apps
- Images of the README made again

## [2026-12-25] fix | Home screens allowed and short videos blocked only when open
- Created: [[2026-12-25-allow-home-screens]], [[allow-home-screens]] (issue #23), [[avoid-false-short-video-blocks]] (issue #24), [[allow-youtube-home-in-firefox]] (issue #25, planned)
- Updated: [[blocking-rules]], [[screen-detection]], [[first-version]], [[2026-12-25-cold-cut-and-taper]], [[block-short-videos-and-feeds]], README.md
- Requested by the user after using 0.2.1 on the real apps; built in 0.4.0

## [2026-12-25] docs | README images for 0.4.0
- Updated: README.md, docs/imagens/capa.png, docs/imagens/regras.png

## [2026-12-25] fix | Home pages allowed in the Firefox extension
- Updated: [[allow-youtube-home-in-firefox]], [[add-basic-firefox-blocking]], [[blocking-rules]], [[first-version]], README.md
- Extension 0.2.0, loaded in Firefox for the first time

## [2026-12-25] docs | MIT license
- Created outside the wiki: LICENSE
- Updated: README.md

## [2026-12-26] task | Feedback after a day with 0.4.0
- Created: [[stop-instagram-feed-at-stories]] (issue #32), [[detect-waking-reliably]] (issue #33), [[show-time-per-app-by-day]] (issue #34), [[choose-apps-to-limit]] (issue #35)
- Requested by the user after using the app on the phone; nothing built yet

## [2026-12-26] fix | Waking noticed and the Instagram feed stopped at the stories
- Updated: [[stop-instagram-feed-at-stories]], [[detect-waking-reliably]], [[blocking-rules]], [[sleep-window]], [[screen-detection]], [[first-version]], [[2026-12-25-allow-home-screens]], README.md
- Built in 0.5.0; not confirmed on the real apps

## [2026-12-26] feat | Time per app in a day, and the feed closed around the floating bar
- Updated: [[show-time-per-app-by-day]], [[stop-instagram-feed-at-stories]], [[focus-screens]], [[screen-detection]], [[first-version]]
- Built in 0.6.0

## [2026-12-26] fix | Attempt rows with large numbers
- Updated: [[show-time-per-app-by-day]], [[stop-instagram-feed-at-stories]] (done), [[first-version]]
- Built in 0.6.1; the feed panel and the pie chart were confirmed by the user on the phone

## [2026-12-26] ticket:new | Choosing the apps, and the version in Settings
- Created: [[build-app-choice-screens]] (issue #39, vertical: ui), [[count-chosen-apps-in-statistics]] (issue #40, vertical: ui), [[show-app-version]] (issue #41, vertical: ui)
- Updated: [[choose-apps-to-limit]] (issue #35, now high priority; screens and statistics moved to their own tasks), [[focus-screens]], [[time-budget]], [[change-delay]]
- Screens proposed in https://claude.ai/artifact/HCo9urcHH7VzQDoF4Wj4Qx, waiting for the user's approval; nothing built yet

## [2026-12-26] wiki:increment | Sleep as an option of each chosen app
- Updated: [[choose-apps-to-limit]] (issue #35), [[build-app-choice-screens]] (issue #39), [[sleep-window]]
- Decided by the user: each chosen app can close during sleep and after waking or not; on by default

## [2026-12-26] raw-source:add | App choice screens approved
- Created: [[src-app-choice]], [[2026-12-26-limit-chosen-apps]], [[limit-all-apps-together]], [[notice-substitute-apps]]
- Updated: [[focus-screens]], [[choose-apps-to-limit]], [[build-app-choice-screens]], [[count-chosen-apps-in-statistics]], [[show-app-version]]
- Approved by the user, who asked to document first and then build

## [2026-12-26] feat | Daily limit for chosen apps, and the version in Settings
- Updated: [[choose-apps-to-limit]], [[build-app-choice-screens]], [[count-chosen-apps-in-statistics]], [[show-app-version]], [[blocking-rules]], [[time-budget]], [[sleep-window]], [[local-database]], [[first-version]], [[focus-screens]], README.md, docs/privacidade.md
- Built in 0.7.0; tried on the emulator, not yet on the phone

## [2026-12-26] test | Full-screen game counted on the real phone
- 0.7.0 installed over 0.6.1; accessibility stayed on
- A full-screen game was recognised and its time counted
- Still to check on the phone: a video app, floating window, sleep, loosening request
- Updated: [[choose-apps-to-limit]] (issue #35)

## [2026-12-26] test | Phone tests of 0.7.0 approved by the user
- Approved on the real phone; sleep and the block after waking could not be tested well
- Confirming a loosening request 24 h later was not yet possible on the same day
- Updated: [[choose-apps-to-limit]] (issue #35)

## [2026-12-26] ticket:done | 0.7.0 tasks closed after the phone tests
- Done: [[choose-apps-to-limit]] (#35), [[build-app-choice-screens]] (#39), [[count-chosen-apps-in-statistics]] (#40), [[show-app-version]] (#41)
- Unchecked edge cases in those pages were not verified

## [2026-12-26] wiki:remove | Neutral wording for the reason to limit chosen apps
- Updated: [[2026-12-26-limit-chosen-apps]], [[choose-apps-to-limit]] (issue #35)

## [2026-12-26] fix | Sites blocked in Samsung Internet (0.7.1)
- Updated: [[block-sites-in-phone-browsers]] (issue #7)

## [2026-12-26] fix | Empty button on the Firefox sleep screen (extension 0.2.1)
- Updated: [[add-basic-firefox-blocking]] (issue #10)

## [2026-12-26] wiki:increment | GitHub labels synced with the tasks
- [[show-time-per-app-by-day]] (issue #34) is closed, so done

## [2026-12-27] fix | No more false blocks in browser screens without an address bar (0.7.2)
- Updated: [[block-sites-in-phone-browsers]] (issue #7)

## [2026-12-27] wiki:increment | Expected tests and traceability (RWS with TDD)
- Declared expected tests in the behaviour pages and added `## Test Traceability` to every task
- 73 of 76 declared tests are green; pending: ids in [[lock-focus-as-device-owner]], [[limit-all-apps-together]], [[notice-substitute-apps]]
- Most existing tests only got their ID; new ones for what had none, among them the database columns and, moved to `core` test first, the 5 s unknown screen and the address bar choice
- Task status `done` became `completed`; `schema/schema.md` now holds the test conventions

## [2026-12-27] wiki:increment | CI for pull requests and main
- Every check runs on pull requests and again after the merge into main
- Updated: [[development-setup]]

## [2026-12-27] ticket:done | Open issues reviewed against the tests and real use
- Closed as done: #1–#10, #12–#16, #18, #23–#25 and #33, with what was not checked written in each task
- Not chosen: [[limit-all-apps-together]] (#42) and [[notice-substitute-apps]] (#43); their expected tests left the pages
- Still open: [[lock-focus-as-device-owner]] (#11)
