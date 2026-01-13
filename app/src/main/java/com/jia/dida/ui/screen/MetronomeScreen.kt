package com.jia.dida.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jia.dida.ui.components.*
import com.jia.dida.ui.viewmodel.MetronomeViewModel

/**
 * 节拍器主界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MetronomeScreen(
    viewModel: MetronomeViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("滴答步频器") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            PlayButton(
                isPlaying = state.isPlaying,
                onClick = { viewModel.togglePlayback() },
                modifier = Modifier.size(80.dp)
            )
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            // 顶部：节拍指示器
            BeatIndicator(
                beatCount = state.beatCount,
                isPlaying = state.isPlaying,
                modifier = Modifier.padding(top = 32.dp)
            )
            
            // 中部：BPM 显示
            BpmDisplay(
                bpm = state.bpm,
                modifier = Modifier.padding(vertical = 32.dp)
            )
            
            // 底部：BPM 控制
            BpmControl(
                bpm = state.bpm,
                onBpmChange = { viewModel.setBpm(it) },
                onIncrease = { viewModel.increaseBpm() },
                onDecrease = { viewModel.decreaseBpm() },
                modifier = Modifier.padding(bottom = 80.dp)
            )
        }
    }
}
