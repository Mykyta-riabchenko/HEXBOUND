# Enemy Bestiary

Standard archetypes (bosses are specified separately). Values and exact ability numbers are encounter data to be balanced after combat contracts are approved. All obey shared movement, targeting, status, and activation rules; no hidden bonuses.

| ID | Name | Role / behavior | Tell and counterplay | First region |
|---|---|---|---|---|
| EN_RIFTLING | Riftling | Basic melee skirmisher; closes on exposed targets | Short lunge telegraph; kite or protect low-HP allies | Prologue |
| EN_ASH_HOUND | Ash Hound | Fast melee; leaves a brief Burning cell after its attack | Ember trail previews destination; block lane or bait it onto a clear cell | Ashen Marches |
| EN_CINDER_ADEPT | Cinder Adept | Ranged fire zone control | Marks target cells before a fire burst; move out or interrupt | Ashen Marches |
| EN_MARCH_RAIDER | March Raider | Durable frontline; pushes adjacent units | Braces before Shield Break; avoid hazard-adjacent cells | Ashen Marches |
| EN_GLASSWING | Glasswing | Fragile ranged attacker that repositions | Wing flare previews its line shot; obstruct LOS or close distance | Glasswood |
| EN_BRIARBOUND | Briarbound | Rooting controller guarding terrain | Roots cells with visible vine markers; use alternate routes or ranged attacks | Glasswood |
| EN_MIRE_STALKER | Mire Stalker | Ambush predator that marks isolated units | Mark appears before its leap; group allies and defend marked target | Glasswood |
| EN_ARCHIVE_SENTINEL | Archive Sentinel | Slow armored guardian; shields nearby allies | Rune glow shows shield area; disperse or focus the guardian | Frozen Archive |
| EN_PALE_ECHO | Pale Echo | Delayed strike and initiative disruption | Echo cell/target displayed one activation early; displace or interrupt | Frozen Archive |
| EN_FROSTBOUND | Frostbound | Ranged Chill support | Frost line is shown before firing; break line of sight or prepare cleanse | Frozen Archive |
| EN_HOLLOW_ACOLYTE | Hollow Acolyte | Support unit that channels a small Rift ward | Channel icon and linked cells visible; disrupt or defeat before completion | Hollow Cathedral |
| EN_RIFT_WARDEN | Rift Warden | Summoned defender; blocks a lane temporarily | Arrival cell preview; avoid funneling into blocked routes | Hollow Cathedral |
| EN_REFRAIN_ENVOY | Refrain Envoy | Ritual specialist; advances a telegraphed pattern | Participant/cell links visible; displace, control, or remove a participant | Hollow Cathedral |

## AI fairness
Enemy AI uses the same legal-action and status rules as the player. Tells disclose target, danger cells, effect category/strength, and interruption windows per GDD §8.6. Difficulty may adjust planning depth and team composition, not hidden damage or free actions.

## Assumptions and acceptance evidence
DEFAULT: 12 archetypes to satisfy the requested 8–12 range while supporting four themes. Final class/ability naming must be reviewed against Agent 02 catalog. Evidence: every archetype has role, visible tell, counterplay, and region placement; no archetype depends on undocumented rules.
