package com.fongmi.quickjs;

// Compat shim for spider jars built against the FongMi wrapper package.
//
// The jar binds its parser functions (pdfh/pdfa/pd/pdfl) with
// `invoke-interface ... Lcom/fongmi/quickjs/JSObject;.setProperty(...)`, so this
// type must stay an *interface*. Declaring it as a class makes that call throw
// IncompatibleClassChangeError, the parsers silently never register, and drpy
// then dies on "pdfh is not defined" — JS sites render a blank home (#16).
public interface JSObject {

    void setProperty(String name, JSCallFunction function);
}
