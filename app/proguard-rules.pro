# Kotlin
-keepattributes *Annotation*, InnerClasses, Signature, EnclosingMethod
-dontwarn kotlin.**

# kotlinx-serialization
-keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
-keepclasseswithmembers class com.shazaya.app.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.shazaya.app.**$$serializer { *; }

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Coroutines
-dontwarn kotlinx.coroutines.**

# yt-dlp-android
-keep class com.yausername.** { *; }
-dontwarn com.yausername.**

# FFmpegKit
-keep class com.arthenica.ffmpegkit.** { *; }
-keep class dev.ffmpegkit.** { *; }

# libtorrent4j
-keep class org.libtorrent4j.** { *; }
-keep class org.libtorrent4j.swig.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

# Jsoup
-dontwarn org.jsoup.**

# Security / Biometric
-keep class androidx.security.crypto.** { *; }
-keep class androidx.biometric.** { *; }

# Media3
-keep class androidx.media3.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
