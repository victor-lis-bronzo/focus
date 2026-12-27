---
title: Schema
type: schema
updated: 2026-12-27
---

# Focus project schema

> Read by the agent at the start of every session. Changes only with user approval (`/schema:*`).
> Base: RWS skill — Raw Sources, Wiki & Schema.

## 1. Location and language
| Item | Value |
|---|---|
| Base root | `./` (raw/, wiki/, schema/) |
| Wiki language | en |
| Reading tool | Obsidian / VS Code / GitHub |

## 2. Page types
Skill defaults: `overview`, `entity`, `concept`, `decision`, `ui-spec`, `task`, `synthesis`, `source-summary`.

## 3. Tag taxonomy
| Tag | Meaning |
|---|---|

## 4. Project workflows
- Ingestion: one by one with discussion (default) / batch
- Lint: every ~10 ingestions
- Tasks live in `wiki/tasks/` and are synced to GitHub issues

## 5. Code and architecture conventions
### Behaviour is done only with passing tests
- Behaviour pages declare `## Expected tests`; tasks track them in `## Test Traceability` (RWS skill, rws-skill `c30054e`).
- New or changed behaviour is written test first (red, then green).

### Test conventions
| Area | Framework | Command | Files |
|---|---|---|---|
| Rules | JUnit 4 | `./gradlew :core:test` | `core/src/test/` |
| App | JUnit 4, Robolectric | `./gradlew :app:testDebugUnitTest` | `app/src/test/` |
| Firefox extension | `node:test` | `node --test firefox/` | `firefox/*.test.js` |
| Scripts | `node:test` | `node --test scripts/` | `scripts/*.test.mjs` |

- The test ID goes in a `// Expected test: <slug>/T1` comment above the test, since JVM test names cannot hold `/`.
- `node scripts/check-traceability.mjs` fails when a `green` row's file does not name its ID.
- Builds need JDK 21 ([[development-setup]]).

## 6. Other rules
