#ifndef TAB_H
#define TAB_H

#include <jni.h>

class Tab {
public:
    void create(JNIEnv* env, const char* name) {
        jclass CMenu = env->FindClass("com/bernzy/Floater");
        jmethodID MTab = env->GetStaticMethodID(CMenu, "addTab", "(Ljava/lang/String;)V");
        env->CallStaticVoidMethod(CMenu, MTab, env->NewStringUTF(name));
    }

    void settingsColumn(JNIEnv* env) {
        jclass CMenu = env->FindClass("com/bernzy/Floater");
        jmethodID method = env->GetStaticMethodID(CMenu, "useSettingsColumn", "()V");
        if (method != nullptr) env->CallStaticVoidMethod(CMenu, method);
        env->DeleteLocalRef(CMenu);
    }
};

#endif
