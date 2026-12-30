# Add project specific ProGuard rules here.
-keep class com.example.webviewdebug.JsBridge { *; }
-keepclassmembers class com.example.webviewdebug.JsBridge {
    @android.webkit.JavascriptInterface <methods>;
}
