# Care X (com.jkrdinnovations.carex) — Production R8 / ProGuard Rules
# Hardened for isMinifyEnabled = true with Jetpack Compose, Glance AppWidget, and serialization.

# Preserve stack trace line numbers and generic/annotation metadata
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,EnclosingMethod,InnerClasses,Signature,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault
-keep @androidx.annotation.Keep class * { *; }

# Jetpack Glance AppWidget, Receiver, ActionCallback & internal state/protobuf
-keep class * extends androidx.glance.appwidget.GlanceAppWidget {
    public <init>();
    public *;
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    public <init>();
    public *;
}
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
    public *;
}
-keep class androidx.glance.appwidget.** { *; }
-keep class androidx.glance.state.** { *; }
-keep class androidx.glance.action.** { *; }
-keep class com.example.widget.WidgetXGlanceWidget { *; }
-keep class com.example.widget.WidgetXGlanceReceiver { *; }
-keep class com.example.widget.WidgetXRefreshAction { *; }
-dontwarn androidx.glance.**
-dontwarn androidx.datastore.**

# Jetpack Compose runtime & compiler-generated metadata
-dontwarn androidx.compose.**
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}
-keep class androidx.compose.runtime.Composer { *; }
-keep class androidx.compose.runtime.snapshots.** { *; }

# Kotlin coroutines & serialization metadata safety
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class **
-keepclasseswithmembers class <1>$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepattributes *Annotation*
-dontwarn kotlinx.serialization.**

# Care X local data models & enums (Widget X, AuditSnapshot history)
-keepclassmembers class com.example.data.** { *; }
-keepclassmembers enum com.example.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Android entry points
-keep public class com.example.MainActivity { *; }
-keep public class * extends android.appwidget.AppWidgetProvider {
    public <init>();
}
