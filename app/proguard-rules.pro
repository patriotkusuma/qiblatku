# Qiblatku: jembatan JNI ke inti Rust dipanggil berdasarkan nama.
-keep class id.qiblatku.app.RustBridge { *; }
-keepclasseswithmembernames class * {
    native <methods>;
}
