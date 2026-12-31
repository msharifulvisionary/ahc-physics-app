# ProGuard / R8 rules for AHC Physics – Student Companion

# Preserve Glance AppWidget ActionCallback zero-argument constructors
-keep class * implements androidx.glance.appwidget.action.ActionCallback {
    public <init>();
}

# Preserve Glance AppWidget receivers and callbacks
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    public <init>();
}
-keep class com.example.widget.** { *; }

# Preserve WorkManager Workers
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}

# Preserve Moshi-generated adapters and DTOs
-keep class com.squareup.moshi.** { *; }
-keepclasseswithmembers class * {
    @com.squareup.moshi.* <methods>;
}
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class com.example.data.remote.** { *; }

# Preserve Room entities and database constructors
-keep class * extends androidx.room.RoomDatabase {
    public <init>();
}

# Preserve line numbers for readable crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
