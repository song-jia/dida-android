package com.jia.dida.data.model

/**
 * 节拍器状态数据类
 * 
 * @property bpm 每分钟节拍数（Beats Per Minute）
 * @property isPlaying 是否正在播放
 * @property beatCount 节拍计数，用于触发 UI 动画
 */
data class MetronomeState(
    val bpm: Int = BpmConstants.DEFAULT_BPM,
    val isPlaying: Boolean = false,
    val beatCount: Long = 0
)

/**
 * BPM 相关常量
 */
object BpmConstants {
    const val MIN_BPM = 120           // 最小步频
    const val MAX_BPM = 240           // 最大步频
    const val DEFAULT_BPM = 180       // 默认步频（理想跑步步频）
    const val BPM_STEP = 5            // 按钮调节步进值
}
