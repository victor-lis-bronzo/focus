---
title: "Research addendum: abrupt or gradual reduction, and strong lock"
source_type: dataset
origin: "Agent web searches (search summaries) and official Android docs"
origin_url: ""
captured: 2026-12-25
ingested_by: agent
supersedes: ""
extends: raw/2026-12-25-initial-research.md
tags: [research, android]
---

## Abrupt or gradual (search summaries; papers not opened)
- Smoking, n=697 (https://pmc.ncbi.nlm.nih.gov/articles/PMC5360817): abrupt quitting beat gradual; abstinent at 6 months 22.0% vs 15.5%, even among people who preferred gradual.
- Smartphone, about 600 adults (https://news.rub.de/english/2022-04-20-psychology-fewer-smartphones-more-well-being): one week without a phone vs one hour less per day. Four months later use was down 38 vs 45 min/day; reduction effects were more stable.
- Pediatrics 2024 review (https://pmc.ncbi.nlm.nih.gov/articles/PMC11422191/): reduction more beneficial than total abstinence.
- 2025 meta-analysis (https://pubmed.ncbi.nlm.nih.gov/40038410/): no significant effect of social media abstinence on affect or life satisfaction.
- No trial found comparing abrupt and gradual removal of Reels or Shorts specifically.

## Strong lock (official docs)
- UserManager (https://developer.android.com/reference/android/os/UserManager): a device owner can disallow debugging, safe boot, adding users, and factory reset from Settings.
- adb (https://developer.android.com/tools/adb): remove-active-admin only works for apps declared testOnly.
- Disallowing debugging also stops updates of Focus over adb, so another update path is needed.
