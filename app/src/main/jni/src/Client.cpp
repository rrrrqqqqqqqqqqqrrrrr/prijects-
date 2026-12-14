#include <pthread.h>
#include <jni.h>
#include <src/Socket/client.h>
#include "src/Includes/obfuscate.h"
#include <sys/stat.h>
#include <src/Widgets/ImportWidgets.h>
#include <src/Includes/http.h>
#include "src/Unity/Vector3.hpp"
#include "src/Unity/Vector2.hpp"
#include "src/Unity/Unity.h"
#include "src/Unity/ESP.h"
#include "Includes/Logger.h"
#include "Includes/Utils.h"
#include "src/Widgets/Methods.h"
#include <cmath>
#include <algorithm>
#include <cstdio>
#include <cstring>
#include "Client.h"
#include "BooleanClient.h"

#include <curl/curl.h>
#include "src/Includes/json.h"
#include <android/log.h>
#include <thread>
#include <atomic>
#include <chrono>
#include <cstdlib>
#include <fstream>
#include <sstream>
#include <errno.h>
#include "Namegun.h"

extern bool g_useKernelDriver;


extern "C" JNIEXPORT void JNICALL
Java_com_bernzy_LoginActivity_setKernelDriverMode(JNIEnv *env, jclass clazz, jboolean enable) {
    g_useKernelDriver = enable;
}

extern "C" JNIEXPORT void JNICALL
Java_com_bernzy_LoginActivity_setGameVersionNative(JNIEnv *env, jclass clazz, jstring version) {
    const char *versionStr = env->GetStringUTFChars(version, nullptr);
    g_selectedVersion = std::string(versionStr);
    env->ReleaseStringUTFChars(version, versionStr);
    if (isConnected()) {
        int index = (g_selectedVersion == "v2.133.x") ? 1 : 0;
        SendVersionToServer(index);
    }
}

using json = nlohmann::json;
bool showDive = false;
bool showScale = false;
bool showGhost = false;
bool showMark = false;

struct MemoryChunk {
    char *memory;
    size_t size;
};

int g_screenWidth, g_screenHeight;

struct {
    bool connectClient = false;
    std::string server_msg = "Waiting...";
} Connection;

ESP espOverlay;

std::atomic<int> uisid2iuwaw(8261);
int kbjisui8821 = 0;


extern "C" JNIEXPORT void JNICALL
Java_com_bernzy_Floater_ChangesString(JNIEnv *env, jclass clazz, jint id, jstring value) {
    if (value != nullptr) {
        const char *nativeString = env->GetStringUTFChars(value, 0);
        if (nativeString != nullptr) env->ReleaseStringUTFChars(value, nativeString);
    }
}

static size_t WriteMemoryCallback(void *contents, size_t size, size_t nmemb, void *userp) {
    size_t realsize = size * nmemb;
    struct MemoryChunk *mem = (struct MemoryChunk *)userp;
    char *ptr = (char *)realloc(mem->memory, mem->size + realsize + 1);
    if (!ptr) return 0;
    mem->memory = ptr;
    memcpy(&(mem->memory[mem->size]), contents, realsize);
    mem->size += realsize;
    mem->memory[mem->size] = 0;
    return realsize;
}

uint64_t computeFileFingerprint(const std::string& filePath) {
    std::ifstream file(filePath, std::ios::binary);
    if (!file) return 0;

    uint64_t fingerprint = 14695981039346656037ULL;
    char byte;
    while (file.get(byte)) {
        fingerprint ^= (uint8_t)byte;
        fingerprint *= 1099511628211ULL;
    }
    file.close();
    return fingerprint;
}

std::string getApkPath(JNIEnv* env, jobject context) {
    jclass contextClass = env->GetObjectClass(context);
    jmethodID getPackageCodePath = env->GetMethodID(contextClass, "getPackageCodePath", "()Ljava/lang/String;");
    jstring pathJstr = (jstring)env->CallObjectMethod(context, getPackageCodePath);
    const char* pathCstr = env->GetStringUTFChars(pathJstr, nullptr);
    std::string apkPath(pathCstr);
    env->ReleaseStringUTFChars(pathJstr, pathCstr);
    env->DeleteLocalRef(pathJstr);
    env->DeleteLocalRef(contextClass);
    return apkPath;
}

std::string getPrivateCacheDir(JNIEnv* env, jobject context) {
    jclass contextClass = env->GetObjectClass(context);
    jmethodID getCacheDir = env->GetMethodID(contextClass, "getCacheDir", "()Ljava/io/File;");
    jobject cacheFile = env->CallObjectMethod(context, getCacheDir);
    jclass fileClass = env->GetObjectClass(cacheFile);
    jmethodID getAbsolutePath = env->GetMethodID(fileClass, "getAbsolutePath", "()Ljava/lang/String;");
    jstring pathJstr = (jstring)env->CallObjectMethod(cacheFile, getAbsolutePath);
    const char* pathCstr = env->GetStringUTFChars(pathJstr, nullptr);
    std::string cachePath(pathCstr);
    env->ReleaseStringUTFChars(pathJstr, pathCstr);
    env->DeleteLocalRef(pathJstr);
    env->DeleteLocalRef(cacheFile);
    env->DeleteLocalRef(fileClass);
    env->DeleteLocalRef(contextClass);
    return cachePath + "/.hashdata/";
}

bool retrieveProtectedData(const std::string& url, const std::string& outputPath) {
    CURL* curl = curl_easy_init();
    if (!curl) return false;
    FILE* fp = fopen(outputPath.c_str(), "wb");
    if (!fp) {
        curl_easy_cleanup(curl);
        return false;
    }
    curl_easy_setopt(curl, CURLOPT_URL, url.c_str());
    curl_easy_setopt(curl, CURLOPT_WRITEFUNCTION, fwrite);
    curl_easy_setopt(curl, CURLOPT_WRITEDATA, fp);
    curl_easy_setopt(curl, CURLOPT_SSL_VERIFYPEER, 0L);
    curl_easy_setopt(curl, CURLOPT_SSL_VERIFYHOST, 0L);
    curl_easy_setopt(curl, CURLOPT_TIMEOUT, 10L);
    curl_easy_setopt(curl, CURLOPT_FOLLOWLOCATION, 1L);

    CURLcode res = curl_easy_perform(curl);
    long http_code = 0;
    curl_easy_getinfo(curl, CURLINFO_RESPONSE_CODE, &http_code);
    fclose(fp);
    curl_easy_cleanup(curl);

    if (res != CURLE_OK || http_code != 200) {
        return false;
    }
    return true;
}

std::string decryptXor(const std::string& data, const std::string& key) {
    std::string result = data;
    for (size_t i = 0; i < result.size(); ++i) {
        result[i] ^= key[i % key.size()];
    }
    return result;
}

bool ShowEspwea(JNIEnv* env, jobject context) {
    std::string apkPath = getApkPath(env, context);
    if (apkPath.empty()) {
        return false;
    }
    uint64_t actualHash = computeFileFingerprint(apkPath);
    if (actualHash == 0) {
        return false;
    }
    std::string hashDir = getPrivateCacheDir(env, context);
    if (mkdir(hashDir.c_str(), 0700) == -1 && errno != EEXIST) {
        return false;
    }
    std::string url = "Your_Url";
    std::string localFile = hashDir + "Name.bin";

    if (!retrieveProtectedData(url, localFile)) {
        return false;
    }
    std::ifstream file(localFile, std::ios::binary);
    if (!file) {
        return false;
    }
    std::string encryptedData((std::istreambuf_iterator<char>(file)), std::istreambuf_iterator<char>());
    file.close();
    std::string decrypted = decryptXor(encryptedData, "Your_secret_key");
    if (decrypted.empty()) {
        return false;
    }
    uint64_t expectedHash = std::stoull(decrypted);
    if (actualHash == expectedHash) {
        return true;
    } else {
        return false;
    }
}

bool ShowApk(JNIEnv* env, jobject context) {
    std::string apkPath = getApkPath(env, context);
    if (apkPath.empty()) return false;

    jclass zipFileClass = env->FindClass("java/util/zip/ZipFile");
    if (!zipFileClass) return false;

    jmethodID zipCtor = env->GetMethodID(zipFileClass, "<init>", "(Ljava/lang/String;)V");
    jstring jPath = env->NewStringUTF(apkPath.c_str());
    jobject zipFile = env->NewObject(zipFileClass, zipCtor, jPath);
    env->DeleteLocalRef(jPath);

    if (env->ExceptionCheck() || !zipFile) {
        env->ExceptionClear();
        env->DeleteLocalRef(zipFileClass);
        return false;
    }

    jmethodID entriesMethod = env->GetMethodID(zipFileClass, "entries", "()Ljava/util/Enumeration;");
    jobject entries = env->CallObjectMethod(zipFile, entriesMethod);
    if (env->ExceptionCheck() || !entries) {
        env->ExceptionClear();
        env->DeleteLocalRef(zipFile);
        env->DeleteLocalRef(zipFileClass);
        return false;
    }

    jclass enumClass = env->FindClass("java/util/Enumeration");
    jmethodID hasMore = env->GetMethodID(enumClass, "hasMoreElements", "()Z");
    jmethodID nextElem = env->GetMethodID(enumClass, "nextElement", "()Ljava/lang/Object;");
    jclass zipEntryClass = env->FindClass("java/util/zip/ZipEntry");
    jmethodID getName = env->GetMethodID(zipEntryClass, "getName", "()Ljava/lang/String;");

    bool foundBKLSEC = false;
    bool hasOtherLibrary = false;
    int dexCount = 0;

    while (env->CallBooleanMethod(entries, hasMore)) {
        if (env->ExceptionCheck()) { env->ExceptionClear(); break; }
        jobject entryObj = env->CallObjectMethod(entries, nextElem);
        if (env->ExceptionCheck() || !entryObj) { env->ExceptionClear(); break; }

        jstring entryNameJstr = (jstring)env->CallObjectMethod(entryObj, getName);
        if (env->ExceptionCheck() || !entryNameJstr) { env->ExceptionClear(); env->DeleteLocalRef(entryObj); continue; }

        const char* entryName = env->GetStringUTFChars(entryNameJstr, nullptr);
        std::string name(entryName);
        env->ReleaseStringUTFChars(entryNameJstr, entryName);
        env->DeleteLocalRef(entryNameJstr);
        env->DeleteLocalRef(entryObj);

        if (name.find("lib/") == 0 && name.find(".so") != std::string::npos) {
            size_t lastSlash = name.find_last_of('/');
            std::string baseName = (lastSlash != std::string::npos) ? name.substr(lastSlash + 1) : name;

            if (baseName == "libBKLSEC.so") {
                foundBKLSEC = true;
            } else {
                hasOtherLibrary = true;
            }
        }
        else if (name.length() >= 4 && name.substr(name.length() - 4) == ".dex") {
            dexCount++;
        }
    }

    env->DeleteLocalRef(entries);
    env->DeleteLocalRef(zipFile);
    env->DeleteLocalRef(zipFileClass);
    env->DeleteLocalRef(enumClass);
    env->DeleteLocalRef(zipEntryClass);

    if (!foundBKLSEC) return false;
    if (hasOtherLibrary) return false;
    if (dexCount > 3) return false;

    return true;
}

bool RunCheck(JNIEnv* env, jobject context) {
    if (!ShowEspwea(env, context)) {
        return false;
    }
    if (!ShowApk(env, context)) {
        return false;
    }
    return true;
}

void DrawESP(ESP esp) {
    const int screenHeight = esp.getHeight();
    const int screenWidth = esp.getWidth();
    if (!isConnected() || screenWidth <= 0 || screenHeight <= 0) return;

    if (pEspPlayer.Info) {
        const float topY = 44.0f;
        const float textSize = 18.0f;
        const char* watermark = "BernzyModz";
        Color white(255, 255, 255, 255);
        esp.DrawCenteredText(white, watermark, Vector2(screenWidth / 2.0f, topY), textSize);
    }

    if (kbjisui8821 != 9251) return;


    if (pEspPlayer.drawFov && pPlayer.AimFov > 0) {
        const float centerX = screenWidth / 2.0f;
        const float centerY = screenHeight / 2.0f;
        const float fovRadius = (pPlayer.AimFov / 180.0f) * (screenWidth * 0.55f);
        esp.DrawCircle(pEspPlayer.espColor, 0.0f,
                       Vector2(centerX, centerY), fovRadius);
    }

    Response response = getData(screenWidth, screenHeight);
    if (!response.Success && response.EnemiesInFront == 0 && response.EnemiesBehind == 0) return;

    // Use one stable stroke for the line and box, matching the text outline.
    // The old defaults were zero and could render differently across devices.
    const float espStrokeThickness = std::max(1.0f, std::min(2.0f,
            std::max(pEspPlayer.lineThickness, pEspPlayer.boxThickness)));
    const float textSize = pEspPlayer.textSize;
    auto drawCenteredPlainText = [&](const char* text, float centerX, float y,
                                    float size, Color color) {
        esp.DrawCenteredText(color, text, Vector2(centerX, y), size);
    };

    if (response.PlayerCount <= 0) return;

    auto validPoint = [](const Vector3& point) {
        return std::isfinite(point.X) && std::isfinite(point.Y) &&
               point.X >= -100.0f && point.X <= 100000.0f &&
               point.Y >= -100.0f && point.Y <= 100000.0f;
    };

    bool aimLineTargetFound = false;
    float aimLineTargetX = 0.0f;
    float aimLineTargetY = 0.0f;
    float closestAimDistanceSquared = 1.0e30f;
    const float aimLineFovRadius = (pPlayer.AimFov / 180.0f) * (screenWidth * 0.55f);
    if (pEspPlayer.aimLine && pPlayer.AimFov > 0.0f) {
        const float centerX = screenWidth * 0.5f;
        const float centerY = screenHeight * 0.5f;
        const float fovRadiusSquared = aimLineFovRadius * aimLineFovRadius;
        for (int i = 0; i < response.PlayerCount && i < maxplayerCount; ++i) {
            const auto& candidate = response.Players[i];
            if (candidate.Distancia < 0.1f || candidate.Distancia > 250.0f ||
                !validPoint(candidate.Head)) continue;
            const float dx = candidate.Head.X - centerX;
            const float dy = candidate.Head.Y - centerY;
            const float distanceSquared = dx * dx + dy * dy;
            if (distanceSquared <= fovRadiusSquared &&
                distanceSquared < closestAimDistanceSquared) {
                closestAimDistanceSquared = distanceSquared;
                aimLineTargetX = candidate.Head.X;
                aimLineTargetY = candidate.Head.Y;
                aimLineTargetFound = true;
            }
        }
    }
    if (aimLineTargetFound) {
        esp.DrawLine(Color(0, 255, 0, 255), espStrokeThickness,
                     Vector3(screenWidth * 0.5f, screenHeight * 0.5f, 0),
                     Vector3(aimLineTargetX, aimLineTargetY, 0));
    }

    for (int i = 0; i < response.PlayerCount && i < maxplayerCount; ++i) {
        const auto& player = response.Players[i];
        if (player.Distancia < 0.1f || player.Distancia > 250.0f) continue;
        if (!validPoint(player.Head) || !validPoint(player.Toe)) continue;

        const float top = std::min(player.Head.Y, player.Toe.Y);
        const float bottom = std::max(player.Head.Y, player.Toe.Y);
        const float rawHeight = bottom - top;
        if (!std::isfinite(rawHeight) || rawHeight < 8.0f) continue;

        // Make the box a little narrower on both sides and taller vertically.
        const float topPadding = std::min(23.0f, rawHeight * 0.20f);
        const float bottomPadding = std::min(10.0f, rawHeight * 0.09f);
        const float boxHeight = rawHeight + topPadding + bottomPadding;
        const float width = std::max(8.0f, rawHeight * 0.67f);
        const float boxY = top - topPadding;
        const float boxX = player.Head.X - width * 0.5f;
        if (boxX + width < -100.0f || boxX > screenWidth + 100.0f ||
            boxY + boxHeight < -100.0f || boxY > screenHeight + 100.0f) continue;

        Color playerColor = player.IsCaido ? Color(255, 0, 0, 255) : pEspPlayer.espColor;
        const Rect playerRect(boxX, boxY, width, boxHeight);

        if (pEspPlayer.espLinha) {
            const bool lineFromBottom = pEspPlayer.lineType == LINE_BOTTOM;
            const Vector3 lineStart(screenWidth * 0.5f,
                                    lineFromBottom ? screenHeight : 0.0f, 0);
            const bool showName = pEspPlayer.espName && player.PlayerName[0] != '\0';
            const bool showDistance = pEspPlayer.espDistance && !player.IsCaido;
            const float nameBaseline = boxY - 2.5f;
            const float distanceBaseline = boxY + boxHeight + textSize + 4.0f;
            const float endY = lineFromBottom
                    ? distanceBaseline + (showDistance ? 4.0f : 0.0f)
                    : (showName ? nameBaseline - textSize : boxY);
            esp.DrawLine(playerColor, espStrokeThickness, lineStart,
                         Vector3(boxX + width * 0.5f, endY, 0));
        }
        if (pEspPlayer.espCaixa) {
            if (pEspPlayer.boxType == BOX_FILLED || pEspPlayer.boxType == BOX_ROUNDED) {
                Color fill = playerColor;
                fill.a = pEspPlayer.boxType == BOX_ROUNDED ? 60 : 80;
                esp.DrawFilledRect(fill, Vector3(boxX, boxY, 0), width, boxHeight);
            }
            if (pEspPlayer.boxType == BOX_CORNER)
                esp.DrawBox4Line(playerRect, playerColor, espStrokeThickness);
            else
                esp.DrawBox(playerColor, espStrokeThickness, playerRect);
        }

        if (pEspPlayer.espHealth) {
            // Preserve the original position/size behavior; only slim it at distance.
            const float distanceScale = std::max(0.0f, std::min(1.0f,
                    (player.Distancia - 45.0f) / 80.0f));
            const float nearHealthBarWidth = std::max(3.0f,
                    std::min(6.0f, width * 0.10f));
            const float healthBarWidth = nearHealthBarWidth
                    - distanceScale * (nearHealthBarWidth - 0.75f);
            const float gapFade = std::max(0.0f, std::min(1.0f,
                    (45.0f - player.Distancia) / 40.0f));
            const float healthBarGap = gapFade * 8.0f;
            const float healthBarX = boxX - healthBarGap - healthBarWidth;
            const bool isBot = player.Name;
            const float healthMax = isBot ? 100.0f : 200.0f;
            const float healthValue = (isBot && player.Health <= 0)
                    ? healthMax : static_cast<float>(player.Health);
            esp.DrawVerticalHealthBar(Vector2(healthBarX, boxY), boxHeight,
                                      healthMax, healthValue, healthBarWidth, false);
        }

        if (pEspPlayer.espName && player.PlayerName[0] != '\0') {
            drawCenteredPlainText(player.PlayerName, boxX + width * 0.5f,
                                     boxY - 2.5f, textSize, playerColor);
        }

        if (pEspPlayer.espDistance && !player.IsCaido) {
            char distanceText[24];
            std::snprintf(distanceText, sizeof(distanceText), "%05.2fm", player.Distancia);
            drawCenteredPlainText(distanceText, boxX + width * 0.5f,
                                     boxY + boxHeight + textSize + 4.0f,
                                     textSize, playerColor);
        }
    }
}

void toggleShortcutInJava(JNIEnv *env, jclass clazz, int id, const char* name, int state) {
    jmethodID method = env->GetStaticMethodID(clazz, "manageShortcutButton", "(ILjava/lang/String;I)V");
    if (method) {
        jstring jname = env->NewStringUTF(name);
        env->CallStaticVoidMethod(clazz, method, id, jname, state);
        env->DeleteLocalRef(jname);
    }
}

extern "C"
JNIEXPORT void JNICALL
Java_com_bernzy_Floater_Functions(JNIEnv *env, jclass clazz) {
    Widget widget = Widget(env);
    if (uisid2iuwaw == 7821 ) {
        widget.AddTab(OBFUSCATE("Aimbot"));
        widget.Switch(OBFUSCATE("Aim Ombro"), 40);
        widget.SettingsColumn();
        widget.Switch(OBFUSCATE("Aim Line"), 39);
        widget.Switch(OBFUSCATE("Ignore Knocked"), 22);
        widget.Switch(OBFUSCATE("Draw AimFov"), 27);
        widget.SeekBar(OBFUSCATE("AimFov"), 0, 180, OBFUSCATE(""), 9);
        widget.AddTab(OBFUSCATE("Visuals"));
        widget.Switch(OBFUSCATE("TP Mark"), 38);
        widget.SettingsColumn();
        widget.Switch(OBFUSCATE("Under player"), 3);
        widget.Switch(OBFUSCATE("Scale Down"), 26);
        widget.Switch(OBFUSCATE("Ghost Hack"), 33);
        widget.AddTab(OBFUSCATE("Exploit"));
        widget.Switch(OBFUSCATE("Esp Line"), 11);
        widget.Switch(OBFUSCATE("Esp Box"), 12);
        widget.Switch(OBFUSCATE("Esp Distance"), 13);
        widget.Switch(OBFUSCATE("Esp Name"), 21);
        widget.Switch(OBFUSCATE("Esp Health"), 19);
        widget.SettingsColumn();
        widget.SeekBar(OBFUSCATE("ESP Color"), 0, 9, OBFUSCATE("Color"), 16);
        widget.SeekBar(OBFUSCATE("Line Type"), 0, 1, OBFUSCATE("LineType"), 18);
        widget.SeekBar(OBFUSCATE("Text Size"), 15, 25, OBFUSCATE(""), 20);
        widget.AddTab(OBFUSCATE("Settings"));
        widget.Switch(OBFUSCATE("TP Mark Shortcut"), 106);
        widget.SettingsColumn();
        widget.Switch(OBFUSCATE("Under player Shortcut"), 102);
        widget.Switch(OBFUSCATE("Scale Down Shortcut"), 103);
        widget.Switch(OBFUSCATE("Ghost Hack Shortcut"), 104);
    }
}

std::string do_curl(const std::string& url) {
    CURL *curl = curl_easy_init();
    std::string result = "";
    if(curl) {
        MemoryChunk chunk;
        chunk.memory = (char *)malloc(1);
        chunk.size = 0;
        curl_easy_setopt(curl, CURLOPT_URL, url.c_str());
        curl_easy_setopt(curl, CURLOPT_WRITEFUNCTION, WriteMemoryCallback);
        curl_easy_setopt(curl, CURLOPT_WRITEDATA, (void *)&chunk);
        curl_easy_setopt(curl, CURLOPT_SSL_VERIFYPEER, 0L);
        curl_easy_setopt(curl, CURLOPT_SSL_VERIFYHOST, 0L);
        curl_easy_setopt(curl, CURLOPT_TIMEOUT, 10L);
        CURLcode res = curl_easy_perform(curl);
        if(res == CURLE_OK) {
            result = std::string(chunk.memory, chunk.size);
        }
        curl_easy_cleanup(curl);
        free(chunk.memory);
    }
    return result;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_bernzy_Floater_approveLoginFromServer(JNIEnv *env, jclass clazz) {
    kbjisui8821 = 9251;
    uisid2iuwaw = 7821;
    Namegun::Init();
}

extern "C"
JNIEXPORT void JNICALL
Java_com_bernzy_Floater_ChangesID(JNIEnv *env, jclass clazz, jint id, jint value) {
    if (uisid2iuwaw == 7821) {
        switch (id) {
            case 40:
                pPlayer.AimOmbro = !pPlayer.AimOmbro;
                SendBool(60, pPlayer.AimOmbro);
                break;
            case 7:
                pPlayer.ChestRate = value;
                SendFloat(62, pPlayer.ChestRate);
                break;
            case 8:
                pPlayer.silen4a = !pPlayer.silen4a;
                SendBool(57, pPlayer.silen4a);
                break;
            case 9:
                pPlayer.AimFov = value;
                SendFloat(58, pPlayer.AimFov);
                break;
            case 10:
                pPlayer.AimDistance = value;
                SendFloat(59, pPlayer.AimDistance);
                break;
            case 11:
                pEspPlayer.espLinha = !pEspPlayer.espLinha;
                break;
            case 12:
                pEspPlayer.espCaixa = !pEspPlayer.espCaixa;
                break;
            case 13:
                pEspPlayer.espDistance = !pEspPlayer.espDistance;
                break;
            case 15:
                pEspPlayer.espIden360 = !pEspPlayer.espIden360;
                break;
            case 16:
                if (value == 0) pEspPlayer.espColor = Color(255, 255, 255, 255);
                else if (value == 1) pEspPlayer.espColor = Color(0, 255, 0, 255);
                else if (value == 2) pEspPlayer.espColor = Color(0, 0, 255, 255);
                else if (value == 3) pEspPlayer.espColor = Color(255, 0, 0, 255);
                else if (value == 4) pEspPlayer.espColor = Color(0, 0, 0, 255);
                else if (value == 5) pEspPlayer.espColor = Color(255, 255, 0, 255);
                else if (value == 6) pEspPlayer.espColor = Color(0, 255, 255, 255);
                else if (value == 7) pEspPlayer.espColor = Color(255, 0, 255, 255);
                else if (value == 8) pEspPlayer.espColor = Color(0, 80, 255, 255);
                else if (value == 9) pEspPlayer.espColor = Color(160, 32, 240, 255);
                break;
            case 18:
                pEspPlayer.lineType = static_cast<LineType>(value);
                break;
            case 19:
                pEspPlayer.espHealth = !pEspPlayer.espHealth;
                break;
            case 20:
                pEspPlayer.textSize = (float) value;
                break;
            case 21:
                pEspPlayer.espName = !pEspPlayer.espName;
                break;
            case 22:
                pPlayer.IgnoreKnock = !pPlayer.IgnoreKnock;
                SendBool(55, pPlayer.IgnoreKnock);
                break;
            case 27:
                pEspPlayer.drawFov = !pEspPlayer.drawFov;
                break;
            case 39:
                pEspPlayer.aimLine = !pEspPlayer.aimLine;
                break;
            case 36:
                pPlayer.KillInChest = !pPlayer.KillInChest;
                SendBool(45, pPlayer.KillInChest);
                break;
            case 70:
                pPlayer.HeadRate = value;
                SendFloat(70, pPlayer.HeadRate);
                break;
            case 3:
                pPlayer.DiveKill = !pPlayer.DiveKill;
                SendBool(59, pPlayer.DiveKill);
                if (showDive) {
                    toggleShortcutInJava(env, clazz, 3, "Under player", pPlayer.DiveKill ? 1 : 2);
                }
                break;
            case 102:
                showDive = !showDive;
                if (showDive) {
                    toggleShortcutInJava(env, clazz, 3, "Under player", pPlayer.DiveKill ? 1 : 2);
                } else {
                    toggleShortcutInJava(env, clazz, 3, "Under player", 0);
                }
                break;
            case 26:
                pPlayer.ScaleDown = !pPlayer.ScaleDown;
                SendBool(53, pPlayer.ScaleDown);
                if (showScale) {
                    toggleShortcutInJava(env, clazz, 26, "Scale Down", pPlayer.ScaleDown ? 1 : 2);
                }
                break;
            case 103:
                showScale = !showScale;
                if (showScale) {
                    toggleShortcutInJava(env, clazz, 26, "Scale Down", pPlayer.ScaleDown ? 1 : 2);
                } else {
                    toggleShortcutInJava(env, clazz, 26, "Scale Down", 0);
                }
                break;
            case 33:
                pPlayer.GhostHack = !pPlayer.GhostHack;
                SendBool(48, pPlayer.GhostHack);
                if (showGhost) {
                    toggleShortcutInJava(env, clazz, 33, "Ghost Hack", pPlayer.GhostHack ? 1 : 2);
                }
                break;
            case 104:
                showGhost = !showGhost;
                if (showGhost) {
                    toggleShortcutInJava(env, clazz, 33, "Ghost Hack", pPlayer.GhostHack ? 1 : 2);
                } else {
                    toggleShortcutInJava(env, clazz, 33, "Ghost Hack", 0);
                }
                break;
            case 38:
                pPlayer.TPMark = !pPlayer.TPMark;
                SendBool(43, pPlayer.TPMark);
                if (showMark) {
                    toggleShortcutInJava(env, clazz, 38, "TP Mark", pPlayer.TPMark ? 1 : 2);
                }
                break;
            case 106:
                showMark = !showMark;
                if (showMark) {
                    toggleShortcutInJava(env, clazz, 38, "TP Mark", pPlayer.TPMark ? 1 : 2);
                } else {
                    toggleShortcutInJava(env, clazz, 38, "TP Mark", 0);
                }
                break;
        }
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_bernzy_Floater_PxbftKZXivSr(JNIEnv *env, jclass type, jobject espView, jobject canvas, jint width, jint height) {
    ESP localEsp = ESP(env, espView, canvas);
    if (localEsp.isValid()) { DrawESP(localEsp); }
}

extern "C" JNIEXPORT void JNICALL
Java_com_bernzy_Floater_ftKZXivSr(JNIEnv *env, jclass clazz, jobject ctx) {
    if (!Connection.connectClient) {
        startClient();
        Connection.connectClient = true;
    }
}

extern "C" JNIEXPORT void JNICALL
Java_com_bernzy_Floater_ftKwCvSr(JNIEnv *env, jclass clazz) {
    stopClient();
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_bernzy_LoginActivity_getObfuscatedString(JNIEnv *env, jclass clazz, jint id) {
    switch(id) {
        case 0: return env->NewStringUTF(OBFUSCATE("Bernzy"));
        case 1: return env->NewStringUTF(OBFUSCATE(" Modz"));
        case 3: return env->NewStringUTF(OBFUSCATE("LOGIN"));
        case 4: return env->NewStringUTF(OBFUSCATE("@bernzy01"));
        case 10: return env->NewStringUTF(OBFUSCATE("Select Root Method"));
        case 11: return env->NewStringUTF(OBFUSCATE("Root Selected : "));
        case 12: return env->NewStringUTF(OBFUSCATE("Select"));
        case 15: return env->NewStringUTF(OBFUSCATE("Autenticando..."));
        case 19: return env->NewStringUTF(OBFUSCATE("Kernel Driver"));
        default: return env->NewStringUTF("");
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_com_bernzy_LoginActivity_getObfuscatedColor(JNIEnv *env, jclass clazz, jint id) {
    switch(id) {
        case 50: return (jint)0xFF0A0A0C;
        case 51: return (jint)0xFF0F0F12;
        case 52: return (jint)0xFF1C1C24;
        case 53: return (jint)0xFF0051FF;
        case 54: return (jint)0xFFFFFFFF;
        case 55: return (jint)0xFF62626E;
        case 56: return (jint)0xFF2A1414;
        case 57: return (jint)0xFF142A19;
        case 58: return (jint)0xFFE53935;
        case 59: return (jint)0xFF43A047;
        case 60: return (jint)0xFFFFCDD2;
        case 61: return (jint)0xFFC8E6C9;
        default: return (jint)0xFFFFFFFF;
    }
}

extern "C" JNIEXPORT jstring JNICALL
Java_com_bernzy_Floater_getObfuscatedString(JNIEnv *env, jclass clazz, jint id) {
    switch(id) {
        case 100: return env->NewStringUTF(OBFUSCATE("Bernzy Modz"));
        case 101: return env->NewStringUTF(OBFUSCATE("CLOSE"));
        case 102: return env->NewStringUTF(OBFUSCATE("Authentification"));
        case 103: return env->NewStringUTF(OBFUSCATE("Login Succesful!"));
        case 120: return env->NewStringUTF(OBFUSCATE("White"));
        case 121: return env->NewStringUTF(OBFUSCATE("Green"));
        case 122: return env->NewStringUTF(OBFUSCATE("Blue"));
        case 123: return env->NewStringUTF(OBFUSCATE("Red"));
        case 124: return env->NewStringUTF(OBFUSCATE("Black"));
        case 125: return env->NewStringUTF(OBFUSCATE("Yellow"));
        case 126: return env->NewStringUTF(OBFUSCATE("Cyan"));
        case 127: return env->NewStringUTF(OBFUSCATE("Magenta"));
        case 128: return env->NewStringUTF(OBFUSCATE("Azure"));
        case 129: return env->NewStringUTF(OBFUSCATE("Purple"));
        case 130: return env->NewStringUTF(OBFUSCATE("#ffffff"));
        case 131: return env->NewStringUTF(OBFUSCATE("#00FF00"));
        case 132: return env->NewStringUTF(OBFUSCATE("#0000FF"));
        case 133: return env->NewStringUTF(OBFUSCATE("#FF0000"));
        case 134: return env->NewStringUTF(OBFUSCATE("#000000"));
        case 135: return env->NewStringUTF(OBFUSCATE("#FFFF00"));
        case 136: return env->NewStringUTF(OBFUSCATE("#00FFFF"));
        case 137: return env->NewStringUTF(OBFUSCATE("#FF00FF"));
        case 138: return env->NewStringUTF(OBFUSCATE("#0050FF"));
        case 139: return env->NewStringUTF(OBFUSCATE("#A020F0"));
        case 140: return env->NewStringUTF(OBFUSCATE("Stroke"));
        case 141: return env->NewStringUTF(OBFUSCATE("Filled"));
        case 142: return env->NewStringUTF(OBFUSCATE("Corner"));
        case 150: return env->NewStringUTF(OBFUSCATE("Top"));
        case 151: return env->NewStringUTF(OBFUSCATE("Center"));
        case 152: return env->NewStringUTF(OBFUSCATE("Bottom"));
        default: return env->NewStringUTF("");
    }
}

extern "C" JNIEXPORT jint JNICALL
Java_com_bernzy_Floater_getObfuscatedColor(JNIEnv *env, jclass clazz, jint id) {
    switch(id) {
        case 200: return (jint)0xFFE53935;
        case 201: return (jint)0xFF101116;
        case 202: return (jint)0x20FFFFFF;
        case 203: return (jint)0xFF80828C;
        case 204: return (jint)0xFF252630;
        case 205: return (jint)0xFF22232B;
        case 206: return (jint)0xFF90929C;
        case 207: return (jint)0xFF282A33;
        case 208: return (jint)0xFF2B2D36;
        case 209: return (jint)0xFFF0F0F3;
        case 210: return (jint)0xFFB71C1C;
        case 211: return (jint)0xFFFF5252;
        case 212: return (jint)0xFF00D783;
        case 213: return (jint)0xFFFF5B6E;
        case 214: return (jint)0xFFF2F2F5;
        case 215: return (jint)0xFF000000;
        case 216: return (jint)0x00000000;
        case 217: return (jint)0xFF17181F;
        case 218: return (jint)0xFF272831;
        case 219: return (jint)0xFF15161C;
        default: return (jint)0xFFFFFFFF;
    }
}
