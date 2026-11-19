# Pixel art: use the Codixel skill

Every texture, icon, sprite, mob skin or pixel animation in this repo is made with the **`codixel` skill** (`~/.claude/skills/codixel`, invoke it with the Skill tool before you start). It writes art in code with `core/pixel.js`
(`P.hueRamp` hue-shifted ramps, `P.band` flat bands with a thin dither strip, `P.sheet`/`P.gif` previews), starts complex subjects from a reference image instead of imagination, and checks every step with the user.

Rules we add on top of it:
- **Preview first.** Show a frame sheet and a GIF (`GroidWorld/run/<name>_preview/`); write the game textures only after the user approves.
- **Icons are mirror-symmetric** (compute from `|x - 7.5|`; use the mirrored x for dither lookups) and each must be told apart at 16x16 by silhouette AND colour AND motion.
- Keep the generator in `tools/` (e.g. `tools/icons/delve_icons.js`, the delve boon/curse icons), never hand-edit the generated PNGs. Animations are `.png.mcmeta` strips.
- Mobs: new mobs reuse existing bodies (see `docs/MOB_ART.md`); use codixel for the texture and animation work, with a reference when the subject is complex.
