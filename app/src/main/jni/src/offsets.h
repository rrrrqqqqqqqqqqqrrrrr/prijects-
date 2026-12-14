#pragma once
#include <cstdint>

// Unified offsets interface expected by Server.h / Server.cpp / aim_ombro.cpp.
// Values marked UNSET(0) were not present in the project dump files; fill them
// from the correct dump for the target build before relying on runtime behavior.
// Values filled below are taken from OffsetsFFNormal.h (FF Normal 64-bit dump)
// where the name/meaning matched unambiguously.

struct Offsets {
    // Core / static
    uintptr_t GameFacade_c = 0;      // UNSET: static GameFacade base pointer offset (InitBase in dump)
    uintptr_t StaticClass  = 0xB8;   // from OffsetsFFNormal.h StaticClass
    uintptr_t m_Match      = 0x90;   // from OffsetsFFNormal.h CurrentMatch (m_Match)
    uintptr_t localPlayer  = 0xD8;   // from OffsetsFFNormal.h LocalPlayer
    uintptr_t dictionary   = 0xC0;   // from OffsetsFFNormal.h DictionaryEntities

    // Player / entity state
    uintptr_t isDead       = 0x7C;   // from OffsetsFFNormal.h Player_IsDead
    uintptr_t isClientBot = 0x4A0;  // from OffsetsFFNormal.h IsClientBot
    uintptr_t GhostHack    = 0x80C;  // from OffsetsFFNormal.h GhostHack
    uintptr_t isFiring     = 0x848;  // from OffsetsFFNormal.h IsFiring
    uintptr_t isSight      = 0;      // UNSET
    uintptr_t isVisible    = 0;      // UNSET
    uintptr_t isTeam       = 0;      // UNSET
    uintptr_t isCombined   = 0;      // UNSET

    // Bones / transforms (player object fields)
    uintptr_t HeadBone          = 0x6A0; // from OffsetsFFNormal.h Bones::HEAD
    uintptr_t HipBone           = 0x6A8; // from OffsetsFFNormal.h Bones::HIP
    uintptr_t RootBone          = 0x6C8; // from OffsetsFFNormal.h Bones::ROOT
    uintptr_t NeckBone          = 0x6B0; // from OffsetsFFNormal.h Bones::NECK
    uintptr_t RightShoulderBone = 0x710; // from OffsetsFFNormal.h Bones::RIGHT_SHOULDER
    uintptr_t LeftShoulderBone  = 0x708; // from OffsetsFFNormal.h Bones::LEFT_SHOULDER

    // Transform / position chain (semantics must match Server.cpp usage)
    uintptr_t Transform  = 0; // UNSET
    uintptr_t Transform2 = 0; // UNSET
    uintptr_t MatrixPtr  = 0; // UNSET
    uintptr_t Matrix     = 0; // UNSET
    uintptr_t Position   = 0; // UNSET
    uintptr_t Scale      = 0; // UNSET

    // Camera
    uintptr_t FollowCamera = 0x690; // from OffsetsFFNormal.h FollowCamera
    uintptr_t Camera       = 0x30;  // from OffsetsFFNormal.h Camera
    uintptr_t intPtrCam    = 0;     // UNSET

    // Weapon / player misc
    uintptr_t Weapon           = 0; // UNSET
    uintptr_t Weaponv1         = 0; // UNSET (name as used by Server.cpp)
    uintptr_t AmmoLeft         = 0; // UNSET
    uintptr_t ForceSpeed       = 0; // UNSET
    uintptr_t UserControl      = 0; // UNSET
    uintptr_t Attributes       = 0; // UNSET
    uintptr_t umaData          = 0; // UNSET
    uintptr_t umaAvatarSimple  = 0; // UNSET
    uintptr_t uiInGameScene    = 0; // UNSET
    uintptr_t shortId          = 0; // UNSET
    uintptr_t markPosition     = 0; // UNSET
    uintptr_t mapContentCtrl   = 0; // UNSET
    uintptr_t localMapMarkController = 0; // UNSET
    uintptr_t itemOnHand       = 0; // UNSET
    uintptr_t itemData         = 0; // UNSET
    uintptr_t inventoryManager = 0; // UNSET

    // Aim / combat extras (referenced by Server.cpp)
    uintptr_t AimInfo       = 0;      // UNSET
    uintptr_t StartPos      = 0;      // UNSET
    uintptr_t RayDir        = 0;      // UNSET
    uintptr_t Rotation      = 0;      // UNSET
    uintptr_t AimRotation   = 0x614;  // from OffsetsFFNormal.h AimRotation
    uintptr_t ColliderHead  = 0x740;  // from OffsetsFFNormal.h ColliderHead
    uintptr_t ColliderBody  = 0x80;   // from OffsetsFFNormal.h ColliderBody
    uintptr_t combinedWeapon = 0;     // UNSET
    uintptr_t DamageCont    = 0;      // UNSET
    uintptr_t Health        = 0;      // UNSET (see HealthCur/HealthObj in dump)
    uintptr_t PlayerName    = 0x490;  // from OffsetsFFNormal.h Player_Name
    uintptr_t PlayerData    = 0x70;   // from OffsetsFFNormal.h Player_Data
    uintptr_t ShadowState   = 0x24A8; // from OffsetsFFNormal.h Player_ShadowBase (m_ShadowState)
    uintptr_t XPose         = 0x80;   // from OffsetsFFNormal.h XPose
    uintptr_t TransformType = 0;      // UNSET
    uintptr_t MatchRun      = 0;      // UNSET (dump has Match_IsRunning 0xCC; name not confirmed)
    uintptr_t avatarManager = 0x770;  // from OffsetsFFNormal.h AvatarManager
    uintptr_t bigMapCtrl    = 0;      // UNSET
};

// Named instances referenced by Server.cpp / aim code.
// FFNormal is populated with the known-safe values above (rest UNSET).
// FFMax / FFMaxInd are distinct instances so pointer comparisons/selection compile;
// their values are UNSET and must be filled from the matching build dump.
inline const Offsets FFNormal{};
inline const Offsets FFMax{};
inline const Offsets FFMaxInd{};
