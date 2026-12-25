"use strict";

const direct = ["Ir para o direct", "https://www.instagram.com/direct/inbox/"];
const search = ["Buscar um vídeo", "https://www.youtube.com/results?search_query="];
const reasons = {
  sleep: ["Horário de sono", "Só depois das 8h.", "Instagram, YouTube, TikTok e Threads ficam fechados das 23h às 8h."],
  always: ["Site bloqueado", null, "TikTok e Threads ficam sempre fechados."],
  reels: ["Isso é Reels", null, "O direct continua aberto.", direct],
  explore: ["Isso é o Explorar", null, "O direct continua aberto.", direct],
  shorts: ["Isso é Shorts", null, "Os vídeos longos continuam abertos.", search],
};

const [what, title, detail, out] = reasons[location.hash.slice(1)] ?? reasons.always;
document.getElementById("what").textContent = what;
if (title) document.getElementById("title").textContent = title;
document.getElementById("detail").textContent = detail;
if (out) {
  const link = document.getElementById("out");
  [link.textContent, link.href] = out;
  link.hidden = false;
}
