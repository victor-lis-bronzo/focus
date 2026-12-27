---
title: "First version"
type: concept
status: active
tags: [architecture, detection]
sources: []
related: ["[[architecture]]", "[[screen-detection]]", "[[local-database]]", "[[recognise-instagram-and-youtube-screens]]"]
created: 2026-12-25
updated: 2026-12-27
---

# First version

What was built in the night of 2026-12-25, how it was proven and what is still a guess. Nothing was tried on the real Instagram or YouTube.

## Where things are
| Part | Place |
|---|---|
| Rules, detector, engine, trusted clock | `core/`, plain Kotlin, no Android |
| Element names of the official apps | `core/src/main/kotlin/dev/focus/core/ElementNames.kt`, the only file to fix when recognition breaks |
| Service, database, screens, capture, backup | `app/` |
| Fake Instagram, YouTube and Chrome | `fakeapp/`, emulator only, never on a phone |
| Firefox extension | `firefox/` |

## Evidence
| Proven by | What |
|---|---|
| Unit tests with a fake clock | Limits, 18:00 reserve, pause, weekly cut, day change, sleep, waking at 06:30 and 10:30, waits, 24 h requests, date and zone changes, reboot |
| Image comparison | The seven Brasa screens against the approved images, each under 4% different pixels |
| Image comparison, 0.7.0 | The nine screens of [[src-app-choice]], each under 4%. Lines may be up to 6 dp higher or lower than in the image, 16 in Today and 24 in Day, because Android gives them another height; the words are checked apart |
| Simulated structures with Room and the blocking screen | Detector, rules, database and cover together |
| Screen sizes | Today and Settings at 320, 360, 384 and 412 dp, with normal and large font: no broken numbers, nothing cut or overlapping |
| Emulator, Android 17, size of the S25 Ultra (384 × 832 dp), fake apps | Install from a file, denied access and its release, update keeping the permission, blocking, wait, redirect to direct and search, next Reel, incoming call, stories pause, warning, sleep, browser sites, capture, date change, reboot |

## Not confirmed
As written at the time. Much of it was confirmed in real use on 2026-12-27; each task in `wiki/tasks/` says what is still unchecked.

- Chosen apps on the real phone ([[choose-apps-to-limit]]), added in 0.7.0, above all whether a full-screen game is seen.
- The visit timer over the real apps ([[show-visit-timer]]), added in 0.2.0.
- Every element name of Instagram, YouTube, Chrome and Samsung Internet.
- Skipping Reels, Shorts or Explore with a click or a link.
- Telling an open Short or Reel from a preview by its size ([[avoid-false-short-video-blocks]]), added in 0.4.0.
- Waking after a real night ([[detect-waking-reliably]]), added in 0.5.0.
- Pausing YouTube, picture-in-picture, split screen and DeX.
- Samsung battery management over days.
- The extension in the user's own Firefox, signed in and in private windows. It was loaded in a separate Firefox 158 ([[allow-youtube-home-in-firefox]]).

## Decisions taken without the user
| Subject | Choice |
|---|---|
| Entering Instagram or YouTube | "Entrar mesmo assim" leads to direct or to search, when the app reopened on Reels, Shorts or Explore; before 0.4.0, also from the feed and the YouTube home. There are 5 s to leave that screen; only the phone home, another limited app or a block ends the attempt to leave it sooner (since 0.2.1) |
| Phones narrower than the approved images | Everything shrinks together to keep the proportions |
| Attempt already in progress | Up to 60 s in another app is the same entry; the phone home always ends it; calls and alarms never do |
| Blocked screens and the attempt count | Counted apart, per screen; they do not make the wait longer |
| Limit reached | Uses the blocked layout, with "Agora é pausa.", "O resto é da noite." or "Acabou por hoje." |
| One "time" | Stretches of use separated by less than the pause |
| Four hours without use by day | Counts as waking, as written in [[sleep-window]] |
| New time zone | Adopted after 24 h |
| Unanswered request | Lapses 24 h after it could be confirmed |
| Weekly cut | Counted from the first day of use; editing a rule does not move it |
| Notices | A strip drawn by the service, because Android drops toasts from apps without the notification permission |
| Capture mode | Since version 0.1.0, through `focus.captureMode` in `gradle.properties`, off until turned on in Ajustes. It stops blocking for 20 s per capture |
| Extra pages | "Ajustes" link on Rules leads to permissions, history, backup and capture |
| Chosen apps | No visit timer over them; TikTok and Threads need their release before they can have a limit (0.7.0) |

## Known gaps
- Android can stop letting the service open the blocking screen, seen once on the emulator, without a known trigger; switching the service off and on brings it back. Since 0.6.0 the phone goes home after 3 s without the cover and a notice says what to do.
- Recommendations under a long video and autoplay are not blocked.
- Explorar is blocked whole, so profiles are reached from direct.
- A Reel link opened from another app counts as Reels, not as sent by a friend.
- While capture mode is on, 20 s without blocking can be had at will.

## Expected tests
Not testable: a record of what was built; the behaviours that must keep working are declared on the concept, entity and UI pages.

## Tasks
- [[recognise-instagram-and-youtube-screens]]
- [[block-short-videos-and-feeds]]
