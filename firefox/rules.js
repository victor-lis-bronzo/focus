// Decides from an address and the time. No browser API here, so Node can test it.
"use strict";

const SLEEP_START = 23;
const SLEEP_END = 8;

const SITES = {
  "instagram.com": "instagram",
  "youtube.com": "youtube",
  "tiktok.com": "tiktok",
  "threads.net": "threads",
  "threads.com": "threads",
};

function siteOf(host) {
  const found = Object.keys(SITES).find((site) => host === site || host.endsWith("." + site));
  return found ? SITES[found] : null;
}

/** Returns why the page is blocked, or null: "sleep", "always", "reels", "shorts", "feed", "explore" or "home". */
function reasonToBlock(address, now) {
  let url;
  try {
    url = new URL(address);
  } catch {
    return null;
  }
  const site = siteOf(url.hostname);
  if (!site) return null;
  // Music and Studio are not the YouTube of the rules during the day, but the night covers everything.
  const hour = now.getHours();
  if (hour >= SLEEP_START || hour < SLEEP_END) return "sleep";
  if (site === "tiktok" || site === "threads") return "always";

  const path = url.pathname.replace(/\/+$/, "") || "/";
  const under = (prefix) => path === prefix || path.startsWith(prefix + "/");
  if (site === "instagram") {
    if (path === "/") return "feed";
    if (under("/reels") || under("/reel")) return "reels";
    if (under("/explore")) return "explore";
    return null;
  }
  if (!["youtube.com", "www.youtube.com", "m.youtube.com"].includes(url.hostname)) return null;
  if (path === "/" || path === "/feed/recommended" || path === "/feed/trending") return "home";
  if (under("/shorts")) return "shorts";
  return null;
}

if (typeof module !== "undefined") module.exports = { reasonToBlock };
