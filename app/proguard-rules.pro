# 1. More aggressive renaming
-optimizationpasses 5
-allowaccessmodification
-overloadaggressively
-repackageclasses ''
-dontusemixedcaseclassnames
-renamesourcefileattribute SourceFile

# 2. Maximum Metadata Stripping
# This removes lines numbers, source files, and generic signatures
-keepattributes !*Annotation*,!Signature,!InnerClasses,!EnclosingMethod,!SourceFile,!LineNumberTable

# 3. Kill the Logs
# This is vital. It physically removes Log.d/i/v calls from the dex
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

# 4. Preserve apenas os pontos de entrada; membros comuns podem ser renomeados
-keepnames class com.bernzy.MainActivity
-keepnames class com.bernzy.LoginActivity

# 5. JNI Protection (Necessary since you use NDK)
# Os símbolos JNI precisam manter o nome da classe e dos métodos nativos;
# campos e métodos Java não nativos continuam disponíveis para o R8 renomear.
-keep class com.bernzy.Initialize { native <methods>; }
-keep class com.bernzy.Floater { native <methods>; }
-keep class com.bernzy.ESPView { native <methods>; }
-keep class com.bernzy.AccessRuntime { native <methods>; }
-keepclassmembers class com.bernzy.MainActivity {
    void Funçoes(java.lang.String, java.lang.String, java.lang.String, java.lang.String);
}
-keepclassmembers class com.bernzy.Floater {
    public static void manageShortcutButton(int, java.lang.String, int);
    public static void addCategory(java.lang.String);
    public static void addSeekBar(java.lang.String, int, int, java.lang.String, int);
    public static void addSwitch(java.lang.String, int);
    public static void addButton(java.lang.String, int);
    public static void addTab(java.lang.String);
    public static void useSettingsColumn();
    public static void addTextBox(java.lang.String, int);
}
-keepclassmembers class com.bernzy.ESPView {
    public *** Draw*(...);
}
-keepclassmembers class com.microsoft.xboxone.Protector {
    public static java.lang.String getUrl();
    public static java.lang.String getOwner();
    public static java.lang.String getName();
    public static java.lang.String getVer();
}

# 6. libsu (Required to keep root functions working)
-keep class com.topjohnwu.libsu.** { *; }
