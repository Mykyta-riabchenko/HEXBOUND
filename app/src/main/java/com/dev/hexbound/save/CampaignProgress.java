package com.dev.hexbound.save;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Local campaign progress that is safe to persist independently of battle state. */
public final class CampaignProgress {
    public final String lastScenarioId;
    public final String lastOutcome;
    public final List<String> clearedScenarioIds;

    public CampaignProgress(String lastScenarioId, String lastOutcome, List<String> clearedScenarioIds) {
        this.lastScenarioId = lastScenarioId;
        this.lastOutcome = lastOutcome;
        this.clearedScenarioIds = Collections.unmodifiableList(new ArrayList<>(clearedScenarioIds));
    }

    public static CampaignProgress empty() {
        return new CampaignProgress(null, null, Collections.<String>emptyList());
    }
}
