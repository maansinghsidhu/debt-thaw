# R8 / ProGuard keep rules for DebtThaw (io.appfactory.debtthaw)
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod, Exceptions, RuntimeVisibleParameterAnnotations
-dontwarn kotlin.annotations.jvm.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn org.slf4j.**

# kotlinx.serialization (models, enums, serializers, companions)
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-dontwarn kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class io.appfactory.debtthaw.**.**$$serializer { *; }
-keepclassmembers class io.appfactory.debtthaw.**.** {
    *** Companion;
}
-keepclasseswithmembers class io.appfactory.debtthaw.**.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-keep @kotlinx.serialization.Serializable class io.appfactory.debtthaw.domain.model.** { *; }
-keepclassmembers enum io.appfactory.debtthaw.domain.model.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Room database, entities, DAOs, and generated *_Impl classes
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep class * extends androidx.room.RoomOpenHelper { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao class * { *; }
-keep class io.appfactory.debtthaw.data.local.**_Impl { *; }

# Pure-Kotlin domain engines
-keep class io.appfactory.debtthaw.domain.engine.** { *; }

# Glance Home Screen Widgets & BroadcastReceivers
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidget { *; }
-keep class io.appfactory.debtthaw.platform.DebtThawWidget { *; }
-keep class io.appfactory.debtthaw.platform.DebtThawWidgetReceiver { *; }

# Play-flavor Firebase AI Logic, Firebase Auth, Firestore & Credential Manager (no-op in FOSS)
-dontwarn com.google.firebase.ai.**
-dontwarn com.google.firebase.auth.**
-dontwarn com.google.firebase.firestore.**
-dontwarn io.ktor.**
-dontwarn androidx.credentials.**
-dontwarn com.android.billingclient.**
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# Coroutines
-dontwarn kotlinx.coroutines.debug.**
