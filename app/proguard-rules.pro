# Hazri Pro (Free & Fast) ProGuard / R8 Rules
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep Room entities & DAOs
-keep class com.starboyzind.hazripro.data.db.** { *; }

# Keep AppConfig constants
-keep class com.starboyzind.hazripro.AppConfig { *; }
