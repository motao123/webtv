package com.fongmi.quickjs;

// Compat shim: spider jars built for FongMi reference com.fongmi.quickjs.* types,
// while this app ships the wrapper under com.whl.quickjs.wrapper.*. Without these
// classes the jar's Function constructor cannot bind pdfh/pdfa/pd/pdfl, and JS
// spiders like drpy fail at module load with a ReferenceError.
public class QuickJSContext {

    private final com.whl.quickjs.wrapper.QuickJSContext ctx;

    public QuickJSContext(com.whl.quickjs.wrapper.QuickJSContext ctx) {
        this.ctx = ctx;
    }

    public JSObject getGlobalObject() {
        return new WrapperJSObject(ctx, ctx.getGlobalObject());
    }
}