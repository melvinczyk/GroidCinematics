"use strict";
/*
 * Delve boon and curse icons, made from the ORIGINAL rune stones (tools/icons/source, taken apart by runes_src.js) with the Codixel core (docs/PIXEL_ART.md). Run from GroidWorld/:
 *     node tools/icons/delve_runes.js preview     -> run/icon_preview/ (sheets and GIF; nothing in the game)
 *     node tools/icons/delve_runes.js build       -> the game textures, models and rune_icons.json (only after the preview is approved)
 *
 * Every boon and curse keeps the carved-stone-with-a-glowing-rune look but has its OWN stone shape (by school), rune (one of 9 glyphs in 8 orientations), colour (by the element of
 * what it does: fire orange, frost cyan, poison lime, blood crimson ...) and motion (by school, with its own phase and direction). A check proves no two icons are identical.
 */
const fs = require("fs");
const path = require("path");
const { P, load: loadSrc, faceBox, orient } = require("./runes_src");
const ROOT = path.join(__dirname, "../..");
const DATA = path.join(ROOT, "src/main/resources/data/groidcinematics/memory/delve");
const N = 12;
const hash = (s) => { let h = 2166136261; for (const c of s) h = Math.imul(h ^ c.charCodeAt(0), 16777619); return (h >>> 0); };
const SRC = loadSrc();
const ST = SRC.stones, GL = SRC.glyphs;
const stoneIdx = (n) => ST.findIndex((s) => s.name === n);

// ---- what a boon does -> element (hue, saturation) and trigger --------------------------------------------------------------------------------
const ELEMENT = {          // hue, saturation: spaced round the wheel so no two elements read alike
  blood: [352, 1], might: [10, 1], fire: [28, 1], coin: [48, 1], shock: [62, 1], thorn: [80, 0.8], poison: [100, 1], swift: [130, 1], mend: [156, 0.9], rhythm: [176, 0.95],
  frost: [194, 1], ward: [216, 1], arcane: [238, 0.9], desperate: [258, 0.9], mark: [280, 1], void: [298, 0.75], crit: [318, 1], vital: [338, 0.85],
};
function describe(b, isCurse) {
  const fx = b.fx || [], tags = new Set();
  let trig = "passive";
  for (const f of fx) {
    const a = (f.attr || "").split(".").pop(), eff = (f.effect || "").split(":").pop(), act = f.act || "";
    if (f.t === "proc") trig = { hit: "hit", kill: "kill", hurt: "hurt", crit: "crit", room_start: "room", room_clear: "room" }[f.on] || trig;
    const e = { ignite: "fire", shock: "shock", chain: "shock", chill: "frost", poison: "poison", bleed: "blood", mark: "mark", heal: "mend", absorb: "ward", nova: "arcane", frag: "coin", burst: "fire" }[act];
    if (e) tags.add(e);
    if (f.t === "hit_fire" || f.t === "kill_burst") tags.add("fire");
    if (f.t === "hit_effect") tags.add(eff === "slowness" ? "frost" : eff === "poison" ? "poison" : "arcane");
    if (f.t === "hurt_effect") tags.add(eff === "resistance" || eff === "fire_resistance" ? "ward" : "swift");
    if (f.t === "crit" || f.t === "crit_burst" || f.t === "crit_effect") { tags.add("crit"); if (f.t !== "crit") trig = "crit"; }
    if (f.t === "first_strike" || f.t === "nth_hit") tags.add("rhythm");
    if (f.t === "lifesteal" || f.t === "kill_heal" || f.t === "elite_kill_heal" || f.t === "heal_mult") tags.add(f.t === "lifesteal" ? "blood" : "mend");
    if (f.t === "thorns" || f.t === "hurt_nova") tags.add("thorn");
    if (f.t === "mark") tags.add("mark");
    if (f.t === "frag_mult" || f.t === "spoils_mult") tags.add("coin");
    if (f.t === "kill_absorb") tags.add("ward");
    if (f.t === "low_health" || f.t === "no_heal") tags.add("desperate");
    if (f.t === "taken_mult") tags.add(isCurse ? "void" : "ward");
    if (f.t === "dmg") tags.add("might");
    if (f.t === "attr") tags.add({ attack_damage: "might", attack_speed: "swift", movement_speed: "swift", armor: "ward", max_health: "vital" }[a] || "arcane");
    if (["kill_heal", "kill_burst", "kill_absorb", "kill_effect", "elite_kill_heal"].includes(f.t)) trig = "kill";
    if (f.t === "hurt_effect" || f.t === "hurt_nova") trig = "hurt";
    if (f.t === "hit_effect" || f.t === "hit_fire") trig = "hit";
  }
  if (tags.size === 0) tags.add("arcane");
  const list = [...tags];
  return { trig, tags: list, element: list[0], second: list[1] || list[0] };
}

// ---- which stones a school wears, and which glyph an element prefers -----------------------------------------------------------------------
const SCHOOL_STONES = {
  edge: ["red", "yellow", "pink"], guard: ["normal1", "normal2", "orange"], step: ["green", "blue", "lime"], spark: ["yellow", "orange", "pink"],
  mind: ["purple", "navy", "normal3"], tide: ["lime", "blue", "normal3"], curse: ["navy", "purple", "red"],
};
const ELEMS = Object.keys(ELEMENT);
// ---- runes: built from a stave and carved branches in the style of the originals (angular 1px strokes, 7 x 9), so each boon has its own bigger glyph ------------------
const STAVE = [[[3, 0], [3, 1], [3, 2], [3, 3], [3, 4], [3, 5], [3, 6], [3, 7], [3, 8]], [[3, 0], [3, 1], [3, 2], [3, 3], [3, 4], [3, 5], [3, 6]], [[3, 2], [3, 3], [3, 4], [3, 5], [3, 6], [3, 7], [3, 8]],
  [[2, 1], [2, 2], [2, 3], [2, 4], [2, 5], [2, 6], [2, 7], [4, 1], [4, 2], [4, 3], [4, 4], [4, 5], [4, 6], [4, 7], [3, 4]]];
const TOP = [[], [[4, 0], [5, 1]], [[2, 0], [1, 1]], [[2, 1], [4, 1]], [[1, 0], [2, 0], [4, 0], [5, 0]], [[4, 0], [5, 0], [5, 1]], [[2, 0], [4, 0], [1, 1], [5, 1]], [[3, -1]]];
const MID = [[], [[4, 3], [5, 4]], [[2, 4], [1, 3]], [[2, 3], [1, 4], [4, 4], [5, 3]], [[4, 4], [5, 4], [6, 4]], [[0, 4], [1, 4], [2, 4], [4, 4], [5, 4], [6, 4]], [[4, 3], [5, 3], [5, 4], [5, 5]], [[2, 3], [1, 4], [2, 5]],
  [[4, 3], [5, 4], [4, 5]], [[1, 3], [1, 4], [1, 5], [2, 4]], [[5, 3], [5, 4], [5, 5], [4, 4]], [[2, 5], [1, 6], [4, 3], [5, 2]]];
const BOT = [[], [[4, 8], [5, 7]], [[2, 8], [1, 7]], [[2, 7], [4, 7]], [[1, 8], [2, 8], [4, 8], [5, 8]], [[4, 7], [5, 8]], [[2, 7], [1, 8], [4, 7], [5, 8]], [[4, 8], [5, 8], [6, 8]], [[0, 8], [1, 8], [2, 8]]];
function glyphOf(k) {
  const set = new Map();
  for (const part of [STAVE[k[0]], TOP[k[1]], MID[k[2]], BOT[k[3]]]) for (const [x, y] of part) set.set(x + "," + y, [x, y]);
  const px = [...set.values()], minx = Math.min(...px.map((p) => p[0])), maxx = Math.max(...px.map((p) => p[0])), miny = Math.min(...px.map((p) => p[1])), maxy = Math.max(...px.map((p) => p[1]));
  return { px: px.map(([x, y]) => [x - minx, y - miny]), w: maxx - minx + 1, h: maxy - miny + 1 };
}
const DECOR = ["none", "crack", "gem", "rivets", "crack2"];

function pickMat(it, elem) {                               // a stone colour that does not match the rune's hue (so the rune reads), from the item's hash
  const rh = ELEMENT[elem][0], order = [];
  for (let i = 0; i < MATERIALS.length; i++) order.push((hash(it.id + "m") + i) % MATERIALS.length);
  for (const m of order) { const [, h, sat] = MATERIALS[m]; const d = Math.abs(((h - rh + 540) % 360) - 180); if (!sat || d > 60) return m; }
  return 0;
}
function assign(items) {
  const seen = new Set(), out = [];
  for (const it of items) {
    const d = describe(it, it.curse);
    const elem = d.element, trig = d.trig, ei = ELEMS.indexOf(elem), sh = hash(it.school);
    let shade = 0, si = 0, fl = 0, dc = 0, mat = pickMat(it, elem);
    let k = [(ei + sh) % STAVE.length, 1 + (ei % (TOP.length - 1)), 1 + ((ei * 3 + (sh >>> 3)) % (MID.length - 1)), 0], key;
    for (let tries = 0; ; tries++) {
      const stone = SCHOOL_STONES[it.school][si];
      key = [stone, k.join("."), elem, shade, fl, dc, mat].join("|");
      if (!seen.has(key)) break;
      const s = tries % 7;                                          // collide: base of the rune, its top, the stone, the stone turned over, the decoration, the colour shade
      if (s === 0) k[3] = (k[3] + 1) % BOT.length; else if (s === 1) k[1] = (k[1] + 1) % TOP.length; else if (s === 2) si = (si + 1) % 3; else if (s === 3) fl = 1 - fl; else if (s === 4) dc = (dc + 1) % DECOR.length; else if (s === 5) mat = (mat + 1) % MATERIALS.length; else shade = (shade + 1) % 3;
      if (tries > 800) throw new Error("no free look for " + it.id);
    }
    seen.add(key);
    out.push({ ...it, elem, trig, shade, fl, mat, k: k.slice(), dc, stone: SCHOOL_STONES[it.school][si], phase: hash(it.id + "p") % N, dir: hash(it.id + "d") & 1, key });
  }
  return out;
}

// ---- colour and motion -------------------------------------------------------------------------------------------------------------------------
function glowRamp(elem, shade, curse) {
  const [h, s] = ELEMENT[elem];
  return P.hueRamp(5, { hue: h + (shade - 1) * 9, sat: Math.min(1, s), light: curse ? [0.22, 0.80] : [0.30, 0.92], shift: 18 }).map(P.unpack);       // 0 deep .. 4 white-hot
}
const pulseOf = (it, t) => 0.5 + 0.5 * Math.sin(((t + it.phase / N) % 1) * 2 * Math.PI);

const MATERIALS = [["slate", 0, 0, 1], ["sand", 38, 0.34, 1.1], ["moss", 96, 0.26, 1.0], ["iron", 212, 0.3, 1.0], ["clay", 10, 0.34, 1.0], ["basalt", 268, 0.22, 0.88], ["bone", 48, 0.16, 1.28], ["rust", 24, 0.4, 0.92]];
function material(col, mi) {                              // the stone's grey ramp recoloured: its own lightness, another hue
  const [, h, sat, lm] = MATERIALS[mi];
  if (!sat) return col;
  const l = Math.min(0.92, ((col[0] + col[1] + col[2]) / 765) * lm);
  return P.hsl(h, sat, l);
}
function tint(col, it) {                                   // the same lightness in the element's hue
  const [h, sat] = ELEMENT[it.elem], l = (col[0] + col[1] + col[2]) / 765;
  return P.hsl(h + (it.shade - 1) * 14, Math.min(0.62, sat * 0.62), Math.min(0.85, l * 1.05));
}
function stoneMotion(school, x, y, t, dir, ph) {       // 0..1 over the stone's lit face
  const tt = (t + ph / N) % 1, a = tt * 2 * Math.PI, sg = dir ? -1 : 1;
  switch (school) {
    case "edge": { const g = (sg > 0 ? x + y : 16 - x + y) - (tt * 36 - 4); return Math.abs(g) < 1.6 ? 1 : Math.abs(g) < 3 ? 0.4 : 0; }                    // a bright band cuts across the stone
    case "guard": { const g = y - tt * 22 + 4; return Math.abs(g) < 1.5 ? 0.8 : 0; }                                                                       // a shimmer sweeps down
    case "step": { const g = ((sg > 0 ? y : 16 - y) + tt * 16) % 5; return g < 1 ? 0.7 : 0; }                                                              // stripes climb
    case "spark": { const k = Math.floor(tt * 12); return k === 2 || k === 3 ? 0.7 : k === 7 ? 0.5 : 0; }                                                  // the whole stone flashes
    case "mind": { const r = Math.hypot(x - 7.5, y - 7.5), g = r - tt * 11; return Math.abs(g) < 1.3 ? 0.8 : 0; }                                         // a ring spreads from the middle
    case "tide": { const lvl = (sg > 0 ? 1 - tt : tt) * 20 - 2 + Math.sin(x * 0.9 + a) * 1.1; return y > lvl && y < lvl + 3 ? 0.6 : 0; }                    // a swell passes
    case "curse": return 0.0;
  }
  return 0;
}
function motion(school, gx, gy, w, h, t, dir, ph) {      // 0..1 extra light at a glyph pixel (gx, gy relative to the glyph, w x h its size)
  const tt = (t + ph / N) % 1, cx = (w - 1) / 2, cy = (h - 1) / 2, a = tt * 2 * Math.PI;
  const sgn = dir ? -1 : 1;
  switch (school) {
    case "edge": { const g = (sgn > 0 ? gx + gy : (w - gx) + gy) - (tt * (w + h + 4) - 2); return Math.abs(g) < 1.3 ? 1 : Math.abs(g) < 2.4 ? 0.5 : 0; }
    case "guard": { const k = 0.5 + 0.5 * Math.sin(a); return 0.15 + 0.55 * k; }
    case "step": { const ang = (Math.atan2(gy - cy, gx - cx) / (2 * Math.PI) + 0.5 + (sgn > 0 ? -tt : tt) + 2) % 1; return ang < 0.25 ? 1 - ang * 3 : 0; }
    case "spark": { const f = P.hash(Math.floor(gx / 2), Math.floor(gy / 2), Math.floor(tt * 6) * 3 + ph); return f < 0.3 ? 1 : f < 0.55 ? 0.4 : 0.1; }
    case "mind": { const r = Math.hypot(gx - cx, gy - cy), g = r - (sgn > 0 ? tt : 1 - tt) * (Math.hypot(w, h) * 0.7); return Math.abs(g) < 1.3 ? 1 : Math.abs(g) < 2.2 ? 0.45 : 0; }
    case "tide": { const lvl = (sgn > 0 ? 1 - tt : tt) * (h + 3) - 1.5 + 0.5 * Math.sin(gx * 1.4 + a); const e = gy - lvl; return Math.abs(e) < 1.1 ? 1 : e > 0 && e < 3 ? 0.45 : 0; }
    case "curse": { const k = 0.5 + 0.5 * Math.sin(a); return 0.1 + 0.6 * k * (0.5 + 0.5 * Math.sin(gx * 1.3 + gy + a)); }
  }
  return 0;
}


// ---- particles: what the ELEMENT does, drawn around and over the stone (so two boons of one school still move differently) -------------------------------
function particles(it, f, box, G) {
  const t = ((f / N) + it.phase / N) % 1, out = [], { x0, x1, y0, y1 } = box, w = x1 - x0 + 1, cx = (x0 + x1) / 2, cy = (y0 + y1) / 2;
  const W = [255, 255, 255], r = (k) => P.hash(it.phase, k, 3);
  const pt = (x, y, c) => out.push([Math.round(x), Math.round(y), c]);
  const rise = (k, from, to, c, drift) => { const u = (t * 1 + r(k)) % 1; pt(x0 + 1 + r(k + 9) * (w - 2) + Math.sin(u * 6.28) * drift, from + (to - from) * u, u > 0.8 ? G[2] : c); };
  switch (it.elem) {
    case "fire": rise(1, y0 + 2, y0 - 4, G[4], 1); rise(2, y0 + 3, y0 - 3, G[3], 1.5); break;                                                     // embers lift off the top
    case "frost": { const k = Math.floor(t * 3), sx = x0 + 2 + r(k) * (w - 4), sy = y0 + 2 + r(k + 5) * (y1 - y0 - 4), a = (t * 3) % 1; if (a < 0.7) { pt(sx, sy, W); if (a > 0.15 && a < 0.55) { pt(sx - 1, sy, G[3]); pt(sx + 1, sy, G[3]); pt(sx, sy - 1, G[3]); pt(sx, sy + 1, G[3]); } } break; }   // twinkling ice stars
    case "shock": { const k = Math.floor(t * 6); if (k % 2 === 0) { let x = x0 - 1 + r(k) * (w + 2), y = y0 - 2; for (let i = 0; i < 5; i++) { pt(x, y + i * 1.4, i % 2 ? W : G[4]); x += (r(k + i) - 0.5) * 3; } } break; }   // a jagged arc jumps over the stone
    case "poison": { for (const k of [1, 2]) { const u = (t + r(k)) % 1, x = x0 + 2 + r(k + 4) * (w - 4) + Math.sin(u * 9) * 0.8; pt(x, y1 - u * (y1 - y0 + 2), u > 0.85 ? W : G[3]); } break; }   // bubbles
    case "blood": { const u = (t * 1 + r(1)) % 1, x = x0 + 2 + r(2) * (w - 4); pt(x, y1 + u * 3 - 1, G[3]); pt(x, y1 + u * 3 - 2, G[2]); break; }   // a drip off the underside
    case "ward": { const n = 2 * (w + y1 - y0), u = Math.floor(t * n); for (let i = 0; i < 3; i++) { const q = (u + i) % n; pt(q < w ? x0 + q : q < w + (y1 - y0) ? x1 : q < 2 * w + (y1 - y0) ? x1 - (q - w - (y1 - y0)) : x0, q < w ? y0 : q < w + (y1 - y0) ? y0 + (q - w) : q < 2 * w + (y1 - y0) ? y1 : y1 - (q - 2 * w - (y1 - y0)), i === 2 ? W : G[3]); } break; }   // a light runs round the rim
    case "swift": { for (const k of [0, 1, 2]) { const u = (t * 2 + r(k)) % 1, y = y0 + 2 + k * ((y1 - y0 - 3) / 2); pt(x0 - 1 + (1 - u) * 3, y, u < 0.5 ? G[3] : G[2]); pt(x0 - 2 + (1 - u) * 3, y, G[1]); } break; }   // speed lines
    case "might": { const k = Math.floor(t * 4); if (k % 2 === 0) { for (const [dx, dy] of [[-1, -1], [1, -1], [-1, 1], [1, 1]]) pt(cx + dx * (w / 2 + 0.6), cy + dy * ((y1 - y0) / 2 + 0.6), G[4]); } break; }     // impact ticks at the corners
    case "crit": { const k = Math.floor(t * 3), a = (t * 3) % 1, sx = x1 - 1 + (k % 2) * -((w) - 3), sy = y0 + 1; if (a < 0.8) { pt(sx, sy, W); if (a > 0.1 && a < 0.6) { pt(sx - 1, sy, G[4]); pt(sx + 1, sy, G[4]); pt(sx, sy - 1, G[4]); pt(sx, sy + 1, G[4]); } } break; }   // a star glints on a corner
    case "coin": { const d = Math.floor(t * (w + y1 - y0)); pt(x0 + Math.min(d, w - 1), y0 + Math.max(0, d - w + 1), W); pt(x0 + Math.min(d, w - 1) - 1, y0 + Math.max(0, d - w + 1) + 1, G[4]); break; }   // a glint travels the face
    case "thorn": { for (const sx of [x0 + 1, x1 - 1, cx]) { const a = Math.abs(Math.sin((t + r(sx)) * 3.14)); pt(sx, y0 - Math.round(a * 2), G[3]); } break; }     // spikes grow and shrink on the top
    case "vital": { const beat = Math.max(0, Math.sin(t * 12.56)); if (beat > 0.5) { pt(cx, y0 - 1, G[4]); pt(cx - 1, y0, G[3]); pt(cx + 1, y0, G[3]); } break; }   // a double heartbeat
    case "mark": { const k = Math.floor(t * 6); if (k % 3 === 0) for (const dx of [-2, 2]) pt(cx + dx, y0 - 1, G[4]); else if (k % 3 === 1) pt(cx, y0 - 1, W); break; }   // a blinking eye
    case "mend": { for (const k of [1, 2]) { const u = (t + r(k)) % 1, x = x0 + 2 + r(k + 3) * (w - 4), y = y1 - u * (y1 - y0); pt(x, y, G[4]); pt(x - 1, y, G[3]); pt(x + 1, y, G[3]); pt(x, y - 1, G[3]); pt(x, y + 1, G[3]); } break; }   // little plus signs rise
    case "rhythm": { const k = Math.floor(t * 4); for (let i = 0; i < 4; i++) pt(cx - 4.5 + i * 3, y1 + 1, i === k ? W : G[1]); break; }   // four ticks count under the stone
    case "desperate": { const k = Math.floor(t * 12); if (P.hash(k, it.phase, 1) < 0.35) for (const dx of [-2, 0, 2]) pt(cx + dx, y0 - 1, G[3]); break; }   // sputtering sparks
    case "arcane": { const a = t * 6.28; for (let i = 0; i < 2; i++) { const q = a + i * 3.14; pt(cx + Math.cos(q) * (w / 2 + 1), cy + Math.sin(q) * ((y1 - y0) / 2 + 1), i ? W : G[4]); } break; }   // two lights orbit
    case "void": { const a = t * 6.28; for (let i = 0; i < 3; i++) { const q = a * 1.5 + i * 2.1, rr = (w / 2 + 2) * (1 - ((t + i / 3) % 1) * 0.7); pt(cx + Math.cos(q) * rr, cy + Math.sin(q) * rr, G[i]); } break; }   // dark motes spiral in
  }
  return out;
}

// ---- one frame ---------------------------------------------------------------------------------------------------------------------------------------
function frame(it, f) {
  const t = f / N, curse = it.school === "curse";
  const st = ST[stoneIdx(it.stone)], b = new P.Buf(16, 16), G = glowRamp(it.elem, it.shade, curse);
  const og = glyphOf(it.k), fb = faceBox(st);
  const ox = Math.round(fb.cx - (og.w - 1) / 2), oy = Math.round(fb.cy - (og.h - 1) / 2);
  const gp = og.px.map(([x, y]) => [x + ox, y + oy]), on = new Map(gp.map(([x, y], i) => [x + "," + y, og.px[i]]));
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const c = st.buf.px[y * 16 + x];
    if (!(c >>> 24)) continue;
    let col = P.unpack(c);
    if (curse) col = [col[0] * 0.62, col[1] * 0.5, col[2] * 0.66];                                      // a darker, violet-cold stone
    if (!curse) col = material(col, it.mat);                                                          // the stone's own colour: slate, sand, moss, iron, clay ...
    { const l = (col[0] + col[1] + col[2]) / 3; if (l > 90) { const m = stoneMotion(it.school, x, y, t, it.dir, it.phase); if (m > 0) col = P.mix(col, [255, 255, 255], m * 0.34); } }   // the whole stone takes the school's motion
    let near = 9;
    for (const [gx, gy] of gp) near = Math.min(near, Math.hypot(gx - x, gy - y));
    if (!on.has(x + "," + y) && near < 1.3) col = col.map((v) => v * 0.74);                             // the carved recess round the rune: darker, so the rune stands out of it (no colour glow)
    b.pset(x, y, P.col(col));
  }
  // the rune: lit inside its recess (light from above: the top edge brighter, the underside dimmer), animated per school
  for (const [x, y] of gp) {
    const g = on.get(x + "," + y);
    const up = on.has(x + "," + (y - 1)), dn = on.has(x + "," + (y + 1));
    const k = !up ? 3 : 2;                                                                             // the top edge of a stroke catches the light
    const m = motion(it.school, g[0], g[1], og.w, og.h, t, it.dir, it.phase);
    b.pset(x, y, P.col(P.mix(G[k], G[4], Math.min(1, m * 0.9))));                                     // the motion brightens along the ramp, towards white-hot
  }
  for (const [x, y] of gp) if (!on.has(x + "," + (y + 1))) { const c = b.px[(y + 1) * 16 + x]; if (c >>> 24) b.pset(x, y + 1, P.col(P.mix(P.unpack(c), [0, 0, 0], 0.4))); }   // a dark lip: it is cut in
  decorate(it, b, st, fb, G, t);
  extras(it, b, f, t);
  const box = (() => { let x0 = 16, x1 = 0, y0 = 16, y1 = 0; for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if (st.buf.px[y * 16 + x] >>> 24) { x0 = Math.min(x0, x); x1 = Math.max(x1, x); y0 = Math.min(y0, y); y1 = Math.max(y1, y); } return { x0, x1, y0, y1 }; })();
  for (const [x, y, c] of particles(it, f, box, G)) if (x >= 0 && x < 16 && y >= 0 && y < 16) b.pset(x, y, P.col(c));
  if (it.fl) for (let y = 0; y < 16; y++) for (let x = 0; x < 8; x++) { const i = y * 16 + x, j = y * 16 + 15 - x, tmp = b.px[i]; b.px[i] = b.px[j]; b.px[j] = tmp; }   // the stone turned over: a mirrored cut
  return b;
}
function decorate(it, b, st, fb, G, t) {                 // cracks, a set gem or rivets: the stone's own marks, so two stones of one shape differ
  const face = (x, y) => { const c = b.px[y * 16 + x]; return (c >>> 24) && P.unpack(c)[0] > 60; };
  const x0 = Math.floor(fb.cx - 3), y0 = Math.floor(fb.cy - 4), d = DECOR[it.dc], h = hash(it.id);
  if (d === "crack" || d === "crack2") { let x = x0 + 1 + (h % 3), y = y0; for (let i = 0; i < 6; i++) { if (face(x, y + i)) b.pset(x, y + i, P.col(P.mix(P.unpack(b.px[(y + i) * 16 + x]), [0, 0, 0], 0.5))); x += (i % 2 ? 0 : (d === "crack" ? 1 : -1)); } }
  if (d === "gem") { const gx = x0 + 6 - (h & 1) * 5, gy = y0 - 1; for (const [dx, dy, k] of [[0, 0, 2], [1, 0, 3], [0, 1, 1], [1, 1, 2]]) if (face(gx + dx, gy + dy)) b.pset(gx + dx, gy + dy, P.col(G[k])); if (face(gx, gy)) b.pset(gx, gy, P.col([255, 255, 255])); }
  if (d === "rivets") for (const [dx, dy] of [[0, 0], [7, 9]]) if (face(x0 + dx, y0 + dy)) b.pset(x0 + dx, y0 + dy, P.col(P.mix(P.unpack(b.px[(y0 + dy) * 16 + x0 + dx]), [255, 255, 255], 0.5)));
}
function extras(it, b, f, t) {
  const edge = [];
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const c = b.px[y * 16 + x]; if ((c >>> 24) && P.unpack(c)[0] > 110 && !(b.px[(y - 1) * 16 + x] >>> 24)) edge.push([x, y]); }   // the stone's lit top edge
  const G = glowRamp(it.elem, it.shade, it.school === "curse"), k = Math.floor(((t + it.phase / N) % 1) * Math.max(1, edge.length));
  const at = (i) => edge.length ? edge[((it.dir ? edge.length - 1 - i : i) + edge.length * 4) % edge.length] : null;
  let p;
  if (it.school === "spark" && edge.length) { p = edge[(hash(it.id) + f * 5) % edge.length]; if (p) b.pset(p[0], p[1], P.col([255, 255, 220])); }
  if (it.school === "edge" && (p = at(k))) b.pset(p[0], p[1], P.col([255, 255, 255]));
  if (it.school === "step" && (p = at(k))) b.pset(p[0], p[1], P.col(G[3]));
  if ((it.school === "tide" || it.school === "mind") && edge.length) { p = edge[(Math.floor(((t * 2 + it.phase / N) % 1) * edge.length)) % edge.length]; b.pset(p[0], p[1], P.col(G[3])); }
  if (it.school === "curse") { const wy = 14 - Math.floor(((t + it.phase / N) % 1) * 12); for (let x = 0; x < 16; x++) { const c = b.px[wy * 16 + x]; if ((c >>> 24) && P.unpack(c)[0] < 120 && P.hash(x, wy, it.phase) < 0.1) b.pset(x, wy, P.col(G[3])); } }
}
const frames = (it) => Array.from({ length: N }, (_, f) => frame(it, f));

function loadItems() {
  const d = JSON.parse(fs.readFileSync(path.join(DATA, "boons.json"), "utf8"));
  const items = [];
  for (const b of d.boons) items.push({ id: "b_" + b.id, src: b.id, school: b.family.toLowerCase(), fx: b.fx, name: b.name, curse: false });
  for (const c of d.curses) items.push({ id: "c_" + c.id, src: c.id, school: "curse", fx: c.fx, name: c.name, curse: true });
  return assign(items);
}

module.exports = { P, frames, frame, loadItems, N, ROOT, DATA };

if (require.main === module) {
  const mode = process.argv[2] || "preview";
  const items = loadItems();
  const sig = new Map();
  for (const it of items) { const k = [0, 4, 8].map((f) => Array.from(frame(it, f).px).join(",")).join("/"); if (sig.has(k)) console.log("IDENTICAL", it.id, sig.get(k)); sig.set(k, it.id); }
  console.log(items.length, "icons");
  if (mode === "preview") {
    const out = path.join(ROOT, "run/icon_preview");
    fs.mkdirSync(out, { recursive: true });
    for (const s of ["edge", "guard", "step", "spark", "mind", "tide", "curse"]) {
      const list = items.filter((i) => i.school === s);
      P.save(P.sheet(list.map((it) => ({ buf: frame(it, 3), label: it.src.slice(0, 11), scale: 5 })), { cols: 9, gap: 4, labelScale: 1 }), path.join(out, "sheet_" + s + ".png"));
    }
    const demo = ["edge", "guard", "step", "spark", "mind", "tide", "curse"].map((s) => items.find((i) => i.school === s)), rows = [];
    for (const it of demo) for (const f of [0, 2, 4, 6, 8, 10]) rows.push({ buf: frame(it, f), label: it.school + f, scale: 6 });
    P.save(P.sheet(rows, { cols: 6, gap: 4, labelScale: 1 }), path.join(out, "motion.png"));
    const g = [];
    for (let f = 0; f < N; f++) { const c = new P.Buf(18 * demo.length + 2, 20); c.clear([30, 30, 36]); demo.forEach((it, i) => c.sprite(frame(it, f), 2 + i * 18, 2)); g.push(c); }
    fs.writeFileSync(path.join(out, "motion.gif"), Buffer.from(P.gif(g, { delay: 80, scale: 10 })));
  }
  if (mode === "build") require("./build_game").build(items, frames, N);
}
