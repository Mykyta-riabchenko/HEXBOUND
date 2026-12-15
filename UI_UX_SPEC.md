# HEXBOUND UI/UX Specification

**Status:** Interaction and layout contract for landscape phone prototypes. GDD v1.1 §§17–18 and §24 remain authoritative. Measurements below are starting design tokens; validate on device.

## Layout principles

1. Keep the 5×10 board as the visual anchor during battle; no persistent panel may cover critical occupied, target, danger, or ritual cells.
2. Arrange information around the board, not over it. Use compact side rails and collapsible contextual cards; allow deliberate camera pan/zoom if the Technical Lead supports it.
3. State is redundant: color + shape/icon + text or animation for selection, status, danger, side, and ritual progress.
4. Provide preview before commit for movement, skill range/AoE, damage/effect, equipment changes, and ritual geometry/cost.
5. Touch targets: aim for 48 dp minimum, 56 dp for frequent battle actions; allow spacing, cancel, and undo-before-commit where the rule permits. Validate reachability in landscape.
6. Use safe insets from Android display cutouts/system bars; never anchor a critical control at a notch edge.
7. Design for English and Russian; strings expand without clipping. Avoid text baked into art.

## Responsive composition

**16:9 phone landscape:** board occupies the middle ~62–68% of width. A left rail holds back/menu, round/initiative; a right rail holds selected unit, actions, and contextual details. Footer holds event log and confirmation/cancel controls. In narrow widths, collapse noncritical log and use a drawer for secondary details. The board may scale uniformly but its cell hit areas must remain practical.

**Wider screens:** keep board at a readable scale rather than stretching cells; widen side rails, expose more initiative entries and event history, preserve touch targets. Anchor safe insets to physical edges and center the board in the remaining usable area.

**Vertical sizing:** use safe-area height and a flexible center board. Reserve top band for navigation/round context and bottom band for action/confirmation. At reduced height, hide secondary labels before shrinking board hit areas.

All ratios are starting targets, **TO TEST** with 16:9 low-end and wider notch devices. UI must support a camera/board readability check with 7v7 even if standard encounters use fewer units.

## Battle information hierarchy

- Round number and current phase; active side and unit; compact initiative queue with HP/status pips and stable selected highlight.
- Board cell overlays: movement, legal range, AoE, LOS failure, danger, obstacle/trap, ritual pattern. Overlay legend and distinct iconography available on demand.
- Selected unit card: name/class, HP, shield as a separate labeled bar/value, status icons with duration/source tooltip, resource and ultimate charge.
- Skill actions: Attack, Defense, Ultimate, Ritual, Guard; unavailable reason appears next to button. Show cooldown/charges/resource cost without requiring a second screen.
- Preview: target/cell, estimated damage and mitigation, status chance/conditions (if probabilistic), ally risk, and accepted/rejected state. Use outline patterns as well as color.
- Ritual: candidate participants, required tags, linked geometry, each participant's action/activation cost, preparation progress, interrupt windows, and counterplay hint. Preview geometry must come from the same validation contract as simulation/Host.
- Event log: concise “why” entries such as blocked by obstacle, shield absorbed damage, burn tick, or ritual interrupted. Adjustable speed and replay/event inspection can be later.
- Confirmation bar: confirm/cancel; cancel selection before command submission. No “end turn” control if an action/activation is still incomplete unless a legal skip exists.

## Battle flow wireframe

```text
┌ safe top ───────────────────────────────────────────────────────────┐
│ ‹  Round 03   ACTIVE: Knight      A ▸ Knight  Pyro  Hunter | B ▸ … │
├──────────────┬───────────────────────────────┬─────────────────────┤
│ Objectives   │                               │ Unit: Knight        │
│ [1] Defend   │         HEX BOARD              │ HP  █████  82/100  │
│              │     (50 logical cells)        │ Shield  12         │
│ Event log    │  selected • move • AoE •       │ statuses / resource│
│ [collapse]   │  danger • ritual outlines      │ Attack Defense ... │
├──────────────┴───────────────────────────────┴─────────────────────┤
│ Preview: Shield Bash → target / range / effect      [Cancel] [Go]  │
└ safe bottom ───────────────────────────────────────────────────────┘
```

On 16:9, objective/log text collapses first; board cell size and action hit targets retain priority. A selected-unit card may temporarily slide over the outside edge of the usable board but must not cover critical cells.

## Screen concepts / wireframes

### Roster
```text
┌ Back   Heroes  12/30                         Filter  Sort ┐
│ [portrait] [portrait] [portrait] [portrait] [portrait]   │
│ Name • origin • current class • level • availability     │
│ Selected hero summary                         [Details]  │
└──────────────────────────────────────────────────────────┘
```
Cards show silhouette/portrait, role icon, class, level, and selection state. Filter/sort by class, origin, role, and ready team. Selection uses checkmark plus outline, not only tint.

### Hero details
```text
┌ Back     Hero name / Origin              Class selector ┐
│ portrait / full-body │ Stats + passives                 │
│                      │ Attack Defense Ultimate Passive  │
│                      │ strengths / counters / depth     │
│ [Equipment] [Formation]                         [Done]  │
└─────────────────────────────────────────────────────────┘
```
Class selector shows available classes and confirms one class per battle. Clearly separate origin/base stats, class rules, and equipment modifiers.

### Equipment
```text
┌ Back  Hero   [Weapon] [Shield] [Hat] [Robe] [Accessory] ┐
│ hero preview         │ item list / filters               │
│                      │ stats + skill changes              │
│                      │ before → after                    │
│                 [Compare] [Equip] [Cancel]                │
└───────────────────────────────────────────────────────────┘
```
Selected slot persists while browsing. Show exact changed stats/ability text and source; no opaque power-score-only comparison.

### Formation / pre-battle
```text
┌ Back  Formation  Team 3/7                   Save preset ┐
│ Roster bench │ mini 5×10 hex board │ selected hero data │
│ ready / role │ zone labels + units │ legal cell/invalid │
│              │                     │ [class] [gear]     │
│                 [Start Battle] [Warnings]               │
└──────────────────────────────────────────────────────────┘
```
Only legal deployment cells accept placement. Show the five recommended depth zones as labels/markers; do not hard restrict class placement. Warn about duplicate/invalid cells and missing mandatory encounter requirements.

### Battle results
```text
┌ Victory / Defeat  objective result                         ┐
│ team outcome + short event highlights                      │
│ XP / gold / materials / optional objective rewards          │
│ [Battle report] [Retry] [Continue]                          │
└─────────────────────────────────────────────────────────────┘
```
No misleading reward animation before results are authoritative. Clearly show failed optional objectives and next available action.

### Campaign map
```text
┌ Chapters / region name                         Roster ▣ ┐
│ compact illustrated route with unlocked nodes            │
│ selected mission: objective, recommended team, rewards   │
│ [Replay] [Formation] [Start]                              │
└───────────────────────────────────────────────────────────┘
```
Map is navigable by touch; mission details remain legible and avoid long story text. Offline progress state is explicit.

### LAN lobby
```text
┌ Local Wi-Fi match                 version / connection ● ┐
│ Host: [Create Room]   Client: [Refresh] [Join]            │
│ room list / manual IP or code fallback                    │
│ Team A preview     map/rules       Team B preview          │
│ Ready status / version mismatch / reconnect state          │
│ [Ready] [Start]                                            │
└───────────────────────────────────────────────────────────┘
```
Expose local-network status and actionable discovery errors; never imply internet matchmaking. Disable start until host and client readiness/version checks pass.

## Interaction and accessibility

- Tap selects; a second tap confirms only when preview is shown. Long press opens contextual detail and must not be required for core actions.
- Provide clear back/cancel without cost until a command is submitted. If a legal command is irreversible, confirm and explain consequences.
- Tooltips have persistent text alternatives; icons are not the only label for uncommon statuses/actions.
- Text size scaling and high-contrast option; avoid motion-only meaning and allow reduced VFX/animation speed.
- Minimum touch target should be checked in effective dp after safe-area scaling, not nominal mockup size.
- Keep combat log, status icons, and telegraphs readable in grayscale and with common color-vision simulations.

## UI event contract

UI issues intent requests and renders state/events only; it never edits BattleState. At minimum the presentation layer needs:

- `BattleSnapshot`: phase/round, active side/unit, units/cells, initiative, objectives, resources/statuses, legal actions, and sequence/version.
- `PreviewRequest` / `PreviewResult`: action, target, movement path or ritual participants; legality, costs, affected cells/units, forecast effects, reason code.
- `CommandRequest` / `CommandResult`: stable command ID/sequence, accepted/rejected, reason, authoritative state version.
- `BattleEventBatch`: ordered events for movement, hit, block, status, heal, summon, ritual prepare/interrupt/resolve, objective and victory; presentation IDs are stable and rules-neutral.
- `UIState`: transient selection/tab/camera state only; cannot become rules authority.

Exact fields should align with Technical Lead's architecture and Combat/Ritual specs before implementation.

## Screen and asset checklist

Required screen concepts: roster, hero details, equipment, formation, battle, results, campaign map, LAN lobby. Required battle states: selected unit, initiative, HP/shield/status, range, AoE, danger, ritual pattern. See ART_BIBLE.md for proposed asset dimensions, names and the reusable consistency-review form.

## Assumptions, dependencies, open questions, evidence

- Assumptions: landscape Android is locked; 16:9 and wider safe-area layouts required; 3v3 greybox comes before 7v7 readability signoff.
- Dependencies: Combat/Ritual contracts for previews/reason codes; Technical Lead event/state schema; target/reference devices and selected render pipeline.
- Open: confirm reference devices/minimum Android; test whether phone can preserve board hit size and expose initiative in 7v7; validate final responsive breakpoints with art pipeline.
- Acceptance evidence: capture each screen at 16:9 and wider notched landscape; verify safe insets, board critical-cell visibility, and 48/56 dp targets; inspect every game state in grayscale and with color-vision simulation; verify preview against simulation/Host. No prototype or device tests were run in this specification pass.
