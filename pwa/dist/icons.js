const paths = {
  chat: "M20 11a8 8 0 0 1-8 8H9l-6 3 1.5-6A8.5 8.5 0 1 1 20 11Z M8 10h8m-8 4h5",
  heart: "M12 21 3.8 13C-2 6 6 0 12 6.6 18 0 26 6 20.2 13Z",
  cup: "M4 5h13v9a6 6 0 0 1-6 6h-1a6 6 0 0 1-6-6Z M17 7h2a3.5 3.5 0 0 1 0 7h-2 M8 2h5",
  profile: "M16 8a4 4 0 1 1-8 0 4 4 0 0 1 8 0Z M4 21a8 7 0 0 1 16 0Z",
  settings:
    "M10 2h4l.8 2.6 2 .9 2.5-1 2.1 3.4-1.8 2.2v3.7l1.8 2.3-2.1 3.4-2.5-1-2 .9L14 22h-4l-.8-2.6-2-.9-2.5 1-2.1-3.4 1.8-2.3v-3.7L2.6 8l2.1-3.5 2.5 1 2-.9Z M15.5 12a3.5 3.5 0 1 1-7 0 3.5 3.5 0 0 1 7 0",
  mic: "M9 5a3 3 0 0 1 6 0v7a3 3 0 0 1-6 0ZM5 11a7 7 0 0 0 14 0m-7 7v4m-3 0h6",
  send: "M3 9 21 3l-6 18-3-9ZM12 12l9-9",
  history: "M3 10a9 9 0 1 1 2 8M3 4v6h6m3-3v5l4 2",
  toggle:
    "M8 5h8a7 7 0 0 1 0 14H8A7 7 0 0 1 8 5Zm3 7a3 3 0 1 1-6 0 3 3 0 0 1 6 0",
  sound: "M3 9h4l5-5v16l-5-5H3Zm13-1a6 6 0 0 1 0 8m3-11a10 10 0 0 1 0 14",
  mute: "M3 9h4l5-5v16l-5-5H3Zm13 0 6 6m-6 0 6-6",
  sun: "M17 12a5 5 0 1 1-10 0 5 5 0 0 1 10 0ZM12 2v2m0 16v2M2 12h2m16 0h2M5 5l1 1m12 12 1 1M5 19l1-1M18 6l1-1",
  moon: "M21 14A9 9 0 0 1 10 3a9 9 0 1 0 11 11Z",
  exit: "M10 3H4v18h6m-1-9h13m-5-5 5 5-5 5",
  close: "M5 5l14 14M5 19 19 5",
  trash: "M3 6h18M9 6V3h6v3m4 0-1 15H6L5 6m5 4v7m4-7v7",
  bolt: "M14 2 4 14h7l-1 8 10-13h-7Z",
  sparkle: "M12 1Q13 11 23 12 13 13 12 23 11 13 1 12 11 11 12 1Z",
  install: "M12 2v13m-5-5 5 5 5-5M4 15v6h16v-6",
  wave: "M4 12V9m4 8V5m4 16V3m4 15V6m4 9V9",
  smile: "M22 12a10 10 0 1 1-20 0 10 10 0 0 1 20 0ZM8 9v1m8-1v1m-8 4q4 5 8 0",
};
function mountSprite(ns) {
  const defs = document.querySelector("body > svg defs");
  for (const [id, d] of Object.entries(paths)) {
    const path = document.createElementNS(ns, "path");
    path.id = "nova-icon-" + id;
    path.setAttribute("d", d);
    defs.append(path);
  }
}
export function icon(name) {
  const ns = "http://www.w3.org/2000/svg",
    svg = document.createElementNS(ns, "svg"),
    use = document.createElementNS(ns, "use");
  svg.setAttribute("viewBox", "0 0 24 24");
  svg.setAttribute("aria-hidden", "true");
  svg.classList.add("ico");
  use.setAttribute("href", "#nova-icon-" + name);
  svg.append(use);
  return svg;
}
export function decorate() {
  mountSprite("http://www.w3.org/2000/svg");
  for (const el of document.querySelectorAll("[data-i]"))
    el.prepend(icon(el.dataset.i));
}
