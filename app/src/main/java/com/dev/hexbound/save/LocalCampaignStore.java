package com.dev.hexbound.save;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/** Stores mission results only; it deliberately does not resume a partial battle. */
public final class LocalCampaignStore {
    private static final String PREFERENCES = "hexbound_campaign";
    private static final String SAVE_KEY = "campaign_save_v1";

    private final SharedPreferences preferences;

    public LocalCampaignStore(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE);
    }

    public CampaignProgress read() {
        String encoded = preferences.getString(SAVE_KEY, null);
        return encoded == null ? CampaignProgress.empty() : CampaignSaveCodec.decode(encoded);
    }

    public CampaignProgress recordResult(String scenarioId, String outcome) {
        CampaignProgress previous = read();
        List<String> cleared = new ArrayList<>(previous.clearedScenarioIds);
        if ("SIDE_A_VICTORY".equals(outcome) && !cleared.contains(scenarioId)) cleared.add(scenarioId);
        CampaignProgress updated = new CampaignProgress(scenarioId, outcome, cleared);
        if (!preferences.edit().putString(SAVE_KEY, CampaignSaveCodec.encode(updated)).commit()) {
            throw new IllegalStateException("Could not persist campaign result");
        }
        return updated;
    }
}
