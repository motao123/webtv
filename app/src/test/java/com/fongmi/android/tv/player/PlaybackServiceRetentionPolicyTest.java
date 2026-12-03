package com.fongmi.android.tv.player;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PlaybackServiceRetentionPolicyTest {

    @Test
    public void aRealExitStopsTheService() {
        assertTrue(PlaybackServiceRetentionPolicy.shouldShutdown(true, false, false, false));
    }

    @Test
    public void aRecreatedActivityKeepsPlaybackAlive() {
        // The bug this guards: switching language recreates the activity, and treating that as
        // an exit shut the service down, so the video stopped.
        assertFalse(PlaybackServiceRetentionPolicy.shouldShutdown(true, false, false, true));
    }

    @Test
    public void anotherClientKeepsTheService() {
        assertFalse(PlaybackServiceRetentionPolicy.shouldShutdown(true, true, false, false));
        assertFalse(PlaybackServiceRetentionPolicy.shouldShutdown(true, false, true, false));
    }

    @Test
    public void aNonOwnerNeverStopsTheService() {
        assertFalse(PlaybackServiceRetentionPolicy.shouldShutdown(false, false, false, false));
        assertFalse(PlaybackServiceRetentionPolicy.shouldShutdown(false, false, false, true));
    }
}
