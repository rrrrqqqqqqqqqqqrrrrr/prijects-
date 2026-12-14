#ifndef BOOLEANSERVER_H
#define BOOLEANSERVER_H

struct {
    bool aimhard = false;
    bool selectTarget = false;
    bool silen4a = false;
    float AimFov = 0;
    float AimDistance = 250;
    bool aimbotlock = false;
    bool aimlock = false;
    bool AimOmbro = false;
    int AimTargetBone = 0;
    bool pullenemy = false;
    float ChestRate;
    float HeadRate;
    bool DiveKill = false;
    bool IgnoreKnock = false;
    bool SpeedTimer = false;
    bool ScaleDown = false;
    bool WallBug = false;
    bool GhostHack = false;
    bool KillInChest = false;
    bool TPMark = false;
    bool AimLag = false;
    bool PCMovement = false;
    bool TeleKill = false;
} pPlayer;

struct {
    bool activar = true;
} Actived;

#endif
