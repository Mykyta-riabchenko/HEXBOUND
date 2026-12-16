package com.dev.hexbound.save;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

public class CampaignSaveCodecTest {
    @Test
    public void roundTripsProgressWithoutBattleSnapshot() {
        CampaignProgress source = new CampaignProgress("ashen_marches_greybox", "SIDE_A_VICTORY",
                Arrays.asList("ashen_marches_greybox"));

        CampaignProgress restored = CampaignSaveCodec.decode(CampaignSaveCodec.encode(source));

        assertEquals(source.lastScenarioId, restored.lastScenarioId);
        assertEquals(source.lastOutcome, restored.lastOutcome);
        assertEquals(source.clearedScenarioIds, restored.clearedScenarioIds);
    }

    @Test
    public void emptyProgressCanBeSaved() {
        CampaignProgress restored = CampaignSaveCodec.decode(
                CampaignSaveCodec.encode(CampaignProgress.empty()));

        assertNull(restored.lastScenarioId);
        assertNull(restored.lastOutcome);
        assertEquals(Collections.emptyList(), restored.clearedScenarioIds);
    }

    @Test
    public void rejectsUnknownSchemaInsteadOfOverwritingIt() {
        assertThrows(IllegalArgumentException.class, () -> CampaignSaveCodec.decode(
                "{\"schemaVersion\":99,\"lastScenarioId\":null,\"lastOutcome\":null,\"clearedScenarioIds\":[]}"));
    }
}
