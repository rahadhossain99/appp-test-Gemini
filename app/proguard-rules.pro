# Keep Lumi AI data models & serialization helpers
-keep class com.lumi.ai.data.** { *; }
-keepclassmembers class com.lumi.ai.data.** { *; }

# Keep enums used in persistence and UI state
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep AndroidViewModel constructors
-keep class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}
-keep class * extends androidx.lifecycle.ViewModel {
    public <init>(...);
}

# Keep org.json classes used by ChatHistoryStore and GeminiApiClient
-keep class org.json.** { *; }
-dontwarn org.json.**

# Preserve readable stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes Signature,InnerClasses,EnclosingMethod
