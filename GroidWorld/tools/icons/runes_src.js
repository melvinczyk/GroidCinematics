"use strict";
/*
 * The original rune stones (tools/icons/source/*.png, the Hungry rune pack the delve already used): three blank stones and nine carved runes, each a different stone shape with
 * a glowing glyph. This takes them apart: the STONES (glyph pixels filled back in with the stone's own face colour, so the grey shading and bevel are the original art) and the
 * GLYPHS (the lit pixels). delve_runes.js recombines them: every boon and curse gets its own stone, glyph, orientation, colour and motion.
 */
const fs = require("fs");
const path = require("path");
const SKILL = process.env.CODIXEL || path.join(process.env.USERPROFILE || process.env.HOME, ".claude/skills/codixel/core/pixel.js");
const P = require(SKILL);
const SRC = path.join(__dirname, "source");

const RUNES = ["red", "orange", "yellow", "lime", "green", "blue", "navy", "purple", "pink"];
const BLANKS = ["normal1", "normal2", "normal3"];

function frameOf(buf, i) { return P.crop(buf, 0, 16 * i, 16, 16); }
const A = (c) => c >>> 24;
const chroma = (c) => { const [r, g, b] = P.unpack(c); return Math.max(r, g, b) - Math.min(r, g, b); };

function load() {
  const stones = [], glyphs = [];
  for (const n of BLANKS) stones.push({ name: n, buf: P.load(path.join(SRC, n + ".png")) });
  for (const n of RUNES) {
    const sheet = P.load(path.join(SRC, n + ".png"));
    const f4 = frameOf(sheet, 4), f0 = frameOf(sheet, 0);
    const mask = new Set();
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if (A(f4.px[y * 16 + x]) > 200 && chroma(f4.px[y * 16 + x]) > 60) mask.add(x + "," + y);
    // the stone: glyph pixels take the commonest grey among their solid neighbours
    const stone = new P.Buf(16, 16);
    for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const c = f4.px[y * 16 + x]; if (A(c) > 200) stone.px[y * 16 + x] = c; }
    const count = new Map();
    for (const k of mask) {
      const [x, y] = k.split(",").map(Number);
      for (const [dx, dy] of [[1, 0], [-1, 0], [0, 1], [0, -1], [1, 1], [-1, 1], [1, -1], [-1, -1]]) {
        const xx = x + dx, yy = y + dy;
        if (xx < 0 || yy < 0 || xx > 15 || yy > 15 || mask.has(xx + "," + yy)) continue;
        const c = f4.px[yy * 16 + xx];
        if (A(c) > 200 && chroma(c) < 20 && P.unpack(c)[0] > 40) count.set(c, (count.get(c) || 0) + 1);
      }
    }
    let face = 0, best = -1;
    for (const [c, k] of count) if (k > best) { best = k; face = c; }
    for (const k of mask) { const [x, y] = k.split(",").map(Number); stone.px[y * 16 + x] = face; }
    stones.push({ name: n, buf: stone, face });
    const px = [...mask].map((k) => k.split(",").map(Number));
    const minx = Math.min(...px.map((p) => p[0])), maxx = Math.max(...px.map((p) => p[0])), miny = Math.min(...px.map((p) => p[1])), maxy = Math.max(...px.map((p) => p[1]));
    glyphs.push({ name: n, px: px.map(([x, y]) => [x - minx, y - miny]), w: maxx - minx + 1, h: maxy - miny + 1, at: [minx, miny] });
  }
  for (const s of stones.slice(0, 3)) { s.face = s.buf.px[8 * 16 + 8]; }
  for (const s of stones) s.buf = grow(s.buf);
  return { stones, glyphs };
}

// one pixel more stone all round (the rune gets room to be read): the old black outline becomes the stone's own edge, a new outline goes outside it
function grow(buf) {
  const out = new P.Buf(16, 16), has = (x, y) => x >= 0 && y >= 0 && x < 16 && y < 16 && A(buf.px[y * 16 + x]) > 200;
  const isBlack = (c) => P.unpack(c).every((v) => v < 12);
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    if (has(x, y)) {
      let c = buf.px[y * 16 + x];
      if (isBlack(c)) {                                              // the old outline: take the colour of the stone inside it, a little darker below, lighter above
        let sum = [0, 0, 0], n = 0;
        for (const [dx, dy] of [[1, 0], [-1, 0], [0, 1], [0, -1], [1, 1], [-1, -1], [1, -1], [-1, 1]]) if (has(x + dx, y + dy) && !isBlack(buf.px[(y + dy) * 16 + x + dx])) { const q = P.unpack(buf.px[(y + dy) * 16 + x + dx]); sum = [sum[0] + q[0], sum[1] + q[1], sum[2] + q[2]]; n++; }
        c = n ? P.col([sum[0] / n * 0.82, sum[1] / n * 0.82, sum[2] / n * 0.82]) : c;
      }
      out.px[y * 16 + x] = c;
    }
  }
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    if (A(out.px[y * 16 + x])) continue;
    for (let j = -1; j <= 1; j++) for (let i = -1; i <= 1; i++) if (has(x + i, y + j)) { out.px[y * 16 + x] = P.rgb(0, 0, 0); }
  }
  return out;
}

// the face of a stone: the solid pixels whose colour is the face colour or lighter (not the outline or the dark underside); used to centre a glyph
function faceBox(stone) {
  const xs = [], ys = [];
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const c = stone.buf.px[y * 16 + x];
    if (A(c) > 200 && P.unpack(c)[0] > 100) { xs.push(x); ys.push(y); }
  }
  return { cx: (Math.min(...xs) + Math.max(...xs)) / 2, cy: (Math.min(...ys) + Math.max(...ys)) / 2 };
}

// a glyph in one of its eight orientations (4 turns x flip), as a list of [x, y] with 0,0 at its own top-left
function orient(g, k) {
  let px = g.px.map((p) => p.slice()), w = g.w, h = g.h;
  if (k & 4) px = px.map(([x, y]) => [w - 1 - x, y]);
  for (let i = 0; i < (k & 3); i++) { px = px.map(([x, y]) => [h - 1 - y, x]); [w, h] = [h, w]; }
  return { px, w, h };
}

module.exports = { P, load, faceBox, orient, RUNES, BLANKS, A, chroma };

if (require.main === module) {
  const out = path.join(__dirname, "../../run/icon_preview");
  fs.mkdirSync(out, { recursive: true });
  const { stones, glyphs } = load();
  const items = stones.map((s) => ({ buf: s.buf, label: s.name, scale: 8 }));
  P.save(P.sheet(items, { cols: 6, gap: 5, labelScale: 1 }), path.join(out, "src_stones.png"));
  const gl = [];
  glyphs.forEach((g) => { for (let k = 0; k < 8; k++) { const o = orient(g, k), b = new P.Buf(9, 9); o.px.forEach(([x, y]) => b.pset(x, y, P.rgb(255, 255, 255))); gl.push({ buf: b, label: g.name.slice(0, 3) + k, scale: 6 }); } });
  P.save(P.sheet(gl, { cols: 16, gap: 3, labelScale: 1 }), path.join(out, "src_glyphs.png"));
  console.log(glyphs.map((g) => g.name + " " + g.w + "x" + g.h + " " + g.px.length).join(", "));
}
