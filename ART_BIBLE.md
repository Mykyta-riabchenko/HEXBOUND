# HEXBOUND Art Bible

**Status:** Direction contract for concept and vertical-slice work; final production pipeline is pending a Technical Lead comparison (GDD §18.4, DECISIONS A-08). The GDD remains authoritative.

## Visual promise

HEXBOUND is colorful anime fantasy with expressive faces, crisp ink contours, selective dramatic hatching, clean cel shadows, and readable tactical silhouettes. Manga is a reference for expressive faces, linework, hatching, and composition only. Do not copy its characters, panels, dialogue, costumes, or exact designs. Content remains teen-appropriate: no gore, sexualized underage characters, or explicit imagery.

### Owner-provided visual references

The supplied black-and-white manga pages reinforce these usable visual cues: expressive eye and brow shapes; asymmetrical facial acting; hair grouped into clear masses with fine directional strands; confident outer contours with variable interior line weight; cross-hatching concentrated in shadows; and close, cinematic framing for emotional story beats. Translate these cues into original HEXBOUND faces, fantasy clothing, armor, props, and settings. Do not reproduce the reference characters, contemporary salon setting, panel layouts, dialogue, poses, or signature design details. Story cut-ins may use monochrome ink treatment; playable character and environment assets remain full-color as required by the GDD.

At battle scale, the player should identify team, class role, selected/active state, threat, and major status before reading fine costume details. Presentation supports tactical decisions; VFX must leave board cells and target markers visible.

## Palette and information colors

- **World foundation:** warm parchment stone, deep blue-green shadows, muted slate, and controlled environmental color.
- **Allies:** cyan/blue-violet accents, supported by shield/chevron symbols and outline shape.
- **Enemies:** vermilion/crimson accents, supported by angular warning marks and outline shape.
- **Rituals:** violet for preparation/geometry; gold-white for committed release. Pattern glyphs and participant links carry meaning as well as color.
- **Danger:** red-orange fill with a hazard glyph or striped border; never color alone.
- **Selection:** bright double outline plus corner brackets and a pulsing edge. Avoid fills that hide terrain.
- Status icons use distinct silhouettes and labels/tooltips. Run color-blindness checks and grayscale checks.

Final RGB/hex swatches are **TO TEST** against the actual board background and low-brightness phone screens; do not treat these descriptive hues as production values.

## Line, shape, shading, and lighting

- Use a confident outer contour with thinner interior detail. Vary line weight for face, silhouette, gear, and magical accents.
- Reserve dense hatching for portrait close-ups, dramatic cut-ins, and large boss art. Battle models use sparse, high-contrast marks.
- Cel shading uses one clear shadow family and a restrained secondary bounce/rim light. Facial features remain legible at portrait and battle sizes.
- Materials separate by broad shape and highlight: steel has hard edges, cloth has grouped folds, leather has limited texture, magic has luminous cores with restrained bloom.
- Use key light motivated by the arena, readable team rim light, and contact shadows beneath units. Avoid heavy post-processing and colored fog over the grid.
- VFX use a readable start, path, impact, and end state; particles decay quickly. Telegraphs reserve stable screen space and persist long enough to inspect.

## Character proportions and silhouettes

Use heroic anime proportions with expressive faces and readable hands/weapons. Vary body shape, height, posture, hair mass, armor profile, and weapon outline across the roster. Avoid making every class a recolor of one base design. Test silhouettes as flat black shapes at the smallest phone battle scale.

### Vertical-slice design sheets

**Knight:** broad shield-forward profile, grounded stance, layered practical armor, cool steel with a warm cloth accent. Face reads calm resolve. Shield is a visual anchor, with clear front edge for intercept/block animation. Keep plume/cape detail out of the cell silhouette.

**Pyromancer:** narrow mobile profile, asymmetrical mantle, open casting arm, compact flame focus. Use ember orange and deep plum against dark neutral cloth. Flame shapes point outward and upward; idle flame does not obscure adjacent units. Face reads daring focus, not menace.

**Hunter:** balanced archer silhouette, visible bow/string arc, light layered travel gear, short mantle and a small companion shape that does not confuse unit occupancy. Use forest green, cream, and teal details. Marking shot has a distinct glyph/reticle so the Marked state reads independently of color.

Each sheet should show front/side/back, neutral/attack/defend expressions, weapon grip, battle-scale silhouette, team color variants, and class icon. This is specification, not final approved character art.

## Enemy test concepts

- **Rift Hound:** low four-point silhouette, long ears/spines, violet fissure markings; pounce tell curls body and lights the landing cell.
- **Ashbound Raider:** upright scavenger armor, broad hooked blade; attack tell pulls blade behind shoulder.
- **Glasswood Wisp:** floating leaf/crystal silhouette with bright core; area tell grows a ring on affected cells.
- **Archive Sentinel:** angular robe/armor and clockwork halo; line attack tell aligns halo and marks a straight path.
- **Cathedral Acolyte (elite):** tall folded mantle with lantern staff; summon/ritual tell raises visible sigils around cells.

Enemy concepts must visually match their faction/region and never reuse player silhouettes with only a palette swap.

## Five equipment families

- **Weapon:** biggest class/readability cue; silhouette and grip must remain visible during idle/attack.
- **Shield:** readable defensive identity; avoid covering face or target rings.
- **Hat:** compact head silhouette accent; no tiny protrusions as sole rarity signal.
- **Robe/Mantle:** class and origin color blocking; avoid long cloth trails that mask cell boundaries.
- **Accessory:** small bright focal ornament shown in hero detail and equipment UI; battle visibility is optional.

## Environments and VFX

Board tiles need a quiet value range behind units and overlays. Background scenery sits beyond the play surface with clear cell edges. Keep interaction-critical obstacles distinct from decoration. Vertical-slice arena may use the Ashen Marches: basalt, broken standards, ember seams, and muted sunset; board cells remain neutral enough for overlays.

Class VFX need stable shapes: shield arc (block), directional slash, compact projectile path, persistent burning tile, healing pulse, summon arrival, and ritual participant links. Ultimate/major rituals may briefly zoom or emphasize silhouettes only if action selection is locked and the full board effect remains legible. Never leave a full-screen flash that masks the resolved state.

## Production pipeline comparison (DECISIONS A-08)

| Criterion | 2.5D cel-shaded 3D | 2D skeletal sprites |
|---|---|---|
| Up-front cost | Higher: modeling, rigging, shaders, camera/light setup | Lower initial asset footprint if designs share a rig; custom redraws still cost |
| Readability | Consistent volume and rotations; risk of small faces/details at phone scale | Strong graphic control; risk of flat overlap and awkward rotations/perspective |
| Memory/runtime | Mesh/texture/shader budget; instancing can help; URP and overdraw must be profiled | Texture atlas and bone/mesh deformation budget; overdraw and atlas size must be profiled |
| Animation flexibility | Reusable rigs, 3D movement, weapon/camera changes; animation authoring pipeline required | Fast expressive 2D poses and reuse; severe angle changes need new art or cheats |
| Fit to hex tactics | True turn/facing and 3D board blocking; stable ground contact | Strong 2D composition, but cell depth/order and isometric perspective need careful sorting |

**Working recommendation for the spike:** evaluate 2.5D cel-shaded 3D first because the game has a 3D-like hex board, many directions, repeated animation states across a 10–12 class launch set, and camera scaling needs. This is not a pipeline approval. The Technical Lead and Art Director should build the same two-unit combat vignette in both approaches and compare production hours, minimum-device memory/frame time, silhouette readability at 16:9 phone size, and cost of eight-direction movement/attacks. If the 2D test wins those measures, adopt it. Record the decision in ADR/DECISIONS after review.

## Asset specifications and naming

Use stable IDs, lowercase snake_case, and semantic versions only for incompatible source changes. Suggested: `hb_{category}_{id}_{variant}_{state}_{size}.{ext}`.

| Category | Working spec | Naming example |
|---|---|---|
| UI/status/class/item icons | Square 1:1, vector source + raster export; verify at 24–48 dp; transparent background | `hb_icon_status_burning_v01.png` |
| Portrait | 4:5 crop with face-safe center; layered source where practical | `hb_portrait_class_knight_v01.png` |
| Full-body design | 2:3 reference sheet with front/side/back and callouts; layered source | `hb_concept_hero_knight_v01.psd` |
| 3D model (if selected) | Real-world scale documented; named materials; LODs, rig, and texture budget set by Technical Lead | `hb_model_enemy_rift_hound_v01.fbx` |
| 2D skeletal (if selected) | Layered source, pivot map, atlas and skeleton metadata; export scale tested in scene | `hb_sprite_hero_hunter_idle_v01.png` |
| VFX | Unity prefab/source with duration, bounds, sorting/layer, and gameplay-safe area | `hb_vfx_ritual_link_v01.prefab` |
| Animation | Named states: idle, move, attack, defend, hit, defeat, ultimate, ritual_join; locomotion and cancel rules documented | `hb_anim_class_pyromancer_attack_v01` |
| Environment | Separate gameplay tile/obstacle asset from decorative background; state collision/LOS flags | `hb_env_ashen_obstacle_wall_v01` |

Exact dimensions, texture compression, bone limits, polygon budgets, and import settings depend on pipeline/device spike and are **TO TEST**.

## Asset consistency review template

- Asset ID / version / owner / date:
- GDD section and class/region reference:
- Pipeline and source file:
- Silhouette readable at phone battle scale? Evidence:
- Palette/material/linework matches Art Bible? Evidence:
- Team/status meaning uses shape/icon as well as color?
- Does it obscure a cell, unit, telegraph, or target preview?
- Animation state and pivot/ground contact checked?
- Teen suitability and originality checked?
- Device/performance budget checked:
- Reviewer / pass, revise, or reject / action owner:

## Art QA checklist

- [ ] Full-color anime fantasy; linework and hatching are selective.
- [ ] No copied manga characters/panels/dialogue/exact designs.
- [ ] Content is age-appropriate and avoids graphic gore.
- [ ] Each class and enemy has a distinguishable flat silhouette.
- [ ] Unit feet, cell occupancy, and team identity remain clear at phone scale.
- [ ] Cell state, danger, selection, and status are not encoded by color alone.
- [ ] VFX/telegraphs preserve target and board visibility.
- [ ] Materials and values separate units from the arena in grayscale.
- [ ] Safe margins exist for localization and longer labels.
- [ ] Final pipeline/device budgets are checked after technical spike.

## Assumptions, dependencies, open questions, evidence

- Assumptions: GDD v1.1 art constraints and A-08 remain active; the owner-provided manga pages are style references only, interpreted through the original-design limits above.
- Dependencies: Tech Lead's same-vignette pipeline spike; approved combat cell scale/camera; class team final icon/animation needs; narrative team's faction/region naming.
- Open: choose pipeline after spike; lock exact palette swatches and target-device texture/animation budgets after actual screen captures and profiling.
- Acceptance evidence: compare flat silhouettes at minimum intended battle scale, inspect 16:9 and wider landscape captures, run grayscale/color-vision overlays, and verify VFX do not cover the critical board. No art assets or device tests were created in this specification pass.
