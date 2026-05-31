# MediPredict ProGuard rules

# Keep Retrofit interfaces
-keep interface com.medipredict.network.** { *; }

# Keep Gson model classes
-keep class com.medipredict.models.** { *; }
-keepclassmembers class com.medipredict.models.** { *; }

# Retrofit
-keepattributes Signature
-keepattributes Exceptions
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# OkHttp
-keep class okhttp3.** { *; }
-keep interface okhttp3.** { *; }

# Gson
-keep class com.google.gson.** { *; }
-keep class * implements com.google.gson.TypeAdapterFactory
-keep class * implements com.google.gson.JsonSerializer
-keep class * implements com.google.gson.JsonDeserializer

# Lottie
-keep class com.airbnb.lottie.** { *; }
