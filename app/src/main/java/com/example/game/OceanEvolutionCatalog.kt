package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.AccountEntity
import com.example.data.GameCatalog

enum class MutationRarity(
    val labelEs: String,
    val labelEn: String,
    val color: Color,
    val glowColor: Color
) {
    COMMON("COMÚN", "COMMON", Color(0xFF90A4AE), Color(0xFFCFD8DC)),
    RARE("RARA", "RARE", Color(0xFF29B6F6), Color(0xFF81D4FA)),
    EPIC("ÉPICA", "EPIC", Color(0xFFAB47BC), Color(0xFFEA80FC)),
    LEGENDARY("LEGENDARIA", "LEGENDARY", Color(0xFFFFCA28), Color(0xFFFFF59D)),
    MYTHIC("MÍTICA", "MYTHIC", Color(0xFFFF3D57), Color(0xFF00E5FF))
}

enum class MutationAbility(
    val id: String,
    val nameEs: String,
    val nameEn: String,
    val descEs: String,
    val descEn: String
) {
    NONE("none", "Pura", "Pure", "Aspecto original sin mutación.", "Original appearance without mutation."),
    BIOLUM("biolum", "Pulso Bio-Luz", "Bio-Light Pulse", "Ilumina zonas oscuras y +6% velocidad.", "Lights dark depths & +6% speed."),
    VENOM_SPORE("venom_spore", "Esporas Tóxicas", "Toxic Spores", "Estela venenosa y +8% daño de mordida.", "Toxic spore trail & +8% bite damage."),
    CRYO_VEIL("cryo_veil", "Velo Glacial", "Glacial Veil", "Reduce empuje de corrientes y +8% vida.", "Resists currents & +8% health."),
    SOLAR_FLARE("solar_flare", "Fulgor Solar", "Solar Flare", "Armadura solar dorada y +10% monedas.", "Golden solar armor & +10% coins."),
    STORM_ARC("storm_arc", "Arco de Tormenta", "Storm Arc", "Chispas eléctricas y +10% velocidad.", "Electric arcs & +10% speed."),
    VOLCANIC_CORE("volcanic_core", "Núcleo Magma", "Magma Core", "Brasas vivas y +12% daño de mordida.", "Living embers & +12% bite damage."),
    VOID_ECHO("void_echo", "Eco Abisal", "Abyss Echo", "Placas óseas abisales y +10% resistencia.", "Abyssal bone plates & +10% resistance."),
    PRISM_TIDE("prism_tide", "Marea Prisma", "Prism Tide", "Reflejo arcoíris y +12% XP.", "Rainbow shimmer & +12% XP."),
    ANCIENT_WRATH("ancient_wrath", "Furia Ancestral", "Ancient Wrath", "Runas del Megalodón: +15% daño y +12% vida.", "Megalodon runes: +15% damage & +12% HP."),
    PLAGUE_CARAPACE("plague_carapace", "Coraza de Plaga", "Plague Carapace", "Armadura ósea tóxica: +16% daño y +10% vida.", "Toxic bone armor: +16% damage & +10% HP."),
    BLOOD_SCYTHE("blood_scythe", "Guadaña Carmesí", "Blood Scythe", "Aletas de sangre: +18% daño y +8% velocidad.", "Crimson scythe fins: +18% damage & +8% speed."),
    ATLANTIS_AEGIS("atlantis_aegis", "Égida Atlante", "Atlantis Aegis", "Mármol rúnico sagrado: +18% vida y +10% XP.", "Sacred rune marble: +18% HP & +10% XP."),
    VOID_SINGULARITY("void_singularity", "Singularidad", "Singularity", "Grietas del vacío: +20% daño y +12% velocidad.", "Void fissures: +20% damage & +12% speed."),
    OMEGA_HALO("omega_halo", "Halo Omega", "Omega Halo", "Energía celestial suprema: +25% daño, +20% vida y +15% vel.", "Supreme celestial power: +25% DMG, +20% HP & +15% SPD.")
}

data class MutationSpec(
    val id: String,
    val nameEs: String,
    val nameEn: String,
    val rarity: MutationRarity,
    val ability: MutationAbility,
    val priceCoins: Int,
    val priceGems: Int,
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val finAccent: Color,
    val particleColor: Color,
    val tintMatrix: FloatArray? = null,
    val speedBonusPct: Int = 0,
    val damageBonusPct: Int = 0,
    val hpBonusPct: Int = 0,
    val coinBonusPct: Int = 0,
    val xpBonusPct: Int = 0,
    val emblem: String = "🧬"
)

data class OceanDiscoverySpec(
    val id: String,
    val nameEs: String,
    val nameEn: String,
    val descEs: String,
    val descEn: String,
    val icon: String,
    val accent: Color,
    val rewardCoins: Int,
    val rewardGems: Int
)

data class AncientMegalodonChallengeState(
    val kills: Int,
    val killsGoal: Int,
    val bossKills: Int,
    val bossKillsGoal: Int,
    val barrelsBroken: Int,
    val barrelsGoal: Int,
    val cavesLooted: Int,
    val cavesGoal: Int,
    val discoveries: Int,
    val discoveriesGoal: Int,
    val isUnlocked: Boolean,
    val hasBadge: Boolean
) {
    val allGoalsMet: Boolean
        get() = kills >= killsGoal &&
            bossKills >= bossKillsGoal &&
            barrelsBroken >= barrelsGoal &&
            cavesLooted >= cavesGoal &&
            discoveries >= discoveriesGoal

    val overallProgress: Float
        get() {
            val parts = listOf(
                (kills.toFloat() / killsGoal).coerceIn(0f, 1f),
                (bossKills.toFloat() / bossKillsGoal).coerceIn(0f, 1f),
                (barrelsBroken.toFloat() / barrelsGoal).coerceIn(0f, 1f),
                (cavesLooted.toFloat() / cavesGoal).coerceIn(0f, 1f),
                (discoveries.toFloat() / discoveriesGoal).coerceIn(0f, 1f)
            )
            return parts.average().toFloat()
        }
}

data class MissionGoal(
    val labelEs: String,
    val labelEn: String,
    val current: Int,
    val goal: Int,
    val color: Color
)

data class MissionSharkChallengeState(
    val sharkId: String,
    val titleEs: String,
    val titleEn: String,
    val subtitleEs: String,
    val subtitleEn: String,
    val accent: Color,
    val rewardGems: Int,
    val goals: List<MissionGoal>,
    val isUnlocked: Boolean
) {
    val allGoalsMet: Boolean get() = goals.all { it.current >= it.goal }
    val overallProgress: Float
        get() = if (goals.isEmpty()) 0f else goals.map { (it.current.toFloat() / it.goal.coerceAtLeast(1)).coerceIn(0f, 1f) }.average().toFloat()
}

object OceanEvolutionCatalog {

    const val ANCIENT_MEGALODON_ID = "ancient_megalodon"
    const val MISSION_ATLANTIS_ID = "mission_atlantis_guardian"
    const val MISSION_VOID_ID = "mission_void_executioner"
    const val MISSION_SENTINEL_ID = "mission_abyssal_sovereign"

    val mutations: List<MutationSpec> = listOf(
        MutationSpec(
            id = "none",
            nameEs = "Natural",
            nameEn = "Natural",
            rarity = MutationRarity.COMMON,
            ability = MutationAbility.NONE,
            priceCoins = 0,
            priceGems = 0,
            primaryGlow = Color.Transparent,
            secondaryGlow = Color.Transparent,
            finAccent = Color.Transparent,
            particleColor = Color.Transparent,
            emblem = "🦈"
        ),
        MutationSpec(
            id = "mut_reef_glow",
            nameEs = "Bioluz Arrecife",
            nameEn = "Reef Biolight",
            rarity = MutationRarity.COMMON,
            ability = MutationAbility.BIOLUM,
            priceCoins = 1800,
            priceGems = 0,
            primaryGlow = Color(0xFF00E5FF),
            secondaryGlow = Color(0xFF69F0AE),
            finAccent = Color(0xFF84FFFF),
            particleColor = Color(0xFF80F8FF),
            tintMatrix = floatArrayOf(
                0.92f, 0f, 0.08f, 0f, 6f,
                0f, 1.12f, 0.08f, 0f, 16f,
                0.04f, 0.06f, 1.18f, 0f, 18f,
                0f, 0f, 0f, 1f, 0f
            ),
            speedBonusPct = 6,
            emblem = "✨"
        ),
        MutationSpec(
            id = "mut_coral_bloom",
            nameEs = "Mutación Coral",
            nameEn = "Coral Bloom",
            rarity = MutationRarity.RARE,
            ability = MutationAbility.BIOLUM,
            priceCoins = 4200,
            priceGems = 15,
            primaryGlow = Color(0xFFFF6E8A),
            secondaryGlow = Color(0xFFFFD180),
            finAccent = Color(0xFFFF80AB),
            particleColor = Color(0xFFFFB2C8),
            tintMatrix = floatArrayOf(
                1.18f, 0.04f, 0f, 0f, 18f,
                0.02f, 0.96f, 0.04f, 0f, 4f,
                0.02f, 0f, 1.06f, 0f, 10f,
                0f, 0f, 0f, 1f, 0f
            ),
            speedBonusPct = 6,
            hpBonusPct = 5,
            emblem = "🪸"
        ),
        MutationSpec(
            id = "mut_toxic_spore",
            nameEs = "Espora Tóxica",
            nameEn = "Toxic Spore",
            rarity = MutationRarity.RARE,
            ability = MutationAbility.VENOM_SPORE,
            priceCoins = 5500,
            priceGems = 20,
            primaryGlow = Color(0xFF76FF03),
            secondaryGlow = Color(0xFF00E676),
            finAccent = Color(0xFFB2FF59),
            particleColor = Color(0xFF76FF03),
            tintMatrix = floatArrayOf(
                0.86f, 0.12f, 0f, 0f, 4f,
                0f, 1.24f, 0f, 0f, 22f,
                0f, 0.04f, 0.84f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ),
            damageBonusPct = 8,
            emblem = "☣️"
        ),
        MutationSpec(
            id = "mut_cryo_frost",
            nameEs = "Escarcha Abisal",
            nameEn = "Abyss Frost",
            rarity = MutationRarity.EPIC,
            ability = MutationAbility.CRYO_VEIL,
            priceCoins = 9500,
            priceGems = 38,
            primaryGlow = Color(0xFF80D8FF),
            secondaryGlow = Color(0xFFE0F7FA),
            finAccent = Color(0xFF40C4FF),
            particleColor = Color(0xFFE0F7FA),
            tintMatrix = floatArrayOf(
                0.82f, 0.08f, 0.12f, 0f, 10f,
                0.04f, 1.12f, 0.12f, 0f, 24f,
                0.04f, 0.10f, 1.28f, 0f, 34f,
                0f, 0f, 0f, 1f, 0f
            ),
            hpBonusPct = 8,
            speedBonusPct = 4,
            emblem = "❄️"
        ),
        MutationSpec(
            id = "mut_storm_volt",
            nameEs = "Voltio Tormenta",
            nameEn = "Storm Volt",
            rarity = MutationRarity.EPIC,
            ability = MutationAbility.STORM_ARC,
            priceCoins = 12000,
            priceGems = 48,
            primaryGlow = Color(0xFF00E5FF),
            secondaryGlow = Color(0xFFFFEA00),
            finAccent = Color(0xFFFFFF8D),
            particleColor = Color(0xFFFFF176),
            tintMatrix = floatArrayOf(
                0.98f, 0.06f, 0.06f, 0f, 12f,
                0.02f, 1.12f, 0.08f, 0f, 18f,
                0.04f, 0.08f, 1.24f, 0f, 26f,
                0f, 0f, 0f, 1f, 0f
            ),
            speedBonusPct = 10,
            damageBonusPct = 5,
            emblem = "⚡"
        ),
        MutationSpec(
            id = "mut_solar_gold",
            nameEs = "Fulgor Solar",
            nameEn = "Solar Flare",
            rarity = MutationRarity.LEGENDARY,
            ability = MutationAbility.SOLAR_FLARE,
            priceCoins = 22000,
            priceGems = 85,
            primaryGlow = Color(0xFFFFD54F),
            secondaryGlow = Color(0xFFFF9100),
            finAccent = Color(0xFFFFF59D),
            particleColor = Color(0xFFFFEA00),
            tintMatrix = floatArrayOf(
                1.22f, 0.08f, 0f, 0f, 22f,
                0.04f, 1.08f, 0f, 0f, 12f,
                0f, 0f, 0.78f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ),
            coinBonusPct = 10,
            damageBonusPct = 7,
            emblem = "☀️"
        ),
        MutationSpec(
            id = "mut_magma_vein",
            nameEs = "Vena Volcánica",
            nameEn = "Volcanic Vein",
            rarity = MutationRarity.LEGENDARY,
            ability = MutationAbility.VOLCANIC_CORE,
            priceCoins = 25000,
            priceGems = 95,
            primaryGlow = Color(0xFFFF5722),
            secondaryGlow = Color(0xFFFFCA28),
            finAccent = Color(0xFFFF6D00),
            particleColor = Color(0xFFFF9E80),
            tintMatrix = floatArrayOf(
                1.28f, 0.04f, 0f, 0f, 26f,
                0.02f, 0.84f, 0f, 0f, 4f,
                0f, 0f, 0.74f, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            ),
            damageBonusPct = 12,
            hpBonusPct = 6,
            emblem = "🌋"
        ),
        MutationSpec(
            id = "mut_void_abyss",
            nameEs = "Eco del Abismo",
            nameEn = "Abyssal Echo",
            rarity = MutationRarity.MYTHIC,
            ability = MutationAbility.VOID_ECHO,
            priceCoins = 42000,
            priceGems = 160,
            primaryGlow = Color(0xFFB388FF),
            secondaryGlow = Color(0xFF00E5FF),
            finAccent = Color(0xFFE040FB),
            particleColor = Color(0xFFEA80FC),
            tintMatrix = floatArrayOf(
                0.96f, 0f, 0.14f, 0f, 10f,
                0f, 0.76f, 0.10f, 0f, 2f,
                0.10f, 0.04f, 1.32f, 0f, 28f,
                0f, 0f, 0f, 1f, 0f
            ),
            hpBonusPct = 10,
            damageBonusPct = 10,
            speedBonusPct = 6,
            emblem = "🌀"
        ),
        MutationSpec(
            id = "mut_prism_tide",
            nameEs = "Marea Prisma",
            nameEn = "Prism Tide",
            rarity = MutationRarity.MYTHIC,
            ability = MutationAbility.PRISM_TIDE,
            priceCoins = 48000,
            priceGems = 190,
            primaryGlow = Color(0xFF00E5FF),
            secondaryGlow = Color(0xFFFF4081),
            finAccent = Color(0xFFFFEA00),
            particleColor = Color(0xFF84FFFF),
            tintMatrix = floatArrayOf(
                1.14f, 0.06f, 0.06f, 0f, 14f,
                0.04f, 1.12f, 0.06f, 0f, 12f,
                0.06f, 0.04f, 1.22f, 0f, 20f,
                0f, 0f, 0f, 1f, 0f
            ),
            xpBonusPct = 12,
            speedBonusPct = 8,
            coinBonusPct = 8,
            emblem = "🌈"
        ),
        MutationSpec(
            id = "mut_ancient_rune",
            nameEs = "Runas Antiguas",
            nameEn = "Ancient Runes",
            rarity = MutationRarity.MYTHIC,
            ability = MutationAbility.ANCIENT_WRATH,
            priceCoins = 0,
            priceGems = 0,
            primaryGlow = Color(0xFF00E5FF),
            secondaryGlow = Color(0xFFFFAB00),
            finAccent = Color(0xFFFFD54F),
            particleColor = Color(0xFF40C4FF),
            tintMatrix = floatArrayOf(
                1.08f, 0.04f, 0.06f, 0f, 10f,
                0.02f, 1.06f, 0.08f, 0f, 12f,
                0.04f, 0.06f, 1.20f, 0f, 18f,
                0f, 0f, 0f, 1f, 0f
            ),
            damageBonusPct = 15,
            hpBonusPct = 12,
            speedBonusPct = 6,
            emblem = "🔱"
        ),
        // ===== 5 NUEVAS MUTACIONES EXCLUSIVAS DEL LABORATORIO (SOLO GEMAS) =====
        MutationSpec(
            id = "mut_plague_lord",
            nameEs = "Señor de la Plaga",
            nameEn = "Plague Lord Form",
            rarity = MutationRarity.LEGENDARY,
            ability = MutationAbility.PLAGUE_CARAPACE,
            priceCoins = 0,
            priceGems = 120,
            primaryGlow = Color(0xFF8BC34A),
            secondaryGlow = Color(0xFFC6FF00),
            finAccent = Color(0xFF76FF03),
            particleColor = Color(0xFFCCFF90),
            damageBonusPct = 16,
            hpBonusPct = 10,
            emblem = "🦠"
        ),
        MutationSpec(
            id = "mut_blood_reaper",
            nameEs = "Segador Carmesí",
            nameEn = "Blood Reaper Form",
            rarity = MutationRarity.LEGENDARY,
            ability = MutationAbility.BLOOD_SCYTHE,
            priceCoins = 0,
            priceGems = 165,
            primaryGlow = Color(0xFFFF1744),
            secondaryGlow = Color(0xFFFF5252),
            finAccent = Color(0xFFD50000),
            particleColor = Color(0xFFFF8A80),
            damageBonusPct = 18,
            speedBonusPct = 8,
            emblem = "🩸"
        ),
        MutationSpec(
            id = "mut_atlantis_armor",
            nameEs = "Armadura Atlante",
            nameEn = "Atlantis Armor",
            rarity = MutationRarity.MYTHIC,
            ability = MutationAbility.ATLANTIS_AEGIS,
            priceCoins = 0,
            priceGems = 210,
            primaryGlow = Color(0xFF00E5FF),
            secondaryGlow = Color(0xFFFFD54F),
            finAccent = Color(0xFF84FFFF),
            particleColor = Color(0xFFFFF59D),
            hpBonusPct = 18,
            xpBonusPct = 10,
            emblem = "🏛️"
        ),
        MutationSpec(
            id = "mut_void_star",
            nameEs = "Verdugo del Vacío",
            nameEn = "Void Executioner",
            rarity = MutationRarity.MYTHIC,
            ability = MutationAbility.VOID_SINGULARITY,
            priceCoins = 0,
            priceGems = 260,
            primaryGlow = Color(0xFFD500F9),
            secondaryGlow = Color(0xFFFF4081),
            finAccent = Color(0xFFEA80FC),
            particleColor = Color(0xFFAA00FF),
            damageBonusPct = 20,
            speedBonusPct = 12,
            emblem = "🌑"
        ),
        MutationSpec(
            id = "mut_omega_god",
            nameEs = "Forma Omega Eterna",
            nameEn = "Eternal Omega Form",
            rarity = MutationRarity.MYTHIC,
            ability = MutationAbility.OMEGA_HALO,
            priceCoins = 0,
            priceGems = 340,
            primaryGlow = Color(0xFF00F0FF),
            secondaryGlow = Color(0xFFFFD600),
            finAccent = Color(0xFFEA80FC),
            particleColor = Color(0xFFFFEA00),
            damageBonusPct = 25,
            hpBonusPct = 20,
            speedBonusPct = 15,
            emblem = "🌌"
        )
    )

    val discoveries: List<OceanDiscoverySpec> = listOf(
        OceanDiscoverySpec("disc_cave_coral", "Cueva del Tesoro Coral", "Coral Treasure Cave", "Entra a una cueva secreta y abre su cofre.", "Enter a secret cave & claim its chest.", "🗝️", Color(0xFFFFD54F), 50, 1),
        OceanDiscoverySpec("disc_current_ride", "Corriente Oceánica", "Ocean Current", "Navega dentro de una fuerte corriente marina.", "Ride through a strong marine current.", "🌊", Color(0xFF00E5FF), 25, 0),
        OceanDiscoverySpec("disc_whirlpool", "Vórtice Abisal", "Abyss Whirlpool", "Sobrevive a la succión de un remolino marino.", "Survive the pull of a sea whirlpool.", "🌀", Color(0xFF7C4DFF), 35, 0),
        OceanDiscoverySpec("disc_volcano", "Erupción Submarina", "Submarine Eruption", "Acércate a un volcán activo en erupción.", "Approach an active erupting volcano.", "🌋", Color(0xFFFF5722), 45, 0),
        OceanDiscoverySpec("disc_geyser", "Géiser de Burbujas", "Bubble Geyser", "Impúlsate con una columna ascendente de burbujas.", "Boost inside an ascending bubble vent.", "🫧", Color(0xFF80D8FF), 25, 0),
        OceanDiscoverySpec("disc_jelly_field", "Picadura de Medusa", "Jellyfish Sting", "Sobrevive al encuentro con una medusa bioluminiscente.", "Survive a glowing jellyfish encounter.", "🪼", Color(0xFFEA80FC), 30, 0),
        OceanDiscoverySpec("disc_barrels", "Saqueador de Barriles", "Barrel Breaker", "Destruye barriles y cajas flotantes en el océano.", "Destroy drifting barrels and crates.", "🪵", Color(0xFFFFB74D), 35, 0),
        OceanDiscoverySpec("disc_storm_witness", "Tormenta Eléctrica", "Ocean Storm", "Sobrevive a una tormenta marina con relámpagos.", "Brave an ocean storm with lightning.", "⛈️", Color(0xFF90CAF9), 40, 0)
    )

    fun mutationById(id: String): MutationSpec =
        mutations.find { it.id == id } ?: mutations.first()

    fun discoveryById(id: String): OceanDiscoverySpec? =
        discoveries.find { it.id == id }

    fun parseCsv(csv: String): Set<String> =
        csv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun serializeCsv(ids: Set<String>): String =
        ids.filter { it.isNotBlank() }.sorted().joinToString(",")

    fun relicCount(account: AccountEntity, kindKey: String): Int =
        parseCsv(account.oceanDiscoveriesCsv).count { it.startsWith("rel_${kindKey}_") }

    fun ancientMegalodonState(account: AccountEntity): AncientMegalodonChallengeState {
        val unlocked = parseCsv(account.unlockedSharksCsv).contains(ANCIENT_MEGALODON_ID)
        val discCount = parseCsv(account.oceanDiscoveriesCsv).count { it.startsWith("disc_") }
        return AncientMegalodonChallengeState(
            kills = account.kills,
            killsGoal = 12,
            bossKills = account.bossKills,
            bossKillsGoal = 1,
            barrelsBroken = account.barrelsBroken,
            barrelsGoal = 8,
            cavesLooted = account.cavesLooted,
            cavesGoal = 2,
            discoveries = discCount,
            discoveriesGoal = 3,
            isUnlocked = unlocked,
            hasBadge = account.ancientMegalodonBadge || unlocked
        )
    }

    fun missionChallenges(account: AccountEntity): List<MissionSharkChallengeState> {
        val ownedSharks = parseCsv(account.unlockedSharksCsv)
        val atlantisRelics = relicCount(account, "atlantis")
        val voidCores = relicCount(account, "void")
        val goldPearls = relicCount(account, "gold")
        return listOf(
            MissionSharkChallengeState(
                sharkId = MISSION_ATLANTIS_ID,
                titleEs = "Guardián Atlante",
                titleEn = "Atlantis Guardian",
                subtitleEs = "Explora los mapas y recoge Reliquias Atlantes turquesa brillantes.",
                subtitleEn = "Explore ocean maps and gather glowing turquoise Atlantean Relics.",
                accent = Color(0xFF00E5FF),
                rewardGems = 40,
                goals = listOf(
                    MissionGoal("Reliquias Atlantes", "Atlantean Relics", atlantisRelics, 6, Color(0xFF00E5FF)),
                    MissionGoal("Barriles Rotos", "Barrels Broken", account.barrelsBroken, 6, Color(0xFFFFB74D))
                ),
                isUnlocked = ownedSharks.contains(MISSION_ATLANTIS_ID)
            ),
            MissionSharkChallengeState(
                sharkId = MISSION_SENTINEL_ID,
                titleEs = "Centinela Abisal",
                titleEn = "Abyssal Sentinel",
                subtitleEs = "Encuentra Perlas Doradas flotando en el mar y saquea cuevas secretas.",
                subtitleEn = "Find floating Golden Pearls and loot secret treasure caves.",
                accent = Color(0xFFFFD600),
                rewardGems = 60,
                goals = listOf(
                    MissionGoal("Perlas Doradas", "Golden Pearls", goldPearls, 5, Color(0xFFFFD600)),
                    MissionGoal("Cuevas Saqueadas", "Caves Looted", account.cavesLooted, 3, Color(0xFF00E676))
                ),
                isUnlocked = ownedSharks.contains(MISSION_SENTINEL_ID)
            ),
            MissionSharkChallengeState(
                sharkId = MISSION_VOID_ID,
                titleEs = "Verdugo del Vacío",
                titleEn = "Void Executioner",
                subtitleEs = "Reúne Núcleos Abisales violetas y demuestra tu poder cazando.",
                subtitleEn = "Collect violet Void Cores and prove your strength hunting foes.",
                accent = Color(0xFFE040FB),
                rewardGems = 85,
                goals = listOf(
                    MissionGoal("Núcleos Abisales", "Void Cores", voidCores, 4, Color(0xFFE040FB)),
                    MissionGoal("Eliminaciones", "Kills", account.kills, 15, Color(0xFFFF5252))
                ),
                isUnlocked = ownedSharks.contains(MISSION_VOID_ID)
            )
        )
    }
}
