# AndraxAI ProGuard Rules

# Keep Application class
-keep class com.andrax.ai.AndraxAIApplication { *; }

# Keep Model classes for serialization
-keep class com.andrax.ai.ai.** { *; }
-keep class com.andrax.ai.termux.** { *; }

# Keep ONNX Runtime
-keep class com.microsoft.onnxruntime.** { *; }
-dontwarn com.microsoft.onnxruntime.**

# Keep OkHttp/Gson
-keep class okhttp3.** { *; }
-keep class com.google.gson.** { *; }
-dontwarn okhttp3.**
-dontwarn com.google.gson.**

# Keep Kotlin Coroutines
-keep class kotlinx.coroutines.** { *; }
-dontwarn kotlinx.coroutines.**

# Keep Room
-keep class androidx.room.** { *; }
-keep class com.andrax.ai.data.** { *; }

# Keep DataStore
-keep class androidx.datastore.** { *; }

# Keep Compose
-keep class androidx.compose.** { *; }
-dontwarn androidx.compose.**

# Keep Material3
-keep class com.google.android.material.** { *; }

# Keep Termux API
-keep class com.termux.** { *; }
-dontwarn com.termux.**

# Keep Timber
-keep class com.jakewharton.timber.** { *; }

# Keep Parcelize
-keep class **$$Parcelize { *; }

# Remove logging in release
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
}

# Optimize
-optimizationpasses 5
-allowaccessmodification
-mergeinterfacesaggressively