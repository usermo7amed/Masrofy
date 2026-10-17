# ==============================================================================
# Masrofy Proguard & R8 Optimization Rules
# ==============================================================================

# Keep line numbers and source file attributes for stack traces
-keepattributes SourceFile,LineNumberTable
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# ------------------------------------------------------------------------------
# Kotlinx Serialization
# ------------------------------------------------------------------------------
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <init>(...);
}
-keepclassmembers class * {
    *** Companion;
}
-keepclasseswithmembers class * {
    *** Companion;
}
-keep class kotlinx.serialization.** { *; }

# ------------------------------------------------------------------------------
# Room 3 & SQLite Bundled
# ------------------------------------------------------------------------------
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
-keep class androidx.sqlite.db.** { *; }
-keep class androidx.sqlite.driver.bundled.** { *; }

# ------------------------------------------------------------------------------
# MPAndroidChart
# ------------------------------------------------------------------------------
-keep class com.github.mikephil.charting.** { *; }
-dontwarn com.github.mikephil.charting.**

# ------------------------------------------------------------------------------
# FastExcel Writer (Core Module Exporter)
# ------------------------------------------------------------------------------
-keep class org.dhatim.fastexcel.** { *; }
-dontwarn org.dhatim.fastexcel.**

# ------------------------------------------------------------------------------
# FastExcel Reader + aalto-xml (StAX references missing on Android)
# javax.xml.stream.* is Java SE only — aalto-xml references it at class-load
# time but the actual Android read path doesn't invoke those code paths.
# We suppress all missing-class errors for the entire stax2/aalto stack.
# ------------------------------------------------------------------------------
-keep class org.dhatim.fastexcel.reader.** { *; }
-dontwarn org.dhatim.fastexcel.reader.**
-keep class com.fasterxml.aalto.** { *; }
-dontwarn com.fasterxml.aalto.**
-keep class org.codehaus.stax2.** { *; }
-dontwarn org.codehaus.stax2.**
-dontwarn javax.xml.stream.XMLInputFactory
-dontwarn javax.xml.stream.XMLReporter
-dontwarn javax.xml.stream.XMLResolver
-dontwarn javax.xml.stream.util.XMLEventAllocator

# ------------------------------------------------------------------------------
# DataStore & Protobuf
# ------------------------------------------------------------------------------
-keepclassmembers class * extends androidx.datastore.preferences.core.Preferences { *; }

# ------------------------------------------------------------------------------
# Core App Domain Models (Ensure serialization & reflection safety)
# ------------------------------------------------------------------------------
-keep class com.masrofy.core.model.** { *; }
-keep class com.masrofy.app.data.local.** { *; }
