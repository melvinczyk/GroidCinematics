"use strict";
/* Writes the game files for the icons made by delve_icons.js: strips (16 x 16N) with .mcmeta, item models, and the manifest data/.../rune_icons.json. */
const fs = require("fs");
const path = require("path");

function build(items, frames, N) {
  const { P, ROOT, DATA } = require("./delve_runes");
  const TEX = path.join(ROOT, "src/main/resources/assets/groidcinematics/textures/item");
  const MOD = path.join(ROOT, "src/main/resources/assets/groidcinematics/models/item");
  // the school emblems (the Remembrance codex header and the old rune_<school> items)
  const emb = { edge: "might", guard: "ward", step: "swift", spark: "shock", mind: "mark", tide: "blood", curse: "desperate" };
  const all = items.map((it) => ({ name: "rune_" + it.id, it }));
  for (const s in emb) all.push({ name: "rune_" + s, it: { ...items.find((i) => i.school === s), id: "emblem_" + s, elem: emb[s], trig: "passive", pips: 0, flip: 0, shade: 1, stoneV: 0 } });
  for (const f of fs.readdirSync(TEX)) if (/^rune_(edge|guard|step|spark|mind|tide|curse)_[a-z]+\.png(\.mcmeta)?$/.test(f)) fs.unlinkSync(path.join(TEX, f));   // the old motif icons
  for (const f of fs.readdirSync(MOD)) if (/^rune_(edge|guard|step|spark|mind|tide|curse)_[a-z]+\.json$/.test(f)) fs.unlinkSync(path.join(MOD, f));
  for (const { name, it } of all) {
    const sheet = new P.Buf(16, 16 * N);
    frames(it).forEach((fr, i) => sheet.sprite(fr, 0, 16 * i));
    P.save(sheet, path.join(TEX, name + ".png"));
    fs.writeFileSync(path.join(TEX, name + ".png.mcmeta"), JSON.stringify({ animation: { frametime: 2 } }));
    fs.writeFileSync(path.join(MOD, name + ".json"), JSON.stringify({ parent: "item/generated", textures: { layer0: "groidcinematics:item/" + name } }, null, 2));
  }
  const boons = {}, curses = {};
  for (const it of items) (it.curse ? curses : boons)[it.src] = "rune_" + it.id;
  fs.writeFileSync(path.join(DATA, "rune_icons.json"), JSON.stringify({ _comment: "built by tools/icons/delve_icons.js", icons: all.map((a) => a.name).sort(), boons, curses }, null, 1));
  console.log("wrote", all.length, "icons");
}
module.exports = { build };
