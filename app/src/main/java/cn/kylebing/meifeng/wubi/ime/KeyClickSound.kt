package cn.kylebing.meifeng.wubi.ime

import android.content.Context
import android.media.AudioManager
import android.os.Handler
import android.os.HandlerThread
import java.util.concurrent.atomic.AtomicInteger

/** 系统输入法自带的按键音（与 LatinIME 同一套音效） */
enum class KeyClickSound(private val effect: Int) {
    /** 字符键、候选 */
    Standard(AudioManager.FX_KEYPRESS_STANDARD),
    /** 删除键 */
    Delete(AudioManager.FX_KEYPRESS_DELETE),
    /** 空格 */
    Space(AudioManager.FX_KEYPRESS_SPACEBAR),
    /** 回车及其他功能键 */
    Return(AudioManager.FX_KEYPRESS_RETURN);

    companion object {
        // 播放走独立线程：AudioManager 是跨进程调用，不能占住主线程的按键处理
        private val handler by lazy {
            Handler(HandlerThread("KeyClickSound").apply { start() }.looper)
        }
        // 排队未播的数量；连打时音频若跟不上，丢掉多余的，不让声音越拖越晚
        private val pending = AtomicInteger(0)
        private const val MAX_PENDING = 2
        @Volatile private var audio: AudioManager? = null

        // 按键类型对应系统键盘的音效
        fun of(action: KeyAction): KeyClickSound = when (action) {
            KeyAction.Character, KeyAction.Literal, KeyAction.SelectCandidate -> Standard
            KeyAction.Delete -> Delete
            KeyAction.Space -> Space
            else -> Return
        }
    }

    /** 异步播放，调用方立即返回 */
    fun play(context: Context) {
        if (pending.incrementAndGet() > MAX_PENDING) {
            pending.decrementAndGet()
            return
        }
        val app = context.applicationContext
        handler.post {
            pending.decrementAndGet()
            val am = audio ?: (app.getSystemService(Context.AUDIO_SERVICE) as AudioManager).also { audio = it }
            // 与系统键盘一致：静音、震动模式下不出声
            if (am.ringerMode != AudioManager.RINGER_MODE_NORMAL) return@post
            // 带音量参数的重载不受系统「触摸提示音」开关限制，-1 表示系统默认音量
            am.playSoundEffect(effect, -1f)
        }
    }
}
