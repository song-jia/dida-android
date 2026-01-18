package com.jia.dida.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jia.dida.ui.components.*
import com.jia.dida.ui.viewmodel.MetronomeViewModel

/**
 * 节拍器主界面（简洁版，无顶部标题栏）
 */
@Composable
fun MetronomeScreen(
    viewModel: MetronomeViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 主内容区域
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .statusBarsPadding(),  // 自动处理状态栏安全区域
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween  // 元素均匀分布
        ) {
            // 顶部：节拍指示器
            BeatIndicator(
                beatCount = state.beatCount,
                isPlaying = state.isPlaying,
                modifier = Modifier.padding(top = 48.dp)
            )
            
            // 中部：BPM 显示
            BpmDisplay(
                bpm = state.bpm
            )
            
            // 底部：BPM 控制
            Column(
                modifier = Modifier.padding(bottom = 220.dp),  // 预留播放按钮空间，增加与按钮的距离
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BpmControl(
                    bpm = state.bpm,
                    onBpmChange = { viewModel.setBpm(it) },
                    onIncreaseByOne = { viewModel.increaseBpmByOne() },
                    onDecreaseByOne = { viewModel.decreaseBpmByOne() }
                )
            }
        }
        
        // 播放按钮（浮动在底部中央，提高位置方便单手操作）
        PlayButton(
            isPlaying = state.isPlaying,
            onClick = { viewModel.togglePlayback() },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 96.dp)
                .size(80.dp)
        )
    }
}
