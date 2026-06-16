# Production Obfuscation Optimization configuration for Smart Study Companion
# ----------------------------------------------------------------------------

# Keep Room database schemas intact
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }

# Keep all models inside serialize packets
-keep class com.example.data.** { *; }
-keep @com.squareup.moshi.JsonClass class * { *; }

# Keeping Retrofit HTTP APIs structured correctly for reflection invocation
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers class * {
    @retrofit2.http.** <methods>;
}

# Preserve coroutines reflection hooks
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class * extends kotlinx.coroutines.AbstractCoroutine { *; }

# Hide original filenames safely for source code protection
-keepattributes SourceFile, LineNumberTable
-renamesourcefileattribute SourceFile

