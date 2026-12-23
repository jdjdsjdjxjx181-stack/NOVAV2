export const levels = [
  ["Лёгкий", 2, 1, 2, 1000],
  ["Средний", 3, 3, 4, 700],
  ["Сложный", 3, 5, 7, 450],
];
export function plan(level, width, rng = Math.random, landscape = false, viewport = width) {
  const [, base, min, max, ms] = levels[level];
  const n = level === 2 && landscape && viewport >= 452 && width >= 4 * 96 + 3 * 12 ? 4 : base;
  const order = Array.from({ length: n }, (_, i) => i),
    moves = [];
  const steps = min + Math.floor(rng() * (max - min + 1));
  // A partial Fisher–Yates draw selects two distinct positions for each exchange.
  for (let k = 0; k < steps; k++) {
    const pool = order.map((_, i) => i);
    for (let i = n - 1; i >= n - 2; i--) {
      const j = Math.floor(rng() * (i + 1));
      [pool[i], pool[j]] = [pool[j], pool[i]];
    }
    const [a, b] = pool.slice(-2);
    if (level === 2 && k > 0 && rng() < 0.22) moves.push({ a, b, feint: true });
    moves.push({ a, b, feint: false });
    [order[a], order[b]] = [order[b], order[a]];
  }
  const ball = Math.floor(rng() * n);
  return { n, moves, ms, ball, answer: order.indexOf(ball) };
}
export function score(stats, win, level) {
  const streak = win ? stats.streak + 1 : 0;
  return {
    points: stats.points + (win ? (level + 1) * 10 : 0),
    streak,
    best: Math.max(stats.best, streak),
  };
}
