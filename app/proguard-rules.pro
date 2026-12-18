-keepattributes *Annotation*
-keepattributes Signature
-keepattributes InnerClasses
-keepattributes EnclosingMethod

# Kotlinx Serialization
-keepattributes SourceFile,LineNumberTable
-keep class * extends kotlinx.serialization.KSerializer { *; }
-keepclassmembers class com.ardy.arenglish.data.remote.** { *; }
-keepclassmembers class com.ardy.arenglish.data.local.** { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
