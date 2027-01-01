package com.example.util

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.annotation.DrawableRes
import com.example.R

enum class AppIconStyle(
    val code: String,
    val labelEn: String,
    val labelBn: String,
    val aliasClassName: String,
    @param:DrawableRes val previewRes: Int,
    val badgeColorHex: Long
) {
    DEFAULT(
        code = "default",
        labelEn = "Classic",
        labelBn = "মূল নীল",
        aliasClassName = "com.example.LauncherDefault",
        previewRes = R.drawable.ic_ahc_logo_square,
        badgeColorHex = 0xFF0F172A
    ),
    TEAL_LAB(
        code = "teal_lab",
        labelEn = "Teal Lab",
        labelBn = "টিল ল্যাব",
        aliasClassName = "com.example.LauncherTealLab",
        previewRes = R.drawable.ic_app_icon_teal_lab,
        badgeColorHex = 0xFF0D323B
    ),
    ACADEMIC_LIGHT(
        code = "academic_light",
        labelEn = "Ivory",
        labelBn = "হালকা সাদা",
        aliasClassName = "com.example.LauncherAcademicLight",
        previewRes = R.drawable.ic_app_icon_academic_light,
        badgeColorHex = 0xFFF6F7FB
    ),
    QUANTUM_INDIGO(
        code = "quantum_indigo",
        labelEn = "Quantum",
        labelBn = "কোয়ান্টাম",
        aliasClassName = "com.example.LauncherQuantumIndigo",
        previewRes = R.drawable.ic_app_icon_quantum_indigo,
        badgeColorHex = 0xFF1E1D47
    ),
    EMERALD_BOARD(
        code = "emerald_board",
        labelEn = "Emerald",
        labelBn = "এমেরাল্ড",
        aliasClassName = "com.example.LauncherEmeraldBoard",
        previewRes = R.drawable.ic_app_icon_emerald_board,
        badgeColorHex = 0xFF112B1E
    );

    companion object {
        fun fromCode(code: String?): AppIconStyle =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DEFAULT
    }
}

object AppIconManager {

    /**
     * Switches the active Android launcher icon by enabling the selected activity-alias
     * first, then disabling all others with [PackageManager.DONT_KILL_APP].
     * Returns true if the component state was updated without error.
     */
    fun applyAppIcon(context: Context, style: AppIconStyle): Boolean {
        return runCatching {
            val pm = context.packageManager
            val pkg = context.packageName

            // Enable target alias first so launcher always has a valid entry point
            val targetComponent = ComponentName(pkg, style.aliasClassName)
            if (pm.getComponentEnabledSetting(targetComponent) != PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                pm.setComponentEnabledSetting(
                    targetComponent,
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
            }

            // Disable all other aliases
            AppIconStyle.entries.forEach { candidate ->
                if (candidate != style) {
                    val component = ComponentName(pkg, candidate.aliasClassName)
                    val currentState = pm.getComponentEnabledSetting(component)
                    if (currentState != PackageManager.COMPONENT_ENABLED_STATE_DISABLED) {
                        pm.setComponentEnabledSetting(
                            component,
                            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                            PackageManager.DONT_KILL_APP
                        )
                    }
                }
            }
            true
        }.getOrDefault(false)
    }

    /**
     * Reads which launcher alias is currently active in PackageManager,
     * falling back to [AppIconStyle.DEFAULT].
     */
    fun getActiveAppIcon(context: Context): AppIconStyle {
        val pm = context.packageManager
        val pkg = context.packageName
        AppIconStyle.entries.forEach { style ->
            val state = runCatching {
                pm.getComponentEnabledSetting(ComponentName(pkg, style.aliasClassName))
            }.getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            if (state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED) {
                return style
            }
        }
        return AppIconStyle.DEFAULT
    }
}
