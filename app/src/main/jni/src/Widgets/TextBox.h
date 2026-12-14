class TextBox {
public:
    void create(JNIEnv* env, const char* hint, jint ID) {
        jclass CMenu = env->FindClass("com/bernzy/Floater");
        jmethodID MText = env->GetStaticMethodID(CMenu, "addTextBox", "(Ljava/lang/String;I)V");
        env->CallStaticVoidMethod(CMenu, MText, env->NewStringUTF(hint), ID);
    }
};