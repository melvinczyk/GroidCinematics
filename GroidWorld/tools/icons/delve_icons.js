"use strict";
/*
 * Delve boon and curse icons, drawn with the Codixel core (docs/PIXEL_ART.md). Run from GroidWorld/:
 *     node tools/icons/delve_icons.js preview     (writes the preview sheet and GIF to run/icon_preview/)
 *     node tools/icons/delve_icons.js build       (writes the game textures; only after the preview is approved)
 *
 * Every icon is 16x16, built from |x - 7.5| only, so it is perfectly mirror-symmetric in every frame. A school is a stone (its own silhouette, ramp and
 * animation) with a motif on it (what the boon does). Colours come from P.hueRamp (hue-shifted ramps), never flat lightness ramps.
 */
const fs = require("fs");
const path = require("path");
const SKILL = process.env.CODIXEL || path.join(process.env.USERPROFILE || process.env.HOME, ".claude/skills/codixel/core/pixel.js");
const P = require(SKILL);

const N = 12;                                   // frames per loop
const C = 7.5;

// ---- schools ----------------------------------------------------------------------------------------------------------------------------
// ramp: 0 outline, 1 deep, 2 body, 3 lit, 4 highlight. glow: the colour a motif is drawn in
const SCHOOL = {
  edge:  { hue: 358, sat: 0.72, light: [0.10, 0.70], shift: 38, glow: [255, 240, 226] },
  guard: { hue: 212, sat: 0.62, light: [0.12, 0.72], shift: 34, glow: [232, 244, 255] },
  step:  { hue: 128, sat: 0.62, light: [0.10, 0.68], shift: 44, glow: [240, 255, 214] },
  spark: { hue: 32,  sat: 0.92, light: [0.12, 0.70], shift: 40, glow: [255, 252, 206] },
  mind:  { hue: 268, sat: 0.60, light: [0.12, 0.72], shift: 36, glow: [250, 236, 255] },
  tide:  { hue: 184, sat: 0.70, light: [0.10, 0.70], shift: 36, glow: [232, 255, 252] },
  curse: { hue: 330, sat: 0.55, light: [0.05, 0.50], shift: 30, glow: [255, 112, 134] },
};
for (const k in SCHOOL) SCHOOL[k].ramp = P.hueRamp(5, { hue: SCHOOL[k].hue, sat: SCHOOL[k].sat, light: SCHOOL[k].light, shift: SCHOOL[k].shift });

// ---- stone silhouettes (functions of ax = |x - 7.5| and y) -------------------------------------------------------------------------------
const MASK = {
  edge(ax, y) { const dy = Math.abs(y - 7.5); return ax / 7.3 + dy / 8.0 * (y < 7.5 ? 0.94 : 1.0) <= 1.0; },                 // a tall kite
  guard(ax, y) { const dy = Math.abs(y - 7.5); return ax <= 6.5 && dy <= 6.9 && ax + dy <= 11.4; },                                          // a cut tablet
  step(ax, y) { const dy = Math.abs(y - 7.5); return dy <= 7.0 && ax <= 6.9 && ax * 0.5 + dy * 0.866 <= 6.5 + 0.6 && ax + dy * 0.6 <= 10.2; }, // a hexagon, point up
  spark(ax, y) { const dy = Math.abs(y - 7.5); return (ax + dy <= 8.4 && ax <= 6.6 && dy <= 6.6) || (ax <= 7.6 && dy <= 1.1) || (dy <= 7.6 && ax <= 1.1); }, // an eight-point burst
  mind(ax, y) { const dy = y - 7.5; return ax * ax + dy * dy <= 7.1 * 7.1; },                                                                // an orb
  tide(ax, y) { const dy = y - 7.5; return dy < -0.5 ? ax <= 0.82 * (dy + 8.2) && dy > -7.9 : ax * ax + (dy - 1.0) * (dy - 1.0) <= 6.9 * 6.9 && dy <= 7.9; }, // a drop
  curse(ax, y) { const dy = y - 7.5, a = Math.atan2(dy, ax), r = Math.hypot(ax, dy); return r <= 5.7 + 2.2 * Math.pow(Math.max(0, Math.cos(a * 4)), 3); }, // four thorns
};

function stone(school) {
  const m = new Uint8Array(256), d = new Float32Array(256);
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) m[y * 16 + x] = MASK[school](Math.abs(x - C), y) ? 1 : 0;
  // symmetric by construction; distance to the outside for the bevel
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    if (!m[y * 16 + x]) continue;
    let best = 9;
    for (let j = -3; j <= 3; j++) for (let i = -3; i <= 3; i++) {
      const xx = x + i, yy = y + j;
      if (xx < 0 || yy < 0 || xx > 15 || yy > 15 || !m[yy * 16 + xx]) best = Math.min(best, Math.hypot(i, j));
    }
    d[y * 16 + x] = best;
  }
  return { m, d };
}
const STONES = {};
for (const k in SCHOOL) STONES[k] = stone(k);

// ---- body shading: a value 0..1 per pixel from the stone's structure, then flat bands with a thin dither strip -----------------------------
function body(school, ax, y, d, t) {
  const top = 1 - y / 15;                                           // light from straight above (keeps it mirror-symmetric)
  let v = 0.22 + 0.26 * top;
  if (d < 1.5) v += 0.16; else if (d < 2.3) v += 0.06;               // rim catches the light
  switch (school) {
    case "edge": v += 0.34 * (1 - ax / (6.4 * (1 - Math.abs(y - 7.5) / 8))) - 0.10; if (ax < 0.8) v += 0.12; break;      // a centre ridge: two facets
    case "guard": if (d > 2.6 && d < 3.6) v -= 0.16; if (d >= 3.6) v += 0.05; if ((ax > 3.3 && ax < 4.5) && Math.abs(y - 7.5) > 4.6) v -= 0.1; break; // inset panel
    case "step": v += 0.10 * (1 - ax / 7) + (Math.abs(y - 7.5) > 5 ? 0 : 0.06); break;
    case "spark": v += 0.28 * (1 - Math.hypot(ax, y - 7.5) / 7.5); break;
    case "mind": v += 0.30 * (1 - Math.hypot(ax, y - 7.0) / 7.5); break;
    case "tide": v += 0.12 * (1 - ax / 6) + 0.12 * Math.max(0, (y - 6) / 9) * (y > 9 ? 0 : 1); break;
    case "curse": v += 0.0; break;
  }
  return v;
}

// ---- the animation of a stone (one idea per school; everything depends on ax, so it stays symmetric) --------------------------------------
function animate(school, ax, y, d, t, v) {
  // returns [v adjusted, extra brightness 0..1 (towards white-ish glow)]
  const ph = t * 2 * Math.PI;
  let k = 0;
  switch (school) {
    case "edge": {                       // a glint runs down the blade, from the tip, as a "V" (mirrored)
      const g = (ax * 0.9 + y) - (t * 26 - 6);
      if (Math.abs(g) < 1.0) k = 0.9; else if (Math.abs(g) < 1.8) k = 0.35;
      break;
    }
    case "guard": {                      // a shimmer band sweeps from the top to the bottom, rivets blink
      const g = y - (t * 22 - 4);
      if (Math.abs(g) < 1.2) k = 0.45; else if (Math.abs(g) < 2.2) k = 0.18;
      if (Math.abs(ax - 4.5) < 0.6 && Math.abs(y - 3.5) < 0.6 || Math.abs(ax - 4.5) < 0.6 && Math.abs(y - 11.5) < 0.6) k = Math.max(k, (Math.floor(t * 4) % 2) ? 0.8 : 0.1);
      break;
    }
    case "step": {                       // chevrons of light run up the hexagon
      const g = ((y + ax * 0.9) + t * 12) % 6;
      if (d > 1.5 && g < 1.2) k = 0.35;
      break;
    }
    case "spark": {                      // the burst breathes: the rim brightens in a pulse that travels out
      const r = Math.hypot(ax, y - 7.5), g = r - (t * 10 - 2);
      if (Math.abs(g) < 1.0) k = 0.55;
      break;
    }
    case "mind": {                       // a ripple leaves the centre and grows to the rim
      const r = Math.hypot(ax, y - 7.0), g = r - (t * 9.5);
      if (Math.abs(g) < 0.9 && r > 1.5) k = 0.5 * (1 - r / 9);
      break;
    }
    case "tide": {                       // the water line rises, bowed like a smile, a bright crest on it
      const lvl = 17 - ((t * 24) % 20) + 0.25 * ax * ax * 0.12;
      if (Math.abs(y - lvl) < 0.7) k = 0.7; else if (y > lvl && y < lvl + 2.2) k = 0.2;
      break;
    }
    case "curse": {                      // the stone breathes red from within, cold wisps climb in mirrored pairs
      const br = 0.5 + 0.5 * Math.sin(ph);
      if (d > 1.5) k = 0.16 * br;
      const wy = 13 - ((t * 16 + ax * 1.7) % 14);
      if ((ax > 1.8 && ax < 2.6 || ax > 4.2 && ax < 5.0) && Math.abs(y - wy) < 0.6 && d > 1) k = Math.max(k, 0.55);
      break;
    }
  }
  return [v, k];
}

// ---- motifs: left half 4 wide x 8 tall, mirrored. '#' lit, 'o' second tone ------------------------------------------------------------------
const HALF = {
  sword:  ["...#", "...#", "...#", "...#", "..##", "####", "...#", "..##"],
  star:   ["...#", "...#", "..##", "####", "####", "..##", "...#", "...#"],
  target: ["..##", ".#..", "#.##", "#.#.", "#.#.", "#.##", ".#..", "..##"],
  wing:   ["....", "#...", "##..", ".##.", "..##", ".###", "..##", "...#"],
  shield: ["####", "####", "####", "####", ".###", ".###", "..##", "...#"],
  heart:  [".##.", "####", "####", "####", ".###", "..##", "...#", "...."],
  spikes: ["#..#", "#..#", "##.#", "####", "####", "..##", "...#", "...#"],
  drop:   ["...#", "...#", "..##", ".###", "####", "####", ".###", "..##"],
  flame:  ["...#", "..##", "..##", ".###", ".###", "####", ".###", "..##"],
  eye:    ["....", "..##", ".#..", "#.##", "#.##", ".#..", "..##", "...."],
  coin:   ["..##", ".#..", "#.##", "#.#.", "#.#.", "#.##", ".#..", "..##"],
  sun:    ["#..#", ".#.#", "..##", "####", "####", "..##", ".#.#", "#..#"],
  rune:   ["...#", "..#.", ".#.#", "#.#.", "#.#.", ".#.#", "..#.", "...#"],
  halo:   ["..##", ".#..", "#...", "#.##", "#.##", "#...", ".#..", "..##"],
  cross:  ["...#", "...#", "...#", "####", "####", "...#", "...#", "...#"],
  skull:  [".###", "####", "#.##", "#.##", "####", ".#.#", ".#.#", "..##"],
  links:  ["....", ".##.", "#..#", "#.##", "#.##", "#..#", ".##.", "...."],
};
function motifPixels(name) {
  const rows = HALF[name], out = [];
  rows.forEach((r, j) => { for (let i = 0; i < 4; i++) if (r[i] === "#") { out.push([4 + i, 4 + j]); out.push([11 - i, 4 + j]); } });
  return out;
}

// ---- one frame ---------------------------------------------------------------------------------------------------------------------------
function frame(school, motif, f) {
  const S = SCHOOL[school], st = STONES[school], t = f / N, b = new P.Buf(16, 16);
  const ramp = S.ramp.map((c) => P.unpack(c));
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const i = y * 16 + x;
    if (!st.m[i]) continue;
    const ax = Math.abs(x - C), d = st.d[i];
    let col;
    if (d < 1.0) col = ramp[0];                                     // outline (the stone's own darkest, not black)
    else {
      let v = body(school, ax, y, d, t);
      const [v2, k] = animate(school, ax, y, d, t, v);
      const idx = P.band(Math.min(0.999, Math.max(0, v2)), 4, Math.min(x, 15 - x), y, school === 'spark' || school === 'curse' ? 0.1 : 0.22) + 1;
      col = ramp[Math.min(4, idx)];
      if (k > 0) col = P.mix(col, S.glow, Math.min(0.9, k));
    }
    b.pset(x, y, P.col(col));
  }
  // the motif: a shadow one pixel below, then the lit pixels (upper rows a step brighter than lower ones)
  const px = motifPixels(motif), set = new Set(px.map((p) => p[0] + "," + p[1]));
  let bob = 0;
  if (school === "step") bob = [0, 0, -1, -1, -1, 0, 0, 0, 0, 0, 0, 0][f % 12];             // a hop: the motif lifts and lands
  for (const [x, y] of px) for (const [dx, dy] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) {            // a full dark outline round the motif, so it reads on any stone
    const xx = x + dx, yy = y + dy;
    if (!set.has(xx + "," + yy) && xx >= 0 && xx < 16 && st.m[(yy + bob) * 16 + xx]) b.pset(xx, yy + bob, P.col(ramp[1]));
  }
  for (const [x, y] of px) {
    let c = P.mix(S.glow, ramp[4], (y - 4) / 14);
    if (school === "spark") c = P.mix(c, [255, 255, 255], 0.5 * (0.5 + 0.5 * Math.sin(t * 2 * Math.PI * 2 + (x === 7 || x === 8 ? 0 : 1))));
    if (school === "edge") { const g = (Math.abs(x - C) * 0.9 + y) - (t * 26 - 6); if (Math.abs(g) < 1.0) c = [255, 255, 255]; }
    b.pset(x, y + bob, P.col(c));
  }
  return b;
}

function frames(school, motif) { return Array.from({ length: N }, (_, f) => frame(school, motif, f)); }
function symmetric(b) { for (let y = 0; y < 16; y++) for (let x = 0; x < 8; x++) if (b.px[y * 16 + x] !== b.px[y * 16 + 15 - x]) return false; return true; }

module.exports = { P, SCHOOL, HALF, frames, frame, symmetric, N };

if (require.main === module) {
  const mode = process.argv[2] || "preview";
  const emblem = { edge: "sword", guard: "shield", step: "wing", spark: "sun", mind: "eye", tide: "drop", curse: "skull" };
  if (mode === "preview") {
    const out = path.join(__dirname, "../../run/icon_preview");
    fs.mkdirSync(out, { recursive: true });
    const schools = Object.keys(SCHOOL);
    const all = schools.map((s) => frames(s, emblem[s]));
    schools.forEach((s, i) => { if (!all[i].every(symmetric)) console.log("NOT SYMMETRIC", s); });
    // sheet: each school, frames 0,3,6,9 at x8
    const items = [];
    schools.forEach((s, i) => [0, 3, 6, 9].forEach((f) => items.push({ buf: all[i][f], label: s + " " + f, scale: 6 })));
    P.save(P.sheet(items, { cols: 4, gap: 5, labelScale: 1 }), path.join(out, "schools.png"));
    // the motifs on the edge stone, then on a neutral one
    const mo = Object.keys(HALF).map((m) => ({ buf: frame("guard", m, 2), label: m, scale: 6 }));
    P.save(P.sheet(mo, { cols: 6, gap: 5, labelScale: 1 }), path.join(out, "motifs.png"));
    // GIF: all schools side by side
    const g = [];
    for (let f = 0; f < N; f++) { const c = new P.Buf(16 * schools.length + (schools.length + 1) * 2, 20); c.clear([30, 30, 36]); schools.forEach((s, i) => c.sprite(all[i][f], 2 + i * 18, 2)); g.push(c); }
    fs.writeFileSync(path.join(out, "schools.gif"), Buffer.from(P.gif(g, { delay: 70, scale: 10 })));
    console.log("preview in", out);
  }
}
