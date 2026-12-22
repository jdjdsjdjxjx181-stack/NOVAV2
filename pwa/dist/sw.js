const CACHE = "nova-yuki-shell-v3";
const root = new URL("./", self.location.href);
const files = [
  "./",
  "index.html",
  "style.css",
  "manifest.json",
  "app.js",
  "game.js",
  "cups.js",
  "ai.js",
  "jokes.js",
  "offlineResponses.js",
  "icons.js",
  "companion.js",
  "avatar.webp",
  "yuki.webp",
  "icon-192.png",
  "icon-512.png",
  "maskable.png",
];
const urls = new Set(files.map((x) => new URL(x, root).href));
self.addEventListener("install", (event) =>
  event.waitUntil(
    (async () => {
      const cache = await caches.open(CACHE);
      await cache.addAll(
        files.map((x) => new Request(new URL(x, root), { cache: "reload" })),
      );
      await self.skipWaiting();
    })(),
  ),
);
self.addEventListener("activate", (event) =>
  event.waitUntil(
    (async () => {
      for (const key of await caches.keys())
        if (key.startsWith("nova-yuki-shell-") && key !== CACHE)
          await caches.delete(key);
      await self.clients.claim();
    })(),
  ),
);
self.addEventListener("fetch", (event) => {
  const req = event.request;
  if (req.method !== "GET" || !urls.has(req.url)) return;
  event.respondWith(
    caches
      .open(CACHE)
      .then(async (cache) => (await cache.match(req)) || fetch(req)),
  );
});
