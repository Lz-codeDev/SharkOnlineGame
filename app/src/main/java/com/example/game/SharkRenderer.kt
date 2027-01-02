package com.example.game

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.data.BossSpec
import com.example.data.SharkSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun sharkDrawableRes(sharkId: String): Int = when (sharkId) {
    "normal" -> R.drawable.spr_shark_normal
    "reef_neon", "cyber", "cyber_god", "god_cronos", "megagod_galaxy_titan" -> R.drawable.spr_shark_cyber
    "coral_blade", "tiger", "tiger_omega", "god_sobek" -> R.drawable.spr_shark_tiger
    "frost_pup", "ice", "god_odin" -> R.drawable.spr_shark_ice
    "abyss_spark" -> R.drawable.spr_shark_venom_hammer
    "shadow_fin", "ghost", "god_hades", "megagod_void_emperor" -> R.drawable.spr_shark_ghost
    "hammerhead", "hammer_storm", "god_zeus" -> R.drawable.spr_shark_hammerhead
    "white", "white_alpha", "god_ares" -> R.drawable.spr_shark_white
    "megalodon", "megalodon_abyss", "ancient_megalodon", "god_poseidon", "god_anubis", "megagod_leviathan" -> R.drawable.spr_shark_megalodon
    "lava", "lava_emperor", "god_kukulkan", "megagod_apocalypse" -> R.drawable.spr_shark_lava
    "golden", "god_ra", "megagod_phoenix" -> R.drawable.spr_shark_golden
    "hammer_purple_venom" -> R.drawable.spr_shark_venom_hammer
    "leviathan_crystal" -> R.drawable.spr_shark_crystal_leviathan
    "kraken_abyss_king" -> R.drawable.spr_shark_abyss_kraken
    "demon_hell_shark" -> R.drawable.spr_shark_hell_demon
    "creator_boss_sovereign" -> R.drawable.spr_shark_hell_demon
    "mako_azure" -> R.drawable.spr_shark_white
    "thresher_scythe" -> R.drawable.spr_shark_normal
    "goblin_phantom" -> R.drawable.spr_shark_ghost
    "saw_titan" -> R.drawable.spr_shark_hammerhead
    "infected_alpha" -> R.drawable.spr_shark_infected
    "infected_spore_lord" -> R.drawable.spr_shark_plague_lord
    "demon_archfiend" -> R.drawable.spr_shark_inferno_demon
    "demon_blood_reaper" -> R.drawable.spr_shark_blood_reaper
    "prism_colossus_op" -> R.drawable.spr_mut_prism
    "void_behemoth_op" -> R.drawable.spr_mut_void
    "god_astraeus" -> R.drawable.spr_shark_celestial_god
    "god_omega_eternal" -> R.drawable.spr_shark_omega_eternal
    "mission_atlantis_guardian" -> R.drawable.spr_shark_atlantis_guardian
    "mission_void_executioner" -> R.drawable.spr_shark_void_executioner
    "mission_abyssal_sovereign" -> R.drawable.spr_mut_ancient
    "mosasaurus_king" -> R.drawable.spr_shark_mosasaurus
    "megagod_abyss_serpent" -> R.drawable.spr_shark_abyss_serpent
    else -> R.drawable.spr_shark_white
}

fun mutationDrawableRes(mutationId: String): Int? = when (mutationId) {
    "mut_toxic_spore" -> R.drawable.spr_mut_toxic
    "mut_reef_glow", "mut_storm_volt" -> R.drawable.spr_mut_speed
    "mut_coral_bloom" -> R.drawable.spr_mut_brutal
    "mut_cryo_frost" -> R.drawable.spr_mut_arctic
    "mut_magma_vein", "mut_solar_gold" -> R.drawable.spr_mut_magma
    "mut_void_abyss" -> R.drawable.spr_mut_void
    "mut_prism_tide" -> R.drawable.spr_mut_prism
    "mut_ancient_rune" -> R.drawable.spr_mut_ancient
    "mut_plague_lord" -> R.drawable.spr_shark_plague_lord
    "mut_blood_reaper" -> R.drawable.spr_shark_blood_reaper
    "mut_atlantis_armor" -> R.drawable.spr_shark_atlantis_guardian
    "mut_void_star" -> R.drawable.spr_shark_void_executioner
    "mut_omega_god" -> R.drawable.spr_shark_omega_eternal
    else -> null
}

fun sharkOrMutationDrawableRes(sharkId: String, mutationId: String): Int =
    mutationDrawableRes(mutationId) ?: sharkDrawableRes(sharkId)

object SharkSpriteCache {
    private val cache = mutableMapOf<Int, ImageBitmap>()

    fun get(context: Context, sharkId: String): ImageBitmap? {
        val resId = sharkDrawableRes(sharkId)
        cache[resId]?.let { return it }
        return runCatching {
            BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()?.also {
                cache[resId] = it
            }
        }.getOrNull()
    }

    fun getAll(context: Context): Map<String, ImageBitmap> {
        val ids = listOf(
            "normal", "reef_neon", "coral_blade", "frost_pup", "abyss_spark", "shadow_fin",
            "hammerhead", "tiger", "white", "megalodon",
            "ghost", "lava", "ice", "golden", "cyber",
            "white_alpha", "hammer_storm", "tiger_omega",
            "megalodon_abyss", "lava_emperor", "cyber_god",
            "god_poseidon", "god_zeus", "god_hades", "god_ares", "god_anubis",
            "god_sobek", "god_kukulkan", "god_ra", "god_odin", "god_cronos",
            "megagod_leviathan", "megagod_apocalypse", "megagod_void_emperor",
            "megagod_phoenix", "megagod_galaxy_titan",
            "hammer_purple_venom", "leviathan_crystal", "kraken_abyss_king",
            "demon_hell_shark", "ancient_megalodon", "creator_boss_sovereign",
            "mako_azure", "thresher_scythe", "goblin_phantom", "saw_titan",
            "infected_alpha", "infected_spore_lord", "demon_archfiend", "demon_blood_reaper",
            "prism_colossus_op", "void_behemoth_op", "god_astraeus", "god_omega_eternal",
            "mission_atlantis_guardian", "mission_void_executioner", "mission_abyssal_sovereign",
            "mosasaurus_king", "megagod_abyss_serpent"
        )
        val map = ids.mapNotNull { id -> get(context, id)?.let { id to it } }.toMap().toMutableMap()
        val mutRes = listOf(
            "mut_toxic" to R.drawable.spr_mut_toxic,
            "mut_speed" to R.drawable.spr_mut_speed,
            "mut_brutal" to R.drawable.spr_mut_brutal,
            "mut_arctic" to R.drawable.spr_mut_arctic,
            "mut_magma" to R.drawable.spr_mut_magma,
            "mut_void" to R.drawable.spr_mut_void,
            "mut_prism" to R.drawable.spr_mut_prism,
            "mut_ancient" to R.drawable.spr_mut_ancient,
            "mut_plague" to R.drawable.spr_shark_plague_lord,
            "mut_reaper" to R.drawable.spr_shark_blood_reaper,
            "mut_atlantis" to R.drawable.spr_shark_atlantis_guardian,
            "mut_void_exec" to R.drawable.spr_shark_void_executioner,
            "mut_omega" to R.drawable.spr_shark_omega_eternal
        )
        mutRes.forEach { (key, resId) ->
            cache[resId]?.let { map[key] = it } ?: runCatching {
                BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()?.also {
                    cache[resId] = it
                    map[key] = it
                }
            }
        }
        return map
    }
}

@Composable
fun rememberSharkSprites(): Map<String, ImageBitmap> {
    val context = LocalContext.current
    return remember { SharkSpriteCache.getAll(context) }
}

object SharkRenderer {

    private fun omegaFilter(stripeStyle: String): ColorFilter? = when (stripeStyle) {
        "omega_crimson" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.55f, 0f, 0f, 0f, 45f,
                    0f, 0.58f, 0f, 0f, 0f,
                    0f, 0f, 0.58f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_storm" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.55f, 0f, 0f, 0f, 0f,
                    0f, 1.25f, 0f, 0f, 25f,
                    0f, 0f, 1.65f, 0f, 55f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_venom" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.62f, 0f, 0f, 0f, 0f,
                    0f, 1.5f, 0f, 0f, 32f,
                    0f, 0f, 0.65f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_abyss" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.18f, 0f, 0f, 0f, 24f,
                    0f, 0.55f, 0f, 0f, 0f,
                    0f, 0f, 1.55f, 0f, 52f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_solar" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.5f, 0.1f, 0f, 0f, 35f,
                    0f, 1.15f, 0f, 0f, 15f,
                    0f, 0f, 0.45f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "omega_god" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.38f, 0f, 0.25f, 0f, 28f,
                    0f, 0.95f, 0.15f, 0f, 14f,
                    0.18f, 0f, 1.58f, 0f, 45f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_poseidon" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.48f, 0f, 0.15f, 0f, 0f,
                    0f, 1.32f, 0.22f, 0f, 34f,
                    0f, 0.18f, 1.72f, 0f, 68f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_zeus" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.28f, 0.22f, 0f, 0f, 42f,
                    0.12f, 1.35f, 0.2f, 0f, 42f,
                    0.2f, 0.1f, 1.65f, 0f, 62f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_hades" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.78f, 0f, 0.25f, 0f, 14f,
                    0f, 1.18f, 0f, 0f, 22f,
                    0.25f, 0f, 1.48f, 0f, 38f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_ares" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.75f, 0.15f, 0f, 0f, 58f,
                    0f, 0.45f, 0f, 0f, 0f,
                    0f, 0f, 0.45f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_anubis" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.15f, 0.25f, 0f, 0f, 22f,
                    0.1f, 0.92f, 0.18f, 0f, 14f,
                    0f, 0.1f, 0.85f, 0f, 8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_sobek" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.52f, 0.1f, 0f, 0f, 0f,
                    0.12f, 1.62f, 0f, 0f, 38f,
                    0f, 0.15f, 0.78f, 0f, 8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_kukulkan" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.15f, 0.35f, 0f, 0f, 24f,
                    0.15f, 1.48f, 0f, 0f, 30f,
                    0f, 0.1f, 0.52f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_ra" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.68f, 0.28f, 0f, 0f, 55f,
                    0.12f, 1.42f, 0f, 0f, 34f,
                    0f, 0f, 0.35f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_odin" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.95f, 0.1f, 0.22f, 0f, 28f,
                    0.08f, 1.38f, 0.28f, 0f, 44f,
                    0.12f, 0.22f, 1.72f, 0f, 66f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "god_cronos" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.55f, 0f, 0.42f, 0f, 36f,
                    0f, 1.05f, 0.25f, 0f, 18f,
                    0.35f, 0.18f, 1.78f, 0f, 62f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_leviathan" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    0.55f, 0.08f, 0.35f, 0f, 16f,
                    0.08f, 1.48f, 0.28f, 0f, 38f,
                    0.22f, 0.22f, 1.88f, 0f, 70f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_apocalypse" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.85f, 0.25f, 0f, 0f, 62f,
                    0.12f, 1.08f, 0f, 0f, 22f,
                    0f, 0f, 0.35f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_void" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.42f, 0f, 0.45f, 0f, 38f,
                    0f, 0.48f, 0.28f, 0f, 0f,
                    0.38f, 0f, 1.82f, 0f, 68f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_phoenix" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.28f, 0.32f, 0f, 0f, 32f,
                    0.15f, 1.68f, 0.1f, 0f, 44f,
                    0f, 0.1f, 0.72f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "megagod_galaxy" -> ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.65f, 0.08f, 0.55f, 0f, 48f,
                    0.1f, 1.18f, 0.38f, 0f, 28f,
                    0.42f, 0.24f, 1.92f, 0f, 74f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        "boss_creator_sovereign" -> null
        "megagod_venom_hammer", "megagod_crystal_leviathan", "megagod_abyss_kraken", "megagod_hell_demon" -> null
        "infected_alpha", "infected_plague", "demon_archfiend", "demon_blood",
        "op_prism", "op_void", "god_astraeus", "megagod_omega_eternal",
        "mission_atlantis", "mission_void", "prehistoric_mosasaurus", "megagod_abyss_serpent" -> null
        "mission_sentinel" -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(0.86f,0.18f,0f,0f,10f, 0.08f,1.28f,0.08f,0f,22f, 0f,0.08f,0.86f,0f,6f, 0f,0f,0f,1f,0f)))
        "mako_azure" -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(0.58f,0f,0.12f,0f,0f, 0f,1.15f,0.2f,0f,18f, 0.1f,0.2f,1.65f,0f,52f, 0f,0f,0f,1f,0f)))
        "thresher_indigo" -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(0.76f,0f,0.2f,0f,10f, 0f,0.9f,0.18f,0f,10f, 0.22f,0.12f,1.55f,0f,42f, 0f,0f,0f,1f,0f)))
        "goblin_crimson" -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(1.52f,0.1f,0.12f,0f,36f, 0f,0.52f,0.08f,0f,0f, 0.18f,0f,0.72f,0f,12f, 0f,0f,0f,1f,0f)))
        "saw_bronze" -> ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(1.38f,0.22f,0f,0f,26f, 0.1f,1.02f,0f,0f,10f, 0f,0f,0.55f,0f,0f, 0f,0f,0f,1f,0f)))
        else -> null
    }

    private fun androidColorMatrix(stripeStyle: String): android.graphics.ColorMatrix? = when (stripeStyle) {
        "omega_crimson" -> android.graphics.ColorMatrix(floatArrayOf(1.55f,0f,0f,0f,45f, 0f,0.58f,0f,0f,0f, 0f,0f,0.58f,0f,0f, 0f,0f,0f,1f,0f))
        "omega_storm" -> android.graphics.ColorMatrix(floatArrayOf(0.55f,0f,0f,0f,0f, 0f,1.25f,0f,0f,25f, 0f,0f,1.65f,0f,55f, 0f,0f,0f,1f,0f))
        "omega_venom" -> android.graphics.ColorMatrix(floatArrayOf(0.62f,0f,0f,0f,0f, 0f,1.5f,0f,0f,32f, 0f,0f,0.65f,0f,0f, 0f,0f,0f,1f,0f))
        "omega_abyss" -> android.graphics.ColorMatrix(floatArrayOf(1.18f,0f,0f,0f,24f, 0f,0.55f,0f,0f,0f, 0f,0f,1.55f,0f,52f, 0f,0f,0f,1f,0f))
        "omega_solar" -> android.graphics.ColorMatrix(floatArrayOf(1.5f,0.1f,0f,0f,35f, 0f,1.15f,0f,0f,15f, 0f,0f,0.45f,0f,0f, 0f,0f,0f,1f,0f))
        "omega_god" -> android.graphics.ColorMatrix(floatArrayOf(1.38f,0f,0.25f,0f,28f, 0f,0.95f,0.15f,0f,14f, 0.18f,0f,1.58f,0f,45f, 0f,0f,0f,1f,0f))
        "god_poseidon" -> android.graphics.ColorMatrix(floatArrayOf(0.48f,0f,0.15f,0f,0f, 0f,1.32f,0.22f,0f,34f, 0f,0.18f,1.72f,0f,68f, 0f,0f,0f,1f,0f))
        "god_zeus" -> android.graphics.ColorMatrix(floatArrayOf(1.28f,0.22f,0f,0f,42f, 0.12f,1.35f,0.2f,0f,42f, 0.2f,0.1f,1.65f,0f,62f, 0f,0f,0f,1f,0f))
        "god_hades" -> android.graphics.ColorMatrix(floatArrayOf(0.78f,0f,0.25f,0f,14f, 0f,1.18f,0f,0f,22f, 0.25f,0f,1.48f,0f,38f, 0f,0f,0f,1f,0f))
        "god_ares" -> android.graphics.ColorMatrix(floatArrayOf(1.75f,0.15f,0f,0f,58f, 0f,0.45f,0f,0f,0f, 0f,0f,0.45f,0f,0f, 0f,0f,0f,1f,0f))
        "god_anubis" -> android.graphics.ColorMatrix(floatArrayOf(1.15f,0.25f,0f,0f,22f, 0.1f,0.92f,0.18f,0f,14f, 0f,0.1f,0.85f,0f,8f, 0f,0f,0f,1f,0f))
        "god_sobek" -> android.graphics.ColorMatrix(floatArrayOf(0.52f,0.1f,0f,0f,0f, 0.12f,1.62f,0f,0f,38f, 0f,0.15f,0.78f,0f,8f, 0f,0f,0f,1f,0f))
        "god_kukulkan" -> android.graphics.ColorMatrix(floatArrayOf(1.15f,0.35f,0f,0f,24f, 0.15f,1.48f,0f,0f,30f, 0f,0.1f,0.52f,0f,0f, 0f,0f,0f,1f,0f))
        "god_ra" -> android.graphics.ColorMatrix(floatArrayOf(1.68f,0.28f,0f,0f,55f, 0.12f,1.42f,0f,0f,34f, 0f,0f,0.35f,0f,0f, 0f,0f,0f,1f,0f))
        "god_odin" -> android.graphics.ColorMatrix(floatArrayOf(0.95f,0.1f,0.22f,0f,28f, 0.08f,1.38f,0.28f,0f,44f, 0.12f,0.22f,1.72f,0f,66f, 0f,0f,0f,1f,0f))
        "god_cronos" -> android.graphics.ColorMatrix(floatArrayOf(1.55f,0f,0.42f,0f,36f, 0f,1.05f,0.25f,0f,18f, 0.35f,0.18f,1.78f,0f,62f, 0f,0f,0f,1f,0f))
        "megagod_leviathan" -> android.graphics.ColorMatrix(floatArrayOf(0.55f,0.08f,0.35f,0f,16f, 0.08f,1.48f,0.28f,0f,38f, 0.22f,0.22f,1.88f,0f,70f, 0f,0f,0f,1f,0f))
        "megagod_apocalypse" -> android.graphics.ColorMatrix(floatArrayOf(1.85f,0.25f,0f,0f,62f, 0.12f,1.08f,0f,0f,22f, 0f,0f,0.35f,0f,0f, 0f,0f,0f,1f,0f))
        "megagod_void" -> android.graphics.ColorMatrix(floatArrayOf(1.42f,0f,0.45f,0f,38f, 0f,0.48f,0.28f,0f,0f, 0.38f,0f,1.82f,0f,68f, 0f,0f,0f,1f,0f))
        "megagod_phoenix" -> android.graphics.ColorMatrix(floatArrayOf(1.28f,0.32f,0f,0f,32f, 0.15f,1.68f,0.1f,0f,44f, 0f,0.1f,0.72f,0f,10f, 0f,0f,0f,1f,0f))
        "megagod_galaxy" -> android.graphics.ColorMatrix(floatArrayOf(1.65f,0.08f,0.55f,0f,48f, 0.1f,1.18f,0.38f,0f,28f, 0.42f,0.24f,1.92f,0f,74f, 0f,0f,0f,1f,0f))
        "mako_azure" -> android.graphics.ColorMatrix(floatArrayOf(0.58f,0f,0.12f,0f,0f, 0f,1.15f,0.2f,0f,18f, 0.1f,0.2f,1.65f,0f,52f, 0f,0f,0f,1f,0f))
        "thresher_indigo" -> android.graphics.ColorMatrix(floatArrayOf(0.76f,0f,0.2f,0f,10f, 0f,0.9f,0.18f,0f,10f, 0.22f,0.12f,1.55f,0f,42f, 0f,0f,0f,1f,0f))
        "goblin_crimson" -> android.graphics.ColorMatrix(floatArrayOf(1.52f,0.1f,0.12f,0f,36f, 0f,0.52f,0.08f,0f,0f, 0.18f,0f,0.72f,0f,12f, 0f,0f,0f,1f,0f))
        "saw_bronze" -> android.graphics.ColorMatrix(floatArrayOf(1.38f,0.22f,0f,0f,26f, 0.1f,1.02f,0f,0f,10f, 0f,0f,0.55f,0f,0f, 0f,0f,0f,1f,0f))
        "mission_sentinel" -> android.graphics.ColorMatrix(floatArrayOf(0.86f,0.18f,0f,0f,10f, 0.08f,1.28f,0.08f,0f,22f, 0f,0.08f,0.86f,0f,6f, 0f,0f,0f,1f,0f))
        else -> null
    }

    private fun nativeSkinFilter(
        skinId: String,
        stripeStyle: String,
        frozen: Boolean,
        venomized: Boolean,
        mutationId: String = "none"
    ): android.graphics.ColorFilter? {
        val mutMatrix = if (mutationId != "none") OceanEvolutionCatalog.mutationById(mutationId).tintMatrix else null
        return when {
            frozen -> android.graphics.PorterDuffColorFilter(Color(0x7080E5FF).toArgb(), android.graphics.PorterDuff.Mode.SRC_ATOP)
            venomized -> android.graphics.PorterDuffColorFilter(Color(0x66C63BFF).toArgb(), android.graphics.PorterDuff.Mode.SRC_ATOP)
            mutMatrix != null -> android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix(mutMatrix))
            skinId == "neon_ocean" -> android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix(floatArrayOf(0.6f,0f,0f,0f,0f, 0f,1.15f,0f,0f,20f, 0f,0f,1.45f,0f,40f, 0f,0f,0f,1f,0f)))
            skinId == "crimson_war" -> android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix(floatArrayOf(1.45f,0f,0f,0f,35f, 0f,0.72f,0f,0f,0f, 0f,0f,0.72f,0f,0f, 0f,0f,0f,1f,0f)))
            skinId == "obsidian" -> android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix(floatArrayOf(0.75f,0f,0f,0f,18f, 0f,0.65f,0f,0f,0f, 0f,0f,1.25f,0f,30f, 0f,0f,0f,1f,0f)))
            skinId == "emerald_reef" -> android.graphics.ColorMatrixColorFilter(android.graphics.ColorMatrix(floatArrayOf(0.65f,0f,0f,0f,0f, 0f,1.32f,0f,0f,20f, 0f,0f,0.85f,0f,10f, 0f,0f,0f,1f,0f)))
            else -> androidColorMatrix(stripeStyle)?.let { android.graphics.ColorMatrixColorFilter(it) }
        }
    }

    // Reusable mesh buffers so zero garbage allocations happen per frame!
    private const val MESH_COLS = 20
    private const val MESH_ROWS = 6
    private val rigVerts = FloatArray((MESH_COLS + 1) * (MESH_ROWS + 1) * 2)
    private val rigPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG)

    private fun skinColorFilter(skinId: String, stripeStyle: String, frozen: Boolean, venomized: Boolean): ColorFilter? {
        return when {
            frozen -> ColorFilter.tint(Color(0x6680E5FF), androidx.compose.ui.graphics.BlendMode.SrcAtop)
            venomized -> ColorFilter.tint(Color(0x5576FF03), androidx.compose.ui.graphics.BlendMode.SrcAtop)
            skinId == "neon_ocean" -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.6f, 0f, 0f, 0f, 0f,
                        0f, 1.15f, 0f, 0f, 20f,
                        0f, 0f, 1.45f, 0f, 40f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            skinId == "crimson_war" -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        1.45f, 0f, 0f, 0f, 35f,
                        0f, 0.72f, 0f, 0f, 0f,
                        0f, 0f, 0.72f, 0f, 0f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            skinId == "obsidian" -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.75f, 0f, 0f, 0f, 18f,
                        0f, 0.65f, 0f, 0f, 0f,
                        0f, 0f, 1.25f, 0f, 30f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            skinId == "emerald_reef" -> ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        0.65f, 0f, 0f, 0f, 0f,
                        0f, 1.32f, 0f, 0f, 20f,
                        0f, 0f, 0.85f, 0f, 10f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
            )
            else -> omegaFilter(stripeStyle)
        }
    }

    /**
     * Renders a photorealistic HD shark sprite facing RIGHT at local origin (0,0),
     * sliced into smooth flexing vertical strips for lifelike swimming wave motion!
     */
    fun DrawScope.drawShark(
        spec: SharkSpec,
        sprites: Map<String, ImageBitmap> = emptyMap(),
        skinId: String = "default",
        decorId: String = "none",
        center: Offset,
        angleRad: Float = 0f,
        scale: Float = 1f,
        flipY: Boolean = false,
        swimPhase: Float = 0f,
        biteAmount: Float = 0f,
        shieldActive: Boolean = false,
        frozen: Boolean = false,
        venomized: Boolean = false,
        ghostAlpha: Float = 1f,
        mutationId: String = "none",
        turnVelocity: Float = 0f
    ) {
        val mutSpriteKey = when (mutationId) {
            "mut_toxic_spore" -> "mut_toxic"
            "mut_reef_glow", "mut_storm_volt" -> "mut_speed"
            "mut_coral_bloom" -> "mut_brutal"
            "mut_cryo_frost" -> "mut_arctic"
            "mut_magma_vein", "mut_solar_gold" -> "mut_magma"
            "mut_void_abyss" -> "mut_void"
            "mut_prism_tide" -> "mut_prism"
            "mut_ancient_rune" -> "mut_ancient"
            "mut_plague_lord" -> "mut_plague"
            "mut_blood_reaper" -> "mut_reaper"
            "mut_atlantis_armor" -> "mut_atlantis"
            "mut_void_star" -> "mut_void_exec"
            "mut_omega_god" -> "mut_omega"
            else -> null
        }
        val bitmap = mutSpriteKey?.let { sprites[it] } ?: sprites[spec.id]
        val baseAlpha = (if (spec.stripeStyle == "ghost") 0.88f else 1f) * ghostAlpha
        val mut = if (mutationId != "none") OceanEvolutionCatalog.mutationById(mutationId) else null
        // Use natural art colors for the 8 exact mutated shark forms; apply clean tint matrix only for color variants.
        val needsTintVariant = mutationId in setOf("mut_reef_glow", "mut_storm_volt", "mut_solar_gold")
        val filter = if (needsTintVariant && mut?.tintMatrix != null && !frozen && !venomized) {
            ColorFilter.colorMatrix(ColorMatrix(mut.tintMatrix))
        } else {
            skinColorFilter(skinId, spec.stripeStyle, frozen, venomized)
        }
        val effectiveDecor = if (decorId != "none") decorId else when (spec.stripeStyle) {
            "omega_solar" -> "horns"
            "omega_god" -> "halo"
            else -> "none"
        }

        val clampedTurn = turnVelocity.coerceIn(-1.2f, 1.2f)
        // Subtle living head pitch/nod even while cruising or idling
        val headPitchDeg = sin(swimPhase * 0.85f) * 2.4f + clampedTurn * 5.8f - biteAmount * 3.5f
        withTransform({
            translate(center.x, center.y)
            rotate(degrees = (angleRad * 180f / PI).toFloat() + headPitchDeg, pivot = Offset.Zero)
            val biteStretchX = 1f + biteAmount * 0.11f
            val biteSquashY = 1f + biteAmount * 0.05f
            scale(
                scaleX = scale * biteStretchX,
                scaleY = (if (flipY) -scale else scale) * biteSquashY,
                pivot = Offset.Zero
            )
        }) {
            // Celestial God / Mega God / Sovereign Boss Aura + Rotating Rays + Animated Wings!
            if (spec.isGod && spec.id != "megagod_abyss_serpent") {
                val pulse = 0.88f + sin(swimPhase * 1.6f) * 0.14f
                val auraRadius = when {
                    spec.isCreatorBoss -> 196f * pulse
                    spec.isMegaGod -> 178f * pulse
                    else -> 152f * pulse
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            spec.accentColor.copy(alpha = (if (spec.isCreatorBoss) 0.62f else 0.50f) * baseAlpha),
                            spec.finColor.copy(alpha = 0.30f * baseAlpha),
                            Color.Transparent
                        ),
                        center = Offset(0f, 0f),
                        radius = auraRadius
                    ),
                    radius = auraRadius,
                    center = Offset.Zero
                )
                // Subtle translucent divine ring (clean & sleek, never cluttered!)
                if (spec.isMegaGod || spec.isCreatorBoss) {
                    val rW = 132f + sin(swimPhase * 1.4f) * 6f
                    val rH = 54f + sin(swimPhase * 2f) * 4f
                    drawOval(
                        color = spec.accentColor.copy(alpha = 0.28f * baseAlpha),
                        topLeft = Offset(-rW, -rH),
                        size = Size(rW * 2f, rH * 2f),
                        style = Stroke(width = if (spec.isCreatorBoss) 2.6f else 2f)
                    )
                }
                // Soft subtle rays behind body
                val rayTotal = if (spec.isCreatorBoss) 8 else 6
                for (r in 0 until rayTotal) {
                    val ang = swimPhase * 0.35f + r * (2f * PI.toFloat() / rayTotal)
                    val len = auraRadius * 0.85f
                    drawLine(
                        color = spec.accentColor.copy(alpha = 0.20f * baseAlpha),
                        start = Offset(cos(ang) * 32f, sin(ang) * 24f),
                        end = Offset(cos(ang) * len, sin(ang) * (len * 0.62f)),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                }
                // Stylized animated mythological wings ONLY for original gods (custom monster art already has incredible silhouettes!)
                val isCustomArt = spec.id in setOf(
                    "hammer_purple_venom", "leviathan_crystal", "kraken_abyss_king", "demon_hell_shark", "creator_boss_sovereign",
                    "infected_alpha", "infected_spore_lord", "demon_archfiend", "demon_blood_reaper",
                    "prism_colossus_op", "void_behemoth_op", "god_astraeus", "god_omega_eternal",
                    "mission_atlantis_guardian", "mission_void_executioner", "mission_abyssal_sovereign",
                    "mosasaurus_king", "megagod_abyss_serpent"
                )
                if (!isCustomArt) {
                    val wingFlap = sin(swimPhase * 2.1f) * 14f
                    val wingStretch = if (spec.isMegaGod) 1.12f else 1f
                    val wingPath = Path().apply {
                        moveTo(14f, -16f)
                        lineTo(-56f * wingStretch, (-84f + wingFlap) * wingStretch)
                        lineTo(-28f * wingStretch, (-50f + wingFlap * 0.6f) * wingStretch)
                        lineTo(-74f * wingStretch, (-64f + wingFlap) * wingStretch)
                        lineTo(-24f, -20f)
                        close()
                    }
                    drawPath(wingPath, color = spec.finColor.copy(alpha = 0.58f * baseAlpha))
                    drawPath(wingPath, color = spec.accentColor.copy(alpha = 0.72f * baseAlpha), style = Stroke(width = 2.0f, join = StrokeJoin.Round))
                }
            } else if (spec.tier >= 4 || skinId != "default") {
                // Soft pulsing elemental underwater aura behind legendary sharks or skins
                val auraPulse = 0.94f + sin(swimPhase * 1.6f) * 0.08f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(spec.accentColor.copy(alpha = 0.30f * baseAlpha), Color.Transparent),
                        center = Offset(0f, 0f),
                        radius = 128f * auraPulse
                    ),
                    topLeft = Offset(-130f * auraPulse, -74f * auraPulse),
                    size = Size(260f * auraPulse, 148f * auraPulse)
                )
            }

            if (bitmap != null) {
                // TRUE SEAMLESS 16x4 SKELETAL MESH RIG (ZERO cuts, ZERO vertical seams!)
                val drawW = 248f
                val drawH = 124f
                val halfW = drawW / 2f
                val halfH = drawH / 2f
                val isKraken = spec.id == "kraken_abyss_king"
                val waveAmp = when {
                    isKraken -> 11.5f
                    spec.isCreatorBoss -> 11f
                    spec.isMegaGod -> 10.5f
                    else -> 9.8f
                }

                // Living jaw physics: continuous breathing + gentle snapping even while swimming/idling
                val idleJawBreath = (sin(swimPhase * 0.72f) * 0.5f + 0.5f).let { it * it * 0.34f }
                val idleJawSnap = (sin(swimPhase * 1.48f + 0.9f) * 0.5f + 0.5f).let {
                    if (it > 0.78f) ((it - 0.78f) / 0.22f) * 0.22f else 0f
                }
                val effectiveJaw = maxOf(biteAmount, (idleJawBreath + idleJawSnap).coerceAtMost(0.45f))
                val gillBreath = sin(swimPhase * 0.72f - 0.75f)
                val headBob = sin(swimPhase * 0.92f + 0.35f) * (3.2f + biteAmount * 4.2f)

                var vi = 0
                for (row in 0..MESH_ROWS) {
                    val v = row.toFloat() / MESH_ROWS
                    val centeredV = v - 0.5f // -0.5 top .. +0.5 bottom
                    for (col in 0..MESH_COLS) {
                        val u = col.toFloat() / MESH_COLS // 0 tail .. 1 snout
                        val inv = 1f - u
                        // Smooth carangiform spine wave: strong tail whip + gentle counter-motion at head
                        val tailFlex = inv * inv * (0.45f + 0.55f * inv)
                        val headFlex = if (u > 0.52f) ((u - 0.52f) / 0.48f) else 0f
                        // Gill breathing expansion across chest/gills
                        val gillZone = if (u in 0.46f..0.76f) sin(((u - 0.46f) / 0.30f) * PI.toFloat()) else 0f
                        val bodyBreath = 1f + gillBreath * 0.042f * gillZone + sin(swimPhase * 0.85f) * 0.022f * sin(u * PI.toFloat())

                        // Independent articulated UPPER snout lift & LOWER jaw drop around hinge u=0.58
                        val upperJawMask = if (u > 0.62f && v <= 0.52f) {
                            ((u - 0.62f) / 0.38f) * ((0.52f - v) / 0.52f).coerceIn(0f, 1f)
                        } else 0f
                        val lowerJawMask = if (u > 0.56f && v > 0.48f) {
                            ((u - 0.56f) / 0.44f) * ((v - 0.48f) / 0.52f).coerceIn(0f, 1f)
                        } else 0f
                        val jawOpenPx = effectiveJaw * 16.5f
                        val upperSnoutLift = -upperJawMask * jawOpenPx * 0.58f
                        val lowerJawDrop = lowerJawMask * jawOpenPx * 1.05f
                        val lowerJawRecoil = -lowerJawMask * effectiveJaw * 4.5f
                        val snoutLunge = if (u > 0.70f) biteAmount * ((u - 0.70f) / 0.30f) * 8.5f else 0f

                        // Spine bends naturally during turning + constant subtle head sway
                        val turnBend = -clampedTurn * inv * inv * 19f
                        val spineWave = sin(swimPhase - u * 4.2f) * tailFlex * waveAmp
                        val headSway = headBob * headFlex * headFlex + clampedTurn * headFlex * 5.5f
                        val tentacleRipple = if (isKraken && u < 0.65f) {
                            sin(swimPhase * 1.55f - u * 5.4f + v * 4.0f) * (0.65f - u) * 10.5f
                        } else 0f
                        val x = -halfW + u * drawW + snoutLunge + lowerJawRecoil
                        val y = centeredV * drawH * bodyBreath + spineWave + headSway + turnBend + tentacleRipple + upperSnoutLift + lowerJawDrop
                        rigVerts[vi++] = x
                        rigVerts[vi++] = y
                    }
                }

                val customArt = spec.id in setOf(
                    "hammer_purple_venom", "leviathan_crystal", "kraken_abyss_king", "demon_hell_shark", "creator_boss_sovereign",
                    "infected_alpha", "infected_spore_lord", "demon_archfiend", "demon_blood_reaper",
                    "prism_colossus_op", "void_behemoth_op", "god_astraeus", "god_omega_eternal",
                    "mission_atlantis_guardian", "mission_void_executioner", "mission_abyssal_sovereign",
                    "mosasaurus_king", "megagod_abyss_serpent"
                )
                val effectiveMutId = if (needsTintVariant) mutationId else "none"
                val hasNativeMutSprite = mutSpriteKey != null && bitmap == sprites[mutSpriteKey]
                val effectiveFilter = when {
                    frozen || venomized -> nativeSkinFilter(skinId, spec.stripeStyle, frozen, venomized, effectiveMutId)
                    hasNativeMutSprite && needsTintVariant -> nativeSkinFilter("default", "none", false, false, mutationId)
                    hasNativeMutSprite -> null
                    customArt && skinId == "default" && effectiveMutId == "none" -> null
                    else -> nativeSkinFilter(skinId, spec.stripeStyle, frozen, venomized, effectiveMutId)
                }
                rigPaint.alpha = (baseAlpha * 255f).toInt().coerceIn(0, 255)
                rigPaint.colorFilter = effectiveFilter
                drawContext.canvas.nativeCanvas.drawBitmapMesh(
                    bitmap.asAndroidBitmap(),
                    MESH_COLS,
                    MESH_ROWS,
                    rigVerts,
                    0,
                    null,
                    0,
                    rigPaint
                )

                // Bite flash snap glow right at the jaws when biting!
                if (biteAmount > 0.25f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xAAFFFFFF), spec.accentColor.copy(alpha = 0.55f), Color.Transparent),
                            center = Offset(86f, 12f),
                            radius = 36f * biteAmount
                        ),
                        radius = 36f * biteAmount,
                        center = Offset(86f, 12f)
                    )
                }
            } else {
                // Fallback clean silhouette if bitmap not yet loaded
                val body = Path().apply {
                    moveTo(96f, 0f)
                    quadraticTo(28f, -34f, -68f, -6f)
                    lineTo(-104f, -34f)
                    lineTo(-86f, 0f)
                    lineTo(-100f, 30f)
                    lineTo(-68f, 8f)
                    quadraticTo(28f, 32f, 96f, 0f)
                    close()
                }
                drawPath(body, brush = Brush.verticalGradient(listOf(spec.bodyTop, spec.bodyBottom)))
            }

            // Decorations (positioned precisely on photorealistic shark head)
            when (effectiveDecor) {
                "crown" -> {
                    val crown = Path().apply {
                        moveTo(28f, -32f)
                        lineTo(24f, -54f)
                        lineTo(37f, -40f)
                        lineTo(46f, -58f)
                        lineTo(54f, -40f)
                        lineTo(65f, -52f)
                        lineTo(59f, -30f)
                        close()
                    }
                    drawPath(crown, color = Color(0xFFFFD700))
                    drawPath(crown, color = Color(0xFFFF8F00), style = Stroke(width = 2f, join = StrokeJoin.Round))
                    drawCircle(Color(0xFFFF1744), radius = 3f, center = Offset(46f, -37f))
                }
                "halo" -> {
                    drawOval(
                        color = Color(0xFF00E5FF),
                        topLeft = Offset(18f, -64f),
                        size = Size(54f, 13f),
                        style = Stroke(width = 4f)
                    )
                    drawOval(
                        color = Color.White.copy(alpha = 0.85f),
                        topLeft = Offset(20f, -62f),
                        size = Size(50f, 9f),
                        style = Stroke(width = 1.6f)
                    )
                }
                "horns" -> {
                    val horn = Path().apply {
                        moveTo(46f, -24f)
                        quadraticTo(38f, -58f, 14f, -64f)
                        quadraticTo(30f, -42f, 34f, -26f)
                        close()
                    }
                    drawPath(horn, color = Color(0xFF3E1810))
                    drawPath(horn, color = Color(0xFFFF5722), style = Stroke(width = 2.2f))
                }
                "visor" -> {
                    // Disabled flat cyan/red rectangle overlay that rendered as a visual scratch on the shark head.
                }
            }

            // Unique Mythological God Modifications (crowns, trident crests, solar disks, runes, lightning & glowing eyes!)
            if (spec.isGod && spec.id != "megagod_abyss_serpent") {
                // Glowing divine eye flare
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color.White, spec.accentColor, Color.Transparent),
                        center = Offset(74f, -8f),
                        radius = 16f
                    ),
                    radius = 16f,
                    center = Offset(74f, -8f)
                )
                drawCircle(Color.White, radius = 4f, center = Offset(74f, -8f))

                // Orbiting celestial energy orbs/runes
                for (o in 0 until 4) {
                    val ang = swimPhase * 1.1f + o * (PI.toFloat() / 2f)
                    val ox = cos(ang) * 108f
                    val oy = sin(ang) * 52f
                    drawCircle(spec.accentColor.copy(alpha = 0.85f), radius = 6.5f, center = Offset(ox, oy))
                    drawCircle(Color.White, radius = 2.8f, center = Offset(ox, oy))
                }

                // God-specific head regalia
                when (spec.id) {
                    "god_poseidon" -> {
                        // Golden Trident crest
                        drawLine(Color(0xFFFFD700), Offset(42f, -26f), Offset(42f, -72f), strokeWidth = 4f)
                        drawLine(Color(0xFFFFD700), Offset(28f, -54f), Offset(56f, -54f), strokeWidth = 4f)
                        drawLine(Color(0xFF00FFFF), Offset(28f, -54f), Offset(28f, -68f), strokeWidth = 3.5f)
                        drawLine(Color(0xFF00FFFF), Offset(56f, -54f), Offset(56f, -68f), strokeWidth = 3.5f)
                    }
                    "god_ra" -> {
                        // Blazing Solar Disk behind head
                        drawCircle(
                            brush = Brush.radialGradient(listOf(Color(0xFFFFFF8D), Color(0xFFFF9100), Color.Transparent), Offset(44f, -50f), 34f),
                            radius = 34f,
                            center = Offset(44f, -50f)
                        )
                        drawCircle(Color(0xFFFFD600), radius = 16f, center = Offset(44f, -50f), style = Stroke(width = 3.5f))
                    }
                    "god_zeus", "god_odin" -> {
                        // Crackling lightning bolts
                        val bolt = Path().apply {
                            moveTo(22f, -68f)
                            lineTo(38f, -44f)
                            lineTo(28f, -42f)
                            lineTo(48f, -22f)
                        }
                        drawPath(bolt, color = Color.White, style = Stroke(width = 4.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        drawPath(bolt, color = spec.accentColor, style = Stroke(width = 2.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    "god_cronos" -> {
                        // Rotating Time Rings
                        drawOval(
                            color = Color(0xFFFFEA00).copy(alpha = 0.85f),
                            topLeft = Offset(-72f, -72f),
                            size = Size(144f, 144f),
                            style = Stroke(width = 3.2f)
                        )
                        drawOval(
                            color = Color(0xFF00FFFF).copy(alpha = 0.8f),
                            topLeft = Offset(-102f, -46f),
                            size = Size(204f, 92f),
                            style = Stroke(width = 2.6f)
                        )
                    }
                    else -> {
                        // Ornate Divine Crown + Floating Halo
                        val godCrown = Path().apply {
                            moveTo(22f, -30f)
                            lineTo(14f, -62f)
                            lineTo(34f, -44f)
                            lineTo(46f, -68f)
                            lineTo(58f, -44f)
                            lineTo(76f, -60f)
                            lineTo(66f, -28f)
                            close()
                        }
                        drawPath(godCrown, color = spec.accentColor)
                        drawPath(godCrown, color = spec.finColor, style = Stroke(width = 2.4f, join = StrokeJoin.Round))
                    }
                }
                // Floating Celestial Halo above every God shark
                drawOval(
                    color = spec.accentColor,
                    topLeft = Offset(10f, -78f),
                    size = Size(68f, 15f),
                    style = Stroke(width = 3.5f)
                )
                drawOval(
                    color = Color.White.copy(alpha = 0.9f),
                    topLeft = Offset(14f, -76f),
                    size = Size(60f, 11f),
                    style = Stroke(width = 1.4f)
                )
            }

            // Shield Overlay
            if (shieldActive) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1800E5FF), Color(0x6600E5FF)),
                        center = Offset.Zero,
                        radius = 128f
                    ),
                    radius = 128f,
                    center = Offset.Zero
                )
                drawCircle(
                    color = Color(0xFF80FFFF),
                    radius = 128f,
                    center = Offset.Zero,
                    style = Stroke(width = 4f)
                )
            }
        }
    }

    fun DrawScope.drawBoss(
        spec: BossSpec,
        sprites: Map<String, ImageBitmap> = emptyMap(),
        center: Offset,
        phase: Float,
        scale: Float = 1f,
        hpRatio: Float = 1f
    ) {
        withTransform({
            translate(center.x, center.y)
            scale(scale, scale, pivot = Offset.Zero)
        }) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(spec.secondaryColor.copy(alpha = 0.36f), Color.Transparent),
                    radius = 190f
                ),
                radius = 190f
            )
            when (spec.id) {
                "boss_kraken" -> {
                    for (t in 0..7) {
                        val baseAngle = (t / 8f) * 2f * PI.toFloat() - 0.2f
                        val tent = Path().apply {
                            moveTo(cos(baseAngle) * 32f, sin(baseAngle) * 26f + 30f)
                            val wx = cos(baseAngle) * 140f + sin(phase * 2.2f + t) * 28f
                            val wy = sin(baseAngle) * 105f + 62f + cos(phase * 1.8f + t) * 20f
                            quadraticTo(cos(baseAngle) * 76f, sin(baseAngle) * 60f + 52f, wx, wy)
                        }
                        drawPath(tent, color = spec.primaryColor, style = Stroke(width = 22f, cap = StrokeCap.Round))
                        drawPath(tent, color = spec.secondaryColor.copy(alpha = 0.65f), style = Stroke(width = 7f, cap = StrokeCap.Round))
                    }
                    drawOval(
                        brush = Brush.radialGradient(listOf(spec.secondaryColor, spec.primaryColor, Color(0xFF21052D))),
                        topLeft = Offset(-70f, -92f),
                        size = Size(140f, 138f)
                    )
                    drawCircle(Color(0xFFFFEA00), 12f, Offset(-26f, -12f))
                    drawCircle(Color(0xFFFFEA00), 12f, Offset(26f, -12f))
                    drawCircle(Color(0xFF1A0010), 5.5f, Offset(-26f, -12f))
                    drawCircle(Color(0xFF1A0010), 5.5f, Offset(26f, -12f))
                }
                "boss_lava_leviathan" -> {
                    val lavaSpec = com.example.data.GameCatalog.sharkById("lava")
                    drawShark(
                        spec = lavaSpec,
                        sprites = sprites,
                        decorId = "horns",
                        center = Offset.Zero,
                        scale = 1.65f,
                        swimPhase = phase * 3.8f,
                        biteAmount = 0.45f + sin(phase * 3f) * 0.25f
                    )
                }
                "boss_ice_dragon" -> {
                    val wingY = sin(phase * 3.2f) * 30f
                    val wing = Path().apply {
                        moveTo(-10f, -22f)
                        lineTo(-82f, -135f + wingY)
                        lineTo(44f, -86f + wingY * 0.6f)
                        close()
                    }
                    drawPath(wing, color = Color(0xCC80E5FF))
                    drawPath(wing, color = Color.White, style = Stroke(width = 3f))
                    val iceSpec = com.example.data.GameCatalog.sharkById("ice")
                    drawShark(
                        spec = iceSpec,
                        sprites = sprites,
                        center = Offset.Zero,
                        scale = 1.55f,
                        swimPhase = phase * 3.8f,
                        biteAmount = if (hpRatio < 0.5f) 0.7f else 0.25f
                    )
                }
                "boss_sovereign" -> {
                    val sovSpec = com.example.data.GameCatalog.sharkById("creator_boss_sovereign")
                    drawShark(
                        spec = sovSpec,
                        sprites = sprites,
                        decorId = "crown",
                        center = Offset.Zero,
                        scale = 1.92f,
                        swimPhase = phase * 3.4f,
                        biteAmount = 0.55f + sin(phase * 4.5f) * 0.30f
                    )
                }
                else -> {
                    val megaSpec = com.example.data.GameCatalog.sharkById("megalodon")
                    drawShark(
                        spec = megaSpec,
                        sprites = sprites,
                        center = Offset.Zero,
                        scale = 1.78f,
                        swimPhase = phase * 3.0f,
                        biteAmount = 0.5f + sin(phase * 4f) * 0.25f
                    )
                }
            }
        }
    }
}
