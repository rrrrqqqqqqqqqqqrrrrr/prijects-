#pragma once
#include <cstdint>

// ============================================================
//  OFFSETS FREE FIRE NORMAL (100% 64-BIT ARM64-V8A) — com.dts.freefireth
//  Extraído e validado diretamente do dump.cs (Dumper 1)
// ============================================================

struct OffsetsFFNormal64
{

    // --- Core / GameFacade (FF Normal 64-bit: 0xAC1E768) ---
    static constexpr uintptr_t InitBase           = 0xAC1E768; // GameFacade static base pointer (GameFacade_c)
    static constexpr uintptr_t StaticClass        = 0xB8;      // Il2CppClass static_fields
    static constexpr uintptr_t CurrentGame        = 0x0;       // public static BaseGame CurrentGame


    // --- Match & Entities ---
    static constexpr uintptr_t CurrentMatch       = 0x90;      // protected JMAGGLCNGIG m_Match
    static constexpr uintptr_t Match_IsRunning    = 0xCC;      // protected KEAPJFONHFM LOEPAKMFNJO
    static constexpr uintptr_t LocalPlayer        = 0xD8;      // protected Player MHJCLOPOBAA
    static constexpr uintptr_t DictionaryEntities = 0xC0;      // protected Dictionary`2 m_ReplicationEntitis

    // --- Dictionary Internals (IL2CPP 64-bit) ---
    static constexpr uintptr_t DictEntries        = 0x18;      // Buffer de entradas
    static constexpr uintptr_t DictCount          = 0x20;      // Quantidade de elementos
    struct Dictionary {
        static constexpr uintptr_t ENTRY_VALUE    = 0x10;
        static constexpr uintptr_t ENTRY_SIZE     = 0x18;
    };

    // --- Entity & Transform ---
    static constexpr uintptr_t m_CachedTransform  = 0x58;      // protected Transform m_CachedTransform; (GCommon.Entity)

    // --- Player / AttackableEntity ---
    static constexpr uintptr_t Player_IsDead      = 0x7C;      // private Boolean CGJLEBOGBNP (AttackableEntity.get_IsDead)
    static constexpr uintptr_t Player_Name        = 0x490;     // protected String BDHGDLFDHAL | OriginalNickName = 0x4A0
    static constexpr uintptr_t Player_Data        = 0x70;      // protected IPRIDataPool m_PRIDataPool
    static constexpr uintptr_t PlayerAttributes   = 0x768;     // protected PlayerAttributes IODLOCEJIOK
    static constexpr uintptr_t IsClientBot        = 0x4A0;     // public Boolean IsClientBot
    static constexpr uintptr_t GhostHack          = 0x80C;     // protected Boolean BLLOBDENKDG
    static constexpr uintptr_t AimRotation        = 0x614;     // private Quaternion <AKKPEKIHGAH>k__BackingField

    // --- Health Internals ---
    static constexpr uintptr_t HealthCur          = 0x10;      // protected ReplicationData[] m_Datas
    static constexpr uintptr_t HealthObj          = 0x20;      // protected Object[] m_Handlers
    static constexpr uintptr_t HealthVal          = 0x18;      // public Void* Value

    // --- ShadowState (Fallen / Knocked) ---
    static constexpr uintptr_t Player_ShadowBase    = 0x24A8;  // public FCIFKKJNAJF m_ShadowState
    static constexpr uintptr_t Player_ShadowBaseAlt = 0x2498;  // private Single FIHHCDIGADN
    static constexpr uintptr_t XPose                = 0x80;    // public KOJPEFFGGIJ JDFKCAAFFKN
    static constexpr uintptr_t IsKnockedBleed       = 0x1258;  // public Boolean IsKnockedDownBleed
    static constexpr uintptr_t IsKnockedBleedGS     = 0x1259;  // public Boolean IsKnockDownBleedingFromGS
    static constexpr uintptr_t IsKnockDownBot       = 0x25FC;  // public Boolean isKnockDown

    // --- Avatar & Teammates ---
    static constexpr uintptr_t AvatarManager        = 0x770;     // protected AvatarManager GGJOLDEEIEN
    static constexpr uintptr_t Avatar               = 0x138;     // internal IUmaAvatar LHEDBMJJOLM
    static constexpr uintptr_t Avatar_Data          = 0x28;      // public UMAData umaData
    static constexpr uintptr_t Avatar_Data_IsTeam   = 0x81;      // public Boolean isTeammate
    static constexpr uintptr_t Avatar_IsVisible     = 0x101;     // private Boolean IsVisible


    // --- Camera & ViewMatrix ---
    static constexpr uintptr_t FollowCamera       = 0x690;     // protected FollowCamera AHNCPOJPPCL
    static constexpr uintptr_t Camera             = 0x30;      // protected Camera AFMGCAELKBD
    static constexpr uintptr_t CameraIntPtr       = 0x10;      // private IntPtr m_CachedPtr
    static constexpr uintptr_t MainCameraTransform= 0x3E8;     // public Transform MainCameraTransform
    static constexpr uintptr_t ViewMatrix         = 0x100;     // native ViewMatrix in UnityEngine.Camera

    // --- Combat & Weapon ---
    static constexpr uintptr_t FireInterval       = 0x258;     // private Single CILIDJHLLJA
    static constexpr uintptr_t NoReload           = 0x111;     // public Boolean ShootNoReload
    static constexpr uintptr_t Vehicle            = 0x920;     // protected Vehicle NABHAGPOHJF (Carro ou Cavalo)
    static constexpr uintptr_t SkillTransformer   = 0x127C;    // private JHEOKBLGKFO JLAABPLPCFF (1=Wukong, 2=Orion, 4=WukongAlt)
    static constexpr uintptr_t TransformObject    = 0x1288;    // public GameObject m_TransformObject
    static constexpr uintptr_t CamouflageUniform  = 0xD40;     // public GameObject m_CamouflageUniformGO (Wukong Bush)

    // --- Collider (Aim Collider) ---
    static constexpr uintptr_t ColliderHead       = 0x740;
    static constexpr uintptr_t ColliderBody       = 0x80;

    // --- State ---
    static constexpr uintptr_t IsFiring        = 0x848;    // private Boolean <AHDLLHMLNFI>k__BackingField

    // --- Silent Aim ---
    struct SilentAim {
        static constexpr uintptr_t ISFIRING        = 0x848;    // IsFiring (0x848)
        static constexpr uintptr_t AIMING_INFO     = 0xE58;    // private CGKJLKPMGDJ PKIOAMDCOPB
        static constexpr uintptr_t SHOOT_DIR_OUT   = 0x40;     // public Vector3 HLDECMJFKJK
        static constexpr uintptr_t SHOOT_DIR_START = 0x4C;     // public Vector3 EKPLMDDKOGB
        static constexpr uintptr_t HIT_POS_1       = 0x28;     // public Vector3 HPCOJHGFEEG
        static constexpr uintptr_t HIT_POS_2       = 0x34;     // public Vector3 DOJDNHCGFGK
        static constexpr uintptr_t HIT_PART        = 0x64;     // public LKOOALMKJND DKPDBLLJEAA (1=Head, 2=Body)
    };

    // --- MonoString (System.String 64-bit) ---
    static constexpr uintptr_t StringLength       = 0x10;      // length
    static constexpr uintptr_t StringChars        = 0x14;      // chars UTF-16

    // --- 15 Ossos Reais (64-bit ARM64) ---
    struct Bones {
        static constexpr uintptr_t HEAD           = 0x6A0;     // protected ITransformNode GBKFHDFCPMD
        static constexpr uintptr_t NECK           = 0x6B0;     // protected ITransformNode FFFPCADFFGA
        static constexpr uintptr_t ROOT           = 0x6C8;     // protected ITransformNode IIPBIDIBJDK
        static constexpr uintptr_t SPINE          = 0x6C0;     // protected ITransformNode CFMDINAGALM
        static constexpr uintptr_t HIP            = 0x6A8;     // protected ITransformNode COBFGNOIPMF
        static constexpr uintptr_t LEFT_SHOULDER  = 0x708;     // protected ITransformNode FFDPGNIKAEK
        static constexpr uintptr_t LEFT_ELBOW     = 0x730;     // protected ITransformNode IMLDFGHNLBP
        static constexpr uintptr_t LEFT_HAND      = 0x720;     // protected ITransformNode CLCEEJMGBGE
        static constexpr uintptr_t RIGHT_SHOULDER = 0x710;     // protected ITransformNode FOELKAHABCD
        static constexpr uintptr_t RIGHT_ELBOW    = 0x728;     // protected ITransformNode DJAOGHBOBOJ
        static constexpr uintptr_t RIGHT_HAND     = 0x718;     // protected ITransformNode JLAECGNPCHC
        static constexpr uintptr_t LEFT_ANKLE     = 0x6D8;     // protected ITransformNode GPIBDOCMHBE
        static constexpr uintptr_t LEFT_FOOT      = 0x6E8;     // protected ITransformNode GMJLIMFHMAE
        static constexpr uintptr_t RIGHT_ANKLE    = 0x6E0;     // protected ITransformNode EMNIJJCEKDD
        static constexpr uintptr_t RIGHT_FOOT     = 0x6F0;     // protected ITransformNode JMHBBGIKBNO
    };

    // --- Player Direct Access ---
    struct Player {
        static constexpr uintptr_t HEAD_TF         = 0x6A0;     // GBKFHDFCPMD
        static constexpr uintptr_t HIP_TF          = 0x6A8;     // COBFGNOIPMF
    };

    // --- Transform (Unity 64-bit) ---
    struct Transform {
        static constexpr uintptr_t OBJ_VALUE       = 0x10;
        static constexpr uintptr_t MATRIX_VALUE    = 0x38;
        static constexpr uintptr_t MATRIX_LIST     = 0x18;
        static constexpr uintptr_t MATRIX_INDICES  = 0x20;
        static constexpr uintptr_t INDEX_VALUE     = 0x40;
        static constexpr uintptr_t INDEX_SIZE      = 0x4;
        static constexpr uintptr_t MATRIX_SIZE     = 0x30;
        static constexpr uintptr_t SCALE_OFFSET    = 0x20;
        static constexpr uintptr_t ROTATION_OFFSET = 0x10;
        static constexpr uintptr_t POSITION_OFFSET = 0x0;
    };


};

using OffsetsFFNormal = OffsetsFFNormal64;
