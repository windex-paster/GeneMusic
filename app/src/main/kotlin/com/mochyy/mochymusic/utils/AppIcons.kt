// the launcher icons Gene can wear: 18 finished pictures, each an activity-alias in the manifest with exactly one switched on

package com.mochyy.mochymusic.utils

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.edit
import com.mochyy.mochymusic.R

/** [name] is what's saved for the icon in use, so it must never change; [number] is its place in the picker, 1 to 18 */
class AppIcon private constructor(
    val name: String,
    val alias: String,
    @DrawableRes val foreground: Int,
    @ColorRes val background: Int,
    val number: Int,
    /** the same picture on a see-through background, for the brand mark the app draws in its own screens */
    @DrawableRes val mark: Int,
    /** the icon's own short name, shown in the picker */
    @androidx.annotation.StringRes val label: Int,
) {
    companion object {
        private val Art = listOf(
        R.drawable.gene_icon_01,
        R.drawable.gene_icon_02,
        R.drawable.gene_icon_03,
        R.drawable.gene_icon_04,
        R.drawable.gene_icon_05,
        R.drawable.gene_icon_06,
        R.drawable.gene_icon_07,
        R.drawable.gene_icon_08,
        R.drawable.gene_icon_09,
        R.drawable.gene_icon_10,
        R.drawable.gene_icon_11,
        R.drawable.gene_icon_12,
        R.drawable.gene_icon_13,
        R.drawable.gene_icon_14,
        R.drawable.gene_icon_15,
        R.drawable.gene_icon_16,
        R.drawable.gene_icon_17,
        R.drawable.gene_icon_18,
        )

        private val Labels = listOf(
        R.string.app_icon_name_01,
        R.string.app_icon_name_02,
        R.string.app_icon_name_03,
        R.string.app_icon_name_04,
        R.string.app_icon_name_05,
        R.string.app_icon_name_06,
        R.string.app_icon_name_07,
        R.string.app_icon_name_08,
        R.string.app_icon_name_09,
        R.string.app_icon_name_10,
        R.string.app_icon_name_11,
        R.string.app_icon_name_12,
        R.string.app_icon_name_13,
        R.string.app_icon_name_14,
        R.string.app_icon_name_15,
        R.string.app_icon_name_16,
        R.string.app_icon_name_17,
        R.string.app_icon_name_18,
        )

        private val Marks = listOf(
        R.drawable.gene_mark_01,
        R.drawable.gene_mark_02,
        R.drawable.gene_mark_03,
        R.drawable.gene_mark_04,
        R.drawable.gene_mark_05,
        R.drawable.gene_mark_06,
        R.drawable.gene_mark_07,
        R.drawable.gene_mark_08,
        R.drawable.gene_mark_09,
        R.drawable.gene_mark_10,
        R.drawable.gene_mark_11,
        R.drawable.gene_mark_12,
        R.drawable.gene_mark_13,
        R.drawable.gene_mark_14,
        R.drawable.gene_mark_15,
        R.drawable.gene_mark_16,
        R.drawable.gene_mark_17,
        R.drawable.gene_mark_18,
        )

        // the tenth is the one the app ships with, the plain gradient arrow; its alias is the manifest's default one
        val Default = AppIcon("Default", "IconDefault", Art[9], R.color.gene_icon_background, 10, Marks[9], Labels[9])

        val entries: List<AppIcon> = Art.mapIndexed { i, art ->
            if (i == 9) Default else AppIcon("Gene%02d".format(i + 1), "IconGene%02d".format(i + 1), art, R.color.gene_icon_background, i + 1, Marks[i], Labels[i])
        }

        /** the picker's two rows of nine: the glass and 3d ones, then the flat ones */
        val rows: List<List<AppIcon>> = entries.chunked(9)
    }
}

object AppIcons {

    private var live: androidx.compose.runtime.MutableState<AppIcon>? = null

    /** the icon in use as state, so every mark in the app changes the moment another one is picked */
    fun live(context: Context): androidx.compose.runtime.State<AppIcon> =
        live ?: androidx.compose.runtime.mutableStateOf(current(context)).also { live = it }

    fun current(context: Context): AppIcon =
        prefs(context).getString(Key, null)?.let { name -> AppIcon.entries.firstOrNull { it.name == name } } ?: AppIcon.Default

    /** an icon an older version saved that no longer exists falls back to the default one, which has to be switched back on since the old one's alias is gone */
    fun migrate(context: Context) {
        val saved = prefs(context).getString(Key, null) ?: return
        if (AppIcon.entries.none { it.name == saved }) apply(context, AppIcon.Default)
    }

    /** the icon a launch came from, read off the alias that started it; null for anything but a tap on an icon */
    fun launchedFrom(intent: Intent?): AppIcon? {
        val started = intent?.component?.className ?: return null
        return AppIcon.entries.firstOrNull { started.endsWith(".${it.alias}") }
    }

    /** every icon is a finished picture, so no launch's splash shows one */
    @Suppress("UNUSED_PARAMETER")
    fun splashShows(icon: AppIcon?): Boolean = false

    @Suppress("UNUSED_PARAMETER")
    fun syncSplash(activity: Activity, icon: AppIcon = current(activity)) = Unit

    /** switches the launcher to [icon]; the launcher redraws it on its own time, a few seconds on some phones */
    fun apply(context: Context, icon: AppIcon) {
        val pm = context.packageManager
        // the new one first, so for a moment there are two icons rather than none
        pm.setComponentEnabledSetting(componentOf(context, icon), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
        AppIcon.entries.filter { it != icon }.forEach {
            pm.setComponentEnabledSetting(componentOf(context, it), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
        }
        prefs(context).edit { putString(Key, icon.name) }
        live?.value = icon
    }

    // the aliases are named after the code's package, which a debug build's app id doesn't share
    private fun componentOf(context: Context, icon: AppIcon) = ComponentName(context, "com.mochyy.mochymusic.${icon.alias}")

    private fun prefs(context: Context) = context.getSharedPreferences("app_icon", Context.MODE_PRIVATE)

    private const val Key = "icon"
}
