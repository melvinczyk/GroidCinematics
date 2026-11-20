// Vissiyah's Wing Cyclone: a fire tornado, built in code with codixel (docs/PIXEL_ART.md). Preview: node tools/vfx_art/fire_cyclone.js
// A funnel (narrow at the ground, wide at the top), twisted by diagonal bands that wind up it, a hot core, torn smoky edges, embers orbiting it.
const P = require(process.env.HOME + "/.claude/skills/codixel/core/pixel.js");
const W = 44, H = 60, T = 24, FRAMES = 24;
const ramp = P.hueRamp(5, { hue: 12, shift: 38, sat: 0.9, satDrop: 0.2, light: [0.1, 0.82] });          // deep ember red -> orange -> pale yellow
const pal = ramp.map((c) => (Array.isArray(c) ? c : c));
const toRgb = (c) => (typeof c === "number" ? P.unpack(c).slice(0, 3) : c);
const rgb = ramp.map(toRgb), colr = rgb.map(P.col);

function funnel(h) { if (h < 0) return 0; const w = 0.12 + 0.88 * Math.pow(Math.min(h, 1), 1.25); return h > 0.86 ? w * Math.sqrt(Math.max(0, 1 - Math.pow((h - 0.86) / 0.18, 2))) : w; }     // half-width fraction at height h (0 ground .. 1 top)

function drawFrame(f) {
  const t = f, b = new P.Buf(W, H), cx = W / 2, ground = H - 3, ht = H - 7, wmax = 18, rnd = P.rng(5);
  for (let y = 0; y < H; y++) {
    const h = (ground - y) / ht;
    if (h < -0.03 || h > 1.04) continue;
    const hw = wmax * funnel(h);
    const sway = Math.sin(((t / T) * 2 + h * 1.1) * Math.PI) * 2 * h * h;
    for (let x = 0; x < W; x++) {
      const nz = P.loopNoise(x * 0.16, y * 0.12, t, T, 0.5, 3, 11), nz2 = P.loopNoise(x * 0.3 + 30, y * 0.22, t, T, 0.8, 2, 17);
      const ex = x - cx - sway + (nz - 0.5) * 4 * h;                       // edge torn sideways more toward the top
      const dx = ex / Math.max(hw, 1);
      if (Math.abs(dx) > 1 + (nz2 - 0.5) * 0.25) continue;
      // bands wind up the funnel: a screw, seen as diagonals that move up and around with time
      const sw = Math.sin(Math.asin(P.clamp(dx, -0.999, 0.999)) * 2 + h * 11 - (t / T) * Math.PI * 2 * 2), screw = P.clamp(sw * 3 + 0.2, -1, 1) * 0.5 + 0.5;   // ribbons wound around a cylinder
      const front = Math.cos(dx * Math.PI * 0.5);                          // the lit face of the cylinder, bright in the middle
      let v = 0.34 + 0.22 * front + 0.46 * screw * (0.5 + 0.5 * front) + (nz - 0.5) * 0.22 - 0.22 * h - 0.14 * dx * dx;
      v += Math.max(0, 0.10 - Math.abs(h - 0.04)) * 1.6;                   // hot base where it touches the ground
      if (v < 0.2) continue;
      const k = P.clamp((v - 0.15) * 1.3, 0, 0.999) * ramp.length;
      b.pset(x, y, colr[Math.min(ramp.length - 1, Math.floor(k))]);   // flat bands, no dither
    }
  }
  // embers orbiting it (a few, a whole number of turns per loop)
  for (let i = 0; i < 5; i++) {
    const ph = (i / 5) + (t / T) * (i % 2 ? 1 : -1) * 2, a = ph * Math.PI * 2, h = ((i * 0.37 + (t / T) * 0.6) % 1);
    const r = wmax * funnel(h) * 1.08, ex = cx + Math.sin(a) * r, ey = ground - h * ht;
    if (Math.cos(a) > -0.2) b.pset(Math.round(ex), Math.round(ey), colr[4 - (i % 2)]);
  }
  return P.selout(b, colr[1], colr[0]);
}

const frames = [];
for (let f = 0; f < FRAMES; f++) frames.push(drawFrame(f));
const dir = __dirname + "/../../run/fire_cyclone_preview/";
const sheet = P.sheet([0, 4, 8, 12, 16, 20].map((i) => ({ buf: frames[i], label: "F" + i })), { cols: 6, scale: 5, gap: 4 });
P.save(sheet, dir + "sheet.png");
require("fs").writeFileSync(dir + "cyclone.gif", P.gif(frames.map((fr) => P.scaled ? fr : fr), { delay: 60, scale: 5 }));
// the game strip: 24 frames stacked (an animated texture, .png.mcmeta), unlit tones read as glow
P.save(P.pack(frames, { cols: 1, pad: 0 }), dir + "frame_strip.png");
console.log("ok", dir);
