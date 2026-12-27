#!/usr/bin/env node
// The RWS linter only checks that a green row's test file exists. This checks the file names the test ID.
import { existsSync, readdirSync, readFileSync } from "node:fs";
import { join, resolve } from "node:path";
import { fileURLToPath } from "node:url";

export function untagged(root) {
  const tasks = join(root, "wiki/tasks");
  return readdirSync(tasks).filter((name) => name.endsWith(".md")).sort().flatMap((name) =>
    readFileSync(join(tasks, name), "utf8").split("\n").flatMap((line) => {
      const [, id, file, state] = line.split("|").map((cell) => cell.replace(/`/g, "").trim());
      if (state !== "green") return [];
      const path = join(root, file);
      const named = existsSync(path) && new RegExp(`${id}(?!\\d)`).test(readFileSync(path, "utf8"));
      return named ? [] : [`${name}: ${id} is not named in ${file}`];
    }),
  );
}

if (process.argv[1] && resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const problems = untagged(resolve(process.argv[2] ?? "."));
  problems.forEach((problem) => console.error(problem));
  if (problems.length) process.exit(1);
  console.log("Every green row is named in its test file.");
}
