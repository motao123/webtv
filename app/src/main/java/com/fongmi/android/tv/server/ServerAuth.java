package com.fongmi.android.tv.server;

import android.text.TextUtils;

import java.security.SecureRandom;

import fi.iki.elonen.NanoHTTPD;

/**
 * Helpers for the local HTTP server.
 *
 * <p>There is deliberately no access control here: the server answers anyone that can reach its
 * port, which is how the projects this app is derived from behave (webhtv/webhtv, FongMi/TV). An
 * earlier revision gated sensitive paths behind a per-process token, but that made casting fail on
 * every television — a renderer only ever receives a URL and could not be handed a token the app
 * did not embed, and other callers had no way to learn it.</p>
 *
 * <p>What remains is locality inspection (used by the relay to decide whether it is serving a
 * remote client) and the process secret that pairs two devices for state sync.</p>
 */
public class ServerAuth {

    private static final String TOKEN = token();

    /** Secret used to pair devices for login-state sync; not an access credential any more. */
    public static String tokenValue() {
        return TOKEN;
    }

    public static boolean isLocal(NanoHTTPD.IHTTPSession session) {
        String ip = remoteIp(session);
        if (TextUtils.isEmpty(ip)) return false;
        return "127.0.0.1".equals(ip) || "::1".equals(ip) || "localhost".equalsIgnoreCase(ip);
    }

    private static String remoteIp(NanoHTTPD.IHTTPSession session) {
        return session.getHeaders().get("remote-addr");
    }

    private static String token() {
        byte[] bytes = new byte[24];
        new SecureRandom().nextBytes(bytes);
        StringBuilder builder = new StringBuilder();
        for (byte b : bytes) builder.append(Integer.toString((b & 0xff) + 0x100, 16).substring(1));
        return builder.toString();
    }
}
