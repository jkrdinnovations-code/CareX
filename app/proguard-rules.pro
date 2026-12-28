# Care X (com.jkrdinnovations.carex / com.example) - Production R8 / ProGuard Rules

# 1. Stack traces, line numbers, annotations & @Keep
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,EnclosingMethod,InnerClasses,Signature,RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations,AnnotationDefault
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

# 2. App entry points (Both com.example & com.jkrdinnovations.carex)
-keep public class com.example.MainActivity { *; }
-keep public class com.jkrdinnovations.carex.MainActivity { *; }
-keep public class * extends android.app.Application {
    public <init>();
}
-keep public class * extends android.app.Activity {
    public <init>(...);
}
-keep public class * extends android.app.Service {
    public <init>();
}
-keep public class * extends android.content.BroadcastReceiver {
    public <init>();
}
-keep public class * extends android.appwidget.AppWidgetProvider {
    public <init>();
}

# 3. Jetpack Glance AppWidget, Receiver & ActionCallback
-keep class * extends androidx.glance.appwidget.GlanceAppWidget {
    public <init>(...);
    public *;
}
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    public <init>(...);
    public *;
}
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>(...);
    public *;
}
-keep class androidx.glance.appwidget.** { *; }
-keep class androidx.glance.state.** { *; }
-keep class androidx.glance.action.** { *; }
-keep class com.example.widget.** { *; }
-keep class com.jkrdinnovations.carex.**widget** { *; }
-keep class com.jkrdinnovations.carex.**Widget** { *; }

# 4. Jetpack Compose runtime & compiler metadata
-keepclassmembers class * {
    @androidx.compose.runtime.Composable *;
}
-keep class androidx.compose.runtime.Composer { *; }
-keep class androidx.compose.runtime.snapshots.** { *; }
-keep class androidx.compose.runtime.internal.** { *; }

# 5. Kotlin coroutines & reflection safety
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
-keep class kotlin.reflect.** { *; }
-keep class kotlin.Metadata { *; }

# 6. Kotlinx serialization & JSON model safety
-keepattributes *Annotation*,InnerClasses
-keep,includedescriptorclasses class **$$serializer { *; }
-keepclassmembers class com.example.** {
    *** Companion;
}
-keepclassmembers class com.jkrdinnovations.carex.** {
    *** Companion;
}

# 7. Local data models, enums & ViewModels
-keep class com.example.data.** { *; }
-keepclassmembers enum com.example.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class com.jkrdinnovations.carex.data.** { *; }
-keepclassmembers enum com.jkrdinnovations.carex.data.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
-keep class **ViewModel** {
    public <init>(...);
    public *;
}

# 8. Suppressed warnings
-dontwarn androidx.glance.**
-dontwarn androidx.datastore.**
-dontwarn androidx.compose.**
-dontwarn kotlinx.coroutines.**
-dontwarn kotlinx.serialization.**
