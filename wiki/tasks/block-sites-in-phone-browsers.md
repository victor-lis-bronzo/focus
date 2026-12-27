---
title: "Block the same sites in the phone browsers"
type: task
status: completed
tags: [blocking]
vertical: blocking
priority: medium
depends_on: ["[[show-attempt-screen]]"]
github_issue: 7
implements: []
sources: [raw/2026-12-25-first-version-rules.md]
related: ["[[blocking-rules]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Block the same sites in the phone browsers

## Context and Goal
Close the browser route in Chrome and Samsung Internet.
See [[blocking-rules]].

## Acceptance Criteria
- [x] Instagram, YouTube, TikTok and Threads sites are blocked in both browsers
- [x] Other sites are unaffected
- [ ] An attempt counts on the attempt screen

## Edge Cases and Errors (TDD Targets)
- [x] Private tabs
- [x] Mobile and short addresses such as m.youtube.com and youtu.be
- [ ] Links opened inside other apps
- [x] No browsing history is stored

## Progress
2026-12-25: Works with a fake browser on the emulator. The name of the address bar in Chrome and Samsung Internet is a guess, and private tabs and custom tabs were not tried. Details in [[first-version]].

2026-12-26, 0.7.1: on the real phone the sites opened in Samsung Internet. The name of the address bar was right, but its text begins with an invisible direction mark, so `instagram.com` did not match. The bar also leaves the screen while the page scrolls; the last page read in each browser is now remembered. The block of Instagram was confirmed on the phone; the hidden bar only in unit tests; Chrome was not tried.

2026-12-27, 0.7.2: remembering the last page blocked every screen of the browser without an address bar after a blocked site, such as a web app installed from the browser. Reproduced on the emulator with the fake browser and removed: a screen without the bar is not judged. The invisible mark fix stays. A page reopened with the bar hidden passes until the bar is shown. A blocked site installed as a web app has no address bar and is never blocked. Browsers outside Chrome and Samsung Internet are not blocked.

2026-12-27: confirmed by the user in real use on the phone. Samsung Internet and Chrome, private tabs included. Links opened inside other apps were not checked.

## Test Traceability
| Expected test | Test file | State | Note |
|---|---|---|---|
| `blocking-rules/T12` | `core/src/test/kotlin/dev/focus/core/DetectorTest.kt` | green |  |
| `blocking-rules/T13` | `core/src/test/kotlin/dev/focus/core/DetectorTest.kt` | green |  |
| `blocking-rules/T13` | `firefox/rules.test.js` | green |  |
| `blocking-rules/T16` | `core/src/test/kotlin/dev/focus/core/AddressBarTest.kt` | green | |
| `blocking-rules/T16` | `app/src/test/kotlin/dev/focus/app/WindowReaderTest.kt` | green | |
