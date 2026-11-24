"use strict";
/*
 * The Memory Hall smith's icons (docs/proposals/MEMORY_SMITH.md), drawn in code with the Codixel core (docs/PIXEL_ART.md). Run from GroidWorld/:
 *     node tools/icons/smith_icons.js preview     -> run/smith_icons_preview/ (a sheet; nothing in the game)
 *     node tools/icons/smith_icons.js build       -> assets/groidcinematics/textures/gui/smith/*.png (only after the preview is approved)
 *
 * 16x16 each, mirror-symmetric where the thing is (gems, sockets, lock, armour, bag, flame), hue-shifted ramps, a darkest-ramp outline on the inside edge.
 *   gem_0..5     the Delve's own crystals (textures/gui/delve/reforge_*_big1) as the gem of each socket tier (Common is the cyan one in iron grey)
 *   socket_0..5  an EMPTY socket of that tier: the same crystal hollowed out, a rim in the tier's colour round a dark inside
 *   ashes        the currency, ANIMATED (a 16 x 128 strip, 8 frames): the Delve's fragment shard turned to ash with embers breathing in its cracks and a spark rising
 *   anvil, hammer, ashes (the currency), lock, bag (wares), armor (carried piece), flame (forge), arrow (to), up (raise), coin
 */
const fs = require("fs");
const path = require("path");
const P = require("C:/Users/Nick/.claude/skills/codixel/core/pixel.js");
const ROOT = path.join(__dirname, "../..");
const S = 16;
const dx = (x) => Math.abs(x - 7.5);
const TIERS = [
  { name: "common", hue: 40, sat: 0.1, light: [0.12, 0.78] },
  { name: "uncommon", hue: 125, sat: 0.62, light: [0.1, 0.72] },
  { name: "rare", hue: 212, sat: 0.7, light: [0.12, 0.74] },
  { name: "epic", hue: 272, sat: 0.62, light: [0.12, 0.74] },
  { name: "mythic", hue: 28, sat: 0.85, light: [0.1, 0.7] },
  { name: "ancient", hue: 322, sat: 0.78, light: [0.12, 0.76] },
];
const ramp = (t, n = 6) => P.hueRamp(n, { hue: t.hue, sat: t.sat, light: t.light, shift: 45 });

/** Paints {@code mask(x, y)} shaded by {@code shade(x, y)} (0..1) through {@code r}; the edge pixels of the mask take the darkest step. */
function shaded(mask, shade, r, opt = {}) {
  const b = new P.Buf(S, S), n = r.length;
  for (let y = 0; y < S; y++)
    for (let x = 0; x < S; x++) {
      if (!mask(x, y)) continue;
      const edge = !mask(x - 1, y) || !mask(x + 1, y) || !mask(x, y - 1) || !mask(x, y + 1);
      if (edge) {
        b.pset(x, y, opt.rim ? opt.rim(x, y) : r[0]);
        continue;
      }
      const v = Math.max(0, Math.min(0.999, shade(x, y)));
      b.pset(x, y, r[1 + P.band(v, n - 1, x, y, 0.1)]);
    }
  return b;
}

const grid = (rows, map) => {
  const b = new P.Buf(S, S);
  rows.forEach((row, y) => {
    if (row.length !== S) throw new Error("row " + y + " is " + row.length + ": " + row);
    for (let x = 0; x < S; x++) if (map[row[x]]) b.pset(x, y, map[row[x]]);
  });
  return b;
};

// ---- gems and sockets, one per tier, from the Delve's crystals
const GUI = path.join(ROOT, "src/main/resources/assets/groidcinematics/textures");
const CRYSTAL = ["blue", "green", "blue", "purple", "orange", "red"];
const alpha = (v) => (v >>> 24) & 255;
const lum = (v) => { const [r, g, b] = P.unpack(v); return (0.3 * r + 0.59 * g + 0.11 * b) / 255; };

function gem(t, i) {
  const base = P.load(path.join(GUI, "gui/delve/reforge_" + CRYSTAL[i] + "_big1.png"));
  if (i !== 0) return base;
  const r = P.hueRamp(7, { hue: 40, sat: 0.08, light: [0.12, 0.82], shift: 20 }), b = new P.Buf(S, S);   // Common: the same crystal in iron grey
  for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) {
    const v = base.get(x, y);
    if (alpha(v)) b.pset(x, y, r[Math.max(0, Math.min(6, Math.round(lum(v) * 6.4)))]);
  }
  return b;
}

function socket(t, i) {
  const g = gem(t, i), r = ramp(t), b = new P.Buf(S, S);
  const solid = (x, y) => alpha(g.get(x, y)) > 0;
  const edgeAt = (x, y) => solid(x, y) && (!solid(x - 1, y) || !solid(x + 1, y) || !solid(x, y - 1) || !solid(x, y + 1));
  let top = S, bot = 0;
  for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) if (solid(x, y)) { top = Math.min(top, y); bot = Math.max(bot, y); }
  const mid = top + (bot - top) * 0.5;
  for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) {
    if (!solid(x, y)) continue;
    const next = [[-1, 0], [1, 0], [0, -1], [0, 1]].some(([a, c]) => edgeAt(x + a, y + c));
    if (edgeAt(x, y)) b.pset(x, y, y < mid ? r[4] : r[3]);                            // the rim of the setting, lit on its upper half
    else if (next) b.pset(x, y, y < mid ? r[1] : r[2]);                              // the lip going down into it: dark under the top rim, lit under the bottom one
    else {                                                                           // the hollow: dark, with the faint ghost of the gem that belongs in it
      const gv = P.unpack(g.get(x, y)), k = 0.2;
      b.pset(x, y, P.col([13 + (gv[0] - 13) * k, 8 + (gv[1] - 8) * k, 8 + (gv[2] - 8) * k]));
    }
  }
  return b;
}

// ---- things
const IRON = P.hueRamp(6, { hue: 212, sat: 0.14, light: [0.1, 0.78], shift: 30 });
const WOOD = P.hueRamp(5, { hue: 28, sat: 0.5, light: [0.1, 0.5], shift: 30 });
const GOLD = P.hueRamp(6, { hue: 42, sat: 0.75, light: [0.1, 0.74], shift: 40 });
const EMBER = P.hueRamp(6, { hue: 20, sat: 0.95, light: [0.1, 0.72], shift: 50 });
const ASH = P.hueRamp(6, { hue: 24, sat: 0.08, light: [0.1, 0.7], shift: 20 });
const RED = P.hueRamp(5, { hue: 2, sat: 0.65, light: [0.1, 0.5], shift: 20 });
const c = (a) => P.col(a);

function anvil() {
  const o = IRON[0], map = { o, 1: IRON[1], 2: IRON[2], 3: IRON[3], 4: IRON[4], 5: IRON[5], h: EMBER[4], w: EMBER[5], g: EMBER[2] };
  return grid([
    "................",
    "................",
    ".....oooooo.....",
    "....ohhwhhho....",
    "..oooooooooooo..",
    ".o555555555553o.",
    "o4444444444443o.",
    ".ooo44444444oo..",
    "...oo333333oo...",
    "....o333333o....",
    "....o333333o....",
    "...oo333333oo...",
    "..o3333333333o..",
    "..oooooooooooo..",
    "................",
    "................",
  ], map);
}

function hammer() {
  const map = { o: IRON[0], 5: IRON[5], 4: IRON[4], 3: IRON[3], 2: IRON[2], p: WOOD[0], a: WOOD[2], b: WOOD[3], c: WOOD[4] };
  return grid([
    "................",
    "................",
    "..oooooooooooo..",
    ".o555555555553o.",
    ".o444444444443o.",
    ".o333333333332o.",
    "..oooooooooooo..",
    "......pabcp.....",
    "......pabcp.....",
    "......pabcp.....",
    "......pabcp.....",
    "......pabcp.....",
    "......pabcp.....",
    "......pabcp.....",
    ".......pppp.....",
    "................",
  ].map((r) => (r.length === 16 ? r : r.padEnd(16, "."))), map);
}

const ASH_FRAMES = 8;
/** The Delve's fragment shard turned to ash: grey, with embers breathing in a few cracks and a spark that rises and fades over the loop. */
function ashesFrame(f) {
  const base = P.load(path.join(GUI, "item/fragment.png")), b = new P.Buf(S, S);
  const cracks = [[6, 9, 0], [7, 8, 0.15], [8, 7, 0.3], [9, 10, 0.5], [7, 11, 0.65], [10, 8, 0.8], [6, 6, 0.4], [8, 9, 0.9], [9, 6, 0.7], [7, 5, 0.2], [10, 11, 0.35], [6, 12, 0.55]];
  for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) {
    const v = base.get(x, y);
    if (!alpha(v)) continue;
    const l = lum(v), edge = ![[-1, 0], [1, 0], [0, -1], [0, 1]].every(([a, c]) => alpha(base.get(x + a, y + c)));
    b.pset(x, y, edge ? ASH[0] : ASH[Math.max(1, Math.min(4, Math.round(0.4 + l * 3.4)))]);
  }
  for (const [x, y, ph] of cracks) {
    if (!alpha(base.get(x, y))) continue;
    const heat = 0.5 + 0.5 * Math.sin(2 * Math.PI * (f / ASH_FRAMES + ph));
    b.pset(x, y, EMBER[1 + Math.round(heat * 4)]);
  }
  const t = f / ASH_FRAMES, sy = Math.round(5 - t * 5), sx = 10 + Math.round(Math.sin(t * 6.28) * 1.2);   // a spark lifting off the top
  if (sy >= 0) b.pset(sx, sy, EMBER[t < 0.6 ? 5 : 3]);
  if (sy >= 0 && t < 0.3) b.pset(sx, sy + 1, EMBER[2]);
  return b;
}
function ashes() {
  const strip = new P.Buf(S, S * ASH_FRAMES);
  for (let f = 0; f < ASH_FRAMES; f++) {
    const b = ashesFrame(f);
    for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) { const v = b.get(x, y); if (v) strip.pset(x, f * S + y, v); }
  }
  return strip;
}

function lock() {
  const body = (x, y) => y >= 8 && y <= 14 && dx(x) <= 5.5;
  const ring = (x, y) => y >= 1 && y <= 8 && Math.hypot(dx(x), y - 8) <= 5.2 && Math.hypot(dx(x), y - 8) >= 2.7;
  const b = new P.Buf(S, S);
  const shackle = shaded(ring, (x, y) => 0.85 - dx(x) / 12, IRON);
  const bod = shaded(body, (x, y) => 0.88 - (y - 8) / 9, GOLD);
  for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) {
    const a = shackle.get(x, y), d = bod.get(x, y);
    if (d) b.pset(x, y, d); else if (a) b.pset(x, y, a);
  }
  for (const [x, y] of [[7, 10], [8, 10], [7, 11], [8, 11], [7, 12], [8, 12]]) b.pset(x, y, GOLD[0]);
  b.pset(6, 10, GOLD[0]); b.pset(9, 10, GOLD[0]);
  return b;
}

function bag() {
  const hw = (y) => (y <= 4 ? 2.4 : y === 5 ? 2.2 : 2.4 + 4.2 * Math.sin(((y - 5) / 9.6) * Math.PI * 0.92 + 0.1));
  const body = (x, y) => y >= 2 && y <= 14 && dx(x) <= hw(y);
  const r = P.hueRamp(6, { hue: 34, sat: 0.55, light: [0.1, 0.66], shift: 30 });
  const b = shaded(body, (x, y) => 0.82 - dx(x) / 13 - (y - 5) / 16, r);
  for (let x = 5; x <= 10; x++) b.pset(x, 5, RED[3]);                       // the cord round its neck
  for (const [x, y] of [[5, 2], [10, 2]]) b.pset(x, y, r[0]);                // the gathered mouth
  for (const [x, y, k] of [[7, 9, 5], [8, 9, 5], [6, 10, 4], [9, 10, 4], [6, 11, 3], [9, 11, 3], [7, 12, 3], [8, 12, 3], [7, 10, 5], [8, 10, 5], [7, 11, 4], [8, 11, 4]]) b.pset(x, y, GOLD[k]);
  return b;
}

function armor() {
  const mask = (x, y) => {
    if (y < 2 || y > 14) return false;
    if (y <= 4) return dx(x) <= 6.6 && dx(x) >= 2.2;                                   // the shoulders, the neck cut between them
    if (y <= 6) return dx(x) <= 6.6 && !(dx(x) > 4.6 && y === 6 && false);
    if (y <= 13) return dx(x) <= 4.6 - Math.max(0, y - 10) * 0.4;
    return dx(x) <= 2.6;
  };
  const r = IRON;
  const b = shaded(mask, (x, y) => 0.9 - dx(x) / 12 - (y - 2) / 22 + (y === 7 && dx(x) <= 4 ? -0.35 : 0), r);
  for (let y = 7; y <= 13; y++) b.pset(7, y, r[4]), b.pset(8, y, r[4]);                  // the ridge down the middle
  return b;
}

function flame() {
  const hw = (y) => {
    const t = (14 - y) / 13;                                              // 0 at the foot, 1 at the tip
    return 5.6 * Math.pow(Math.max(0, 1 - t), 0.75) * Math.min(1, Math.sqrt(t * 5 + 0.35));
  };
  const mask = (x, y) => y >= 1 && y <= 14 && dx(x) <= hw(y);
  return shaded(mask, (x, y) => {
    const t = (14 - y) / 13, core = 1 - dx(x) / Math.max(0.5, hw(y));
    return 0.3 + 0.55 * core * (1 - t * 0.55) + (t < 0.3 && core > 0.5 ? 0.15 : 0);
  }, EMBER);
}

function arrow() {
  const mask = (x, y) => (x >= 2 && x <= 9 && y >= 6 && y <= 9) || (x >= 8 && x <= 14 && Math.abs(y - 7.5) <= (14.4 - x) * 0.62);
  return shaded(mask, (x, y) => 0.66 - Math.abs(y - 7.5) / 9 + (x > 10 ? 0.06 : 0), EMBER);
}

function up() {
  const b = new P.Buf(S, S);
  for (const oy of [0, 5]) {
    for (let k = 0; k <= 6; k++) for (const sx of [-1, 1]) {
      const x = Math.round(7.5 + sx * (k + 0.5) - (sx > 0 ? 0 : 0)), y = 3 + oy + (6 - k) * 0 + k;
      const px = sx < 0 ? 7 - k : 8 + k;
      b.pset(px, 2 + oy + k, EMBER[5 - Math.min(4, Math.floor(oy / 3))]);
      b.pset(px, 3 + oy + k, EMBER[2]);
    }
  }
  return b;
}

function coin() {
  const m = (x, y) => Math.hypot(x - 7.5, y - 7.5) <= 6.4;
  const b = shaded(m, (x, y) => 0.95 - (Math.hypot(x - 7.5, y - 7.5) / 8) + (y < 8 ? 0.1 : -0.1), GOLD);
  for (const [x, y] of [[7, 5], [8, 5], [7, 6], [8, 6], [7, 7], [8, 7], [7, 8], [8, 8], [7, 9], [8, 9], [7, 10], [8, 10]]) b.pset(x, y, GOLD[2]);
  return b;
}

const ICONS = {};
TIERS.forEach((t, i) => {
  ICONS["gem_" + i] = gem(t, i);
  ICONS["socket_" + i] = socket(t, i);
});
Object.assign(ICONS, { anvil: anvil(), hammer: hammer(), ashes: ashes(), lock: lock(), bag: bag(), armor: armor(), flame: flame(), arrow: arrow(), up: up(), coin: coin() });

const mode = process.argv[2] || "preview";
if (mode === "preview") {
  const out = path.join(ROOT, "run/smith_icons_preview");
  fs.mkdirSync(out, { recursive: true });
  const names = Object.keys(ICONS).filter((n) => n !== "ashes");
  const frames = Array.from({ length: ASH_FRAMES }, (_, f) => ashesFrame(f));
  P.save(P.sheet([...names.map((n) => ({ buf: ICONS[n], label: n })), ...frames.map((b, f) => ({ buf: b, label: "ashes " + f }))], { cols: 8, scale: 6, gap: 6 }), path.join(out, "sheet.png"));
  const bg = frames.map((b) => { const o = new P.Buf(S, S); o.clear(P.col([17, 11, 8])); for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) { const v = b.get(x, y); if (v) o.pset(x, y, v); } return o; });
  fs.writeFileSync(path.join(out, "ashes.gif"), Buffer.from(P.gif(bg, { delay: 120, scale: 8 })));
  // the same icons at 1x on the screen's own colour, and at 2x, as the game will show them
  const strip = new P.Buf(names.length * 20 + 4, 44);
  strip.clear(P.col([17, 11, 8]));
  names.forEach((n, i) => {
    const b = ICONS[n];
    for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) {
      const v = b.get(x, y);
      if (v) { strip.pset(4 + i * 20 + x, 4 + y, v); strip.pset(4 + i * 20 + x, 24 + y, v); }
    }
  });
  P.save(strip.scaled(3), path.join(out, "strip.png"));
  console.log("preview in", out);
} else if (mode === "build") {
  const dir = path.join(ROOT, "src/main/resources/assets/groidcinematics/textures/gui/smith");
  fs.mkdirSync(dir, { recursive: true });
  for (const [n, b] of Object.entries(ICONS)) P.save(b, path.join(dir, n + ".png"));
  console.log("wrote", Object.keys(ICONS).length, "icons to", dir);
}
