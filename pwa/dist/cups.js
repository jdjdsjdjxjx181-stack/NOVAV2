import { plan, levels, score } from "./game.js";
const cupArt =
  '<svg viewBox="0 0 96 96" aria-hidden="true"><path d="M75 26C96 17 99 61 80 61L72 58" stroke="#90d5ff" fill="none" stroke-width="6"/><path d="M11 80 19 16Q48 6 76 16L86 80Q49 93 11 80Z" fill="#22294b" stroke="#80eeff" stroke-width="2"/><path d="M11 80 19 16Q48 6 76 16L86 80Q49 93 11 80Z" fill="url(#tint)"/><path d="M19 16Q49 25 76 16M14 75Q48 86 83 75" stroke="#e0eaff" fill="none" stroke-width="2"/><path d="M27 27 23 62" stroke="#fff9" stroke-width="5" stroke-linecap="round"/><path fill="#d9fbff" d="M50 32Q52 47 64 48 52 50 50 64 48 50 36 48 48 47 50 32"/></svg>';
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
export function cups({ $, get, put, vibe, choose, reduced }) {
  const board = $("board"),
    play = $("play"),
    level = $("level"),
    result = $("result");
  let difficulty = get("level", 1),
    stats = get("stats", { points: 0, streak: 0, best: 0 });
  let state = "idle",
    round,
    order,
    token = 0,
    ball,
    spacing,
    origin,
    previousWidth;
  function update() {
    for (const key of ["points", "streak", "best"])
      $(key).textContent = stats[key];
    level.lastChild.textContent = levels[difficulty][0];
  }
  function pos(i, y = 0) {
    return "translate3d(" + (origin + i * spacing) + "px," + y + "px,0)";
  }
  const orientation = matchMedia("(orientation: landscape)");
  orientation.addEventListener?.("change", setup);
  function setup() {
    token++;
    state = "idle";
    board.replaceChildren();
    update();
    level.disabled = play.disabled = false;
    play.textContent = "Начать";
    result.textContent = "Запомни, где шарик, и следи за кружкой.";
    const w = board.clientWidth;
    previousWidth = w;
    if (!w) return;
    round = plan(difficulty, w, Math.random, orientation.matches, window.innerWidth);
    spacing = Math.min(126, (w - 96) / (round.n - 1));
    origin = (w - 96 - spacing * (round.n - 1)) / 2;
    ball = document.createElement("span");
    ball.className = "ball";
    board.append(ball);
    ball.style.transform = pos(round.ball, 0) + " translateX(33px)";
    order = Array.from({ length: round.n }, (_, i) => {
      const el = document.createElement("button");
      el.innerHTML = cupArt;
      el.className = "cup";
      el.disabled = true;
      el.style.transform = pos(i, i === round.ball ? -54 : 0);
      el.onclick = () => guess(order.indexOf(el));
      board.append(el);
      return el;
    });
  }
  async function move(el, from, to, arc, ms, feint = false) {
    const first = pos(from),
      last = pos(feint ? from : to),
      middle = pos(from + (to - from) * (feint ? 0.24 : 0.5), arc);
    if (reduced()) {
      // Mark the pair before the discrete exchange so it can still be tracked.
      el.classList.add("marked");
      await sleep(ms * 0.7);
      el.style.transform = last;
      el.classList.remove("marked");
      await sleep(ms * 0.3);
      return;
    }
    el.style.willChange = "transform";
    const a = el.animate(
      [{ transform: first }, { transform: middle }, { transform: last }],
      { duration: ms, easing: "ease-in-out" },
    );
    el.style.transform = last;
    await a.finished.catch(() => {});
    el.style.willChange = "";
  }
  async function run() {
    if (!["idle", "done"].includes(state)) return;
    if (state === "done") setup();
    const t = token;
    state = "mix";
    play.disabled = level.disabled = true;
    if (orientation.matches) board.scrollIntoView({ block: "center" });
    result.textContent = "Следи за шариком…";
    await sleep(900);
    if (t !== token) return;
    const holder = order[round.ball];
    holder.animate(
      [{ transform: pos(round.ball, -54) }, { transform: pos(round.ball) }],
      { duration: reduced() ? 0 : 260 },
    );
    holder.style.transform = pos(round.ball);
    await sleep(280);
    if (t !== token) return;
    ball.hidden = true;
    for (const { a, b, feint } of round.moves) {
      const arc = reduced() ? 0 : 34;
      await Promise.all([
        move(order[a], a, b, -arc, round.ms, feint),
        move(order[b], b, a, arc, round.ms, feint),
      ]);
      if (t !== token) return;
      if (!feint) [order[a], order[b]] = [order[b], order[a]];
    }
    state = "ready";
    result.textContent = "Где шарик? Выбери кружку.";
    order.forEach((el, i) => {
      el.disabled = false;
      el.setAttribute("aria-label", "Кружка " + (i + 1));
    });
  }
  function guess(i) {
    if (state !== "ready" || i < 0) return;
    state = "done";
    vibe();
    const win = i === round.answer;
    stats = score(stats, win, difficulty);
    put("stats", stats);
    update();
    ball.style.transform = pos(round.answer) + " translateX(33px)";
    ball.hidden = false;
    order.forEach((el, k) => {
      el.disabled = true;
      if (k === i || k === round.answer) {
        el.animate([{ transform: pos(k) }, { transform: pos(k, -54) }], {
          duration: reduced() ? 0 : 260,
        });
        el.style.transform = pos(k, -54);
      }
    });
    result.textContent = win
      ? "Хм… Ловко! +" + (difficulty + 1) * 10 + " очков."
      : "Почти! Шарик под кружкой №" + (round.answer + 1) + ".";
    play.textContent = "Играть снова";
    play.disabled = level.disabled = false;
  }
  level.onclick = () =>
    choose(
      "Сложность",
      levels.map(([label], i) => [
        label,
        () => {
          difficulty = i;
          put("level", i);
          setup();
        },
      ]),
    );
  play.onclick = run;
  new ResizeObserver(() => {
    if (board.clientWidth && previousWidth !== board.clientWidth) setup();
  }).observe(board);
  return {
    reset: setup,
    stop() {
      token++;
    },
  };
}
