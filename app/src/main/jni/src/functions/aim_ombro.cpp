// ============================================================
//   functions/aim_ombro.cpp
//   Aim Target – Troca o ponteiro do Hips (COBFGNOIPMF = 0x6B0)
//   pelo Pescoço (0x6B8) ou Ombro (0x718/0x710) de forma thread-safe
//   - Proteção estrita contra perda do nó de quadril original
//   - Sincronização via mutex contra race conditions
//   - Taxa de amostragem equilibrada (~160Hz / 6ms) para poupar bateria e CPU
//   - Suporte a fallback inteligente com restauração limpa
// ============================================================

#include "../Server.h"
#include "../Offsets.h"
#include "functions.h"
#include "../Unity/Vector3.hpp"

#include <thread>
#include <atomic>
#include <mutex>
#include <chrono>
#include <unistd.h>

static std::mutex             s_aimOmbroMutex;
static std::atomic<uintptr_t> s_aimOmbroTargetObj{ 0 };
static uintptr_t              s_lastTargetObj   = 0;
static uintptr_t              s_originalHipTF   = 0;
static bool                   s_isSwapped       = false;

static void RestoreAimOmbro_Locked() {
    if (s_isSwapped && IsValidPointer(s_lastTargetObj) && IsValidPointer(s_originalHipTF)) {
        Write<uintptr_t>(s_lastTargetObj + currentOffsets->HipBone, s_originalHipTF);
    }
    s_isSwapped     = false;
    s_lastTargetObj = 0;
    s_originalHipTF = 0;
}

void RestoreAimOmbro() {
    std::lock_guard<std::mutex> lock(s_aimOmbroMutex);
    RestoreAimOmbro_Locked();
}

void SetAimOmbroTarget(uintptr_t targetObj) {
    std::lock_guard<std::mutex> lock(s_aimOmbroMutex);
    if (s_lastTargetObj != 0 && s_lastTargetObj != targetObj) {
        RestoreAimOmbro_Locked();
    }
    s_aimOmbroTargetObj.store(targetObj);
}

void ClearAimOmbroTarget() {
    std::lock_guard<std::mutex> lock(s_aimOmbroMutex);
    RestoreAimOmbro_Locked();
    s_aimOmbroTargetObj.store(0);
}

uintptr_t GetOriginalHipTF(uintptr_t targetObj) {
    std::lock_guard<std::mutex> lock(s_aimOmbroMutex);
    if (s_isSwapped && s_lastTargetObj == targetObj && IsValidPointer(s_originalHipTF)) {
        return s_originalHipTF;
    }
    return 0;
}

void AimOmbroThread() {
    while (true) {
        if (!pPlayer.AimOmbro || g_currentLocalPlayer == 0) {
            {
                std::lock_guard<std::mutex> lock(s_aimOmbroMutex);
                if (s_isSwapped) {
                    RestoreAimOmbro_Locked();
                }
            }
            usleep(25000); // 25ms quando inativo
            continue;
        }

        bool isFiring = false;
        if (currentOffsets->isFiring != 0 && IsValidPointer(g_currentLocalPlayer)) {
            isFiring = (Read<uint8_t>(g_currentLocalPlayer + currentOffsets->isFiring) != 0);
        }

        if (!isFiring) {
            {
                std::lock_guard<std::mutex> lock(s_aimOmbroMutex);
                if (s_isSwapped) {
                    RestoreAimOmbro_Locked();
                }
            }
            usleep(6000);
            continue;
        }

        uintptr_t targetObj = s_aimOmbroTargetObj.load();
        if (!IsValidPointer(targetObj)) {
            {
                std::lock_guard<std::mutex> lock(s_aimOmbroMutex);
                if (s_isSwapped) {
                    RestoreAimOmbro_Locked();
                }
            }
            usleep(6000);
            continue;
        }

        bool isDead = (Read<uint8_t>(targetObj + currentOffsets->isDead) != 0);
        if (isDead) {
            {
                std::lock_guard<std::mutex> lock(s_aimOmbroMutex);
                if (s_isSwapped) {
                    RestoreAimOmbro_Locked();
                }
                s_aimOmbroTargetObj.store(0);
            }
            usleep(6000);
            continue;
        }

        {
            std::lock_guard<std::mutex> lock(s_aimOmbroMutex);

            if (s_isSwapped && s_lastTargetObj != 0 && s_lastTargetObj != targetObj) {
                RestoreAimOmbro_Locked();
            }

            uintptr_t currentHipTF = Read<uintptr_t>(targetObj + currentOffsets->HipBone);
            uintptr_t neckTF      = Read<uintptr_t>(targetObj + currentOffsets->NeckBone);
            uintptr_t rShoulderTF = Read<uintptr_t>(targetObj + currentOffsets->RightShoulderBone);
            uintptr_t lShoulderTF = Read<uintptr_t>(targetObj + currentOffsets->LeftShoulderBone);
            uintptr_t headTF      = Read<uintptr_t>(targetObj + currentOffsets->HeadBone);
            if (!headTF) headTF   = GetPlayerHeadTF(targetObj);

            uintptr_t targetBoneTF = 0;
            if (pPlayer.AimTargetBone == 0) {
                targetBoneTF = IsValidPointer(rShoulderTF) ? rShoulderTF : lShoulderTF;
            } else {
                targetBoneTF = neckTF;
            }

            if (!IsValidPointer(targetBoneTF)) {
                targetBoneTF = headTF;
            }

            if (IsValidPointer(currentHipTF) && IsValidPointer(targetBoneTF)) {
                if (!s_isSwapped) {
                    bool isUpperBone = (currentHipTF == targetBoneTF ||
                                        currentHipTF == neckTF ||
                                        currentHipTF == rShoulderTF ||
                                        currentHipTF == lShoulderTF ||
                                        currentHipTF == headTF);
                    if (!isUpperBone) {
                        s_originalHipTF = currentHipTF;
                        s_lastTargetObj = targetObj;
                        s_isSwapped     = true;
                    }
                }

                if (s_isSwapped && currentHipTF != targetBoneTF) {
                    Write<uintptr_t>(targetObj + currentOffsets->HipBone, targetBoneTF);
                }
            }
        }

        usleep(6000); // ~160Hz
    }
}
