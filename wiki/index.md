---
title: Index
type: index
updated: 2026-12-26
---

# Index

> Last updated: 2026-12-26 · 52 pages · 9 sources

## Overview
- [[overview]] — What Focus is and its initial goals.

## Entities
- [[local-database]] — Attempts, usage, rules and change requests.

## Concepts
- [[architecture]] — Parts of the app, how they talk and the order of work.
- [[first-version]] — What was built, how it was proven and what is still a guess.
- [[screen-detection]] — How screens are recognised and what happens when they are not.
- [[development-setup]] — Proven tool versions, build, install and signing.
- [[blocking-rules]] — What stays reachable and what never opens.
- [[time-budget]] — Daily, per-time and reserved limits.
- [[sleep-window]] — Hours when social media is blocked.
- [[change-delay]] — Waits before a rule can be loosened.

## Decisions
- [[2026-12-25-native-android-app]] — Native app over the official apps. · status: active
- [[2026-12-25-cold-cut-and-taper]] — Short videos cut at once, long videos tapered. · status: active
- [[2026-12-25-allow-home-screens]] — Home screens allowed; short videos blocked when opened. · status: active
- [[2026-12-25-lock-after-test-week]] — Full lock only after a test week. · status: active
- [[2026-12-26-limit-chosen-apps]] — Any app can have a daily limit; loosening waits 24 h. · status: active

## UI Specs
- [[focus-screens]] — Approved screens and the Brasa theme. · status: active

## Implementation Tasks
- [[recognise-instagram-and-youtube-screens]] — Prove that Instagram and YouTube screens can be recognised. · vertical: detection · status: planned · issue: #1
- [[create-android-app-base]] — Create the Android app base and permission setup. · vertical: core · status: in_progress · issue: #2
- [[block-short-videos-and-feeds]] — Block Reels, Shorts, feeds, TikTok and Threads. · vertical: blocking · status: in_progress · issue: #3
- [[show-attempt-screen]] — Show the attempt screen before and instead of blocked apps. · vertical: blocking · status: in_progress · issue: #4
- [[enforce-time-budgets]] — Enforce daily, per-time and reserved limits. · vertical: limits · status: in_progress · issue: #5
- [[enforce-sleep-window]] — Block social media during sleep and after waking. · vertical: limits · status: in_progress · issue: #6
- [[block-sites-in-phone-browsers]] — Block the same sites in the phone browsers. · vertical: blocking · status: in_progress · issue: #7
- [[delay-rule-loosening]] — Delay loosening a rule by 24 hours. · vertical: lock · status: in_progress · issue: #8
- [[build-settings-and-charts]] — Build the settings and usage charts. · vertical: ui · status: in_progress · issue: #9
- [[add-basic-firefox-blocking]] — Add basic blocking to Firefox on the notebook. · vertical: desktop · status: in_progress · issue: #10
- [[lock-focus-as-device-owner]] — Lock Focus as device owner after the test week. · vertical: lock · status: planned · issue: #11
- [[build-brasa-theme-and-components]] — Build the Brasa theme and shared UI components. · vertical: ui · status: in_progress · issue: #12
- [[build-blocking-screens]] — Build the attempt, blocked and sleep screens. · vertical: ui · status: in_progress · issue: #13
- [[build-today-screen]] — Build the Today screen. · vertical: ui · status: in_progress · issue: #14
- [[build-rules-and-request-screens]] — Build the Rules and loosening request screens. · vertical: ui · status: in_progress · issue: #15
- [[export-and-restore-backup]] — Export and restore a backup of Focus data. · vertical: core · status: in_progress · issue: #16
- [[show-visit-timer]] — Show how long the current visit has lasted. · vertical: ui · status: in_progress · issue: #18
- [[allow-home-screens]] — Allow the Instagram and YouTube home screens. · vertical: blocking · status: in_progress · issue: #23
- [[avoid-false-short-video-blocks]] — Block Reels and Shorts only when one is really open. · vertical: detection · status: in_progress · issue: #24
- [[allow-youtube-home-in-firefox]] — Open the YouTube home in the Firefox extension. · vertical: desktop · status: in_progress · issue: #25
- [[stop-instagram-feed-at-stories]] — Keep the stories reachable without scrolling the feed. · vertical: blocking · status: done · issue: #32
- [[detect-waking-reliably]] — Start the hour after waking on the real phone. · vertical: limits · status: in_progress · issue: #33
- [[show-time-per-app-by-day]] — Open a day in the history and see a pie chart per app. · vertical: ui · status: in_progress · issue: #34
- [[choose-apps-to-limit]] — Give any installed app a daily limit. · vertical: limits · status: in_progress · issue: #35
- [[build-app-choice-screens]] — Choose an app, set its limit, change it and remove it. · vertical: ui · status: in_progress · issue: #39
- [[count-chosen-apps-in-statistics]] — Total, attempts and pie chart with every chosen app. · vertical: ui · status: in_progress · issue: #40
- [[show-app-version]] — Small line with the version at the end of Ajustes. · vertical: ui · status: in_progress · issue: #41
- [[limit-all-apps-together]] — One daily ceiling for all apps, on top of each limit. · vertical: limits · status: planned · issue: #42
- [[notice-substitute-apps]] — Suggest a limit when an app without a rule grows. · vertical: limits · status: planned · issue: #43

## Syntheses
- [[intervention-options]] — Means to reduce use, with evidence and caveats. · sources: 2

## Sources
- [[src-problem-statement]] — The problem Focus addresses and what is expected of it.
- [[src-initial-research]] — Behavioural evidence, existing apps, Android and Linux options.
- [[src-cold-turkey-and-lock]] — Abrupt or gradual reduction; Android lock restrictions.
- [[src-brasa-theme]] — Approved screens as images and code.
- [[src-bored-eye]] — The logo, and the attempt and sleep screens with it.
- [[src-app-choice]] — Screens to choose apps and limit them.

## Gaps
- Who holds the code that turns Focus off.
- Evidence for a visible time counter.
- Whether stories can stay reachable while the Instagram feed is blocked.
- Blocking Shorts paths through browser policy.
