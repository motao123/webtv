package com.fongmi.quickjs;

import com.whl.quickjs.wrapper.JSArray;

// Bridges com.fongmi.quickjs.JSObject (interface shape expected by spider jars)
// onto the wrapper object this app actually ships.
public class WrapperJSObject implements JSObject {

    private final com.whl.quickjs.wrapper.QuickJSContext ctx;
    private final com.whl.quickjs.wrapper.JSObject object;

    WrapperJSObject(com.whl.quickjs.wrapper.QuickJSContext ctx, com.whl.quickjs.wrapper.JSObject object) {
        this.ctx = ctx;
        this.object = object;
    }

    @Override
    public void setProperty(String name, JSCallFunction function) {
        object.setProperty(name, args -> convert(function.call(args)));
    }

    private Object convert(Object result) {
        // The wrapper's JNI rejects Object[] returns, but jar parsers (pdfa/pdfl) use them.
        if (!(result instanceof Object[])) return result;
        Object[] items = (Object[]) result;
        JSArray array = ctx.createNewJSArray();
        for (int i = 0; i < items.length; i++) array.set(items[i], i);
        return array;
    }
}
