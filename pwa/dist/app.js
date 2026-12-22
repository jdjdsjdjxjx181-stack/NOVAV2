import { icon, decorate } from "./icons.js";
import { companion } from "./companion.js";
import { lines, category, pick } from "./offlineResponses.js";
import { jokes } from "./jokes.js";
import { cups } from "./cups.js";
import { ask, models } from "./ai.js";
const $ = (id) => document.getElementById(id);
const native = window.location.hostname === "appassets.androidplatform.net" && window.NovaControls;
const memory = new Map();
function get(k, d) {
  try {
    return memory.get(k) ?? JSON.parse(localStorage.getItem("nova:" + k)) ?? d;
  } catch {
    return memory.get(k) ?? d;
  }
}
function put(k, v) {
  memory.set(k, v);
  try {
    localStorage.setItem("nova:" + k, JSON.stringify(v));
  } catch {
    notify("Хранилище недоступно. Данные останутся до перезагрузки.");
  }
}
let timer;
function notify(text) {
  clearTimeout(timer);
  $("notice").hidden = false;
  $("notice").textContent = text;
  timer = setTimeout(() => ($("notice").hidden = true), 3200);
}
function choose(title, options) {
  $("title").textContent = title;
  $("choices").replaceChildren();
  for (const [label, action] of options) {
    const b = document.createElement("button");
    b.textContent = label;
    b.onclick = () => {
      $("dialog").close();
      action();
    };
    $("choices").append(b);
  }
  $("dialog").showModal();
}
$("cancel").onclick = () => $("dialog").close();
const vibe = () => {
  if (!get("vibrate", true)) return;
  if (native) native.pulse();
  else navigator.vibrate?.(15);
};
const reduced = () => matchMedia("(prefers-reduced-motion: reduce)").matches;
decorate();
const system = matchMedia("(prefers-color-scheme: dark)");
function theme() {
  const option = get("theme", "auto"),
    dark = option === "auto" ? system.matches : option === "dark";
  document.documentElement.dataset.theme = dark ? "dark" : "light";
  document.querySelector("meta[name=theme-color]").content = dark
    ? "#1a1d2e"
    : "#eef2ff";
  $("theme").replaceChildren(icon(dark ? "sun" : "moon"));
  $("palette").value = option;
}
theme();
system.onchange = theme;
$("theme").onclick = () => {
  put(
    "theme",
    document.documentElement.dataset.theme === "dark" ? "light" : "dark",
  );
  theme();
};
$("palette").onchange = (e) => {
  put("theme", e.target.value);
  theme();
};
function syncAudio() {
  for (const id of ["sound", "vibrate"]) $(id).checked = get(id, true);
  $("audio").replaceChildren(icon($("sound").checked ? "sound" : "mute"));
  $("audio").setAttribute("aria-pressed", $("sound").checked);
}
syncAudio();
for (const id of ["sound", "vibrate"])
  $(id).onchange = (e) => {
    put(id, e.target.checked);
    syncAudio();
    if (id === "vibrate") vibe();
  };
$("audio").onclick = () => {
  put("sound", !get("sound", true));
  syncAudio();
};
$("name").value = get("name", "");
$("name").oninput = (e) => put("name", e.target.value.trim());
if (get("name", ""))
  $("quote").textContent =
    "О, " + get("name", "") + "! Не думай, что я тут тебя ждала…";
const helpers = { $, get, put, vibe, reduced, choose };
companion(helpers);
const game = cups(helpers);
let page = "yuki",
  key = "",
  busy = false,
  request,
  voice,
  installEvent;
let messages = get("history", []);
function go(id) {
  if (page === id) return;
  if (page === "game") game.stop();
  if (page === "chat") voice?.abort();
  $(page).hidden = true;
  page = id;
  $(id).hidden = false;
  for (const el of document.querySelectorAll("nav button")) {
    if (el.dataset.go === id) el.setAttribute("aria-current", "page");
    else el.removeAttribute("aria-current");
  }
  if (page === "game") game.reset();
  if (page === "history") archive();
  if (page === "chat") bottom();
}
document
  .querySelectorAll("[data-go]")
  .forEach((el) => (el.onclick = () => go(el.dataset.go)));
const providers = $("provider");
providers.value = get("provider", "Gemini");
function model() {
  $("model").value = get("model:" + providers.value, models[providers.value]);
}
model();
providers.onchange = () => {
  key = "";
  $("key").value = "";
  request?.abort();
  put("provider", providers.value);
  model();
  sync();
};
$("model").onchange = (e) => {
  const value = e.target.value.trim() || models[providers.value];
  put("model:" + providers.value, value);
  model();
};
function connected() {
  return navigator.onLine && get("online", true) && !!key;
}
function sync() {
  const enabled = connected();
  $("mode").setAttribute("aria-checked", enabled);
  $("mode").querySelector("span").textContent = enabled ? "Онлайн" : "Офлайн";
  $("online").checked = get("online", true);
  $("status").textContent = enabled
    ? providers.value
    : !navigator.onLine
      ? "Нет сети · локальные фразы"
      : get("online", true) && !key
        ? "Офлайн · нет ключа"
        : "Локальные фразы";
  $("connection").textContent = key
    ? "Ключ в памяти текущего сеанса. Проверка при отправке."
    : "Без ключа работают локальные ответы.";
  $("disconnect").hidden = !key;
}
function mode(enable) {
  put("online", enable);
  if (!enable) request?.abort();
  sync();
  if (enable && !key) {
    go("settings");
    $("access").scrollIntoView({ block: "center" });
    notify("Для онлайн-чата введи ключ провайдера.");
  } else if (enable && !navigator.onLine)
    notify("Онлайн-чат вернётся при подключении к сети.");
}
$("mode").onclick = () => mode(!get("online", true) || !key);
$("online").onchange = (e) => mode(e.target.checked);
$("access").onsubmit = (e) => {
  e.preventDefault();
  key = $("key").value.trim();
  $("key").value = "";
  if (!key) return;
  mode(true);
  go("chat");
};
$("disconnect").onclick = () => {
  key = "";
  mode(false);
};
window.addEventListener("online", sync);
window.addEventListener("offline", () => {
  request?.abort();
  sync();
});
sync();
function bottom() {
  const el = $("messages");
  el.scrollTop = el.scrollHeight;
}
function bubble(m, target = $("messages")) {
  const node = document.createElement("div");
  node.className = "glass bubble" + (m.role === "user" ? " mine" : "");
  if (target === $("archive")) {
    const time = document.createElement("time");
    time.textContent =
      (m.role === "user" ? "Ты" : "Юки") +
      " · " +
      new Date(m.time).toLocaleString("ru", {
        dateStyle: "short",
        timeStyle: "short",
      });
    node.append(time);
  }
  node.append(document.createTextNode(m.text));
  target.append(node);
}
function archive() {
  $("archive").replaceChildren();
  for (const m of [...messages].reverse()) bubble(m, $("archive"));
  $("erase").disabled = !messages.length;
  if (!messages.length)
    $("archive").textContent = "Здесь появятся твои разговоры с Юки.";
}
function display() {
  $("messages").replaceChildren();
  if (!messages.length)
    bubble({
      role: "assistant",
      text: "Ну привет! Расскажешь, как прошёл день? Или мне начать с анекдота?",
    });
  for (const m of messages) bubble(m);
}
display();
function add(role, text) {
  const m = { role, text, time: Date.now() };
  messages.push(m);
  if (messages.length > 100) messages.shift();
  put("history", messages);
  bubble(m);
  bottom();
  if (page === "history") archive();
}
$("erase").onclick = () =>
  choose("Удалить историю на этом устройстве?", [
    [
      "Удалить сообщения",
      () => {
        messages = [];
        put("history", []);
        archive();
        display();
      },
    ],
  ]);
const wait = (ms) => new Promise((r) => setTimeout(r, ms));
async function send(raw, local = false) {
  const text = raw.trim();
  if (!text || busy) return;
  busy = true;
  for (const id of ["send", "joke", "story", "mic", "erase"])
    $(id).disabled = true;
  const kind = category(text);
  add("user", text);
  const typing = document.createElement("div");
  typing.className = "bubble glass typing";
  typing.setAttribute("aria-label", "Юки печатает");
  typing.innerHTML = "<i></i><i></i><i></i>";
  $("messages").append(typing);
  bottom();
  let answer;
  try {
    if (!local && connected() && kind !== "joke") {
      request = new AbortController();
      const timeout = setTimeout(() => request?.abort(), 24000);
      try {
        answer = await ask({
          provider: providers.value,
          model: $("model").value,
          key,
          name: get("name", ""),
          history: messages,
          signal: request.signal,
        });
      } catch (e) {
        if (["401", "403"].includes(e.message)) {
          key = "";
          sync();
        }
        notify(
          (["401", "403"].includes(e.message)
            ? "Проверь API-ключ. "
            : e.message === "429"
              ? "Лимит запросов. "
              : "ИИ недоступен. ") + "Отвечаю локально.",
        );
      } finally {
        clearTimeout(timeout);
        request = null;
      }
    }
    if (!answer) {
      await wait(500 + Math.random() * 1000);
      answer = pick(
        kind === "joke" ? jokes : lines[kind],
        get("last:" + kind, ""),
      );
      put("last:" + kind, answer);
    }
    typing.remove();
    add("assistant", answer);
    $("joke").lastChild.textContent = kind === "joke" ? "Ещё" : "Анекдот";
  } finally {
    busy = false;
    typing.remove();
    for (const id of ["send", "joke", "story", "mic", "erase"])
      $(id).disabled = false;
  }
}
$("compose").onsubmit = (e) => {
  e.preventDefault();
  if (!busy && $("input").value.trim()) {
    send($("input").value);
    $("input").value = "";
  }
};
$("joke").onclick = () =>
  send($("joke").textContent === "Ещё" ? "Ещё" : "Расскажи анекдот", true);
$("story").onclick = () => send("Расскажи что-нибудь", true);
const Speech = window.SpeechRecognition || window.webkitSpeechRecognition;
if (!Speech && !native) $("mic").hidden = true;
if (native) {
  window.novaSpeech = (words) => {
    if (!words) return notify("Голосовой ввод недоступен.");
    $("input").value = words.slice(0, 4000);
  };
  window.novaBack = () => {
    if ($("dialog").open) $("dialog").close();
    else if (page !== "yuki") go("yuki");
    else return false;
    return true;
  };
}
$("mic").onclick = () => {
  if (voice) {
    voice.stop();
    return;
  }
  if (!navigator.onLine || !get("online", true)) {
    notify("Голосовой ввод требует сети.");
    return;
  }
  if (native) return native.dictate();
  voice = new Speech();
  voice.lang = "ru-RU";
  voice.onresult = (e) => {
    $("input").value = e.results[0][0].transcript;
  };
  voice.onerror = () => notify("Голосовой ввод недоступен. Проверь микрофон.");
  voice.onend = () => {
    voice = null;
    $("mic").classList.remove("primary");
  };
  try {
    voice.start();
    $("mic").classList.add("primary");
  } catch {
    voice = null;
    notify("Не удалось включить микрофон.");
  }
};
let restingHeight = innerHeight;
function resize() {
  const v = window.visualViewport;
  if (v && v.scale > 1.01) return;
  if (document.activeElement !== $("input")) restingHeight = innerHeight;
  document.documentElement.style.setProperty(
    "--h",
    (v?.height ?? innerHeight) + "px",
  );
  document.body.classList.toggle(
    "keyboard",
    page === "chat" &&
      document.activeElement === $("input") &&
      ((v?.height ?? innerHeight) < Math.max(restingHeight, innerHeight) - 100 || innerHeight < 540),
  );
  if (page === "chat") bottom();
}
window.visualViewport?.addEventListener("resize", resize);
window.addEventListener("resize", resize);
$("input").onfocus = resize;
$("input").onblur = () => requestAnimationFrame(resize);
resize();
window.addEventListener("beforeinstallprompt", (e) => {
  e.preventDefault();
  installEvent = e;
});
$("install").onclick = async () => {
  if (!installEvent) {
    $("how").hidden = false;
    return;
  }
  await installEvent.prompt();
  installEvent = null;
};
$("install").hidden = matchMedia("(display-mode: standalone)").matches;
window.addEventListener("appinstalled", () => {
  $("install").hidden = true;
  $("how").hidden = true;
});
if (native) {
  $("install").hidden = true;
  $("cache").textContent = "NOVA · Юки 1.1.1 · Всё для офлайн-режима уже в приложении.";
} else if ("serviceWorker" in navigator) {
  navigator.serviceWorker
    .register("./sw.js")
    .then(() => navigator.serviceWorker.ready)
    .then(() => {
      $("cache").textContent = "Готово к работе без сети.";
    })
    .catch(() => {
      $("cache").textContent = "Кэш не установлен. Проверь соединение и HTTPS.";
    });
} else
  $("cache").textContent = "Этому браузеру нужен HTTPS для офлайн-запуска.";

$("backup").onclick = () => {
  const snapshot = JSON.stringify({
    format: "nova-yuki-1", history: messages,
    name: get("name",""), theme: get("theme","auto"),
    pets: get("pets",0), stats: get("stats",{points:0,streak:0,best:0}),
    level: get("level",1), sound: get("sound",true), vibrate: get("vibrate",true)
  });
  if (native) return native.exportData(snapshot);
  const a = document.createElement("a");
  a.download = "NOVA-Yuki.json";
  a.href = URL.createObjectURL(new Blob([snapshot],{type:"application/json"}));
  a.click();
  setTimeout(() => URL.revokeObjectURL(a.href),30000);
};
