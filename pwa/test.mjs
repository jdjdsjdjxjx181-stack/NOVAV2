import test from "node:test";
import assert from "node:assert/strict";
import { readFileSync as read } from "node:fs";
import vm from "node:vm";
import { plan, score } from "./dist/game.js";
import { zone } from "./dist/companion.js";
import { category, lines, pick } from "./dist/offlineResponses.js";
import { jokes } from "./dist/jokes.js";
import { ask } from "./dist/ai.js";
test("shuffle follows actual exchanges, including feints", () => {
  let seed = 762;
  const random = () =>
    (seed = (seed * 1664525 + 1013904223) >>> 0) / 4294967296;
  for (const width of [320, 360, 384, 411, 412, 480, 780])
    for (let l = 0; l < 3; l++)
      for (let i = 0; i < 200; i++) {
        const p = plan(l, width, random, true);
        assert.equal(p.n, l === 0 ? 2 : l === 2 && width >= 452 ? 4 : 3);
        assert.equal(p.ms, [1000, 700, 450][l]);
        let swaps = 0,
          ball = p.ball;
        for (const { a, b, feint } of p.moves) {
          assert.notEqual(a, b);
          assert.ok(Math.min(a, b) >= 0 && Math.max(a, b) < p.n);
          if (feint) {
            assert.equal(l, 2);
            continue;
          }
          swaps++;
          if (a === ball) ball = b;
          else if (b === ball) ball = a;
        }
        assert.ok(swaps >= [1, 3, 5][l] && swaps <= [2, 4, 7][l]);
        assert.equal(ball, p.answer);
      }
});
test("scores retain best streak", () => {
  const win = score({ points: 0, streak: 1, best: 1 }, true, 2);
  assert.deepEqual(score(win, false, 1), { points: 30, streak: 0, best: 2 });
});
test("touch regions", () => {
  assert.equal(zone(0.45, 0.19), "pet");
  assert.equal(zone(0.35, 0.43), "waving");
  assert.equal(zone(0.44, 0.62), "giggle");
  assert.equal(zone(0.02, 0.2), null);
});
test("local categories and non-repeating jokes", () => {
  for (const [s, k] of Object.entries({
    "Привет!": "hello",
    "как дела?": "mood",
    "что делаешь": "doing",
    "расскажи что-нибудь": "story",
    "мне грустно": "care",
    пока: "bye",
    "расскажи анекдот": "joke",
    ещё: "joke",
    покажи: "other",
  }))
    assert.equal(category(s), k);
  assert.ok(Object.values(lines).flat().length >= 30);
  for (const list of [...Object.values(lines), jokes])
    for (const old of list)
      assert.notEqual(
        pick(list, old, () => 0),
        old,
      );
});
test("API routing, no cache and error handling", async () => {
  const initial = global.fetch;
  try {
    for (const provider of ["Gemini", "Groq", "DeepSeek"]) {
      const args = {
        provider,
        key: "test-only-key",
        model: "test",
        history: [{ role: "user", text: "Hi" }],
      };
      global.fetch = async (url, options) => {
        assert.equal(options.cache, "no-store");
        assert.equal(options.method, "POST");
        assert.ok(!url.includes(args.key) && !options.body.includes(args.key));
        return Response.json(
          provider === "Gemini"
            ? { candidates: [{ content: { parts: [{ text: "ok" }] } }] }
            : { choices: [{ message: { content: "ok" } }] },
        );
      };
      assert.equal(await ask(args), "ok");
      global.fetch = async () => new Response("", { status: 429 });
      await assert.rejects(ask(args), /429/);
    }
  } finally {
    global.fetch = initial;
  }
});
test("offline shell precaches all assets and ignores API POST", async () => {
  const removed = [];
  const events = {},
    files = new Map(),
    base = "https://test.invalid/pwa/";
  const cache = {
    addAll: async (requests) => {
      for (const r of requests)
        files.set(
          r.url,
          read("dist/" + (new URL(r.url).pathname.slice(5) || "index.html")),
        );
    },
    match: (r) => files.get(r.url),
  };
  const context = {
    self: {
      location: { href: base + "sw.js" },
      addEventListener: (k, fn) => (events[k] = fn),
      skipWaiting() {},
      clients: { claim() {} },
    },
    URL,
    Request,
    caches: {
      open: async (name) => {
        assert.equal(name, "nova-yuki-shell-v3");
        return cache;
      },
      keys: async () => ["nova-yuki-shell-v1", "nova-yuki-shell-v2", "nova-yuki-shell-v3", "unrelated"],
      delete: async (key) => removed.push(key),
    },
    fetch: () => {
      throw Error("offline");
    },
  };
  vm.runInNewContext(read("dist/sw.js", "utf8"), context);
  for (const name of ["install", "activate"])
    await events[name]({ waitUntil: (p) => p });
  for (const f of [
    "",
    "index.html",
    "app.js",
    "style.css",
    "manifest.json",
    "yuki.webp",
    "avatar.webp",
    "icons.js",
    "offlineResponses.js",
    "game.js",
    "cups.js",
    "companion.js",
    "jokes.js",
    "ai.js",
    "icon-192.png",
    "icon-512.png",
    "maskable.png",
  ]) {
    let result;
    events.fetch({
      request: new Request(base + f),
      respondWith: (p) => (result = p),
    });
    assert.ok((await result).length > 0, f);
  }
  events.fetch({
    request: new Request(base + "chat", { method: "POST" }),
    respondWith: () => assert.fail(),
  });
  const manifest = JSON.parse(read("dist/manifest.json"));
  assert.deepEqual(removed, ["nova-yuki-shell-v1", "nova-yuki-shell-v2"]);
  assert.equal(manifest.orientation, "any");
  assert.equal(manifest.display, "standalone");
  for (const i of manifest.icons) {
    const buf = read("dist/" + i.src);
    assert.equal(buf.readUInt32BE(16) + "x" + buf.readUInt32BE(20), i.sizes);
  }
});

test("primary pointer, cooldown and suppressed context menu", async () => {
  const { companion } = await import("./dist/companion.js");
  const person = {
    getBoundingClientRect: () => ({ left: 0, top: 0, width: 100, height: 100 }),
    setPointerCapture() {},
  };
  const nodes = { person, quote: {}, count: {}, pet: {}, particles: { replaceChildren() {} } };
  let saved = 0, pulses = 0, blocked = false;
  companion({ $: id => nodes[id], get: (_, d) => d === true ? false : d,
    put: (_, n) => saved = n, vibe: () => pulses++, reduced: () => true });
  const e = { pointerId: 1, isPrimary: true, clientX: 45, clientY: 18, button: 0 };
  person.oncontextmenu({ preventDefault: () => blocked = true });
  person.onpointerdown(e);
  person.onpointerdown({ ...e, pointerId: 2, isPrimary: false });
  person.onpointerup({ ...e, pointerId: 2 });
  assert.equal(saved, 0);
  person.onpointermove({ ...e, clientX: 59 });
  person.onpointerup(e);
  nodes.pet.onclick();
  assert.deepEqual([saved, pulses, blocked], [1, 1, true]);
});

test("hard mode requires landscape, 452px viewport and four full touch lanes", () => {
  for (const [width, landscape, viewport, count] of [
    [500, false, 540, 3], [420, true, 451, 3], [419, true, 452, 3],
    [420, true, 452, 4], [500, true, 800, 4],
  ]) assert.equal(plan(2, width, Math.random, landscape, viewport).n, count);
});
