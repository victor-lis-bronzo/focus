---
title: "Initial research digest: behavioural evidence and platform options"
source_type: dataset
origin: "Agent web searches, official docs, and read-only adb checks"
origin_url: ""
captured: 2026-12-25
ingested_by: agent
supersedes: ""
extends: ""
tags: [research, android, linux]
---

Digest, not literal copies. "Search summary" means the figures came from search results and the paper itself was not opened.

## Behavioural evidence (search summary)
- one sec, PNAS 2023 (https://pmc.ncbi.nlm.nih.gov/articles/PMC9974409): users closed the target app in 36% of opening attempts; attempts fell 37% from week 1 over 6 weeks. In an online experiment (n=500) the option to dismiss was the strongest feature, the time delay helped, the deliberation message did not.
- one sec long-term, CHI 2024 (https://www.medien.ifi.lmu.de/pubdb/publications/pub/haliburton2024chi/haliburton2024chi.pdf): 13.4 weeks on average, fewer opening attempts. Observational.
- Digital Addiction, Allcott, Gentzkow, Song (https://www.nber.org/papers/w28936): about 2,000 US adults; self-control problems explain about 31% of social media use (48 min/day). Self-set limits cut use substantially; effects of a temporary reduction incentive persisted afterwards.
- Blocking mobile internet, PNAS Nexus 2025 (https://academic.oup.com/pnasnexus/article/4/2/pgaf017/8016017): RCT, n=467, two weeks. Screen time 314 to 161 min/day; better sustained attention, mental health and well-being. Only about a quarter complied for the full two weeks.
- Nudge package RCT, Olson et al. (https://www.doi.org/10.1007/s11469-022-00826-w): ten strategies including greyscale lowered problematic use and screen time and improved sleep.
- Umbrella review 2025 (https://pubmed.ncbi.nlm.nih.gov/39933164/): evidence for digital addiction interventions overall is weak.
- Short-form video meta-analysis, Psychological Bulletin 2025 (https://ifp.nyu.edu/2025/journal-article-abstracts/bul0000498/): 71 studies, 98,299 people; associated with poorer attention (r=-.38) and inhibitory control (r=-.41). Correlational. No creativity meta-analysis found.

## Existing apps
- Opal: on Google Play for Android, 1M+ downloads (https://play.google.com/store/search?q=opal%20screen%20time&c=apps). Its iOS listing has a level that cannot be cancelled; not confirmed for Android.
- Shortstop (com.ladeon.shortstop): blocks Shorts and Reels inside the apps, keeps the rest (https://appgoblin.info/apps/com.ladeon.shortstop, aggregator).
- FeedLock (https://github.com/caasion/FeedLock): accessibility service; blocks Instagram feed, Reels, Explore; keeps DMs and profiles. Stories NOT accessible (stated limitation). README says MIT.
- Shorts Blocker (https://github.com/atick-faisal/Shorts-Blocker): Kotlin, Compose, Apache-2.0; detects Reels and Shorts and presses back. States that app updates may break detection.

## Android platform
- DevicePolicyManager (https://developer.android.com/reference/android/app/admin/DevicePolicyManager): a device owner can block uninstall (setUninstallBlocked), stop force-stop and clear-data (setUserControlDisabledPackages) and suspend apps (setPackagesSuspended).
- Device owner via adb needs a device without accounts (https://source.android.com/docs/devices/admin/testing-setup, search summary).
- Android 17 Advanced Protection blocks accessibility services not classified as accessibility tools (https://www.androidauthority.com/android-17-beta-2-advanced-protection-mode-accessibility-apps-3648860, search summary).
- Developer verification (https://developer.android.com/developer-verification): in Brazil since 2026-09-30 for participating stores; global expansion for all apps in 2027. Limited distribution accounts need no government ID or fee. Google's rollout post says adb installs of unregistered apps remain possible (search summary).

## Linux
- Firefox reads /etc/firefox/policies/policies.json; Chromium reads /etc/chromium/policies/managed/ (search summary). Writing there needs root. Blocking a youtube.com/shorts path by policy was not verified.

## Target devices (read-only check, 2026-12-25)
- Phone: Samsung, Android 17 (SDK 37). Instagram 459.1.0.56.68, YouTube 21.50.522.
- Computer: Linux, Firefox.
