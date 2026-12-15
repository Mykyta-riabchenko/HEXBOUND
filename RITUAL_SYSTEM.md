# Ritual System

Status: design contract for vertical-slice prototyping. GDD_HEXBOUND.md is authoritative. Numeric values marked DEFAULT are tuning starts, not locked balance.

## 1. Design goals and terms

Rituals are team actions whose payoff depends on legal participant positions and whose preparation offers opponents a visible response window. A ritual never bypasses BattleSimulation validation. The client may preview but cannot authorize a ritual.

- **Participant:** an allied living unit named in a ritual command.
- **Anchor:** board cell from which the recipe's geometry is evaluated.
- **Pattern:** a set of occupied cells plus any ordered relationships required by a recipe.
- **Commit:** accepted command that reserves the listed participants and begins preparation.
- **Resolution:** effect application after preparation completes without cancellation.
- **Quick ritual:** 2–3 participants; starts and resolves during one acting side's activation window by default, with a telegraph until the next opposing activation begins.
- **Advanced ritual:** 4–7 participants; commit consumes each participant's current activation and begins a telegraphed preparation state. It resolves at the start of the initiator's next activation window, provided it remains valid. This creates a full enemy response opportunity.

## 2. Reusable data schema

```yaml
id: ritual.ember_arc
name: Ember Arc
lore: Short localized description
participantCount: 2
participantTags: [fire, any]       # one slot per required tag; any is wildcard
pattern:
  type: line                       # adjacency|line|triangle|diamond|ring|star|custom
  ordered: true
  orientation: any                 # any|toward_enemy|q_axis|recipe-defined
  anchor: first                    # first|center|recipe-defined
  radius: 1
cost:
  perParticipant: { resource: heat, amount: 1 }
  team: { resource: none, amount: 0 }
preparation:
  windows: 1                       # 0 quick; 1 advanced default
  telegraph: [pattern, targetArea, effectSummary]
effect:
  target: enemy_units              # enemy_units|ally_units|cells|mixed
  shape: radius
  power: 12
  statuses: []
cooldown: { owner: initiator, rounds: 2 }
interruption:
  onParticipantDeath: cancel
  onParticipantDisplacement: cancel
  onControl: pause                  # pause|cancel|ignore, overridden by control policy
  onSilence: pause
counterplay: [break a participant's position, move out of target area]
```

Implementation must add stable IDs for tags/resources/effects and serialize pending ritual state (participants, anchor/pattern, target, costs paid, owner, remaining windows, recipe version) in BattleState and snapshots. Display names are localization only. Recipes are data, not UI rules.

## 3. Pattern geometry contract

Use axial q,r and distance `max(|dq|, |dr|, |dq+dr|)` from HEX_GRID_SPEC. Let the six shared directions be `D = {(1,0),(1,-1),(0,-1),(-1,0),(-1,1),(0,1)}`. Pattern tests use occupied unit cells, not pixels. Pattern cells must be distinct, in bounds, and contain exactly one eligible participant. No wraparound at board edges.

- **Adjacency:** each participant after the first is distance 1 from at least one earlier participant. A recipe may require a chain or all-pairs adjacency; specify which. Default recipe rule is connected set.
- **Line:** cells are `A + k*d` for one direction `d`; all listed participants lie on the same axial line. Ordered recipes require consecutive cells; otherwise gaps are permitted only if recipe says so.
- **Triangle:** three distinct non-collinear cells. Default equilateral unit triangle: pairwise distance 1; bigger templates specify side length explicitly.
- **Diamond:** four corners of an axial rhombus: `A`, `A+a*d`, `A+b*e`, `A+a*d+b*e`, where a,b are positive integers and d,e are adjacent directions. Default compact diamond uses a=b=1.
- **Ring:** all six neighbors around a center cell (6 participants), unless a recipe defines a partial ring. Ring center need not be occupied.
- **Star:** center plus six neighbor cells; default requires seven participants. The center participant is explicitly designated.
- **Custom:** finite offset list from anchor; offsets are authored in axial coordinates and normalized against the board, never authored in screen coordinates.

Pattern type alone does not determine legality. Recipes may additionally constrain class tags, facing/side, target area, range, line of sight, status, or unique participant roles. Include the required facts in the preview.

## 4. Costs, activation, and timing defaults

1. A ritual command must name recipe ID, participants, anchor, and target parameters. On validation failure, nothing is consumed and the acting unit remains eligible to issue a legal command.
2. All participants must be allied, alive, not exhausted, not already reserved, in the same battle, satisfy role/tag requirements, and have enough required resource. An individual may participate in at most one pending ritual.
3. On accepted commit, each participant pays its listed cost and spends its main action/activation for this round. There is no free movement inside a ritual. Costs are not refunded on interruption by default; recipe may explicitly set partial refund.
4. Quick ritual (2–3): resolves immediately after legal commit and preview confirmation. It can still be resisted/countered by normal defenses; opponents can react after the effect, not between commit and resolution. A recipe with a damaging telegraph must state its target before commit.
5. Advanced ritual (4–7): commit establishes pending state and telegraph. Each participant must remain alive, uncontrolled, and on its recorded cell until resolution. At the next own-side activation window, host revalidates and resolves before offering another friendly command. Opponents receive their regular intervening activations.
6. A control status that prevents a unit's action (Stunned/Frozen under status rules) at commit makes it ineligible. Control applied during preparation pauses the ritual for one activation window; a second such block, or being controlled at resolution, cancels it. Rooted alone does not interrupt. Silence interrupts only if recipe uses a silenced ability/tag, otherwise no effect.
7. On death, voluntary movement, knockback, pull, swap, or forced displacement of a participant, cancel pending advanced ritual immediately. If anchor/target becomes illegal, cancel. A participant cannot be moved by a normal ally command while reserved; hostile displacement can break the recipe.
8. Pending ritual resolution runs before that side's next unit activation, then releases reservations. Ritual cannot recursively trigger another ritual. Summons count only if recipe permits `summon` tag.
9. Win/loss and scenario checks run after each ritual effect batch. Simultaneous team wipe uses standard combat tie-break from COMBAT_RULES; ritual system does not decide the match result.

**DEFAULT frequency limiter:** an individual ritual recipe has cooldown; an advanced ritual also applies team lockout of 2 rounds after it resolves. At most one pending advanced ritual per team. This is a starting rule for TO TEST.

## 5. Preview, interruption, and authority

Before commit, preview lists recipe name/summary, exact participants, cost per participant, activation consumption, pattern cells, target cells/units, known legal/illegal reasons, cooldown and preparation duration. The commit button remains disabled if any check fails. For advanced rituals show telegraph to both sides, including full affected cells and effect category/power band; hidden information must not be used to mislead.

Host validation re-derives all facts from authoritative state: player ownership, current phase/sequence number, recipe version, participant count and uniqueness, living/available states, tags/resources, exact positions and pattern, bounds/occupancy, target legality, LOS/range, costs, cooldown/team lockout, and objective restrictions. Client-supplied result, damage, pattern truth, or target preview is never trusted. Host returns accepted/rejected with stable reason code and resulting state/event batch. Duplicate command sequence numbers are ignored. Snapshot includes pending ritual state so reconnect cannot replay a commit.

Stable rejection reasons: `wrong_phase`, `unknown_recipe`, `wrong_count`, `duplicate_participant`, `not_owned`, `dead_participant`, `participant_busy`, `participant_controlled`, `tag_mismatch`, `pattern_invalid`, `cell_out_of_bounds`, `target_invalid`, `insufficient_resource`, `cooldown`, `team_lockout`, `prep_pending`, `objective_forbids`, `sequence_duplicate`.

## 6. Interruption and counterplay matrix

| Event | Quick ritual | Advanced ritual | Default result |
|---|---|---|---|
| Invalid recipe/pattern/target at commit | Reject | Reject | No cost/action spent |
| Participant killed before commit | Reject | Reject | No cost/action spent |
| Participant killed after commit | N/A after immediate resolve | Cancel | Paid cost remains spent |
| Participant moved/displaced | N/A after immediate resolve | Cancel | Includes push, pull, swap, teleport |
| Participant rooted | Legal unless recipe says movement needed | Continues | Root does not break position |
| Participant stunned/frozen at commit | Reject | Reject | Cannot commit |
| Participant stunned/frozen during prep | N/A | Pause once; cancel if repeated or still controlled at resolution | Prevents control-lock free progress |
| Silence | Depends on recipe tag | Pause only if ritual is ability-dependent; otherwise continues | Recipe declares dependency |
| Target moves out after commit | Effect resolves on locked cells | Revalidate locked target area; empty cells remain empty | No homing unless recipe says tracking |
| Obstacle created in target | Effect revalidates LOS if relevant | Effect revalidates LOS if relevant | No damage through new blocker |
| Summon expires | Immediate resolution unaffected | Cancel if participant | Expiry counts as removal/death |
| Initiator disconnects | Host continues resolved effect | Pending ritual continues from snapshot | Disconnect policy follows LAN rules |
| Team defeated/objective ends | No further batch | Cancel pending, then conclude | Victory check takes precedence |

Counters must be legible before commitment: advanced telegraph, move out of marked cells, displace/control a participant, block LOS where relevant, use shields/resistance/cleanse, or threaten an exposed participant. Every recipe lists at least two applicable counters and one weakness.

## 7. Assumptions, dependencies, open questions

- **DEFAULT:** adjacent participants may be any connected set unless a recipe asks for a stricter pattern.
- **DEFAULT:** quick rituals are immediate; advanced rituals give opponents an intervening activation window.
- **DEFAULT:** costs are paid on commit and not refunded when interrupted; all participants spend their action.
- **TO TEST:** whether quick rituals should allow any reaction window in the future; current model preserves quickness while advanced recipes provide counterplay.
- **TO TEST:** team lockout and control pause limits.
- Depends on approved axial HexGrid contract, combat activation/status timing, class tags/resources, command/event schema, LAN host authority, and UI preview/telegraph contract.
- No GDD locked decision changed. Clarify whether recipes may ever reserve a unit across a round if its team has no remaining activation; current pending state does so until next friendly window.

## 8. Acceptance evidence and status

The authored contract provides shared coordinate math, stable command validation checklist/reason codes, data schema, timing, interruption rules, and 20 deterministic ritual scenarios in RITUAL_CATALOG.md. Prototype verification must show UI preview and host simulation agree for every case; no runtime evidence yet.

Status report: completed — system contract and catalog scenarios authored; files changed — RITUAL_SYSTEM.md, RITUAL_CATALOG.md; decisions made — defaults above; assumptions — section 7; blockers — depends on combat/grid/event contracts; tests/evidence — deterministic expected outcomes in catalog, not executed; next tasks — implement schema/validator and replay test; approvals needed — accept defaults or revise timing/cost/lockout after prototype.
