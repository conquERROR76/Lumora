# ProGuard / R8 rules for Lumora Release APK

-keep class com.bykyo.lumora.MainActivity { *; }
-keep class com.bykyo.lumora.core.display.AmoledLightActivity { *; }
-keep class com.bykyo.lumora.core.service.LumoraNotificationListenerService { *; }
-keep class com.bykyo.lumora.core.service.LumoraBootReceiver { *; }

-keepclassmembers enum com.bykyo.lumora.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}
