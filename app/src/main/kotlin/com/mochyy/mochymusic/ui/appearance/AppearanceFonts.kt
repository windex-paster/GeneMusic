package com.mochyy.mochymusic.ui.appearance

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.theme.ClaudeSerif
import java.io.File
import java.util.Locale

@Immutable
data class FontDescriptor(
    val id: String,
    val name: String,
    val sample: String,
    val tag: String,
    val family: FontFamily,
)

object AppearanceFonts {
    private val interFamily = FontFamily(
        Font(R.font.inter_light, FontWeight.Light),
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
        Font(R.font.inter_bold, FontWeight.Bold),
    )

    private val onestFamily = FontFamily(
        Font(R.font.gf_onest_regular, FontWeight.Normal),
        Font(R.font.gf_onest_bold, FontWeight.Bold),
    )

    private val geologicaFamily = FontFamily(
        Font(R.font.gf_geologica_regular, FontWeight.Normal),
        Font(R.font.gf_geologica_bold, FontWeight.Bold),
    )

    private val unboundedFamily = FontFamily(
        Font(R.font.gf_unbounded_regular, FontWeight.Normal),
        Font(R.font.gf_unbounded_bold, FontWeight.Bold),
    )

    private val literataFamily = FontFamily(
        Font(R.font.gf_literata_regular, FontWeight.Normal),
        Font(R.font.gf_literata_bold, FontWeight.Bold),
    )

    private val cormorantFamily = FontFamily(
        Font(R.font.gf_cormorant_regular, FontWeight.Normal),
        Font(R.font.gf_cormorant_bold, FontWeight.Bold),
    )

    private val yesevaOneFamily = FontFamily(
        Font(R.font.gf_yeseva_one_regular, FontWeight.Normal),
        Font(R.font.gf_yeseva_one_regular, FontWeight.Bold),
    )

    private val ysabeauFamily = FontFamily(
        Font(R.font.gf_ysabeau_regular, FontWeight.Normal),
        Font(R.font.gf_ysabeau_bold, FontWeight.Bold),
    )

    private val martianMonoFamily = FontFamily(
        Font(R.font.gf_martian_mono_regular, FontWeight.Normal),
        Font(R.font.gf_martian_mono_bold, FontWeight.Bold),
    )

    private val exo2Family = FontFamily(
        Font(R.font.gf_exo2_regular, FontWeight.Normal),
        Font(R.font.gf_exo2_bold, FontWeight.Bold),
    )

    private val manropeFamily = FontFamily(
        Font(R.font.gf_manrope_regular, FontWeight.Normal),
        Font(R.font.gf_manrope_bold, FontWeight.Bold),
    )

    private val jetbrainsMonoFamily = FontFamily(
        Font(R.font.gf_jetbrains_mono_regular, FontWeight.Normal),
        Font(R.font.gf_jetbrains_mono_bold, FontWeight.Bold),
    )

    private val montserratFamily = FontFamily(
        Font(R.font.gf_montserrat_regular, FontWeight.Normal),
        Font(R.font.gf_montserrat_bold, FontWeight.Bold),
    )

    private val rubikFamily = FontFamily(
        Font(R.font.gf_rubik_regular, FontWeight.Normal),
        Font(R.font.gf_rubik_bold, FontWeight.Bold),
    )

    private val playfairFamily = FontFamily(
        Font(R.font.gf_playfair_display_regular, FontWeight.Normal),
        Font(R.font.gf_playfair_display_bold, FontWeight.Bold),
    )

    private val ptSerifFamily = FontFamily(
        Font(R.font.gf_pt_serif_regular, FontWeight.Normal),
        Font(R.font.gf_pt_serif_bold, FontWeight.Bold),
    )

    private val oswaldFamily = FontFamily(
        Font(R.font.gf_oswald_regular, FontWeight.Normal),
        Font(R.font.gf_oswald_bold, FontWeight.Bold),
    )

    private val comfortaaFamily = FontFamily(
        Font(R.font.gf_comfortaa_regular, FontWeight.Normal),
        Font(R.font.gf_comfortaa_bold, FontWeight.Bold),
    )

    private val caveatFamily = FontFamily(
        Font(R.font.gf_caveat_regular, FontWeight.Normal),
        Font(R.font.gf_caveat_bold, FontWeight.Bold),
    )

    private val bbhBartleFamily = FontFamily(
        Font(R.font.bbh_bartle_regular, FontWeight.Normal),
    )

    private val commissionerFamily = FontFamily(
        Font(R.font.gf_commissioner_regular, FontWeight.Normal),
        Font(R.font.gf_commissioner_bold, FontWeight.Bold),
    )

    private val golosFamily = FontFamily(
        Font(R.font.gf_golos_regular, FontWeight.Normal),
        Font(R.font.gf_golos_bold, FontWeight.Bold),
    )

    private val wixMadeforFamily = FontFamily(
        Font(R.font.gf_wix_madefor_regular, FontWeight.Normal),
        Font(R.font.gf_wix_madefor_bold, FontWeight.Bold),
    )

    private val rubikMonoOneFamily = FontFamily(
        Font(R.font.gf_rubik_mono_one_regular, FontWeight.Normal),
        Font(R.font.gf_rubik_mono_one_regular, FontWeight.Bold),
    )

    private val ibmPlexMonoFamily = FontFamily(
        Font(R.font.gf_ibm_plex_mono_regular, FontWeight.Normal),
        Font(R.font.gf_ibm_plex_mono_bold, FontWeight.Bold),
    )

    private val pressStart2pFamily = FontFamily(
        Font(R.font.gf_press_start_2p_regular, FontWeight.Normal),
        Font(R.font.gf_press_start_2p_regular, FontWeight.Bold),
    )

    val catalog: List<FontDescriptor> = listOf(
        FontDescriptor("inter", "Inter", "Весь этот мир", "По умолчанию", interFamily),
        FontDescriptor("onest", "Onest", "Весь этот мир", "Гротеск", onestFamily),
        FontDescriptor("geologica", "Geologica", "Весь этот мир", "Геометрик", geologicaFamily),
        FontDescriptor("commissioner", "Commissioner", "Весь этот мир", "Гуманист", commissionerFamily),
        FontDescriptor("manrope", "Manrope", "Весь этот мир", "Чистый", manropeFamily),
        FontDescriptor("golos", "Golos", "Весь этот мир", "Интерфейс", golosFamily),
        FontDescriptor("wix_madefor", "Wix Madefor", "Весь этот мир", "Дисплей", wixMadeforFamily),
        FontDescriptor("unbounded", "Unbounded", "Весь этот мир", "Широкий", unboundedFamily),
        FontDescriptor("oswald", "Oswald", "Весь этот мир", "Узкий", oswaldFamily),
        FontDescriptor("rubik_mono_one", "Rubik Mono One", "WindeXXL", "Блок", rubikMonoOneFamily),
        FontDescriptor("playfair_display", "Playfair Display", "Весь этот мир", "Журнал", playfairFamily),
        FontDescriptor("yeseva_one", "Yeseva One", "Весь этот мир", "Антиква", yesevaOneFamily),
        FontDescriptor("ysabeau", "Ysabeau", "Весь этот мир", "Воздушный", ysabeauFamily),
        FontDescriptor("jetbrains_mono", "JetBrains Mono", "Весь этот мир", "Код", jetbrainsMonoFamily),
        FontDescriptor("ibm_plex_mono", "IBM Plex Mono", "Весь этот мир", "Техно", ibmPlexMonoFamily),
        FontDescriptor("martian_mono", "Martian Mono", "Весь этот мир", "Моно", martianMonoFamily),
        FontDescriptor("exo2", "Exo 2", "Весь этот мир", "Футуризм", exo2Family),
        FontDescriptor("press_start_2p", "Press Start 2P", "WindeXXL", "Пиксель", pressStart2pFamily),
        FontDescriptor("caveat", "Caveat", "Весь этот мир", "Рукопись", caveatFamily),
        FontDescriptor("literata", "Literata", "Весь этот мир", "Книжный", literataFamily),
        FontDescriptor("cormorant", "Cormorant", "Весь этот мир", "Элегантный", cormorantFamily),
        FontDescriptor("montserrat", "Montserrat", "Весь этот мир", "Классика", montserratFamily),
        FontDescriptor("rubik", "Rubik", "Весь этот мир", "Мягкий", rubikFamily),
        FontDescriptor("pt_serif", "PT Serif", "Весь этот мир", "Антиква", ptSerifFamily),
        FontDescriptor("comfortaa", "Comfortaa", "Весь этот мир", "Округлый", comfortaaFamily),
        FontDescriptor("claude_serif", "Lora Serif", "Весь этот мир", "Сериф", ClaudeSerif),
        FontDescriptor("bbh_bartle", "BBH Bartle", "GeneMusic", "Дисплей", bbhBartleFamily),
        FontDescriptor("system", "Системный", "Весь этот мир", "Android", FontFamily.Default),
    )

    private val fontTabOrder = listOf(
        "onest", "geologica", "commissioner", "manrope", "golos",
        "wix_madefor", "unbounded", "oswald", "rubik_mono_one", "playfair_display",
        "yeseva_one", "ysabeau", "jetbrains_mono", "ibm_plex_mono", "martian_mono",
        "exo2", "press_start_2p", "caveat", "literata", "cormorant",
    )

    val fontTabCatalog: List<FontDescriptor> by lazy {
        val byId = catalog.associateBy { it.id }
        fontTabOrder.mapNotNull { byId[it] }
    }

    private val pairingMap = mapOf(
        "inter" to "inter",
        "onest" to "golos",
        "geologica" to "manrope",
        "commissioner" to "onest",
        "manrope" to "manrope",
        "golos" to "onest",
        "wix_madefor" to "manrope",
        "unbounded" to "manrope",
        "oswald" to "onest",
        "rubik_mono_one" to "manrope",
        "playfair_display" to "literata",
        "yeseva_one" to "literata",
        "ysabeau" to "ysabeau",
        "jetbrains_mono" to "ibm_plex_mono",
        "ibm_plex_mono" to "golos",
        "martian_mono" to "jetbrains_mono",
        "exo2" to "onest",
        "press_start_2p" to "ibm_plex_mono",
        "caveat" to "onest",
        "literata" to "literata",
        "cormorant" to "ysabeau",
        "bbh_bartle" to "inter",
    )

    fun pairedBodyFontFor(headingFontId: String): String =
        pairingMap[headingFontId] ?: "inter"

    private val customCache = HashMap<String, FontFamily>()

    fun resolve(fontId: String, customFontPath: String = ""): FontFamily {
        if (fontId == "custom" && customFontPath.isNotBlank()) {
            customCache[customFontPath]?.let { return it }
            val loaded = runCatching {
                val f = File(customFontPath)
                if (f.isFile) FontFamily(Typeface.createFromFile(f)) else null
            }.getOrNull()
            if (loaded != null) {
                customCache[customFontPath] = loaded
                return loaded
            }
        }
        return catalog.firstOrNull { it.id == fontId }?.family ?: interFamily
    }

    fun displayName(fontId: String, customFontName: String = ""): String {
        if (fontId == "custom") return customFontName.ifBlank { "Свой шрифт" }
        return catalog.firstOrNull { it.id == fontId }?.name ?: "Inter"
    }

    fun adjustedWeight(base: FontWeight, delta: Int): FontWeight =
        FontWeight((base.weight + delta).coerceIn(100, 900))

    fun applyCase(text: String, textCase: String): String = when (textCase) {
        "UPPER" -> text.uppercase(Locale.getDefault())
        "LOWER" -> text.lowercase(Locale.getDefault())
        "TITLE" -> text.split(" ").joinToString(" ") { w ->
            w.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
        else -> text
    }

    fun importCustomFont(context: Context, uri: Uri): Pair<String, String>? = runCatching {
        val resolver = context.contentResolver
        val rawName = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: uri.lastPathSegment?.substringAfterLast('/') ?: "custom.ttf"
        val ext = if (rawName.endsWith(".otf", ignoreCase = true)) "otf" else "ttf"
        val dir = File(context.filesDir, "gene_appearance_fonts").apply { mkdirs() }
        val out = File(dir, "custom_${System.currentTimeMillis()}.$ext")
        resolver.openInputStream(uri)?.use { inp ->
            out.outputStream().use { inp.copyTo(it) }
        } ?: return null
        // Validate typeface loads cleanly
        Typeface.createFromFile(out) ?: run { out.delete(); return null }
        val cleanName = rawName.substringBeforeLast('.').take(40).ifBlank { "Свой шрифт" }
        out.absolutePath to cleanName
    }.getOrNull()
}
