# Add project specific ProGuard rules here.
# Keep game state and models
-keepattributes *Annotation*
-keep class com.frogconnect2.** { *; }

# Don't warn about Android web views
-dontwarn android.webkit.**

# Keep Compose classes
-keep class androidx.compose.** { *; }

# Keep Room entities
-keep class * extends androidx.room.Entity { *; }
