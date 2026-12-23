import { pick } from "./offlineResponses.js";
export function zone(x, y) {
  if (x < 0 || x > 1 || y < 0 || y > 1) return null;
  if (y < 0.34 && x > 0.19 && x < 0.76) return "pet";
  if (y >= 0.34 && y < 0.56 && ((x > 0.26 && x < 0.4) || (x > 0.5 && x < 0.65)))
    return "waving";
  if (y >= 0.34 && y < 0.91 && x > 0.24 && x < 0.68) return "giggle";
  return null;
}
const words = {
  pet: [
    "Эй… Ну ладно, ещё чуть-чуть.",
    "Я не мурлычу! Это наушники…",
    "Только ушки не помни, хорошо?",
    "М-м… Никому об этом ни слова!",
    "Твоя рука такая тёплая…",
  ],
  waving: ["Привет-привет! Я тебя вижу.", "Ладно, держи пять!", "А вот и ты!"],
  giggle: [
    "Хи-хи… Щекотно же!",
    "Эй, осторожнее с худи!",
    "Ну всё, теперь моя очередь!",
  ],
};
export function companion({ $, get, put, vibe, reduced }) {
  let last = -Infinity,
    touch,
    hold,
    audio;
  const person = $("person"),
    container = $("particles"),
    quote = $("quote");
  $("count").textContent = get("pets", 0);
  function prepare() {
    if (!get("sound", true) || !window.AudioContext) return;
    try {
      audio ??= new AudioContext();
      audio.resume().catch(() => {});
    } catch {}
  }
  function purr() {
    if (!audio || !get("sound", true)) return;
    const t = audio.currentTime,
      osc = audio.createOscillator(),
      gain = audio.createGain();
    osc.type = "triangle";
    osc.frequency.setValueAtTime(175, t);
    osc.frequency.exponentialRampToValueAtTime(96, t + 0.65);
    gain.gain.value = 0;
    for (let i = 0; i < 16; i++) {
      gain.gain.linearRampToValueAtTime(
        0.14 * Math.sin((Math.PI * i) / 16),
        t + 0.04 * i + 0.015,
      );
      gain.gain.linearRampToValueAtTime(0.015, t + 0.04 * i + 0.039);
    }
    gain.gain.linearRampToValueAtTime(0, t + 0.69);
    osc.connect(gain).connect(audio.destination);
    osc.start(t);
    osc.stop(t + 0.7);
  }
  function hearts() {
    if (reduced()) return;
    const start = performance.now();
    const pieces = Array.from({ length: 9 }, (_, i) => {
      const el = document.createElement("span");
      el.textContent = "♥";
      container.append(el);
      el.style.cssText =
        "left:" +
        (i % 2 ? 34 : 60) +
        "%;top:32%;font-size:" +
        (13 + Math.random() * 14) +
        "px";
      return {
        el,
        x: (i % 2 ? -1 : 1) * (18 + Math.random() * 64),
        y: 45 + Math.random() * 75,
      };
    });
    function draw(now) {
      if (reduced()) {
        container.replaceChildren();
        return;
      }
      const f = Math.min(1, (now - start) / 990);
      for (const { el, x, y } of pieces) {
        el.style.transform =
          "translate3d(" +
          x * f +
          "px," +
          -y * f +
          "px,0) scale(" +
          (1 - f * 0.4) +
          ")";
        el.style.opacity = String(1 - f * f);
        if (f === 1) el.remove();
      }
      if (f < 1) requestAnimationFrame(draw);
    }
    requestAnimationFrame(draw);
  }
  function respond(area) {
    if (!area || performance.now() - last < 1350) return;
    last = performance.now();
    vibe();
    person.className = area;
    setTimeout(() => (person.className = ""), 1120);
    quote.textContent = pick(words[area], quote.textContent);
    if (area === "pet") {
      const n = get("pets", 0) + 1;
      put("pets", n);
      $("count").textContent = n;
      container.replaceChildren();
      hearts();
      purr();
    }
  }
  function hit(e) {
    const r = person.getBoundingClientRect();
    return zone((e.clientX - r.left) / r.width, (e.clientY - r.top) / r.height);
  }
  person.oncontextmenu = (e) => e.preventDefault();
  person.ondragstart = (e) => e.preventDefault();
  person.onpointerdown = (e) => {
    if (!e.isPrimary || touch || e.button !== 0) return;
    if (!hit(e)) return;
    prepare();
    person.setPointerCapture(e.pointerId);
    touch = { id: e.pointerId, x: e.clientX, y: e.clientY, area: hit(e) };
    hold = setTimeout(() => {
      if (touch && !touch.done) {
        touch.done = true;
        respond(touch.area);
      }
    }, 450);
  };
  person.onpointermove = (e) => {
    if (e.pointerId !== touch?.id || touch.done) return;
    if (Math.hypot(e.clientX - touch.x, e.clientY - touch.y) > 10) {
      clearTimeout(hold);
      if (hit(e) === "pet") {
        touch.done = true;
        respond("pet");
      }
    }
  };
  function end(e) {
    if (touch?.id !== e.pointerId) return;
    if (!touch.done && e.type === "pointerup" && touch.area === hit(e))
      respond(touch.area);
    clearTimeout(hold);
    touch = null;
  }
  person.onpointerup =
    person.onlostpointercapture =
    person.onpointercancel =
      end;
  $("pet").onclick = () => {
    prepare();
    respond("pet");
  };
}
