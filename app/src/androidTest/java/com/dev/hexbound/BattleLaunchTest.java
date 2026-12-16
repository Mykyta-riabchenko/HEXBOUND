package com.dev.hexbound;

import android.content.pm.ActivityInfo;
import android.view.View;
import android.view.ViewGroup;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class BattleLaunchTest {
    @Test
    public void launcherBuildsVisibleLandscapeGameView() {
        try (ActivityScenario<BattleActivity> scenario = ActivityScenario.launch(BattleActivity.class)) {
            scenario.onActivity(activity -> {
                assertEquals(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, activity.getRequestedOrientation());
                View content = activity.findViewById(android.R.id.content);
                assertNotNull(content);
                assertTrue(content instanceof ViewGroup);
                assertTrue("Activity should contain its game view", ((ViewGroup) content).getChildCount() > 0);
            });
        }
    }
}
