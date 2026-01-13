package com.jia.dida.domain

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * 节拍器引擎
 * 负责精确计时和音频节拍播放
 */
class MetronomeEngine {
    
    private var toneGenerator: ToneGenerator? = null
    private var beatJob: Job? = null
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying
    
    init {
        // 初始化音频生成器
        // STREAM_MUSIC: 使用音乐流
        // 80: 音量 (0-100)
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 开始播放节拍
     * @param bpm 每分钟节拍数
     * @param scope 协程作用域
     * @param onBeat 每次节拍时的回调（用于 UI 更新）
     */
    fun start(bpm: Int, scope: CoroutineScope, onBeat: () -> Unit) {
        stop() // 先停止之前的任务
        
        _isPlaying.value = true
        
        // 计算节拍间隔（毫秒）
        // 60,000 毫秒 / bpm = 每次节拍的间隔
        val intervalMs = (60_000 / bpm).toLong()
        
        beatJob = scope.launch {
            while (isActive && _isPlaying.value) {
                try {
                    // 播放节拍音
                    playBeat()
                    // 触发回调（更新 UI）
                    onBeat()
                    // 等待下一次节拍
                    delay(intervalMs)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    
    /**
     * 停止播放
     */
    fun stop() {
        _isPlaying.value = false
        beatJob?.cancel()
        beatJob = null
    }
    
    /**
     * 播放单次节拍音
     * TONE_PROP_BEEP: 短促的提示音
     * 50: 持续时间 50ms
     */
    private fun playBeat() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * 释放资源
     * 在不再需要节拍器时调用（如 Activity/ViewModel 销毁）
     */
    fun release() {
        stop()
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
