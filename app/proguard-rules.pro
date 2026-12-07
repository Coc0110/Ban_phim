# Keep custom views inflated via XML layouts
-keep public class com.banphim.ui.** {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

-keep public class com.banphim.drawing.** {
    public <init>(android.content.Context);
    public <init>(android.content.Context, android.util.AttributeSet);
    public <init>(android.content.Context, android.util.AttributeSet, int);
}

# Keep enum values/valueOf used with SharedPreferences persistence
-keepclassmembers enum com.banphim.drawing.PenStyle {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep entry points declared in AndroidManifest.xml
-keep public class com.banphim.MainActivity
-keep public class com.banphim.SettingsActivity
-keep public class com.banphim.GuideActivity
-keep public class com.banphim.ime.DrawingKeyboardService
