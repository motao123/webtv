package com.fongmi.android.tv.utils;

import okhttp3.HttpUrl;

/**
 * Decides whether a URL handed to a DLNA renderer still needs the server token.
 *
 * <p>Play URLs frequently point back at this device: {@code /tvbus} for the TVBus / Force
 * parsers, {@code proxy://} schemes rewritten to {@code /proxy}, {@code /cache}, {@code /media},
 * {@code /image/}. The in-app player reaches them over loopback, which the server allows without
 * a token. A renderer is never loopback — it arrives over the LAN — and every one of those paths
 * is token-protected there, so the cast URL has to carry the token or the television receives a
 * 401 and sits on a loading screen forever.</p>
 *
 * <p>Matches on host and port only, never on a path list: a new protected endpoint added later
 * must not be able to reintroduce the same silent failure.</p>
 */
public final class CastUrl {

    private CastUrl() {
    }

    /**
     * @param port  the port this device's server listens on; a URL on any other port is none of
     *              our business even when the host string matches
     * @param lanIp the address the renderer will use to reach this device, already substituted
     *              for loopback by the caller
     */
    public static boolean needsToken(String url, int port, String lanIp) {
        if (url == null || url.isEmpty() || port <= 0) return false;
        // A URL that already carries a token must not get a second one: two token params make
        // the server read whichever one the query parser happened to keep last.
        if (url.contains("token=")) return false;
        HttpUrl parsed = HttpUrl.parse(url);
        if (parsed == null || parsed.port() != port) return false;
        String host = parsed.host();
        if ("127.0.0.1".equals(host) || "::1".equals(host) || "localhost".equalsIgnoreCase(host)) return true;
        return lanIp != null && !lanIp.isEmpty() && host.equalsIgnoreCase(lanIp);
    }
}
