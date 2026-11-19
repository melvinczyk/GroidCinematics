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
const ELEMENT = {
  fire: [22, 0.95], shock: [54, 0.95], frost: [192, 0.85], poison: [96, 0.85], blood: [352, 0.88], ward: [214, 0.78], swift: [140, 0.78], might: [6, 0.82],
  crit: [318, 0.82], coin: [44, 0.92], thorn: [78, 0.62], vital: [336, 0.72], mark: [276, 0.72], mend: [164, 0.78], rhythm: [176, 0.7], desperate: [250, 0.7], arcane: [200, 0.5], void: [300, 0.6],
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
const GLYPH_OF = (e) => ELEMS.indexOf(e) % GL.length;

function assign(items) {
  const seen = new Set(), out = [];
  for (const it of items) {
    const d = describe(it, it.curse);
    const elem = d.element, trig = d.trig;
    let shade = 0, o = 0, si = 0, fl = 0, gi = GLYPH_OF(elem), key;
    for (let tries = 0; ; tries++) {
      const stone = SCHOOL_STONES[it.school][si];
      key = [stone, gi, o, elem, shade, fl].join("|");
      if (!seen.has(key)) break;
      const s = tries % 5;                                          // collide: orientation, stone, glyph, the stone turned over, colour shade
      if (s === 0) o = (o + 1) % 8; else if (s === 1) si = (si + 1) % 3; else if (s === 2) gi = (gi + 1) % GL.length; else if (s === 3) fl = 1 - fl; else shade = (shade + 1) % 3;
      if (tries > 400) throw new Error("no free look for " + it.id);
    }
    seen.add(key);
    out.push({ ...it, elem, trig, shade, fl, o, stone: SCHOOL_STONES[it.school][si], gi, phase: hash(it.id + "p") % N, dir: hash(it.id + "d") & 1, key });
  }
  return out;
}

// ---- colour and motion -------------------------------------------------------------------------------------------------------------------------
function glowRamp(elem, shade, curse) {
  const [h, s] = ELEMENT[elem];
  return P.hueRamp(5, { hue: h + (shade - 1) * 14, sat: Math.min(1, s + 0.05), light: curse ? [0.16, 0.74] : [0.24, 0.90], shift: 34 }).map(P.unpack);       // 0 deep .. 4 white-hot
}
const pulseOf = (it, t) => 0.5 + 0.5 * Math.sin(((t + it.phase / N) % 1) * 2 * Math.PI);

function tint(col, it) {                                   // the same lightness in the element's hue
  const [h, sat] = ELEMENT[it.elem], l = (col[0] + col[1] + col[2]) / 765;
  return P.hsl(h + (it.shade - 1) * 14, Math.min(0.62, sat * 0.62), Math.min(0.85, l * 1.05));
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

// ---- one frame ---------------------------------------------------------------------------------------------------------------------------------------
function frame(it, f) {
  const t = f / N, curse = it.school === "curse";
  const st = ST[stoneIdx(it.stone)], b = new P.Buf(16, 16), G = glowRamp(it.elem, it.shade, curse);
  const og = orient(GL[it.gi], it.o), fb = faceBox(st);
  const ox = Math.round(fb.cx - (og.w - 1) / 2), oy = Math.round(fb.cy - (og.h - 1) / 2);
  const gp = og.px.map(([x, y]) => [x + ox, y + oy]), on = new Map(gp.map(([x, y], i) => [x + "," + y, og.px[i]]));
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const c = st.buf.px[y * 16 + x];
    if (!(c >>> 24)) continue;
    let col = P.unpack(c);
    if (curse) col = [col[0] * 0.62, col[1] * 0.5, col[2] * 0.66];                                      // a darker, violet-cold stone
    col = P.mix(col, tint(col, it), curse ? 0.34 : 0.46);                                                // the stone takes a little of its element's colour (frost, ember, moss ...)
    let spill = 0, near = 9;                                                                            // the glow of the rune spills onto the stone near it
    for (const [gx, gy] of gp) { const dd = Math.hypot(gx - x, gy - y); near = Math.min(near, dd); if (dd < 2.4) spill += Math.exp(-dd * 1.25) * 0.28; }
    if (!on.has(x + "," + y) && near < 1.5) col = col.map((v) => v * 0.7);                              // the carved recess round the rune: darker, so the glyph stands out of it
    if (spill > 0 && !on.has(x + "," + y)) col = P.mix(col, G[2], Math.min(0.42, spill * (0.7 + 0.5 * pulseOf(it, t))));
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
  extras(it, b, f, t);
  if (it.fl) for (let y = 0; y < 16; y++) for (let x = 0; x < 8; x++) { const i = y * 16 + x, j = y * 16 + 15 - x, tmp = b.px[i]; b.px[i] = b.px[j]; b.px[j] = tmp; }   // the stone turned over: a mirrored cut
  return b;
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
