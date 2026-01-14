package com.jia.dida.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 节拍指示器
 * 每次节拍时会有缩放动画
 * 
 * @param beatCount 节拍计数，变化时触发动画
 * @param isPlaying 是否正在播放
 */
@Composable
fun BeatIndicator(
    beatCount: Long,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    // 使用 LaunchedEffect 监听 beatCount 变化，触发动画
    var animationTrigger by remember { mutableStateOf(false) }
    
    LaunchedEffect(beatCount) {
        if (beatCount > 0 && isPlaying) {
            animationTrigger = true
            kotlinx.coroutines.delay(100)  // 动画持续时间
            animationTrigger = false
        }
    }
    
    // 缩放动画
    val scale by animateFloatAsState(
        targetValue = if (animationTrigger) 1.3f else 1f,
        animationSpec = tween(
            durationMillis = 100,
            easing = LinearOutSlowInEasing
        ),
        label = "beat_scale"
    )
    
    // 颜色
    val color = if (isPlaying) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    Box(
        modifier = modifier
            .size(80.dp)
            .scale(scale)
            .background(color, CircleShape)
    )
}
