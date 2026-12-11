package com.fongmi.android.tv.server.process;

import static fi.iki.elonen.NanoHTTPD.newFixedLengthResponse;

import com.fongmi.android.tv.server.Nano;
import com.fongmi.android.tv.server.impl.Process;
import com.github.catvod.utils.Asset;
import com.google.gson.JsonPrimitive;

import java.util.Map;

import fi.iki.elonen.NanoHTTPD.IHTTPSession;
import fi.iki.elonen.NanoHTTPD.Response;
import fi.iki.elonen.NanoHTTPD.Response.Status;

public class Parse implements Process {

    private static final String MIME_HTML_UTF8 = "text/html; charset=utf-8";

    @Override
    public boolean isRequest(IHTTPSession session, String url) {
        return url.startsWith("/parse");
    }

    @Override
    public Response doResponse(IHTTPSession session, String url, Map<String, String> files) {
        try {
            Map<String, String> params = session.getParms();
            String jxs = escapeJs(params.get("jxs"));
            String targetUrl = escapeJs(params.get("url"));
            String html = String.format(Asset.read("parse.html"), jxs, targetUrl);
            return newFixedLengthResponse(Status.OK, MIME_HTML_UTF8, html);
        } catch (Exception e) {
            return Nano.error(e.getMessage());
        }
    }

    /**
     * Escapes a value for a JS string literal that lives inside a {@code <script>} element.
     *
     * <p>JSON escaping alone is not enough here: it leaves {@code <} untouched, and the HTML
     * tokenizer ends a raw-text script as soon as it reads {@code </script>}, whatever the JS
     * string state is. So a value such as {@code </script><script>...} would close the block and
     * inject markup. The angle brackets, ampersand and the two JS line separators are escaped to
     * {@code \\uXXXX}, which is inert in HTML but evaluates to the original character in JS.</p>
     */
    private static String escapeJs(String value) {
        if (value == null) return "";
        String json = new JsonPrimitive(value).toString();
        String inner = json.substring(1, json.length() - 1);
        StringBuilder out = new StringBuilder(inner.length() + 16);
        for (int i = 0; i < inner.length(); i++) {
            char c = inner.charAt(i);
            switch (c) {
                case '<' -> out.append("\\u003c");
                case '>' -> out.append("\\u003e");
                case '&' -> out.append("\\u0026");
                case '\u2028' -> out.append("\\u2028");
                case '\u2029' -> out.append("\\u2029");
                default -> out.append(c);
            }
        }
        return out.toString();
    }
}
