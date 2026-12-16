package com.dev.hexbound.core;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Parses the versioned JSON content asset into immutable definitions. Uses only
 * org.json, which is available both on Android and in JVM unit tests.
 */
public final class ContentLoader {
    private ContentLoader() {
    }

    public static GameContent load(String json) {
        try {
            return parse(new JSONObject(json));
        } catch (JSONException e) {
            throw new IllegalArgumentException("Invalid HEXBOUND content JSON: " + e.getMessage(), e);
        }
    }

    public static GameContent parse(JSONObject root) throws JSONException {
        int schemaVersion = root.getInt("schemaVersion");
        String contentVersion = root.getString("contentVersion");

        JSONObject rulesJson = root.getJSONObject("rules");
        JSONObject charge = rulesJson.getJSONObject("charge");
        JSONObject guard = rulesJson.getJSONObject("guard");
        JSONObject ritualRules = rulesJson.getJSONObject("ritual");
        GameContent.ContentRules rules = new GameContent.ContentRules(
                charge.getInt("max"),
                charge.getInt("perActivationCap"),
                charge.getInt("damageDealt"),
                charge.getInt("hpDamageTaken"),
                charge.getInt("defenseUse"),
                charge.getInt("statusOrProtect"),
                guard.getInt("defenseBonus"),
                ritualRules.getInt("damageCapPercent"),
                ritualRules.getInt("shieldCapPercent"));

        Map<String, StatusDef> statuses = new LinkedHashMap<>();
        JSONArray statusArray = root.getJSONArray("statuses");
        for (int i = 0; i < statusArray.length(); i++) {
            JSONObject o = statusArray.getJSONObject(i);
            StatusDef s = new StatusDef(
                    o.getString("id"),
                    o.optString("name", o.getString("id")),
                    o.optString("description", ""),
                    o.getString("tickPhase"),
                    o.getString("stackPolicy"),
                    o.optInt("maxStacks", 1),
                    o.optBoolean("dispellable", true),
                    o.optBoolean("periodic", false),
                    o.optString("damageType", "status"),
                    o.optBoolean("skipsMainAction", false),
                    o.optBoolean("preventsVoluntaryMovement", false),
                    o.optBoolean("preventsForcedMovement", false),
                    o.optBoolean("preventsMainAction", false),
                    o.optBoolean("blocksNonBasicAbilities", false),
                    o.optInt("incomingDamageBonus", 0),
                    o.optInt("speedBonus", 0),
                    o.optDouble("incomingDamagePercent", 0.0),
                    o.optDouble("outgoingDamagePercent", 0.0));
            if (statuses.put(s.id, s) != null) {
                throw new IllegalArgumentException("Duplicate status id: " + s.id);
            }
        }

        Map<String, AbilityDef> abilities = new LinkedHashMap<>();
        JSONArray abilityArray = root.getJSONArray("abilities");
        for (int i = 0; i < abilityArray.length(); i++) {
            AbilityDef a = parseAbility(abilityArray.getJSONObject(i));
            if (abilities.put(a.id, a) != null) {
                throw new IllegalArgumentException("Duplicate ability id: " + a.id);
            }
        }

        Map<String, ClassDef> classes = new LinkedHashMap<>();
        JSONArray classArray = root.getJSONArray("classes");
        for (int i = 0; i < classArray.length(); i++) {
            JSONObject o = classArray.getJSONObject(i);
            List<String> tags = stringList(o.getJSONArray("tags"));
            List<String> abilityIds = stringList(o.getJSONArray("abilityIds"));
            JSONObject stats = o.getJSONObject("stats");
            JSONObject growth = o.getJSONObject("growth");
            JSONObject resource = o.getJSONObject("resource");
            List<PassiveDef> passives = new ArrayList<>();
            JSONArray passiveArray = o.optJSONArray("passives");
            if (passiveArray != null) {
                for (int p = 0; p < passiveArray.length(); p++) {
                    JSONObject po = passiveArray.getJSONObject(p);
                    passives.add(new PassiveDef(
                            po.getString("id"),
                            po.optString("name", po.getString("id")),
                            po.optString("description", ""),
                            po.getString("type"),
                            po.has("statusId") ? po.getString("statusId") : null,
                            po.optInt("perAlly", 0),
                            po.optInt("max", 0),
                            po.optInt("amount", 0),
                            po.optInt("bonus", 0)));
                }
            }
            ClassDef c = new ClassDef(
                    o.getString("id"),
                    o.getString("name"),
                    o.optString("role", ""),
                    tags,
                    stats.getInt("hp"), stats.getInt("attack"), stats.getInt("defense"),
                    stats.getInt("movement"), stats.getInt("speed"),
                    growth.getInt("hpPerLevel"), growth.getInt("attackPerLevel"),
                    growth.getInt("defensePerLevel"), growth.getDouble("skillScalePerLevel"),
                    resource.getString("id"), resource.getString("name"),
                    resource.getInt("cap"), resource.optInt("initial", 0),
                    resource.optInt("chargeInitial", 0), resource.optInt("chargeMax", 100),
                    abilityIds, passives);
            if (classes.put(c.id, c) != null) {
                throw new IllegalArgumentException("Duplicate class id: " + c.id);
            }
        }

        Map<String, RitualDef> rituals = new LinkedHashMap<>();
        JSONArray ritualArray = root.optJSONArray("rituals");
        if (ritualArray != null) {
            for (int i = 0; i < ritualArray.length(); i++) {
                JSONObject o = ritualArray.getJSONObject(i);
                RitualDef r = new RitualDef(
                        o.getString("id"),
                        o.getString("name"),
                        o.optString("description", ""),
                        o.getString("kind"),
                        o.getInt("participantCount"),
                        stringList(o.getJSONArray("participantTags")),
                        o.getString("patternType"),
                        o.getString("costType"),
                        o.optString("costResource", "class"),
                        o.getInt("costAmount"),
                        o.optInt("cooldownRounds", 2),
                        o.getString("effectType"),
                        o.optInt("power", 0),
                        o.optString("damageType", "fire"),
                        o.has("statusId") ? o.getString("statusId") : null,
                        o.optInt("statusDurationTicks", 0),
                        o.optInt("statusMagnitude", 0),
                        o.optInt("targetRange", 0),
                        o.optBoolean("losFromFirst", false),
                        o.optInt("damageCapPercent", 20),
                        o.optInt("shieldAmount", 0),
                        o.optInt("shieldDurationTicks", 0),
                        o.optDouble("areaRadius", 0.0),
                        o.optInt("maxShieldTargets", 0));
                if (rituals.put(r.id, r) != null) {
                    throw new IllegalArgumentException("Duplicate ritual id: " + r.id);
                }
            }
        }

        Map<String, ScenarioDef> scenarios = new LinkedHashMap<>();
        JSONArray scenarioArray = root.getJSONArray("scenarios");
        for (int i = 0; i < scenarioArray.length(); i++) {
            JSONObject o = scenarioArray.getJSONObject(i);
            List<ScenarioDef.UnitSpec> units = new ArrayList<>();
            JSONObject teams = o.getJSONObject("teams");
            Iterator<String> sideKeys = teams.keys();
            while (sideKeys.hasNext()) {
                String sideKey = sideKeys.next();
                HexGrid.Side side = HexGrid.Side.valueOf(sideKey);
                JSONArray arr = teams.getJSONArray(sideKey);
                for (int u = 0; u < arr.length(); u++) {
                    JSONObject uo = arr.getJSONObject(u);
                    units.add(new ScenarioDef.UnitSpec(
                            uo.getString("id"), uo.getString("name"), uo.getString("classId"),
                            uo.getInt("q"), uo.getInt("r"), uo.optInt("level", 1), side,
                            uo.has("resourceInitial") ? uo.getInt("resourceInitial") : -1));
                }
            }
            ScenarioDef scenario = new ScenarioDef(
                    o.getString("id"), o.getString("name"), o.optString("description", ""),
                    o.optString("arenaId", "ashen_marches"), o.optString("rulesetNote", ""), units);
            if (scenarios.put(scenario.id, scenario) != null) {
                throw new IllegalArgumentException("Duplicate scenario id: " + scenario.id);
            }
        }

        GameContent content = new GameContent(schemaVersion, contentVersion, rules, statuses, classes,
                abilities, rituals, scenarios);
        content.validate();
        return content;
    }

    private static AbilityDef parseAbility(JSONObject o) throws JSONException {
        List<EffectDef> effects = new ArrayList<>();
        JSONArray effectArray = o.optJSONArray("effects");
        if (effectArray != null) {
            for (int i = 0; i < effectArray.length(); i++) {
                JSONObject eo = effectArray.getJSONObject(i);
                EffectDef.Builder b = new EffectDef.Builder(eo.getString("type"));
                b.power = eo.optInt("power", 0);
                b.damageType = eo.optString("damageType", "physical");
                b.directSingleTarget = eo.optBoolean("directSingleTarget", false);
                b.areaEnemies = eo.optBoolean("areaEnemies", false);
                if (eo.has("statusId")) b.statusId = eo.getString("statusId");
                b.durationTicks = eo.optInt("durationTicks", 0);
                b.magnitude = eo.optInt("magnitude", 0);
                b.distance = eo.optInt("distance", 0);
                b.amount = eo.optInt("amount", 0);
                b.oncePerActivation = eo.optBoolean("oncePerActivation", false);
                b.condition = eo.optString("condition", "always");
                b.selfAsTarget = eo.optBoolean("selfAsTarget", false);
                b.radius = eo.optInt("radius", 0);
                b.selfAmount = eo.optInt("selfAmount", 0);
                b.durationRounds = eo.optInt("durationRounds", 0);
                b.replaceOnlyIfLarger = eo.optBoolean("replaceOnlyIfLarger", false);
                b.redirectPercent = eo.optInt("redirectPercent", 50);
                b.directOnly = eo.optBoolean("directOnly", true);
                b.requireAdjacent = eo.optBoolean("requireAdjacent", true);
                b.untilCasterNextActivation = eo.optBoolean("untilCasterNextActivation", true);
                b.untilTargetNextActivation = eo.optBoolean("untilTargetNextActivation", true);
                // Retaliate reuses statusId/durationTicks/magnitude/damage fields.
                effects.add(new EffectDef(b));
            }
        }
        return new AbilityDef(
                o.getString("id"),
                o.getString("name"),
                o.optString("description", ""),
                o.getString("kind"),
                o.optBoolean("attackTag", false),
                o.optBoolean("nonBasic", false),
                o.getString("targetType"),
                o.optInt("minRange", 0),
                o.optInt("maxRange", 0),
                o.optBoolean("requiresLos", false),
                o.optInt("radius", 0),
                o.optBoolean("centerNotAlly", false),
                o.optInt("targetUnitMin", 0),
                o.optInt("targetUnitMax", 0),
                o.has("requiresStatus") ? o.getString("requiresStatus") : null,
                o.optInt("resourceCost", 0),
                o.optInt("chargeCost", 0),
                o.optInt("cooldown", 0),
                o.optInt("chargeOnUse", 0),
                o.optBoolean("chargeOnHpDamage", false),
                effects);
    }

    private static List<String> stringList(JSONArray arr) throws JSONException {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) result.add(arr.getString(i));
        return result;
    }
}
