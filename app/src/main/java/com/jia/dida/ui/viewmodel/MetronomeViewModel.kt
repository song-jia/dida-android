package com.jia.dida.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jia.dida.data.model.BpmConstants
import com.jia.dida.data.model.MetronomeState
import com.jia.dida.data.repository.PreferencesRepository
import com.jia.dida.domain.MetronomeEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * 节拍器 ViewModel
 * 管理 UI 状态和业务逻辑
 */
class MetronomeViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = PreferencesRepository(application)
    private val engine = MetronomeEngine()
    
    private val _state = MutableStateFlow(MetronomeState())
    val state: StateFlow<MetronomeState> = _state.asStateFlow()
    
    init {
        // 应用启动时加载保存的 BPM 设置
        loadSavedBpm()
    }
    
    /**
     * 从 DataStore 加载用户上次保存的 BPM
     */
    private fun loadSavedBpm() {
        viewModelScope.launch {
            repository.userBpm.collect { savedBpm ->
                _state.update { it.copy(bpm = savedBpm) }
            }
        }
    }
    
    /**
     * 设置 BPM
     * 会自动保存到 DataStore 并在播放时立即生效
     */
    fun setBpm(bpm: Int) {
        val validBpm = bpm.coerceIn(BpmConstants.MIN_BPM, BpmConstants.MAX_BPM)
        _state.update { it.copy(bpm = validBpm) }
        
        // 异步保存到 DataStore
        viewModelScope.launch {
            repository.saveBpm(validBpm)
        }
        
        // 如果正在播放，重启以更新速度
        if (_state.value.isPlaying) {
            startMetronome()
        }
    }
    
    /**
     * 增加 BPM（步进 5）
     */
    fun increaseBpm() {
        val newBpm = (_state.value.bpm + BpmConstants.BPM_STEP)
            .coerceAtMost(BpmConstants.MAX_BPM)
        setBpm(newBpm)
    }
    
    /**
     * 减少 BPM（步进 5）
     */
    fun decreaseBpm() {
        val newBpm = (_state.value.bpm - BpmConstants.BPM_STEP)
            .coerceAtLeast(BpmConstants.MIN_BPM)
        setBpm(newBpm)
    }

    /**
     * 增加 BPM（步进 1）- 精确微调
     */
    fun increaseBpmByOne() {
        val newBpm = (_state.value.bpm + 1)
            .coerceAtMost(BpmConstants.MAX_BPM)
        setBpm(newBpm)
    }

    /**
     * 减少 BPM（步进 1）- 精确微调
     */
    fun decreaseBpmByOne() {
        val newBpm = (_state.value.bpm - 1)
            .coerceAtLeast(BpmConstants.MIN_BPM)
        setBpm(newBpm)
    }
    
    /**
     * 切换播放/停止状态
     */
    fun togglePlayback() {
        if (_state.value.isPlaying) {
            stopMetronome()
        } else {
            startMetronome()
        }
    }
    
    /**
     * 开始播放节拍器
     */
    private fun startMetronome() {
        engine.start(
            bpm = _state.value.bpm,
            scope = viewModelScope,
            onBeat = {
                // 每次节拍时更新计数（用于触发 UI 动画）
                _state.update { it.copy(beatCount = it.beatCount + 1) }
            }
        )
        _state.update { it.copy(isPlaying = true) }
    }
    
    /**
     * 停止播放节拍器
     */
    private fun stopMetronome() {
        engine.stop()
        _state.update { it.copy(isPlaying = false, beatCount = 0) }
    }
    
    /**
     * ViewModel 被清理时释放资源
     */
    override fun onCleared() {
        super.onCleared()
        engine.release()
    }
}
