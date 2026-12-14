LOCAL_PATH := $(call my-dir)

# --- Define CURL Prebuilt ---
include $(CLEAR_VARS)
LOCAL_MODULE := curl_static
LOCAL_SRC_FILES := src/static/curl/$(TARGET_ARCH_ABI)/libcurl.a
include $(PREBUILT_STATIC_LIBRARY)

# --- Module: palmeiras ---
include $(CLEAR_VARS)

LOCAL_MODULE    := native

LOCAL_SRC_FILES := \
    src/Client.cpp \
    src/Namegun.cpp \
    src/Socket/client.cpp \
    src/MemfdHelper.cpp

LOCAL_C_INCLUDES := \
    $(LOCAL_PATH)/src \
    $(LOCAL_PATH)/src/Includes \
    $(LOCAL_PATH)/src/Includes/curl \
    $(LOCAL_PATH)/src/Socket \
    $(LOCAL_PATH)/src/Unity

# Flags de compilação
LOCAL_CFLAGS    := -Wno-error=format-security -fpermissive -fvisibility=hidden -fexceptions -frtti -DNDEBUG -Os -fdata-sections -ffunction-sections
LOCAL_CPPFLAGS  := -fvisibility=hidden -DNDEBUG -std=c++17 -fexceptions -frtti -Os -fdata-sections -ffunction-sections
LOCAL_LDFLAGS   := -Wl,--exclude-libs,ALL -s -latomic -Wl,--gc-sections
LOCAL_LDLIBS    := -llog -landroid -lz

# Linka apenas a biblioteca estática do Curl.
LOCAL_STATIC_LIBRARIES := curl_static

LOCAL_ARM_MODE  := arm

include $(BUILD_SHARED_LIBRARY)

# --- Module: UtilityHelper ---
include $(CLEAR_VARS)
LOCAL_MODULE := BKLKILL
LOCAL_SRC_FILES := src/Server.cpp src/Socket/server.cpp
LOCAL_C_INCLUDES := $(LOCAL_PATH)/src $(LOCAL_PATH)/src/Includes
LOCAL_CPPFLAGS  := -fvisibility=hidden -DNDEBUG -std=c++17 -fexceptions -frtti
LOCAL_CFLAGS    := -Wno-error=format-security -fpermissive -fvisibility=hidden -fexceptions -frtti -DNDEBUG
LOCAL_LDFLAGS   := -Wl,--exclude-libs,ALL -s
LOCAL_LDLIBS    := -llog -lz
LOCAL_ARM_MODE  := arm
include $(BUILD_EXECUTABLE)
