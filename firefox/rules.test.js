"use strict";
const test = require("node:test");
const assert = require("node:assert");
const { reasonToBlock } = require("./rules.js");

const day = new Date(2027, 0, 4, 14, 0);
const at = (hour, minute = 0) => new Date(2027, 0, 4, hour, minute);

// Expected test: blocking-rules/T10
test("blocks short videos and Explore by day", () => {
  const cases = {
    "https://www.instagram.com/reels/": "reels",
    "https://www.instagram.com/reel/abc/": "reels",
    "https://www.instagram.com/explore/tags/x/": "explore",
    "https://www.youtube.com/shorts/abc": "shorts",
    "https://m.youtube.com/shorts/abc": "shorts",
    "https://www.tiktok.com/@x": "always",
    "https://www.threads.com/": "always",
  };
  for (const [url, reason] of Object.entries(cases)) assert.equal(reasonToBlock(url, day), reason, url);
});

// Expected test: blocking-rules/T11
test("home pages, direct, profiles, search and long videos work by day", () => {
  for (const url of [
    "https://www.instagram.com/",
    "https://www.instagram.com/?hl=pt",
    "https://www.instagram.com/stories/someone/1/",
    "https://www.youtube.com/",
    "https://m.youtube.com/",
    "https://www.instagram.com/direct/inbox/",
    "https://www.instagram.com/someone/",
    "https://www.instagram.com/reelsfan/",
    "https://www.youtube.com/results?search_query=a",
    "https://www.youtube.com/watch?v=a",
    "https://music.youtube.com/",
  ]) assert.equal(reasonToBlock(url, day), null, url);
});

// Expected test: sleep-window/T1
test("everything social is closed from 23h to 8h", () => {
  const direct = "https://www.instagram.com/direct/inbox/";
  assert.equal(reasonToBlock(direct, at(22, 59)), null);
  assert.equal(reasonToBlock(direct, at(23)), "sleep");
  assert.equal(reasonToBlock(direct, at(7, 59)), "sleep");
  assert.equal(reasonToBlock(direct, at(8)), null);
  for (const url of ["https://www.youtube.com/watch?v=a", "https://www.youtube.com/", "https://www.instagram.com/"])
    assert.equal(reasonToBlock(url, at(3)), "sleep", url);
});

// Expected test: blocking-rules/T13
test("other sites are never touched", () => {
  for (const url of ["https://example.com/", "https://notyoutube.com/", "https://youtube.com.example.org/shorts/", "about:blank", "x"])
    assert.equal(reasonToBlock(url, at(3)), null, url);
});
