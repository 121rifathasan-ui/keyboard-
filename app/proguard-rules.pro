# Keep IME service, MainActivity, and Unity Ads classes for Play Store release builds (R8/ProGuard)
-keep class com.example.ime.LipiInputMethodService { *; }
-keep class com.example.MainActivity { *; }
-keepattributes SourceFile,LineNumberTable

# Unity Ads SDK keep rules
-keepattributes JavascriptInterface
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keep class com.unity3d.ads.** { *; }
-keep class com.unity3d.services.** { *; }
-dontwarn com.unity3d.services.**
