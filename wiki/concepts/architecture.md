---
title: "Architecture"
type: concept
status: active
tags: [architecture]
sources: [raw/2026-12-25-first-version-rules.md, raw/2026-12-25-grill-technical.md]
related: ["[[screen-detection]]", "[[local-database]]", "[[2026-12-25-native-android-app]]", "[[development-setup]]"]
created: 2026-12-25
updated: 2026-12-27
---

# Architecture

One native Android app. Everything runs on the phone; there is no server and no internet permission.

```mermaid
flowchart LR
    A["Instagram, YouTube, browsers"] -->|"Android reports a screen change"| B["Detector"]
    B -->|"which screen"| C["Rules"]
    D[("Local database")] <--> C
    C -->|"allow, wait or block"| E["Blocking screen"]
    E -->|"left or entered"| D
    D --> F["Today and Rules screens"]
```

| Part | Job | Must not |
|---|---|---|
| Detector | Turn Android accessibility events into a known screen ([[screen-detection]]) | Decide anything or store content |
| Rules | Answer allow, wait or block from the screen, time and usage | Use Android classes, so it can be tested on the computer |
| Blocking screen | Cover the app with the screens in [[focus-screens]]; Sair goes to the phone home | Hold rules of its own |
| Database | Keep attempts, usage, rules and requests ([[local-database]]) | Leave the phone, except by the user's export |
| App screens | Show Today and Rules, request changes | Change a rule without passing through Rules |

The parts above exist in code since 2026-12-25; see [[first-version]].

## Principles
- The rules receive the current time as an input. Limits, sleep and the 24 h wait are tested without waiting.
- The detector is the part expected to break when Instagram or YouTube changes, so it is isolated.
- If Focus itself fails, calls, alarms and the rest of the phone keep working.

## Order of work
1. [[recognise-instagram-and-youtube-screens]], then [[create-android-app-base]].
2. [[build-brasa-theme-and-components]] and [[build-blocking-screens]].
3. [[show-attempt-screen]] and [[block-short-videos-and-feeds]].
4. [[enforce-time-budgets]], [[enforce-sleep-window]] and [[block-sites-in-phone-browsers]].
5. [[build-today-screen]], [[build-rules-and-request-screens]], [[delay-rule-loosening]] and [[build-settings-and-charts]].
6. [[export-and-restore-backup]], one week of real use, then [[lock-focus-as-device-owner]].

[[add-basic-firefox-blocking]] is independent and can enter at any point.

## Expected tests
- T1: Given the installed app When its permissions are read Then it asks for none, so nothing can reach the network
- T2: Given the accessibility service When another app tries to bind it Then only Android can
- T3: Given the blocking screen never appears When an app has to be covered Then the rules say to send the phone home
