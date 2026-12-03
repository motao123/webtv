package com.fongmi.android.tv.player;

/**
 * Decides whether leaving a playback activity may stop the background playback service.
 *
 * <p>A configuration change (language, size, theme) destroys and recreates the activity in place.
 * Treating that as a real exit shut the service down and killed the video — visible as "switch
 * language, playback stops". When the activity is only being recreated the service must survive so
 * the new instance can reclaim it; {@code isOwner()} compares the playback key, so reclaiming works.
 *
 * <p>Kept as a pure function so the rule is unit-tested without an Android runtime.
 */
public final class PlaybackServiceRetentionPolicy {

    private PlaybackServiceRetentionPolicy() {
    }

    /**
     * @param owner                 this activity is the one driving the playback
     * @param hasExternalClient     something outside this activity still uses the service
     * @param hasPlayerCallback     another callback is still attached
     * @param changingConfigurations the activity is being recreated, not exited
     */
    public static boolean shouldShutdown(boolean owner, boolean hasExternalClient, boolean hasPlayerCallback, boolean changingConfigurations) {
        if (!owner) return false;
        if (changingConfigurations) return false;
        return !hasExternalClient && !hasPlayerCallback;
    }
}
