"use strict";

function check(tabId, address) {
  const reason = reasonToBlock(address, new Date());
  if (!reason) return;
  // The address is not passed on: the page only needs the reason.
  browser.tabs.update(tabId, { url: browser.runtime.getURL("blocked.html") + "#" + reason, loadReplace: true });
}

const sites = { url: ["instagram.com", "youtube.com", "tiktok.com", "threads.net", "threads.com"].map((hostSuffix) => ({ hostSuffix })) };

browser.webNavigation.onBeforeNavigate.addListener(({ tabId, frameId, url }) => {
  if (frameId === 0) check(tabId, url);
}, sites);

// Both sites change pages without loading them again.
browser.webNavigation.onHistoryStateUpdated.addListener(({ tabId, frameId, url }) => {
  if (frameId === 0) check(tabId, url);
}, sites);

// Closes what is already open when the night begins.
browser.alarms.create("sleep", { periodInMinutes: 1 });
browser.alarms.onAlarm.addListener(async () => {
  for (const tab of await browser.tabs.query({})) if (tab.url) check(tab.id, tab.url);
});
