# FFmpegKit Proguard rules
-keep class com.arthenica.ffmpegkit.** { *; }
-dontwarn com.arthenica.ffmpegkit.**
-keep class com.arthenica.smartexception.** { *; }
-dontwarn com.arthenica.smartexception.**

# Room Proguard rules
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Application Models
-keep class com.videoconverter.data.model.** { *; }
-keep class com.videoconverter.data.local.entity.** { *; }

# Google Mobile Ads (AdMob) & UMP Consent SDK
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**

# Security, Network & Anti-Tamper Core
-keep class com.videoconverter.security.SecurityGuard { *; }
-keep class com.videoconverter.ads.AdMobManager { *; }
-keep class com.videoconverter.ads.ConsentManager { *; }
-keep class com.videoconverter.ads.ProFeatureManager { *; }
-keep class com.videoconverter.util.NetworkMonitor { *; }

# Anti-Reverse Engineering & Integrity Protections
-repackageclasses ''
-allowaccessmodification
