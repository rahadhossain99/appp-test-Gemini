# Preserve source file names and line numbers for readable stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Lumi AI data models and serialization helpers
-keep class com.lumi.ai.data.** { *; }
-keepclassmembers class com.lumi.ai.data.** { *; }

# Keep enums cleanly for JSON and state mapping
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep AndroidViewModel subclasses and constructors
-keep class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Keep org.json classes used by ChatHistoryStore and GeminiApiClient
-keep class org.json.** { *; }
-dontwarn org.json.**

# Strip verbose debug logs in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}
