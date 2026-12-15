# Ritual Catalog

Status: candidate recipes for prototyping. Values are **DEFAULT**, not balance-locked. All are validated and resolved by BattleSimulation/Host. Coordinates use the shared axial contract in RITUAL_SYSTEM.md and GDD §6. No class fantasy or locked scope is changed.

## Catalog conventions

- Costs are per named participant. `1 Rune` etc. are provisional class resource labels; the class schema must map tags/resources to stable IDs.
- Damage/heal/shield are provisional level-1 points. AoE radius is axial distance. Attacks require normal legal target/LOS checks.
- `q+` means toward enemy only as a deployment-facing hint; it never replaces actual axial geometry.
- Every listed ritual consumes participants' actions on commit. Quick effects resolve immediately; advanced rituals telegraph until next friendly window and give the enemy a response window.
- Counts cover all integers from 2 through 7.

## Quick rituals (2–3 participants)

### R01 — Ember Arc (2; quick)
- **Tags/pattern:** one fire, one any; adjacent pair, ordered from caster to target lane.
- **Cost/effect:** each pays 1 Heat; choose one enemy within 4 of either participant and LOS from first participant; deal 16 fire damage, apply Burning 1 round. If participants are Knight/Pyromancer? no required classes; fire tag is enough.
- **Weakness/counters:** single target and short range. Counter with Shielded/fire resistance or break LOS before commitment. No guaranteed kill: capped to 20% max HP per target through ritual damage cap.

### R02 — Hunter's Crossmark (2; quick)
- **Tags/pattern:** one Hunter/Ranger tag, one any; line of 2 cells, consecutive; designated target must be Marked and in participant's range.
- **Cost/effect:** each pays 1 Focus/appropriate resource; deal 12 physical damage and refresh Marked for 1 round. No bonus critical.
- **Weakness/counters:** needs prior Mark and line. Counter by cleansing Mark or occupying/blocking line; armor reduces damage.

### R03 — Bulwark Oath (3; quick)
- **Tags/pattern:** one protector, two any; equilateral triangle, side 1.
- **Cost/effect:** each pays 1 Resolve/appropriate resource; choose up to 3 allies within 2 of triangle center, grant 14 shield through next round.
- **Weakness/counters:** no damage/control; shield expires. Counter with shield-break/strip or force the team to split before commit; shield cap prevents stacking above 25% max HP.

### R04 — Verdant Snare (3; quick)
- **Tags/pattern:** one nature, one hunter/trapper, one any; connected adjacency.
- **Cost/effect:** nature pays 1 Nature, hunter pays 1 Focus, third pays 1 available class resource; target one cell within 4 of anchor, root first enemy entering it until its next activation (max one trigger, one round).
- **Weakness/counters:** cell trap is visible and avoidable; counter by walking around, ranged attack to clear, or cleanse Rooted. Cannot trigger on a boss for more than 1 activation.

## Advanced rituals (4–7 participants)

### R05 — Cinderwheel (4; advanced)
- **Tags/pattern:** at least one fire, three any; compact diamond plus occupied center? pattern is four diamond corners, center is anchor and need not be occupied.
- **Cost/effect:** each pays 1 resource; select 3-cell radius-1 cluster within 4 of center; deal 18 fire damage to enemies and leave Burning cells for 1 round.
- **Weakness/counters:** requires four exposed positions and preparation. Counter by displacing any corner, leaving marked cluster, or using fire shield. Maximum 20% max HP per target.

### R06 — Fourfold Ward (4; advanced)
- **Tags/pattern:** one protector, one support, two any; line of 4 consecutive cells.
- **Cost/effect:** each pays 1 resource; grant up to 4 allies in radius 2 of line center 18 shield and cleanse one Burning/Poison stack.
- **Weakness/counters:** no offense, positions easy to interrupt. Counter by controlling/displacing a participant or applying fresh control after the one-status cleanse; shield cap 25% max HP.

### R07 — Storm Relay (5; advanced)
- **Tags/pattern:** one storm, four any; connected set with path of five cells; chain target must be visible from at least one participant.
- **Cost/effect:** each pays 1 Charge/resource; strike up to 3 enemies, 14 lightning damage each, jumps to next target within 2; no repeat target.
- **Weakness/counters:** damage spreads and can be split. Counter by spreading units beyond jump distance, insulating shield, or interrupting a relay participant. Per target max 20% max HP.

### R08 — Glasswood Covenant (5; advanced)
- **Tags/pattern:** one nature, one healer, three any; custom offsets forming connected bent chain with no repeated cell.
- **Cost/effect:** each pays 1 resource; allies within radius 2 of anchor heal 12 and gain Rooted resistance for one round; does not revive.
- **Weakness/counters:** low burst and stationary recipients. Counter by interrupting; anti-heal reduces recovery; healing cannot exceed max HP.

### R09 — Sixfold Eclipse (6; advanced)
- **Tags/pattern:** one shadow/necromancer, five any; six-person ring around one empty center.
- **Cost/effect:** each pays 1 resource; enemies in radius 2 of center are Weakened and take 12 shadow damage.
- **Weakness/counters:** requires complete ring and open center; targets can leave. Counter by interrupting any ring unit, moving out, or using shadow resistance. Boss control duration is reduced to one activation; damage capped 20% max HP.

### R10 — Star of Asteria (7; advanced; major)
- **Tags/pattern:** one ritualist, one support, five any; center plus all six neighbors (seven distinct participants).
- **Cost/effect:** each pays 2 class resource; team lockout 3 rounds; select center or a legal cell within 1. Allies in radius 2 gain 20 shield and Haste (initiative +1 for next queue only).
- **Weakness/counters:** maximum roster commitment, no damage, must hold the pattern. Counter by displacing/controlling any participant, splitting allies before commit, or shield strip; shield cap 25% max HP. One major ritual per team per battle (**TO TEST**).

### R11 — Riftseal Lance (4; advanced)
- **Tags/pattern:** one runologist, one mage, two any; line of four consecutive cells aimed at enemy half.
- **Cost/effect:** each pays 1 resource; deal 24 arcane damage to first enemy along line and 8 to the next; remove one summon/construct shield object in the path only if its rule permits destruction.
- **Weakness/counters:** narrow lane and predictable telegraph. Counter by moving targets off line, blocking LOS, or using arcane ward. Each unit capped 20% max HP.

### R12 — Last Light Refrain (6; advanced)
- **Tags/pattern:** one healer, one bard, four any; two adjacent triangles sharing one edge (rhombus of four cells plus two recipe-defined outer cells, all connected).
- **Cost/effect:** each pays 1 resource; heal all allies 10, cleanse one control status from one chosen ally, and grant 8 shield to the cleansed ally. No revival.
- **Weakness/counters:** low healing per participant and expensive. Counter with interruption, anti-heal, or reapply control after cleanse; heal is subject to normal max HP.

## Counterplay and interruption matrix

| Rituals | Main counters (at least two) | Weakness |
|---|---|---|
| R01 | fire shield/resistance; break LOS or range | one target, short reach |
| R02 | cleanse Mark; block line/armor | requires setup and straight line |
| R03 | shield strip; split/displace protector | defensive only, shield cap |
| R04 | avoid/clear trap; cleanse Root | visible single-cell trigger |
| R05 | displace a corner; leave telegraphed AoE/fire shield | four-cell commitment and cluster dependent |
| R06 | interrupt participant; reapply control | no damage, short shield duration |
| R07 | spread beyond chain range; interrupt/insulate | limited targets and capped hits |
| R08 | interrupt; anti-heal | delayed, low burst and no revive |
| R09 | move away; interrupt/ring break/shadow resistance | requires full ring and empty center |
| R10 | break star/displace; control; shield strip | entire team invested; no damage |
| R11 | leave line; block LOS/arcane ward | narrow telegraphed path |
| R12 | interrupt; anti-heal/reapply control | costly, low direct healing, no revive |

## Deterministic test cases

Each test assumes fresh authoritative BattleState except where it explicitly describes a transition. Expected outcomes are normative for the defaults in RITUAL_SYSTEM.md.

| ID | Setup/command/event | Expected result |
|---|---|---|
| RT-01 | Commit R01 with two eligible adjacent allies, sufficient resources, legal target | Accepted; both pay; both spend activation; 16 damage + Burning, one event batch |
| RT-02 | R01 participants are distance 2 | Reject `pattern_invalid`; no cost or action spent |
| RT-03 | R02 target not Marked | Reject `target_invalid`; unchanged state |
| RT-04 | R03 three cells form straight line, not unit triangle | Reject `pattern_invalid` |
| RT-05 | R04 chosen trap cell out of bounds | Reject `cell_out_of_bounds`; no costs |
| RT-06 | R04 enemy never enters trapped cell | Ritual resolves; trap expires after one round without triggering |
| RT-07 | R05 valid four corners; enemy remains in AoE through prep | Commit accepted; opponent sees telegraph; resolves 18 fire damage and Burning |
| RT-08 | R05 participant displaced before resolve | Pending ritual cancels; no effect; costs remain paid; reservations released |
| RT-09 | R05 participant killed before resolve | Cancel; no effect; remaining living participants stay exhausted; costs not refunded |
| RT-10 | R06 participant stunned during prep once, then recovers before next resolution | Preparation pauses one window; resolves on following eligible friendly window if all conditions valid |
| RT-11 | R06 participant is stunned again during prep | Cancel; no effect |
| RT-12 | R07 six units offered for five-person recipe | Reject `wrong_count`; no participants reserved |
| RT-13 | R07 repeats same unit ID twice | Reject `duplicate_participant` |
| RT-14 | R07 target chain includes a unit twice | Host resolves each target at most once; second occurrence omitted |
| RT-15 | R08 healing target at max HP | Ritual accepted; HP remains capped; valid resistance persists |
| RT-16 | R09 ring has one missing neighbor | Reject `pattern_invalid`; no cost/action spent |
| RT-17 | R10 six-unit star missing center | Reject `wrong_count` or `pattern_invalid` (count check first; stable ordering: wrong_count) |
| RT-18 | R10 valid star; send same sequence-number commit twice | First accepted; duplicate ignored/rejected `sequence_duplicate`; cost charged once |
| RT-19 | R11 blocker is created on line during prep | At resolution LOS revalidated; blocked target receives no damage; legal remaining targets still follow recipe path rule |
| RT-20 | R12 selected ally already at max HP and no control status | Valid; heal stays capped, shield applied if legal; no revival or extra target effect |

## Open questions and status

- **TO TEST:** major ritual once-per-battle restriction; baseline GDD says limit frequency but does not choose this exact cap.
- **TO TEST:** exact resource mappings and level-1 numbers with Class Designer.
- **DEFAULT:** Advanced R10 is 7 participants, satisfying maximum pattern scale; MVP only requires one 2–3 participant recipe.
- **Dependencies:** shared combat/control timing, hex geometry, class tags/resource IDs, LOS/object rules, BattleCommand/Event schemas, UI telegraph/preview and host snapshots.
- **Acceptance evidence:** 12 candidate recipes cover participant counts 2–7, each has at least two counters and a weakness; 20 expected outcome cases are specified. No executable prototype evidence yet; validate these against the shared simulator and host validator before calling accepted.
