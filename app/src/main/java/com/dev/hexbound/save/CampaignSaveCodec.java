package com.dev.hexbound.save;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Versioned JSON envelope for campaign results; battle snapshots are never stored here. */
public final class CampaignSaveCodec {
    public static final int CURRENT_SCHEMA_VERSION = 1;

    private CampaignSaveCodec() { }

    public static String encode(CampaignProgress progress) {
        JSONObject root = new JSONObject();
        JSONArray cleared = new JSONArray();
        try {
            root.put("schemaVersion", CURRENT_SCHEMA_VERSION);
            root.put("lastScenarioId", progress.lastScenarioId == null
                    ? JSONObject.NULL : progress.lastScenarioId);
            root.put("lastOutcome", progress.lastOutcome == null ? JSONObject.NULL : progress.lastOutcome);
            for (String id : progress.clearedScenarioIds) cleared.put(id);
            root.put("clearedScenarioIds", cleared);
            return root.toString();
        } catch (JSONException e) {
            throw new IllegalStateException("Could not encode campaign save", e);
        }
    }

    public static CampaignProgress decode(String json) {
        try {
            JSONObject root = new JSONObject(json);
            int version = root.getInt("schemaVersion");
            if (version != CURRENT_SCHEMA_VERSION) {
                throw new IllegalArgumentException("Unsupported campaign save schema " + version);
            }
            String scenarioId = nullableString(root, "lastScenarioId");
            String outcome = nullableString(root, "lastOutcome");
            if (outcome != null && !("SIDE_A_VICTORY".equals(outcome)
                    || "SIDE_B_VICTORY".equals(outcome) || "DRAW".equals(outcome))) {
                throw new IllegalArgumentException("Unknown saved battle outcome " + outcome);
            }
            if ((scenarioId == null) != (outcome == null)) {
                throw new IllegalArgumentException("Saved scenario and outcome must be present together");
            }
            JSONArray ids = root.getJSONArray("clearedScenarioIds");
            List<String> cleared = new ArrayList<>();
            Set<String> unique = new HashSet<>();
            for (int i = 0; i < ids.length(); i++) {
                String id = ids.getString(i);
                if (id.trim().isEmpty() || !unique.add(id)) {
                    throw new IllegalArgumentException("Invalid or duplicate cleared scenario ID");
                }
                cleared.add(id);
            }
            return new CampaignProgress(scenarioId, outcome, cleared);
        } catch (JSONException e) {
            throw new IllegalArgumentException("Malformed campaign save", e);
        }
    }

    private static String nullableString(JSONObject root, String key) throws JSONException {
        Object value = root.get(key);
        if (value == JSONObject.NULL) return null;
        if (!(value instanceof String) || ((String) value).trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid saved value for " + key);
        }
        return (String) value;
    }
}
