## Knowledge base (RWS)
This project is governed by the **RWS (Raw Sources, Wiki & Schema)** architecture.
- Before any task, always read `schema/schema.md` and consult `wiki/index.md`.
- Follow the commands in the `/<scope>:<action>` format and consult the skill's router (`/rws:summary`) to decide on actions.
- `raw/` is immutable. Every wiki change updates `wiki/index.md` and `wiki/log.md`.
- Behaviour is done only with passing tests, written first: follow `schema/schema.md` §5 for test IDs and commands.
