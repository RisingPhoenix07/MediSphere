// Project a cylindrical helix into SVG. Depth changes the bead size and the
// apparent vertical position of each strand as it turns behind the axis.
const rungs = 19;
const steps = 16;
const turn = Math.PI * 2;
const round = (value: number) => Number(value.toFixed(1));

function point(index: number, phase: number) {
  const angle = phase + index * turn / 8.5;
  const depth = Math.cos(angle);
  return {
    x: 90 + 53 * Math.sin(angle) * (1 + .13 * depth),
    y: 16 + index * 19 + 5 * depth,
    radius: 4 + 1.65 * depth,
  };
}

type Point = ReturnType<typeof point>;

function rail(points: Point[]) {
  const pair = (x: number, y: number) => `${round(x)} ${round(y)}`;
  return points.slice(1).reduce((path, end, index) => {
    const start = points[index];
    const previous = points[Math.max(0, index - 1)];
    const following = points[Math.min(points.length - 1, index + 2)];
    const startControl = pair(start.x + (end.x - previous.x) / 6, start.y + (end.y - previous.y) / 6);
    const endControl = pair(end.x - (following.x - start.x) / 6, end.y - (following.y - start.y) / 6);
    return `${path}C${startControl} ${endControl} ${pair(end.x, end.y)}`;
  }, `M${pair(points[0].x, points[0].y)}`);
}

function dot(x: number, y: number, radius: number) {
  const r = round(radius);
  return `M${round(x + r)} ${round(y)}a${r} ${r} 0 1 0 ${-2 * r} 0a${r} ${r} 0 1 0 ${2 * r} 0Z`;
}

const frames = Array.from({ length: steps }, (_, step) => {
  const phase = step * turn / steps + .72;
  const first = Array.from({ length: rungs }, (_, index) => point(index, phase));
  const second = Array.from({ length: rungs }, (_, index) => point(index, phase + Math.PI));
  const beads = first.flatMap((vertex, index) => [vertex, second[index]]);
  return {
    rails: rail(first) + rail(second),
    bonds: first.map(({ x, y }, index) => `M${round(x)} ${round(y)}L${round(second[index].x)} ${round(second[index].y)}`).join(''),
    beads: beads.map(({ x, y, radius }) => dot(x, y, radius)).join(''),
    highlights: beads.map(({ x, y, radius }) => dot(x - radius * .28, y - radius * .32, radius * .32)).join(''),
  };
});

const parts = ['bonds', 'rails', 'beads', 'highlights'] as const;

export const helixPaths = parts.map(part => ({
  part,
  initial: frames[0][part],
  phases: [...frames, frames[0]].map(frame => frame[part]).join(';'),
}));
