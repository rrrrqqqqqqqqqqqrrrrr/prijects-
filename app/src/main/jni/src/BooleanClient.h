// Define enum types first
enum BoxType {
    BOX_STROKE = 0,
    BOX_FILLED = 1,
    BOX_CORNER = 2,
    BOX_ROUNDED = 3
};

enum LineType {
    LINE_TOP = 0,
    LINE_BOTTOM = 1
};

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

struct {
    bool espLinha = false;
    bool espCaixa = false;
    bool espHealth = false;
    bool espDistance = false;
    bool espName = false;
    bool espIden360 = false;
    bool drawFov = false;
    bool aimLine = false;
    bool espCount = false;
    bool espWeapon = false;
    bool Info = true;
    float textSize = 15.0f;
    float lineThickness = 0.0f;
    float boxThickness = 0.0f;
    Color espColor = Color::White();
    BoxType boxType = BOX_STROKE;
    LineType lineType = LINE_TOP;
} pEspPlayer;
