package cn.kylebing.meifeng.wubi.ime

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import cn.kylebing.meifeng.wubi.data.KeyboardPrefs

/** 按键震动：力度档与 iOS InputFeedback 对齐，设置页预览与打字共用 */
object KeyHaptic {
    fun tap(view: View) {
        if (!KeyboardPrefs.hapticEnabled) return
        play(view.context, KeyboardPrefs.hapticIntensityLevel, view)
    }

    /** 设置页拖动档位时即时预览 */
    fun preview(context: Context, level: Int) {
        play(context, level, host = null)
    }

    private fun play(context: Context, level: Int, host: View?) {
        val clamped = level.coerceIn(0, KeyboardPrefs.HAPTIC_MAX)
        // 「系统」档：走系统键盘点击触感，最接近原生输入法
        if (clamped == 1 && host != null) {
            host.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
            return
        }
        val vibrator = vibrator(context) ?: return
        if (!vibrator.hasVibrator()) return
        val intensity = KeyboardPrefs.hapticIntensity(clamped)
        val durationMs = when (clamped) {
            0 -> 12L
            1 -> 18L
            2 -> 16L
            3 -> 22L
            4 -> 28L
            else -> 34L
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val amplitude = if (vibrator.hasAmplitudeControl()) {
                (intensity * 255f).toInt().coerceIn(1, 255)
            } else {
                VibrationEffect.DEFAULT_AMPLITUDE
            }
            vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(durationMs)
        }
    }

    private fun vibrator(context: Context): Vibrator? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(VibratorManager::class.java) ?: return null
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }
}
