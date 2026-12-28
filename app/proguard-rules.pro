# Care X (com.jkrdinnovations.carex) — Production R8 / ProGuard Rules
# Hardened for R8 Full Mode (isMinifyEnabled = true) with Jetpack Compose, Glance AppWidget,
# WorkManager / Room (transitive via Glance), androidx.startup, and ViewModel reflection.

# Preserve stack trace line numbers and generic/annotation metadata
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,EnclosingMethod,InnerClasses,Signature,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault
-keep @androidx.annotation.Keep class * { *; }

# CRITICAL COLD-START FIX: Room / WorkManager (transitive via androidx.glance:glance-appwidget:1.1.1)
# room-runtime 2.2.5 and work-runtime 2.7.1 consumer rules omit `{ <init>(); }`, causing R8 Full Mode
# to strip androidx.work.impl.WorkDatabase_Impl.<init>() and InputMerger.<init>().
# Without these rules, InitializationProvider.onCreate() crashes before MainActivity.onCreate().
-keep class * extends androidx.room.RoomDatabase {
    public <init>();
    *;
}
-keep class androidx.work.impl.WorkDatabase_Impl {
    public <init>();
    *;
}
-keep class * extends androidx.work.InputMerger {
    public <init>();
}
-keep public class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * extends androidx.work.Worker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class androidx.work.WorkerParameters { *; }
-keep class androidx.work.impl.background.systemjob.SystemJobService {
    public <init>();
}
-keep class * implements androidx.startup.Initializer {
    public <init>();
    public *;
}

# AndroidX Lifecycle ViewModel / AndroidViewModel reflective constructors (by viewModels())
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    public <init>();
}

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
-keepclassmembers class * extends androidx.glance.appwidget.protobuf.GeneratedMessageLite {
    <fields>;
}
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}
-keep class com.jkrdinnovations.carex.widget.WidgetXGlanceWidget { *; }
-keep class com.jkrdinnovations.carex.widget.WidgetXGlanceReceiver { *; }
-keep class com.jkrdinnovations.carex.widget.WidgetXRefreshAction { *; }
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
-keepclassmembers class com.jkrdinnovations.carex.data.** { *; }
-keepclassmembers enum com.jkrdinnovations.carex.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Android entry points
-keep public class com.jkrdinnovations.carex.MainActivity { *; }
-keep public class * extends android.app.Application {
    public <init>();
    public *;
}
-keep public class * extends android.appwidget.AppWidgetProvider {
    public <init>();
}
