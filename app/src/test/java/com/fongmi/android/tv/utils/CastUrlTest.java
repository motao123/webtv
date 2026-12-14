package com.fongmi.android.tv.utils;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CastUrlTest {

    private static final int PORT = 9978;
    private static final String LAN = "192.168.5.9";

    @Test
    public void loopbackPlayUrlsNeedTheToken() {
        assertTrue(CastUrl.needsToken("http://127.0.0.1:9978/tvbus", PORT, LAN));
        assertTrue(CastUrl.needsToken("http://localhost:9978/proxy?do=danmaku&key=1", PORT, LAN));
        assertTrue(CastUrl.needsToken("http://[::1]:9978/media/1.ts", PORT, LAN));
    }

    @Test
    public void lanAddressedPlayUrlsNeedTheTokenToo() {
        // The cast path rewrites loopback to the LAN address before this check runs.
        assertTrue(CastUrl.needsToken("http://192.168.5.9:9978/tvbus", PORT, LAN));
        assertTrue(CastUrl.needsToken("http://192.168.5.9:9978/proxy?do=wallpaper", PORT, LAN));
    }

    @Test
    public void thirdPartyUrlsAreLeftAlone() {
        assertFalse(CastUrl.needsToken("https://cdn.example.com/live/a.m3u8", PORT, LAN));
        assertFalse(CastUrl.needsToken("http://example.com:9978/a.ts", PORT, LAN));
        assertFalse(CastUrl.needsToken("http://192.168.5.10:9978/tvbus", PORT, LAN));
    }

    @Test
    public void alreadySignedUrlsAreNotSignedTwice() {
        assertFalse(CastUrl.needsToken("http://192.168.5.9:9978/tvbus?token=abc", PORT, LAN));
        assertFalse(CastUrl.needsToken("http://192.168.5.9:9978/m3u8?url=x&id=1&token=abc", PORT, LAN));
    }

    @Test
    public void nonHttpAndMalformedInputsAreIgnored() {
        assertFalse(CastUrl.needsToken("file:///storage/emulated/0/a.mp4", PORT, LAN));
        assertFalse(CastUrl.needsToken("", PORT, LAN));
        assertFalse(CastUrl.needsToken(null, PORT, LAN));
        assertFalse(CastUrl.needsToken("http://192.168.5.9:9978/tvbus", 0, LAN));
    }

    @Test
    public void missingLanAddressStillMatchesLoopback() {
        assertTrue(CastUrl.needsToken("http://127.0.0.1:9978/tvbus", PORT, ""));
        assertFalse(CastUrl.needsToken("http://192.168.5.9:9978/tvbus", PORT, ""));
    }
}
