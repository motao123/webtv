# TV
-keep class androidx.leanback.widget.** { *; }
-keep class com.fongmi.quickjs.method.** { *; }
-keep class com.fongmi.android.tv.bean.** { *; }

# Gson
-keep class com.google.gson.** { *; }

# SimpleXML
-keep interface org.simpleframework.xml.core.Label { public *; }
-keep class * implements org.simpleframework.xml.core.Label { public *; }
-keep interface org.simpleframework.xml.core.Parameter { public *; }
-keep class * implements org.simpleframework.xml.core.Parameter { public *; }
-keep interface org.simpleframework.xml.core.Extractor { public *; }
-keep class * implements org.simpleframework.xml.core.Extractor { public *; }
-keepclassmembers,allowobfuscation class * { @org.simpleframework.xml.Path <fields>; }
-keepclassmembers,allowobfuscation class * { @org.simpleframework.xml.Root <fields>; }
-keepclassmembers,allowobfuscation class * { @org.simpleframework.xml.Text <fields>; }
-keepclassmembers,allowobfuscation class * { @org.simpleframework.xml.Element <fields>; }
-keepclassmembers,allowobfuscation class * { @org.simpleframework.xml.Attribute <fields>; }
-keepclassmembers,allowobfuscation class * { @org.simpleframework.xml.ElementList <fields>; }

# OkHttp
-dontwarn okhttp3.**
-keep class okio.** { *; }
-keep class okhttp3.** { *; }

# JGit (git cloud backup)
-dontwarn java.lang.ProcessHandle
-dontwarn java.lang.management.ManagementFactory
-dontwarn org.eclipse.jgit.**
-keep class org.eclipse.jgit.** { *; }

# CatVod
-keep class com.github.catvod.Proxy { *; }
-keep class com.github.catvod.crawler.** { *; }
-keep class * extends com.github.catvod.crawler.Spider

# Jianpian
-keep class com.p2p.** { *; }

# JUPnP
-dontwarn org.jupnp.**
-keep class org.jupnp.** { *; }
-keep class javax.xml.** { *; }

# Nano
-keep class fi.iki.elonen.** { *; }

# NewPipeExtractor
-keep class javax.script.** { *; }
-keep class jdk.dynalink.** { *; }
-keep class org.mozilla.javascript.* { *; }
-keep class org.mozilla.javascript.** { *; }
-keep class org.mozilla.javascript.engine.** { *; }
-keep class org.mozilla.classfile.ClassFileWriter
-keep class org.schabi.newpipe.extractor.timeago.patterns.** { *; }
-keep class org.schabi.newpipe.extractor.services.youtube.protos.** { *; }
-dontwarn org.mozilla.javascript.JavaToJSONConverters
-dontwarn org.mozilla.javascript.tools.**
-dontwarn com.google.re2j.**
-dontwarn javax.script.**
-dontwarn jdk.dynalink.**

# Sardine
-keep class com.thegrizzlylabs.sardineandroid.** { *; }

# TVBus
-keep class com.tvbus.engine.** { *; }

# XunLei
-keep class com.xunlei.downloadlib.** { *; }

# Zxing
-keep class com.google.zxing.** { *; }
# ViewBinding classes must not be horizontally merged: the merged holder defers a
# missing-view failure from bind() into a later field read and crashes playback
# with an opaque NPE (issue #10). Keeping them intact also preserves the
# generated "Missing required view with ID" error for diagnosis.
-keep class * extends androidx.viewbinding.ViewBinding { *; }

# Reached only from libplayer.so (JNI) when MPV opens an ISO/BD image. R8 sees no Java caller, so
# without this the class is stripped or renamed: mpv_create() then throws NoClassDefFoundError,
# the MPV kernel never initialises, and playback sits in its initial paused state (issue #17).
# Debug builds are not minified, which is why this only failed in releases.
-keep class com.fongmi.android.tv.player.iso.** { *; }

# Spider jars built for other FongMi wrappers look these types up by their literal
# names (Lcom/fongmi/quickjs/QuickJSContext;, .../JSObject;, .../JSCallFunction;) and
# call setProperty/getGlobalObject/call by name. R8 renames them, so a release build
# resolves nothing: "NoClassDefFoundError: Failed resolution of:
# Lcom/fongmi/quickjs/QuickJSContext;" and pdfh/pdfa/pd/pdfl never register (#16).
# Kept as a whole because the jar's dex calls interface methods on JSObject.
-keep class com.fongmi.quickjs.QuickJSContext { *; }
-keep class com.fongmi.quickjs.WrapperJSObject { *; }
-keep interface com.fongmi.quickjs.JSObject { *; }
-keep interface com.fongmi.quickjs.JSCallFunction { *; }
