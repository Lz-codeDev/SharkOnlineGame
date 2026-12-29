package com.example.data

import androidx.compose.ui.graphics.Color

enum class SpecialPower(
    val id: String,
    val nameEs: String,
    val nameEn: String,
    val cooldownSec: Float,
    val accent: Color
) {
    DASH("dash", "Dash Turbina", "Turbo Dash", 3.5f, Color(0xFF00E5FF)),
    SUPER_BITE("super_bite", "Súper Mordida", "Super Bite", 4.5f, Color(0xFFFF3B47)),
    TAIL_SLAM("tail_slam", "Golpe de Cola", "Tail Slam", 5.5f, Color(0xFFFFC933)),
    SONIC_ROAR("sonic_roar", "Rugido Sónico", "Sonic Roar", 6.5f, Color(0xFFB388FF)),
    ICE_FREEZE("ice_freeze", "Congelar de Hielo", "Ice Freeze", 7.0f, Color(0xFF84FFFF)),
    FIRE_BREATH("fire_breath", "Aliento de Fuego", "Fire Breath", 6.0f, Color(0xFFFF5722)),
    VENOM_BITE("venom_bite", "Mordida Venenosa", "Venom Bite", 5.0f, Color(0xFF76FF03)),
    SHIELD("shield", "Escudo Abisal", "Abyss Shield", 8.0f, Color(0xFF40C4FF))
}

data class SharkSpec(
    val id: String,
    val nameEs: String,
    val nameEn: String,
    val descEs: String,
    val descEn: String,
    val priceCoins: Int,
    val priceGems: Int,
    val baseDamage: Int,
    val baseHealth: Int,
    val baseSpeed: Int,
    val baseBitePower: Int,
    val tier: Int, // 1..5 shark teeth rating
    val scale: Float,
    val primaryPower: SpecialPower,
    val secondaryPower: SpecialPower,
    val bodyTop: Color,
    val bodyBottom: Color,
    val finColor: Color,
    val accentColor: Color,
    val stripeStyle: String, // none, hammer, tiger, scars, ghost, lava, ice, gold, cyber, omega_*, god_*, megagod_*, boss_creator_*
    val staffOnly: Boolean = false
) {
    val isGod: Boolean get() = stripeStyle.startsWith("god_") || stripeStyle.startsWith("megagod_") || stripeStyle.startsWith("boss_creator_")
    val isMegaGod: Boolean get() = stripeStyle.startsWith("megagod_")
    val isCreatorBoss: Boolean get() = staffOnly || stripeStyle.startsWith("boss_creator_")
    val isOmega: Boolean get() = stripeStyle.startsWith("omega_")
}

data class ShopCosmetic(
    val id: String,
    val category: String, // SKIN, TRAIL, DECOR, BOOSTER
    val nameEs: String,
    val nameEn: String,
    val descEs: String,
    val descEn: String,
    val priceCoins: Int,
    val priceGems: Int,
    val colorPrimary: Color,
    val colorSecondary: Color,
    val rarity: String = "",
    val previewEmoji: String = ""
)

data class BiomeSpec(
    val id: String,
    val nameEs: String,
    val nameEn: String,
    val startX: Float,
    val endX: Float,
    val skyTop: Color,
    val skyBottom: Color,
    val waterTop: Color,
    val waterMid: Color,
    val waterBottom: Color,
    val sandColor: Color,
    val ambientAccent: Color,
    val bossId: String
)

data class BossSpec(
    val id: String,
    val nameEs: String,
    val nameEn: String,
    val maxHp: Float,
    val damage: Float,
    val rewardCoins: Int,
    val rewardGems: Int,
    val rewardXp: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val homeX: Float,
    val homeY: Float
)

data class RankedLeague(
    val id: String,
    val nameEs: String,
    val nameEn: String,
    val minMmr: Int,
    val color: Color,
    val rewardCoins: Int
)

data class ServerRegion(
    val id: String,
    val name: String,
    val pingMs: Int,
    val playersCount: Int,
    val capacity: Int,
    val modeTag: String
)

enum class GameMode(val id: String, val nameEs: String, val nameEn: String) {
    SINGLE_PLAYER("single", "Un Jugador", "Single Player"),
    MULTIPLAYER("multi", "Multijugador", "Multiplayer"),
    RANKED("ranked", "Modo Ranked", "Ranked Mode")
}

object GameCatalog {
    const val WORLD_WIDTH = 12800f
    const val WORLD_HEIGHT = 2200f
    const val SURFACE_Y = 0f
    const val SKY_MIN_Y = -560f
    const val MAX_UPGRADE_LEVEL = 15

    val sharks: List<SharkSpec> = listOf(
        SharkSpec(
            id = "normal",
            nameEs = "Tiburón Normal",
            nameEn = "Blue Shark",
            descEs = "Ágil cazador costero, perfecto para iniciar tu leyenda.",
            descEn = "Agile coastal hunter, perfect to begin your legend.",
            priceCoins = 0,
            priceGems = 0,
            baseDamage = 36,
            baseHealth = 150,
            baseSpeed = 62,
            baseBitePower = 44,
            tier = 1,
            scale = 0.94f,
            primaryPower = SpecialPower.DASH,
            secondaryPower = SpecialPower.SUPER_BITE,
            bodyTop = Color(0xFF1D628B),
            bodyBottom = Color(0xFFE1F3FC),
            finColor = Color(0xFF164A6A),
            accentColor = Color(0xFF4FC3F7),
            stripeStyle = "none"
        ),
        SharkSpec(
            id = "hammerhead",
            nameEs = "Tiburón Martillo",
            nameEn = "Hammerhead",
            descEs = "Cabeza en T con radar natural y golpe de cola devastador.",
            descEn = "T-shaped head with natural radar and devastating tail slam.",
            priceCoins = 7500,
            priceGems = 40,
            baseDamage = 52,
            baseHealth = 195,
            baseSpeed = 68,
            baseBitePower = 58,
            tier = 2,
            scale = 1.04f,
            primaryPower = SpecialPower.TAIL_SLAM,
            secondaryPower = SpecialPower.DASH,
            bodyTop = Color(0xFF536878),
            bodyBottom = Color(0xFFDDE7EE),
            finColor = Color(0xFF3E4F5C),
            accentColor = Color(0xFFFFD54F),
            stripeStyle = "hammer"
        ),
        SharkSpec(
            id = "tiger",
            nameEs = "Tiburón Tigre",
            nameEn = "Tiger Shark",
            descEs = "Rayas salvajes y mordida venenosa que drena a sus presas.",
            descEn = "Savage stripes and venom bite that drains prey.",
            priceCoins = 15000,
            priceGems = 75,
            baseDamage = 55,
            baseHealth = 195,
            baseSpeed = 68,
            baseBitePower = 62,
            tier = 3,
            scale = 1.1f,
            primaryPower = SpecialPower.VENOM_BITE,
            secondaryPower = SpecialPower.DASH,
            bodyTop = Color(0xFF455D6E),
            bodyBottom = Color(0xFFE6E9D8),
            finColor = Color(0xFF2D3F4B),
            accentColor = Color(0xFF76FF03),
            stripeStyle = "tiger"
        ),
        SharkSpec(
            id = "white",
            nameEs = "Tiburón Blanco",
            nameEn = "Great White",
            descEs = "Depredador alfa del océano con mandíbulas imparables.",
            descEn = "Apex ocean predator with unstoppable jaws.",
            priceCoins = 25000,
            priceGems = 120,
            baseDamage = 72,
            baseHealth = 250,
            baseSpeed = 72,
            baseBitePower = 82,
            tier = 3,
            scale = 1.24f,
            primaryPower = SpecialPower.SUPER_BITE,
            secondaryPower = SpecialPower.TAIL_SLAM,
            bodyTop = Color(0xFF2B4354),
            bodyBottom = Color(0xFFF4F8FB),
            finColor = Color(0xFF1F313E),
            accentColor = Color(0xFF80D8FF),
            stripeStyle = "scars"
        ),
        SharkSpec(
            id = "megalodon",
            nameEs = "Megalodón",
            nameEn = "Megalodon",
            descEs = "Coloso prehistórico cuyo rugido sónico paraliza el mar.",
            descEn = "Prehistoric colossus whose sonic roar shakes the sea.",
            priceCoins = 45000,
            priceGems = 180,
            baseDamage = 92,
            baseHealth = 360,
            baseSpeed = 70,
            baseBitePower = 98,
            tier = 4,
            scale = 1.48f,
            primaryPower = SpecialPower.SONIC_ROAR,
            secondaryPower = SpecialPower.SUPER_BITE,
            bodyTop = Color(0xFF39323C),
            bodyBottom = Color(0xFFD5D2D9),
            finColor = Color(0xFF261F28),
            accentColor = Color(0xFFB388FF),
            stripeStyle = "scars"
        ),
        SharkSpec(
            id = "ghost",
            nameEs = "Tiburón Fantasma",
            nameEn = "Ghost Shark",
            descEs = "Espectro etéreo del abismo protegido por escudo espectral.",
            descEn = "Ethereal abyssal specter guarded by a phase shield.",
            priceCoins = 60000,
            priceGems = 220,
            baseDamage = 84,
            baseHealth = 290,
            baseSpeed = 88,
            baseBitePower = 86,
            tier = 4,
            scale = 1.18f,
            primaryPower = SpecialPower.SHIELD,
            secondaryPower = SpecialPower.SONIC_ROAR,
            bodyTop = Color(0xFF56C8D8),
            bodyBottom = Color(0xFFE0FFFF),
            finColor = Color(0xFF2C9AB7),
            accentColor = Color(0xFF80FFE8),
            stripeStyle = "ghost"
        ),
        SharkSpec(
            id = "lava",
            nameEs = "Tiburón de Lava",
            nameEn = "Lava Shark",
            descEs = "Forjado en el volcán submarino con aliento de fuego puro.",
            descEn = "Forged in the underwater volcano with pure fire breath.",
            priceCoins = 75000,
            priceGems = 260,
            baseDamage = 104,
            baseHealth = 340,
            baseSpeed = 78,
            baseBitePower = 100,
            tier = 5,
            scale = 1.28f,
            primaryPower = SpecialPower.FIRE_BREATH,
            secondaryPower = SpecialPower.SUPER_BITE,
            bodyTop = Color(0xFF291717),
            bodyBottom = Color(0xFF591E12),
            finColor = Color(0xFFD83B0B),
            accentColor = Color(0xFFFF8F00),
            stripeStyle = "lava"
        ),
        SharkSpec(
            id = "ice",
            nameEs = "Tiburón de Hielo",
            nameEn = "Ice Shark",
            descEs = "Soberano del Polo Norte capaz de congelar todo a su paso.",
            descEn = "North Pole sovereign able to freeze everything around it.",
            priceCoins = 75000,
            priceGems = 260,
            baseDamage = 96,
            baseHealth = 355,
            baseSpeed = 82,
            baseBitePower = 94,
            tier = 5,
            scale = 1.28f,
            primaryPower = SpecialPower.ICE_FREEZE,
            secondaryPower = SpecialPower.SHIELD,
            bodyTop = Color(0xFF1F7FA8),
            bodyBottom = Color(0xFFE8FBFF),
            finColor = Color(0xFF69E2FF),
            accentColor = Color(0xFFB3FFFF),
            stripeStyle = "ice"
        ),
        SharkSpec(
            id = "golden",
            nameEs = "Tiburón Dorado",
            nameEn = "Golden Shark",
            descEs = "Leyenda brillante de oro puro con bonificación de monedas.",
            descEn = "Gleaming legend of pure gold with bonus coin drops.",
            priceCoins = 120000,
            priceGems = 380,
            baseDamage = 112,
            baseHealth = 390,
            baseSpeed = 86,
            baseBitePower = 108,
            tier = 5,
            scale = 1.32f,
            primaryPower = SpecialPower.SHIELD,
            secondaryPower = SpecialPower.DASH,
            bodyTop = Color(0xFFD49B00),
            bodyBottom = Color(0xFFFFF0A6),
            finColor = Color(0xFFB57B00),
            accentColor = Color(0xFFFFE57F),
            stripeStyle = "gold"
        ),
        SharkSpec(
            id = "cyber",
            nameEs = "Tiburón Cyber",
            nameEn = "Cyber Shark",
            descEs = "Depredador biomecánico definitivo con pulso sónico EMP.",
            descEn = "Ultimate biomechanical predator with EMP sonic pulse.",
            priceCoins = 150000,
            priceGems = 450,
            baseDamage = 124,
            baseHealth = 420,
            baseSpeed = 94,
            baseBitePower = 118,
            tier = 5,
            scale = 1.36f,
            primaryPower = SpecialPower.SONIC_ROAR,
            secondaryPower = SpecialPower.FIRE_BREATH,
            bodyTop = Color(0xFF182230),
            bodyBottom = Color(0xFF283A52),
            finColor = Color(0xFF00E5FF),
            accentColor = Color(0xFFFF2BD6),
            stripeStyle = "cyber"
        ),
        SharkSpec(
            id = "white_alpha",
            nameEs = "Blanco Alfa Supremo",
            nameEn = "Supreme Alpha White",
            descEs = "Evolución carmesí del Gran Blanco con furia imparable.",
            descEn = "Crimson evolved Great White with unstoppable fury.",
            priceCoins = 185000,
            priceGems = 520,
            baseDamage = 148,
            baseHealth = 485,
            baseSpeed = 98,
            baseBitePower = 138,
            tier = 5,
            scale = 1.42f,
            primaryPower = SpecialPower.SUPER_BITE,
            secondaryPower = SpecialPower.SONIC_ROAR,
            bodyTop = Color(0xFF7F0000),
            bodyBottom = Color(0xFFFFB2B2),
            finColor = Color(0xFF4A0000),
            accentColor = Color(0xFFFF3B47),
            stripeStyle = "omega_crimson"
        ),
        SharkSpec(
            id = "hammer_storm",
            nameEs = "Martillo Tormenta",
            nameEn = "Storm Hammerhead",
            descEs = "Tiburón martillo electrificado que descarga ondas de plasma.",
            descEn = "Electrified hammerhead unleashing plasma shockwaves.",
            priceCoins = 210000,
            priceGems = 590,
            baseDamage = 162,
            baseHealth = 520,
            baseSpeed = 104,
            baseBitePower = 146,
            tier = 5,
            scale = 1.38f,
            primaryPower = SpecialPower.TAIL_SLAM,
            secondaryPower = SpecialPower.ICE_FREEZE,
            bodyTop = Color(0xFF004D73),
            bodyBottom = Color(0xFFB3F2FF),
            finColor = Color(0xFF00E5FF),
            accentColor = Color(0xFF00FFFF),
            stripeStyle = "omega_storm"
        ),
        SharkSpec(
            id = "tiger_omega",
            nameEs = "Tigre Veneno Omega",
            nameEn = "Omega Venom Tiger",
            descEs = "Mutación tóxica esmeralda que derrite armaduras enemigas.",
            descEn = "Emerald toxic mutation that melts enemy armor.",
            priceCoins = 240000,
            priceGems = 660,
            baseDamage = 176,
            baseHealth = 555,
            baseSpeed = 108,
            baseBitePower = 158,
            tier = 5,
            scale = 1.42f,
            primaryPower = SpecialPower.VENOM_BITE,
            secondaryPower = SpecialPower.FIRE_BREATH,
            bodyTop = Color(0xFF004D40),
            bodyBottom = Color(0xFFB9F6CA),
            finColor = Color(0xFF00E676),
            accentColor = Color(0xFF76FF03),
            stripeStyle = "omega_venom"
        ),
        SharkSpec(
            id = "megalodon_abyss",
            nameEs = "Megalodón Abisal",
            nameEn = "Abyssal Megalodon",
            descEs = "Titán prehistórico poseído por energía violeta del abismo.",
            descEn = "Prehistoric titan infused with violet abyssal energy.",
            priceCoins = 320000,
            priceGems = 820,
            baseDamage = 212,
            baseHealth = 700,
            baseSpeed = 106,
            baseBitePower = 188,
            tier = 5,
            scale = 1.62f,
            primaryPower = SpecialPower.SONIC_ROAR,
            secondaryPower = SpecialPower.SHIELD,
            bodyTop = Color(0xFF1A0E2E),
            bodyBottom = Color(0xFFB388FF),
            finColor = Color(0xFF7C4DFF),
            accentColor = Color(0xFFD500F9),
            stripeStyle = "omega_abyss"
        ),
        SharkSpec(
            id = "lava_emperor",
            nameEs = "Emperador de Lava",
            nameEn = "Lava Emperor",
            descEs = "Rey volcánico con cuernos ardientes y daño catastrófico.",
            descEn = "Volcanic king with blazing horns and catastrophic damage.",
            priceCoins = 420000,
            priceGems = 1050,
            baseDamage = 248,
            baseHealth = 780,
            baseSpeed = 114,
            baseBitePower = 216,
            tier = 5,
            scale = 1.56f,
            primaryPower = SpecialPower.FIRE_BREATH,
            secondaryPower = SpecialPower.SUPER_BITE,
            bodyTop = Color(0xFF4A0800),
            bodyBottom = Color(0xFFFFC107),
            finColor = Color(0xFFFF5722),
            accentColor = Color(0xFFFFD600),
            stripeStyle = "omega_solar"
        ),
        SharkSpec(
            id = "cyber_god",
            nameEs = "Cyber Dios Omega",
            nameEn = "Omega Cyber God",
            descEs = "La forma definitiva de Shark Online: poder y velocidad absolutos.",
            descEn = "The ultimate Shark Online form: absolute power and speed.",
            priceCoins = 550000,
            priceGems = 1400,
            baseDamage = 295,
            baseHealth = 940,
            baseSpeed = 126,
            baseBitePower = 250,
            tier = 5,
            scale = 1.64f,
            primaryPower = SpecialPower.SONIC_ROAR,
            secondaryPower = SpecialPower.ICE_FREEZE,
            bodyTop = Color(0xFF160B2D),
            bodyBottom = Color(0xFF00FFFF),
            finColor = Color(0xFFFF2BD6),
            accentColor = Color(0xFFFFE57F),
            stripeStyle = "omega_god"
        ),
        // ===== 10 DIOSES MITOLÓGICOS (PODERES ROTOS • GRANDES EN JUEGO, PEQUEÑOS EN LOBBY) =====
        SharkSpec(
            id = "god_poseidon",
            nameEs = "Poseidón",
            nameEn = "Poseidon",
            descEs = "Dios de los mares: olas sónicas colosales y furia oceánica infinita.",
            descEn = "God of the seas: colossal sonic waves and endless ocean fury.",
            priceCoins = 900000,
            priceGems = 2400,
            baseDamage = 420,
            baseHealth = 1450,
            baseSpeed = 138,
            baseBitePower = 340,
            tier = 6,
            scale = 1.72f,
            primaryPower = SpecialPower.SONIC_ROAR,
            secondaryPower = SpecialPower.SHIELD,
            bodyTop = Color(0xFF003B73),
            bodyBottom = Color(0xFF80F3FF),
            finColor = Color(0xFFFFD700),
            accentColor = Color(0xFF00FFFF),
            stripeStyle = "god_poseidon"
        ),
        SharkSpec(
            id = "god_zeus",
            nameEs = "Zeus",
            nameEn = "Zeus",
            descEs = "Rey del Olimpo: descargas eléctricas ultrarrápidas que arrasan el mapa.",
            descEn = "King of Olympus: lightning strikes that sweep the entire map.",
            priceCoins = 1150000,
            priceGems = 2900,
            baseDamage = 475,
            baseHealth = 1580,
            baseSpeed = 146,
            baseBitePower = 375,
            tier = 6,
            scale = 1.76f,
            primaryPower = SpecialPower.TAIL_SLAM,
            secondaryPower = SpecialPower.SONIC_ROAR,
            bodyTop = Color(0xFF1A237E),
            bodyBottom = Color(0xFFFFFFFF),
            finColor = Color(0xFFFFEA00),
            accentColor = Color(0xFFFFF59D),
            stripeStyle = "god_zeus"
        ),
        SharkSpec(
            id = "god_hades",
            nameEs = "Hades",
            nameEn = "Hades",
            descEs = "Señor del inframundo: veneno espectral letal y drenaje de almas.",
            descEn = "Lord of the underworld: lethal spectral venom and soul drain.",
            priceCoins = 1350000,
            priceGems = 3400,
            baseDamage = 525,
            baseHealth = 1780,
            baseSpeed = 144,
            baseBitePower = 405,
            tier = 6,
            scale = 1.80f,
            primaryPower = SpecialPower.VENOM_BITE,
            secondaryPower = SpecialPower.SHIELD,
            bodyTop = Color(0xFF0F041A),
            bodyBottom = Color(0xFF69F0AE),
            finColor = Color(0xFFAA00FF),
            accentColor = Color(0xFF00E676),
            stripeStyle = "god_hades"
        ),
        SharkSpec(
            id = "god_ares",
            nameEs = "Ares",
            nameEn = "Ares",
            descEs = "Dios de la guerra: súpermordida brutal y aliento bélico incendiario.",
            descEn = "God of war: brutal super bite and blazing war breath.",
            priceCoins = 1600000,
            priceGems = 4000,
            baseDamage = 590,
            baseHealth = 1920,
            baseSpeed = 152,
            baseBitePower = 450,
            tier = 6,
            scale = 1.82f,
            primaryPower = SpecialPower.SUPER_BITE,
            secondaryPower = SpecialPower.FIRE_BREATH,
            bodyTop = Color(0xFF4A0000),
            bodyBottom = Color(0xFFFF8A80),
            finColor = Color(0xFFFF1744),
            accentColor = Color(0xFFFFAB00),
            stripeStyle = "god_ares"
        ),
        SharkSpec(
            id = "god_anubis",
            nameEs = "Anubis",
            nameEn = "Anubis",
            descEs = "Guardián del más allá: oro sagrado y maldición tóxica instantánea.",
            descEn = "Guardian of the afterlife: sacred gold and instant toxic curse.",
            priceCoins = 1900000,
            priceGems = 4700,
            baseDamage = 635,
            baseHealth = 2150,
            baseSpeed = 156,
            baseBitePower = 480,
            tier = 6,
            scale = 1.84f,
            primaryPower = SpecialPower.VENOM_BITE,
            secondaryPower = SpecialPower.SUPER_BITE,
            bodyTop = Color(0xFF14111F),
            bodyBottom = Color(0xFFFFD54F),
            finColor = Color(0xFF00E5FF),
            accentColor = Color(0xFFFFD700),
            stripeStyle = "god_anubis"
        ),
        SharkSpec(
            id = "god_sobek",
            nameEs = "Sobek",
            nameEn = "Sobek",
            descEs = "Dios del Nilo: mandíbula acorazada con golpe de cola apocalíptico.",
            descEn = "God of the Nile: armored jaws with apocalyptic tail slam.",
            priceCoins = 2250000,
            priceGems = 5500,
            baseDamage = 690,
            baseHealth = 2480,
            baseSpeed = 150,
            baseBitePower = 520,
            tier = 6,
            scale = 1.90f,
            primaryPower = SpecialPower.SUPER_BITE,
            secondaryPower = SpecialPower.TAIL_SLAM,
            bodyTop = Color(0xFF003B24),
            bodyBottom = Color(0xFFA7FFEB),
            finColor = Color(0xFFFFC107),
            accentColor = Color(0xFF00E676),
            stripeStyle = "god_sobek"
        ),
        SharkSpec(
            id = "god_kukulkan",
            nameEs = "Kukulcán",
            nameEn = "Kukulkan",
            descEs = "Serpiente emplumada: ciclón de fuego esmeralda y dash relámpago.",
            descEn = "Feathered serpent: emerald fire cyclone and lightning dash.",
            priceCoins = 2700000,
            priceGems = 6500,
            baseDamage = 745,
            baseHealth = 2680,
            baseSpeed = 166,
            baseBitePower = 550,
            tier = 6,
            scale = 1.92f,
            primaryPower = SpecialPower.FIRE_BREATH,
            secondaryPower = SpecialPower.DASH,
            bodyTop = Color(0xFF004D40),
            bodyBottom = Color(0xFFFFD600),
            finColor = Color(0xFFFF3D00),
            accentColor = Color(0xFF1DE9B6),
            stripeStyle = "god_kukulkan"
        ),
        SharkSpec(
            id = "god_ra",
            nameEs = "Ra",
            nameEn = "Ra",
            descEs = "Dios del Sol: supernova ardiente que calcina jefes y océanos.",
            descEn = "Sun God: blazing supernova that scorches bosses and oceans.",
            priceCoins = 3250000,
            priceGems = 7800,
            baseDamage = 815,
            baseHealth = 2950,
            baseSpeed = 170,
            baseBitePower = 585,
            tier = 6,
            scale = 1.96f,
            primaryPower = SpecialPower.FIRE_BREATH,
            secondaryPower = SpecialPower.SHIELD,
            bodyTop = Color(0xFFB33900),
            bodyBottom = Color(0xFFFFFF8D),
            finColor = Color(0xFFFFD600),
            accentColor = Color(0xFFFFF176),
            stripeStyle = "god_ra"
        ),
        SharkSpec(
            id = "god_odin",
            nameEs = "Odín",
            nameEn = "Odin",
            descEs = "Padre de Todo: tormenta glacial divina que congela todo el servidor.",
            descEn = "Allfather: divine glacial storm that freezes the entire server.",
            priceCoins = 4000000,
            priceGems = 9500,
            baseDamage = 890,
            baseHealth = 3350,
            baseSpeed = 176,
            baseBitePower = 615,
            tier = 6,
            scale = 2.00f,
            primaryPower = SpecialPower.ICE_FREEZE,
            secondaryPower = SpecialPower.SONIC_ROAR,
            bodyTop = Color(0xFF0D253F),
            bodyBottom = Color(0xFFE0F7FA),
            finColor = Color(0xFF84FFFF),
            accentColor = Color(0xFFFFD700),
            stripeStyle = "god_odin"
        ),
        SharkSpec(
            id = "god_cronos",
            nameEs = "Cronos",
            nameEn = "Chronos",
            descEs = "Dios del Tiempo: congela la realidad, arrasa con ondas cósmicas y nunca cae.",
            descEn = "God of Time: freezes reality, sweeps cosmic waves and never falls.",
            priceCoins = 5000000,
            priceGems = 12000,
            baseDamage = 980,
            baseHealth = 3800,
            baseSpeed = 185,
            baseBitePower = 650,
            tier = 6,
            scale = 2.05f,
            primaryPower = SpecialPower.ICE_FREEZE,
            secondaryPower = SpecialPower.FIRE_BREATH,
            bodyTop = Color(0xFF1A0033),
            bodyBottom = Color(0xFF80FFFF),
            finColor = Color(0xFFFF00E5),
            accentColor = Color(0xFFFFEA00),
            stripeStyle = "god_cronos"
        ),
        // ===== 5 MEGA DIOSES (DAÑO Y VIDA COLOSALES • AURAS Y ANIMACIONES SUPREMAS) =====
        SharkSpec(
            id = "megagod_leviathan",
            nameEs = "Leviatán Cósmico",
            nameEn = "Cosmic Leviathan",
            descEs = "Mega Dios del cosmos profundo: desintegra jefes con ondas estelares.",
            descEn = "Mega God of the deep cosmos: shatters bosses with starlight waves.",
            priceCoins = 6800000,
            priceGems = 16500,
            baseDamage = 1450,
            baseHealth = 5800,
            baseSpeed = 198,
            baseBitePower = 820,
            tier = 7,
            scale = 2.12f,
            primaryPower = SpecialPower.SONIC_ROAR,
            secondaryPower = SpecialPower.SHIELD,
            bodyTop = Color(0xFF0A1438),
            bodyBottom = Color(0xFF66FFF9),
            finColor = Color(0xFF7C4DFF),
            accentColor = Color(0xFF00FFFF),
            stripeStyle = "megagod_leviathan"
        ),
        SharkSpec(
            id = "megagod_apocalypse",
            nameEs = "Apocalipsis Solar",
            nameEn = "Solar Apocalypse",
            descEs = "Mega Dios de fuego estelar capaz de incinerar océanos enteros.",
            descEn = "Mega God of stellar fire capable of scorching entire oceans.",
            priceCoins = 8600000,
            priceGems = 21000,
            baseDamage = 1780,
            baseHealth = 7200,
            baseSpeed = 208,
            baseBitePower = 940,
            tier = 7,
            scale = 2.16f,
            primaryPower = SpecialPower.FIRE_BREATH,
            secondaryPower = SpecialPower.SUPER_BITE,
            bodyTop = Color(0xFF4A0000),
            bodyBottom = Color(0xFFFFE57F),
            finColor = Color(0xFFFF3D00),
            accentColor = Color(0xFFFFD600),
            stripeStyle = "megagod_apocalypse"
        ),
        SharkSpec(
            id = "megagod_void_emperor",
            nameEs = "Emperador del Vacío",
            nameEn = "Void Emperor",
            descEs = "Mega Dios dimensional que absorbe toda la vida a su alrededor.",
            descEn = "Dimensional Mega God that absorbs all life around it.",
            priceCoins = 11000000,
            priceGems = 26000,
            baseDamage = 2150,
            baseHealth = 8800,
            baseSpeed = 216,
            baseBitePower = 1080,
            tier = 7,
            scale = 2.20f,
            primaryPower = SpecialPower.VENOM_BITE,
            secondaryPower = SpecialPower.SONIC_ROAR,
            bodyTop = Color(0xFF120024),
            bodyBottom = Color(0xFFFF80AB),
            finColor = Color(0xFFD500F9),
            accentColor = Color(0xFFEA80FC),
            stripeStyle = "megagod_void"
        ),
        SharkSpec(
            id = "megagod_phoenix",
            nameEs = "Fénix Abisal Supremo",
            nameEn = "Supreme Abyss Phoenix",
            descEs = "Mega Dios inmortal que renace con llamas esmeralda y oro puro.",
            descEn = "Immortal Mega God reborn in emerald flames and pure gold.",
            priceCoins = 14000000,
            priceGems = 32000,
            baseDamage = 2600,
            baseHealth = 10500,
            baseSpeed = 228,
            baseBitePower = 1220,
            tier = 7,
            scale = 2.26f,
            primaryPower = SpecialPower.FIRE_BREATH,
            secondaryPower = SpecialPower.DASH,
            bodyTop = Color(0xFF003B30),
            bodyBottom = Color(0xFFFFF59D),
            finColor = Color(0xFF00E676),
            accentColor = Color(0xFFFFD700),
            stripeStyle = "megagod_phoenix"
        ),
        SharkSpec(
            id = "megagod_galaxy_titan",
            nameEs = "Titán Galáctico",
            nameEn = "Galactic Titan",
            descEs = "El Mega Dios definitivo de la tienda: fuerza gravitacional absoluta.",
            descEn = "The ultimate shop Mega God: absolute gravitational strength.",
            priceCoins = 18000000,
            priceGems = 40000,
            baseDamage = 3200,
            baseHealth = 13500,
            baseSpeed = 240,
            baseBitePower = 1450,
            tier = 7,
            scale = 2.34f,
            primaryPower = SpecialPower.ICE_FREEZE,
            secondaryPower = SpecialPower.SUPER_BITE,
            bodyTop = Color(0xFF09001F),
            bodyBottom = Color(0xFF84FFFF),
            finColor = Color(0xFFFF00C8),
            accentColor = Color(0xFFFFEA00),
            stripeStyle = "megagod_galaxy"
        ),
        // ===== 4 MONSTRUOS ESPECIALES CON ARTWORK HD Y RIG =====
        SharkSpec(
            id = "hammer_purple_venom",
            nameEs = "Tiburón Martillo Veneno",
            nameEn = "Purple Venom Hammerhead",
            descEs = "Armadura amatista venenosa: cada golpe envenena y baja la vida continuamente.",
            descEn = "Amethyst venom armor: every hit poisons and drains HP over time.",
            priceCoins = 3800000,
            priceGems = 950,
            baseDamage = 2700,
            baseHealth = 2500,
            baseSpeed = 204,
            baseBitePower = 1320,
            tier = 7,
            scale = 2.08f,
            primaryPower = SpecialPower.VENOM_BITE,
            secondaryPower = SpecialPower.TAIL_SLAM,
            bodyTop = Color(0xFF281040),
            bodyBottom = Color(0xFFE0A3FF),
            finColor = Color(0xFF9C27B0),
            accentColor = Color(0xFFEA80FC),
            stripeStyle = "megagod_venom_hammer"
        ),
        SharkSpec(
            id = "leviathan_crystal",
            nameEs = "Leviatán de Cristal",
            nameEn = "Crystal Leviathan",
            descEs = "Monstruo abisal de cristal azul con colmillos helados y ondas eléctricas.",
            descEn = "Abyssal crystal monster with icy fangs and electric shockwaves.",
            priceCoins = 6500000,
            priceGems = 1500,
            baseDamage = 3600,
            baseHealth = 3850,
            baseSpeed = 218,
            baseBitePower = 1650,
            tier = 7,
            scale = 2.22f,
            primaryPower = SpecialPower.ICE_FREEZE,
            secondaryPower = SpecialPower.SONIC_ROAR,
            bodyTop = Color(0xFF0A2242),
            bodyBottom = Color(0xFF80E5FF),
            finColor = Color(0xFF00B0FF),
            accentColor = Color(0xFF84FFFF),
            stripeStyle = "megagod_crystal_leviathan"
        ),
        SharkSpec(
            id = "kraken_abyss_king",
            nameEs = "Kraken Rey del Abismo",
            nameEn = "Abyss King Kraken",
            descEs = "Rey cefalópodo con tentáculos articulados y vórtice abisal devastador.",
            descEn = "Cephalopod king with rigged tentacles and devastating abyss vortex.",
            priceCoins = 12000000,
            priceGems = 3000,
            baseDamage = 3500,
            baseHealth = 3700,
            baseSpeed = 214,
            baseBitePower = 1600,
            tier = 7,
            scale = 2.24f,
            primaryPower = SpecialPower.SONIC_ROAR,
            secondaryPower = SpecialPower.VENOM_BITE,
            bodyTop = Color(0xFF1F0040),
            bodyBottom = Color(0xFFCC66FF),
            finColor = Color(0xFFAA00FF),
            accentColor = Color(0xFFE040FB),
            stripeStyle = "megagod_abyss_kraken"
        ),
        SharkSpec(
            id = "demon_hell_shark",
            nameEs = "Tiburón Demonio Infierno",
            nameEn = "Hell Demon Shark",
            descEs = "Bestia infernal de magma con cuernos ardientes y aliento de fuego letal.",
            descEn = "Infernal magma beast with blazing horns and lethal fire breath.",
            priceCoins = 20000000,
            priceGems = 5000,
            baseDamage = 4000,
            baseHealth = 4000,
            baseSpeed = 232,
            baseBitePower = 1900,
            tier = 7,
            scale = 2.30f,
            primaryPower = SpecialPower.FIRE_BREATH,
            secondaryPower = SpecialPower.SUPER_BITE,
            bodyTop = Color(0xFF2B0000),
            bodyBottom = Color(0xFFFF6E40),
            finColor = Color(0xFFFF1744),
            accentColor = Color(0xFFFF9100),
            stripeStyle = "megagod_hell_demon"
        ),
        // ===== BOSS EXCLUSIVO PARA CREADOR / STAFF / GM (OCULTO PARA JUGADORES) =====
        SharkSpec(
            id = "creator_boss_sovereign",
            nameEs = "Soberano del Abismo BOSS",
            nameEn = "Abyss Sovereign BOSS",
            descEs = "Boss supremo exclusivo de Creador, GM y Staff. Invisible para jugadores.",
            descEn = "Supreme Boss exclusive to Creator, GM and Staff. Hidden from players.",
            priceCoins = 0,
            priceGems = 0,
            baseDamage = 5800,
            baseHealth = 28000,
            baseSpeed = 265,
            baseBitePower = 2400,
            tier = 8,
            scale = 2.48f,
            primaryPower = SpecialPower.SUPER_BITE,
            secondaryPower = SpecialPower.SONIC_ROAR,
            bodyTop = Color(0xFF220008),
            bodyBottom = Color(0xFFFFD54F),
            finColor = Color(0xFFFF1744),
            accentColor = Color(0xFFFFEA00),
            stripeStyle = "boss_creator_sovereign",
            staffOnly = true
        )
    )

    val skins: List<ShopCosmetic> = listOf(
        ShopCosmetic("default", "SKIN", "Clásico", "Classic", "Acabado natural del tiburón.", "Natural shark finish.", 0, 0, Color(0xFF2B6B94), Color(0xFFE0F4FF)),
        ShopCosmetic("neon_ocean", "SKIN", "Neón Abisal", "Abyss Neon", "Líneas bioluminiscentes cian.", "Glowing cyan bioluminescence.", 6000, 35, Color(0xFF00E5FF), Color(0xFF0D47A1)),
        ShopCosmetic("crimson_war", "SKIN", "Guerra Carmesí", "Crimson War", "Escamas rojas de batalla.", "Crimson battle scales.", 9000, 50, Color(0xFFD50000), Color(0xFFFF8A80)),
        ShopCosmetic("obsidian", "SKIN", "Obsidiana", "Obsidian", "Armadura volcánica oscura.", "Dark volcanic armor.", 12000, 70, Color(0xFF1E1B24), Color(0xFFAA00FF)),
        ShopCosmetic("emerald_reef", "SKIN", "Arrecife Esmeralda", "Emerald Reef", "Camuflaje coral brillante.", "Vibrant coral camouflage.", 8000, 45, Color(0xFF00C853), Color(0xFFB9F6CA))
    )

    val trails: List<ShopCosmetic> = listOf(
        // COMUNES
        ShopCosmetic("bubbles", "TRAIL", "Burbujas", "Bubbles", "Estela clásica de burbujas brillantes.", "Classic shimmering bubble wake.", 0, 0, Color(0xFFB3E5FC), Color(0xFFFFFFFF), "COMÚN", "🫧"),
        ShopCosmetic("coral_foam", "TRAIL", "Espuma Coral", "Coral Foam", "Burbujas menta y coral tropical.", "Tropical mint & coral bubbles.", 3500, 20, Color(0xFF69F0AE), Color(0xFFFF8A80), "COMÚN", "🐚"),
        // RARAS
        ShopCosmetic("fire_trail", "TRAIL", "Fuego Volcánico", "Volcanic Fire", "Llamas ardientes y brasas al nadar.", "Blazing flames & embers while swimming.", 7000, 40, Color(0xFFFF5722), Color(0xFFFFD600), "RARA", "🔥"),
        ShopCosmetic("ice_trail", "TRAIL", "Escarcha Polar", "Polar Frost", "Cristales helados girando tras tu cola.", "Spinning frost crystals behind your tail.", 7000, 40, Color(0xFF00E5FF), Color(0xFFE0F7FA), "RARA", "❄️"),
        ShopCosmetic("toxic_trail", "TRAIL", "Veneno Ácido", "Acid Venom", "Goteo neón verde y morado tóxico.", "Toxic neon green & purple drip.", 9000, 50, Color(0xFF76FF03), Color(0xFFD500F9), "RARA", "🧪"),
        // LEGENDARIAS
        ShopCosmetic("gold_trail", "TRAIL", "Polvo Dorado", "Gold Dust", "Estrellas y destellos reales de oro.", "Royal golden stars & shimmer.", 15000, 80, Color(0xFFFFD600), Color(0xFFFFF59D), "LEGENDARIA", "✨"),
        ShopCosmetic("electric_trail", "TRAIL", "Tormenta Rayo", "Thunder Bolt", "Relámpagos eléctricos cian y amarillo.", "Crackling cyan & yellow lightning.", 16500, 90, Color(0xFF00E5FF), Color(0xFFFFFF00), "LEGENDARIA", "⚡"),
        ShopCosmetic("sakura_trail", "TRAIL", "Pétalos Sakura", "Sakura Petals", "Pétalos rosas girando en el océano.", "Drifting pink sakura petals.", 14000, 75, Color(0xFFFF80AB), Color(0xFFFCE4EC), "LEGENDARIA", "🌸"),
        // MÍTICAS
        ShopCosmetic("cyber_trail", "TRAIL", "Estela Cyber", "Cyber Trail", "Datos neón magenta y cian futuristas.", "Futuristic neon magenta & cyan grid.", 28000, 150, Color(0xFFFF2BD6), Color(0xFF00E5FF), "MÍTICA", "💠"),
        ShopCosmetic("void_trail", "TRAIL", "Vacío Abisal", "Abyss Void", "Orbes oscuros con anillo violeta.", "Dark singularities with violet rings.", 35000, 190, Color(0xFF6200EA), Color(0xFFD500F9), "MÍTICA", "🌀"),
        ShopCosmetic("galaxy_trail", "TRAIL", "Nebulosa Galáctica", "Galaxy Nebula", "Cintas cósmicas y estrellas brillantes.", "Cosmic ribbons & twinkling stars.", 42000, 230, Color(0xFF7C4DFF), Color(0xFF00E5FF), "MÍTICA", "🌌"),
        // OP
        ShopCosmetic("inferno_op_trail", "TRAIL", "Infierno Supremo", "Supreme Inferno", "Vórtice infernal rojo, oro y chispas OP.", "Massive crimson & gold OP hellfire.", 85000, 420, Color(0xFFFF1744), Color(0xFFFFEA00), "OP", "☄️"),
        ShopCosmetic("god_omega_op_trail", "TRAIL", "Aura Omega Dios", "Omega God Aura", "Triple cinta divina, estrellas y anillos OP.", "Triple divine ribbon, stars & rings.", 140000, 680, Color(0xFFFFEA00), Color(0xFF00E5FF), "OP", "👑"),
        // EMOJIS
        ShopCosmetic("emoji_party_trail", "TRAIL", "Fiesta Emoji", "Emoji Party", "Lluvia animada: 🔥 💎 👑 ⚡ 🦈 ✨", "Animated burst: 🔥 💎 👑 ⚡ 🦈 ✨", 32000, 160, Color(0xFFFFD600), Color(0xFFFF4081), "EMOJIS", "🔥"),
        ShopCosmetic("emoji_chaos_trail", "TRAIL", "Reino Emoji", "Emoji Kingdom", "Caos animado: 😂 💀 🚀 💥 ❤️ 👑 🦈", "Animated chaos: 😂 💀 🚀 💥 ❤️ 👑 🦈", 45000, 220, Color(0xFFFF2BD6), Color(0xFFFFEA00), "EMOJIS", "🚀")
    )

    val decors: List<ShopCosmetic> = listOf(
        ShopCosmetic("none", "DECOR", "Sin Decoración", "None", "Aspecto puro de depredador.", "Pure predator look.", 0, 0, Color(0xFF607D8B), Color(0xFF90A4AE)),
        ShopCosmetic("crown", "DECOR", "Corona Real", "Royal Crown", "Corona de oro en la cabeza.", "Golden crown on head.", 12000, 65, Color(0xFFFFD700), Color(0xFFFF8F00)),
        ShopCosmetic("halo", "DECOR", "Halo Abisal", "Abyss Halo", "Anillo de energía flotante.", "Floating energy halo.", 10000, 55, Color(0xFF00E5FF), Color(0xFF80D8FF)),
        ShopCosmetic("horns", "DECOR", "Cuernos de Lava", "Lava Horns", "Cuernos volcánicos feroces.", "Fierce volcanic horns.", 14000, 75, Color(0xFFFF3D00), Color(0xFF3E2723)),
        ShopCosmetic("visor", "DECOR", "Visor Cyber", "Cyber Visor", "Lente láser futurista.", "Futuristic laser visor.", 11000, 60, Color(0xFFFF1744), Color(0xFF00E5FF))
    )

    val boosters: List<ShopCosmetic> = listOf(
        ShopCosmetic("double_coins", "BOOSTER", "2× Monedas", "2× Coins", "Duplica las monedas durante 1 partida.", "Double coins for 1 match.", 0, 300, Color(0xFFFFC933), Color(0xFFFF8F00)),
        ShopCosmetic("double_xp", "BOOSTER", "2× XP", "2× XP", "Duplica la XP durante 1 partida.", "Double XP for 1 match.", 0, 120, Color(0xFF00E5FF), Color(0xFF00838F)),
        ShopCosmetic("start_shield", "BOOSTER", "Escudo Inicial", "Start Shield", "Comienza con escudo protector.", "Start with protective shield.", 0, 150, Color(0xFF40C4FF), Color(0xFF01579B)),
        ShopCosmetic("prey_magnet", "BOOSTER", "Imán de Presas", "Prey Magnet", "Atrae monedas y peces cercanos.", "Pulls nearby coins and fish.", 0, 180, Color(0xFF28E05A), Color(0xFF1B5E20))
    )

    val biomes: List<BiomeSpec> = listOf(
        BiomeSpec("beach", "Playa Tropical", "Tropical Beach", 0f, 1600f,
            Color(0xFF4FC3F7), Color(0xFFFFE082), Color(0xFF02A7C7), Color(0xFF026E9B), Color(0xFF03385A), Color(0xFFE3C07B), Color(0xFFFFD54F), "boss_megalodon"),
        BiomeSpec("coral", "Arrecife de Coral", "Coral Reef", 1600f, 3200f,
            Color(0xFF29B6F6), Color(0xFFB3E5FC), Color(0xFF00B4D8), Color(0xFF006D9A), Color(0xFF023047), Color(0xFFD6B47C), Color(0xFFFF6E7F), "boss_kraken"),
        BiomeSpec("city", "Ciudad & Puentes", "City & Bridges", 3200f, 4800f,
            Color(0xFF64B5F6), Color(0xFFE1F5FE), Color(0xFF0D8AB8), Color(0xFF07547E), Color(0xFF032A42), Color(0xFF687A84), Color(0xFF64FFDA), "boss_megalodon"),
        BiomeSpec("sunken", "Ciudad Hundida", "Sunken City", 4800f, 6400f,
            Color(0xFF1E88E5), Color(0xFF80DEEA), Color(0xFF00778F), Color(0xFF004C66), Color(0xFF011F2E), Color(0xFF42595D), Color(0xFF00E5FF), "boss_kraken"),
        BiomeSpec("ocean", "Océano Profundo", "Deep Ocean", 6400f, 8000f,
            Color(0xFF1A237E), Color(0xFF4A659E), Color(0xFF053963), Color(0xFF021F3B), Color(0xFF010D1B), Color(0xFF1A2838), Color(0xFF7C4DFF), "boss_kraken"),
        BiomeSpec("arctic", "Polo Norte & Hielo", "North Pole & Ice", 8000f, 9600f,
            Color(0xFF0D47A1), Color(0xFFA7FFEB), Color(0xFF1B88B3), Color(0xFF0B4E73), Color(0xFF03243B), Color(0xFFBCE6F5), Color(0xFF80FFFF), "boss_ice_dragon"),
        BiomeSpec("volcano", "Volcán de Lava", "Lava Volcano", 9600f, 11200f,
            Color(0xFF3E1818), Color(0xFFFF7043), Color(0xFF5D2119), Color(0xFF3B120E), Color(0xFF1F0706), Color(0xFF2D1916), Color(0xFFFF5722), "boss_lava_leviathan"),
        BiomeSpec("islands", "Islas Salvajes", "Wild Islands", 11200f, 12800f,
            Color(0xFF26C6DA), Color(0xFFFFF176), Color(0xFF00ACC1), Color(0xFF006482), Color(0xFF02314A), Color(0xFFD9BC7A), Color(0xFF69F0AE), "boss_megalodon")
    )

    val bosses: List<BossSpec> = listOf(
        BossSpec("boss_kraken", "Kraken Gigante", "Giant Kraken", 1200f, 24f, 4500, 18, 850, Color(0xFF7B1FA2), Color(0xFFE040FB), 5600f, 1150f),
        BossSpec("boss_megalodon", "Megalodón Jefe Gigante", "Giant Boss Megalodon", 1600f, 30f, 6000, 24, 1100, Color(0xFF2A2430), Color(0xFFFF3B47), 2400f, 950f),
        BossSpec("boss_lava_leviathan", "Leviatán de Lava", "Lava Leviathan", 2000f, 36f, 8000, 32, 1500, Color(0xFFBF360C), Color(0xFFFFD600), 10400f, 1100f),
        BossSpec("boss_ice_dragon", "Dragón Tiburón de Hielo", "Ice Shark Dragon", 1850f, 32f, 7500, 28, 1350, Color(0xFF0288D1), Color(0xFFB3FFFF), 8800f, 850f),
        BossSpec("boss_sovereign", "Soberano del Abismo BOSS", "Abyss Sovereign BOSS", 8500f, 78f, 25000, 120, 5000, Color(0xFF4A0010), Color(0xFFFFD600), 6800f, 1000f)
    )

    const val BANNER_PRICE_GEMS = 1000
    const val STREAK_COOLDOWN_MS = 24L * 60L * 60L * 1000L

    data class StreakReward(
        val day: Int,
        val type: String, // COINS, GEMS, SHARK
        val amount: Int,
        val sharkId: String = "",
        val labelEs: String,
        val labelEn: String
    )

    val streakRewards: List<StreakReward> = listOf(
        StreakReward(1, "COINS", 100, "", "100 Monedas", "100 Coins"),
        StreakReward(2, "COINS", 200, "", "200 Monedas", "200 Coins"),
        StreakReward(3, "GEMS", 5, "", "5 Gemas", "5 Gems"),
        StreakReward(4, "COINS", 350, "", "350 Monedas", "350 Coins"),
        StreakReward(5, "COINS", 500, "", "500 Monedas", "500 Coins"),
        StreakReward(6, "COINS", 750, "", "750 Monedas", "750 Coins"),
        StreakReward(7, "SHARK", 0, "hammerhead", "Tiburón Martillo", "Hammerhead Shark")
    )

    val leagues: List<RankedLeague> = listOf(
        RankedLeague("rookie", "Novato", "Rookie", 0, Color(0xFF90A4AE), 500),
        RankedLeague("bronze", "Bronce", "Bronze", 150, Color(0xFFCD7F32), 1500),
        RankedLeague("silver", "Plata", "Silver", 350, Color(0xFFB0C4DE), 3000),
        RankedLeague("gold", "Oro", "Gold", 700, Color(0xFFFFC933), 6000),
        RankedLeague("diamond", "Diamante", "Diamond", 1200, Color(0xFF00E5FF), 12000),
        RankedLeague("master", "Maestro", "Master", 1800, Color(0xFFB388FF), 22000),
        RankedLeague("legend", "Leyenda Tiburón", "Shark Legend", 2500, Color(0xFFFF3B47), 45000)
    )

    val servers: List<ServerRegion> = listOf(
        ServerRegion("eu_west", "EU-Oeste", 28, 128, 200, "LOCAL"),
        ServerRegion("na_east", "NA-Este", 46, 154, 200, "LOCAL"),
        ServerRegion("latam_sur", "LATAM-Sur", 62, 189, 200, "LOCAL"),
        ServerRegion("asia_norte", "ASIA-Norte", 94, 142, 200, "LOCAL"),
        ServerRegion("oceania_pro", "OCEANIA-Pro", 118, 76, 150, "LOCAL")
    )

    fun sharkById(id: String): SharkSpec = sharks.find { it.id == id } ?: sharks.first()
    fun bossById(id: String): BossSpec = bosses.find { it.id == id } ?: bosses.first()
    fun leagueForMmr(mmr: Int): RankedLeague = leagues.lastOrNull { mmr >= it.minMmr } ?: leagues.first()
    fun nextLeagueForMmr(mmr: Int): RankedLeague? = leagues.firstOrNull { mmr < it.minMmr }
    fun serverById(id: String): ServerRegion = servers.find { it.id == id } ?: servers.first()
    fun skinById(id: String): ShopCosmetic = skins.find { it.id == id } ?: skins.first()
    fun trailById(id: String): ShopCosmetic = trails.find { it.id == id } ?: trails.first()
    fun decorById(id: String): ShopCosmetic = decors.find { it.id == id } ?: decors.first()
    fun biomeAt(x: Float): BiomeSpec {
        val wrapped = ((x % WORLD_WIDTH) + WORLD_WIDTH) % WORLD_WIDTH
        return biomes.firstOrNull { wrapped >= it.startX && wrapped < it.endX } ?: biomes.first()
    }

    fun upgradeCost(currentLevel: Int): Int = 1200 * currentLevel * currentLevel / 2 + 800
    fun xpForLevel(level: Int): Int = 900 + level * 420

    fun parseUpgrades(csv: String): Map<String, Triple<Int, Int, Int>> {
        if (csv.isBlank()) return emptyMap()
        return csv.split("|").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 4) {
                parts[0] to Triple(
                    parts[1].toIntOrNull()?.coerceIn(1, MAX_UPGRADE_LEVEL) ?: 1,
                    parts[2].toIntOrNull()?.coerceIn(1, MAX_UPGRADE_LEVEL) ?: 1,
                    parts[3].toIntOrNull()?.coerceIn(1, MAX_UPGRADE_LEVEL) ?: 1
                )
            } else null
        }.toMap()
    }

    fun serializeUpgrades(map: Map<String, Triple<Int, Int, Int>>): String =
        map.entries.joinToString("|") { "${it.key}:${it.value.first}:${it.value.second}:${it.value.third}" }

    fun parseBoosters(csv: String): Map<String, Int> {
        if (csv.isBlank()) return emptyMap()
        return csv.split("|").mapNotNull { entry ->
            val parts = entry.split(":")
            if (parts.size == 2) {
                val qty = parts[1].toIntOrNull() ?: 0
                if (qty > 0) parts[0] to qty else null
            } else null
        }.toMap()
    }

    fun serializeBoosters(map: Map<String, Int>): String =
        map.entries.filter { it.value > 0 }.joinToString("|") { "${it.key}:${it.value}" }

    fun tr(lang: String, es: String, en: String): String = if (lang == "EN") en else es
}
