import test from "node:test";
import assert from "node:assert";
import { mkdtempSync, mkdirSync, writeFileSync } from "node:fs";
import { tmpdir } from "node:os";
import { join, dirname } from "node:path";
import { untagged } from "./check-traceability.mjs";

function repo(files) {
  const root = mkdtempSync(join(tmpdir(), "trace-"));
  for (const [path, text] of Object.entries(files)) {
    mkdirSync(dirname(join(root, path)), { recursive: true });
    writeFileSync(join(root, path), text);
  }
  return root;
}

const task = (...rows) =>
  `## Test Traceability\n\n| Expected test | Test file | State | Note |\n|---|---|---|---|\n${rows.join("\n")}\n`;

test("a green row whose test file names the ID passes", () => {
  const root = repo({
    "wiki/tasks/a.md": task("| `x/T1` | `t/a.kt` | green | |"),
    "t/a.kt": "// Expected test: x/T1\n",
  });
  assert.deepEqual(untagged(root), []);
});

test("a green row whose test file does not name the ID fails", () => {
  const root = repo({
    "wiki/tasks/a.md": task("| `x/T1` | `t/a.kt` | green | |", "| `x/T2` | `t/gone.kt` | green | |"),
    "t/a.kt": "// Expected test: x/T10\n",
  });
  assert.deepEqual(untagged(root), ["a.md: x/T1 is not named in t/a.kt", "a.md: x/T2 is not named in t/gone.kt"]);
});

test("rows that are not green are left to the linter", () => {
  const root = repo({ "wiki/tasks/a.md": task("| `x/T1` | | pending | |") });
  assert.deepEqual(untagged(root), []);
});
