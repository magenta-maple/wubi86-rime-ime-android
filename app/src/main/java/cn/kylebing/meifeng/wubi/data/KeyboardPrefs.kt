package cn.kylebing.meifeng.wubi.data

import android.graphics.Color

/** 键盘偏好，与 iOS KeyboardPrefs 同一套键名和默认值 */
object KeyboardPrefs {
    const val DEFAULT_ACCENT_HEX = "F95353"
    /** 震动力度最大档：0 极轻 / 1 系统 / 2 轻 / 3 中 / 4 重 / 5 极重 */
    const val HAPTIC_MAX = 5
    private const val HAPTIC_SCHEMA_KEY = "keyboard.haptic.intensity.schema"
    private const val HAPTIC_SCHEMA_CURRENT = 2
    const val KEY_PRESS_HOLD_MAX_MS = 400
    const val KEY_PRESS_HOLD_DEFAULT_MS = 80
    const val DELETE_REPEAT_MAX = 4
    const val DELETE_REPEAT_DEFAULT = 3

    val accentPresets = listOf(
        "F95353", "FF3B30", "FF9500", "FFCC00", "34C759",
        "00C7BE", "007AFF", "5856D6", "AF52DE", "FF2D55"
    )

    private val p get() = AppPaths.prefs

    var hapticEnabled: Boolean
        get() = if (!p.contains("keyboard.haptic.enabled")) true else p.getBoolean("keyboard.haptic.enabled", true)
        set(v) { p.edit().putBoolean("keyboard.haptic.enabled", v).apply() }

    // 按键音（系统键盘音效），默认开，静音模式下不响
    var keySoundEnabled: Boolean
        get() = p.getBoolean("keyboard.sound.enabled", true)
        set(v) { p.edit().putBoolean("keyboard.sound.enabled", v).apply() }

    var hapticIntensityLevel: Int
        get() {
            migrateHapticSchemaIfNeeded()
            if (p.contains("keyboard.haptic.intensity.level")) {
                return p.getInt("keyboard.haptic.intensity.level", 1).coerceIn(0, HAPTIC_MAX)
            }
            // 默认「系统」
            return 1
        }
        set(v) {
            p.edit()
                .putInt("keyboard.haptic.intensity.level", v.coerceIn(0, HAPTIC_MAX))
                .putInt(HAPTIC_SCHEMA_KEY, HAPTIC_SCHEMA_CURRENT)
                .apply()
        }

    // 五档 → 六档：在「轻」前插入「系统」，原 1…4 整体右移
    private fun migrateHapticSchemaIfNeeded() {
        val schema = p.getInt(HAPTIC_SCHEMA_KEY, 0)
        if (schema >= HAPTIC_SCHEMA_CURRENT) return
        val edit = p.edit()
        if (p.contains("keyboard.haptic.intensity.level")) {
            val old = p.getInt("keyboard.haptic.intensity.level", 1)
            val mapped = if (old >= 1) (old + 1).coerceAtMost(HAPTIC_MAX) else 0
            edit.putInt("keyboard.haptic.intensity.level", mapped)
        }
        edit.putInt(HAPTIC_SCHEMA_KEY, HAPTIC_SCHEMA_CURRENT).apply()
    }

    fun hapticIntensity(level: Int = hapticIntensityLevel): Float = when (level.coerceIn(0, HAPTIC_MAX)) {
        0 -> 0.22f
        1 -> 0.52f
        2 -> 0.40f
        4 -> 0.88f
        5 -> 1.0f
        else -> 0.68f
    }

    fun hapticTitle(level: Int = hapticIntensityLevel): String = when (level.coerceIn(0, HAPTIC_MAX)) {
        0 -> "极轻"
        1 -> "系统"
        2 -> "轻"
        4 -> "重"
        5 -> "极重"
        else -> "中"
    }

    var closesSymbolPageAfterInput: Boolean
        get() = if (!p.contains("keyboard.symbolPage.dismissAfterInput")) false
        else p.getBoolean("keyboard.symbolPage.dismissAfterInput", false)
        // commit：设置页与键盘同进程也立刻落盘，避免切换输入框前读到旧值
        set(v) { p.edit().putBoolean("keyboard.symbolPage.dismissAfterInput", v).commit() }

    var candidateRankStep: Int
        get() = if (p.getInt("keyboard.candidateRank.step", 5) == 10) 10 else 5
        set(v) { p.edit().putInt("keyboard.candidateRank.step", if (v == 10) 10 else 5).commit() }

    // 四码唯一：打满四码且只有一个候选时自动上屏。默认开
    var autoSelectUniqueFourCode: Boolean
        get() = p.getBoolean("keyboard.fourCode.autoSelectUnique", true)
        set(v) { p.edit().putBoolean("keyboard.fourCode.autoSelectUnique", v).commit() }

    var clearEmptyCode: Boolean
        get() = p.getBoolean("keyboard.emptyCode.clear", false)
        set(v) { p.edit().putBoolean("keyboard.emptyCode.clear", v).commit() }

    var showCommentInPanel: Boolean
        get() = if (!p.contains("keyboard.candidate.showComment")) true
        else p.getBoolean("keyboard.candidate.showComment", true)
        set(v) { p.edit().putBoolean("keyboard.candidate.showComment", v).commit() }

    var centerCandidatesOnWideScreen: Boolean
        get() = p.getBoolean("keyboard.candidate.centerOnPad", false)
        set(v) { p.edit().putBoolean("keyboard.candidate.centerOnPad", v).commit() }

    var phoneLayout: PhoneKeyboardLayout
        get() {
            val raw = p.getString("keyboard.phone.layout", null)
            PhoneKeyboardLayout.entries.find { it.raw == raw }?.let { return it }
            return if (p.getBoolean("keyboard.phone.physicalStagger", false)) {
                PhoneKeyboardLayout.Physical
            } else {
                PhoneKeyboardLayout.System
            }
        }
        set(v) { p.edit().putString("keyboard.phone.layout", v.raw).apply() }

    // 与 iOS keyboard.phone.physicalStagger 同一键：第二排按实体键盘错位，回删左侧多一颗键
    var phonePhysicalStagger: Boolean
        get() = phoneLayout == PhoneKeyboardLayout.Physical
        set(v) { phoneLayout = if (v) PhoneKeyboardLayout.Physical else PhoneKeyboardLayout.System }

    var enterClearsCode: Boolean
        get() = p.getBoolean("keyboard.enter.clearsCode", false)
        set(v) { p.edit().putBoolean("keyboard.enter.clearsCode", v).commit() }

    var keyPressHoldMillis: Int
        get() = if (!p.contains("keyboard.keyPress.holdMillis")) KEY_PRESS_HOLD_DEFAULT_MS
        else p.getInt("keyboard.keyPress.holdMillis", KEY_PRESS_HOLD_DEFAULT_MS).coerceIn(0, KEY_PRESS_HOLD_MAX_MS)
        set(v) { p.edit().putInt("keyboard.keyPress.holdMillis", v.coerceIn(0, KEY_PRESS_HOLD_MAX_MS)).apply() }

    var deleteRepeatLevel: Int
        get() = if (!p.contains("keyboard.delete.repeatLevel")) DELETE_REPEAT_DEFAULT
        else p.getInt("keyboard.delete.repeatLevel", DELETE_REPEAT_DEFAULT).coerceIn(0, DELETE_REPEAT_MAX)
        set(v) { p.edit().putInt("keyboard.delete.repeatLevel", v.coerceIn(0, DELETE_REPEAT_MAX)).apply() }

    private val deleteIntervalsMs = intArrayOf(150, 115, 85, 60, 40)

    fun deleteRepeatIntervalMs(level: Int = deleteRepeatLevel): Long =
        deleteIntervalsMs[level.coerceIn(0, DELETE_REPEAT_MAX)].toLong()

    fun deleteRepeatTitle(level: Int = deleteRepeatLevel): String = when (level.coerceIn(0, DELETE_REPEAT_MAX)) {
        0 -> "慢"
        1 -> "稍慢"
        3 -> "快"
        4 -> "极快"
        else -> "默认"
    }

    var hdrKeyPressEnabled: Boolean
        get() = p.getBoolean("keyboard.keyPress.hdr", false)
        set(v) { p.edit().putBoolean("keyboard.keyPress.hdr", v).apply() }

    // 底部垫高（dp）：躲开全面屏手势条，空格不再叠在小白条上
    const val BOTTOM_PAD_MAX_DP = 48
    var bottomPadDp: Int
        get() = p.getInt("keyboard.android.bottomPadDp", 0).coerceIn(0, BOTTOM_PAD_MAX_DP)
        set(v) { p.edit().putInt("keyboard.android.bottomPadDp", v.coerceIn(0, BOTTOM_PAD_MAX_DP)).apply() }

    // 键区拉伸：100 为默认 212dp，不含候选栏和垫高
    const val HEIGHT_SCALE_MIN = 80
    const val HEIGHT_SCALE_MAX = 130
    const val HEIGHT_SCALE_DEFAULT = 100
    var heightScalePercent: Int
        get() = p.getInt("keyboard.android.heightScalePercent", HEIGHT_SCALE_DEFAULT)
            .coerceIn(HEIGHT_SCALE_MIN, HEIGHT_SCALE_MAX)
        set(v) {
            p.edit().putInt(
                "keyboard.android.heightScalePercent",
                v.coerceIn(HEIGHT_SCALE_MIN, HEIGHT_SCALE_MAX)
            ).apply()
        }

    var accentColorHex: String
        get() = normalizeHex(p.getString("keyboard.accent.hex", DEFAULT_ACCENT_HEX)) ?: DEFAULT_ACCENT_HEX
        set(v) { p.edit().putString("keyboard.accent.hex", normalizeHex(v) ?: DEFAULT_ACCENT_HEX).apply() }

    val accentColor: Int get() = hexToColor(accentColorHex)

    fun hexToColor(hex: String): Int {
        val n = normalizeHex(hex) ?: DEFAULT_ACCENT_HEX
        return Color.parseColor("#$n")
    }

    fun normalizeHex(raw: String?): String? {
        var s = raw?.trim()?.uppercase()?.removePrefix("#") ?: return null
        if (s.length != 6 || !s.all { it in '0'..'9' || it in 'A'..'F' }) return null
        return s
    }
}

enum class PhoneKeyboardLayout(val raw: String) {
    System("system"),
    Physical("physical"),
    BlackberryQ10("blackberryQ10")
}
