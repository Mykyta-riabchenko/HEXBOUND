# HEXBOUND Hex Grid Specification

Status: DEFAULT geometry specification for the prototype, aligned to GDD v1.1 §§6–7. Rules below are the shared authority for simulation, AI, UI previews, and LAN validation. Board presentation must never define coordinates.

## Coordinates and board

Use axial integer coordinates `(q,r)`, where `q` increases left-to-right across depth and `r` is the lateral row, 0 through 4. The standard board is the Cartesian set `q ∈ [0,9]`, `r ∈ [0,4]` (50 cells). A coordinate is on-board iff both bounds hold. No row staggering or screen-space parity is implied by these logical coordinates; renderer maps each logical coordinate to a center point using a single hex layout transform.

The six directions, in stable order (direction IDs 0–5), are `(1,0),(1,-1),(0,-1),(-1,0),(-1,1),(0,1)`. A neighbor is `p + direction[i]`; adjacency iff distance is 1. Axial distance is `max(|dq|, |dr|, |dq+dr|)`, equivalently `(|dq|+|dr|+|dq+dr|)/2`. All movement, range, AoE, LOS, and ritual geometry use this module.

## Sides, symmetry, depth zones

Side A deployment half is `q=0..4`; Side B is `q=5..9`. The center seam is between `q=4` and `q=5`; there is no center cell/column. Side A depth zones from its edge toward center: Support B `q=0`, Support A `q=1`, Midline B `q=2`, Midline A `q=3`, Frontline `q=4`. Side B is mirrored: Frontline `q=5`, Midline A `q=6`, Midline B `q=7`, Support A `q=8`, Support B `q=9`.

This explicitly reconciles GDD §6.1's grouped q ranges with §6.2's five named rows: every q-column is one depth row; in §6.1 the two Support and Midline rows are grouped. Zone is a recommendation/derived label, not a legality restriction. **DEFAULT:** reflection across the seam maps `(q,r)` to `(9-q,4-r)`; this yields a valid 180-degree axial rotation and preserves adjacency. Mirror symmetry describes gameplay layout; art may use any camera orientation that preserves cell centers.

## Occupancy and pathfinding

Each cell has terrain flags (walkable, blocks LOS) and zero or one blocking combatant. Normal units block movement and cannot share a cell. Nonblocking markers (e.g. trap aura) may coexist according to their own schema. Summons use unit occupancy unless their data explicitly declares nonblocking; turrets/structures block iff specified. A trap is a cell object and does not block by default. Scenario setup rejects out-of-bounds, duplicate blocking occupancy, and deployment outside the owning half.

Movement budget is integer movement points. A normal step costs 1; terrain may declare a positive integer cost. Enumerate reachable cells via Dijkstra, stopping at budget; destination must be reachable and traversable. Paths are shortest-cost paths. Equal-cost path tie-break: lexicographically smallest sequence of direction IDs (stable 0–5 expansion order). Occupants block path traversal and destination, including friendly units; passing requires an explicit ability flag and still cannot end on occupied cells. The mover's origin is treated as vacated during validation. Movement may cross the seam during battle; deployment may not.

Knockback/pull resolves one adjacent step at a time in the displacement direction, up to requested distance. At each step, stop before board edge, blocked terrain, or occupied cell; target remains in last legal cell. **DEFAULT collision:** blocked displacement does not deal extra damage or apply a secondary status unless ability data explicitly says so. Displacement cannot enter a cell with an occupant even when movement passing is allowed. Swap effects validate both final cells atomically or reject with no changes.

## Range, area, lines, and LOS

Range is inclusive axial distance: legal target cell has `minRange ≤ d ≤ maxRange`, with target type and LOS checked separately. Unit-target abilities require a live legal unit of declared relation/type. Cell-target abilities require an in-bounds cell. Self/ally/enemy targeting is explicit; dead units are not valid targets unless an ability says otherwise.

Supported shared shapes: single cell; radius (all cells distance ≤ n from center); ring (distance exactly n); line (a straight axial ray in one of six directions); and listed custom cell offsets. AoE clips to board bounds. A line attack selects one ray direction and cells up to its declared length; it stops at the first LOS-blocking terrain cell. Units do not block LOS by default, but may be declared LOS-blocking by scenario/ability. An attack can still hit a unit occupying a blocking cell before the ray stops beyond it only if the ability says unit-blocked LOS; default unit occupancy does not block. No cover/elevation modifier in v1.

LOS uses cube interpolation from source center to target center, sampling intermediate hexes with deterministic cube rounding. Ties in cube rounding resolve by correcting the coordinate with largest rounding error; exact ties resolve correction order q, then r, then s. Source and target cells are excluded from obstruction checks. **TO TEST:** validate rasterized lines against displayed previews at all board orientations; this deterministic tie rule is the prototype reference.

## Geometry edge conditions

Off-board cells are never created by AoE/path queries. Range and adjacency are coordinate-only. Board reflections preserve distance. A target occupied by a unit is not itself an obstruction for ordinary ranged LOS. Obstacles specify movement and LOS blocking independently. Any future variable board must provide an explicit cell set and deployment halves/zones; it may not infer them from rendering.

## Assumptions, open questions, dependencies

- **DEFAULT:** standard board has the exact 50 cells described above; five depth rows means five q-columns per side, not five r-rows.
- **TO TEST:** renderer's chosen pointy/flat-top orientation and physical cell size; these do not alter logical geometry.
- **TO TEST:** deterministic LOS cube rounding on visual board and mobile scale.
- Dependencies: `COMBAT_RULES.md` consumes these functions; class, ritual, AI, UI, and LAN schemas must call shared grid functions and use stable coordinates.

## Acceptance evidence

Geometry contract is unambiguous: exactly six directions, one distance formula, bounded 50-cell board, side split, depth-zone mapping, deterministic path tie-break and LOS tie-break. Test cases in `COMBAT_RULES.md` cover the expected results. UI previews must be compared cell-for-cell with simulation query outputs before implementation is accepted.
