# 跑步步频提示器 - 实施计划

## 项目概述

**项目名称**：Dida 步频器  
**开发平台**：Android (Kotlin + Jetpack Compose)  
**最低 SDK**：24 (Android 7.0)  
**目标 SDK**：36 (Android 14+)

## 功能需求

### 核心功能
1. **步频节拍器**：按设定的步频（BPM）播放规律的节拍音
2. **步频调节**：120-240 BPM 范围，支持精细调节
3. **播放控制**：开始/停止按钮
4. **设置持久化**：自动保存并恢复用户最后设置的步频
5. **Material 3 设计**：现代化、清晰易用的界面

### 用户需求
- **检测方式**：手动节拍器（用户设定目标步频）
- **提示方式**：声音节拍（播放规律的"滴答"声）
- **UI 风格**：Material Design 3
- **数据持久化**：保存用户最后设置的步频

## 技术架构

### 技术栈
- **UI 框架**：Jetpack Compose + Material 3
- **状态管理**：ViewModel + StateFlow
- **数据持久化**：Jetpack DataStore (Preferences)
- **音频生成**：Android ToneGenerator
- **异步处理**：Kotlin Coroutines + Flow
- **定时器**：Coroutines delay() 高精度计时

### 依赖项

```kotlin
// app/build.gradle.kts
dependencies {
    // 现有依赖
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    
    // 新增依赖
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
}
```

## 项目结构

```
com.jia.dida/
├── data/
│   ├── repository/
│   │   └── PreferencesRepository.kt        // 数据存储管理
│   └── model/
│       └── MetronomeState.kt               // 状态数据类
├── domain/
│   └── MetronomeEngine.kt                  // 节拍器引擎核心逻辑
├── ui/
│   ├── screen/
│   │   └── MetronomeScreen.kt              // 主界面
│   ├── components/
│   │   ├── BpmDisplay.kt                   // 大字体 BPM 显示
│   │   ├── BpmControl.kt                   // 步频调节控件
│   │   ├── PlayButton.kt                   // 播放/停止按钮
│   │   └── BeatIndicator.kt                // 节拍视觉指示器
│   ├── viewmodel/
│   │   └── MetronomeViewModel.kt           // 状态管理
│   └── theme/                               // 主题文件（已有）
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
└── MainActivity.kt
```

## 核心类设计

### 1. MetronomeState.kt - 数据模型

```kotlin
package com.jia.dida.data.model

data class MetronomeState(
    val bpm: Int = 180,              // 当前步频 (默认 180 BPM)
    val isPlaying: Boolean = false,  // 是否正在播放
    val beatCount: Long = 0          // 节拍计数（用于动画）
)

// BPM 常量
object BpmConstants {
    const val MIN_BPM = 120          // 最小步频
    const val MAX_BPM = 240          // 最大步频
    const val DEFAULT_BPM = 180      // 默认步频
    const val BPM_STEP = 5           // 步进值
}
```

### 2. PreferencesRepository.kt - 数据存储

```kotlin
package com.jia.dida.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.jia.dida.data.model.BpmConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DataStore 扩展
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesRepository(private val context: Context) {
    
    companion object {
        private val BPM_KEY = intPreferencesKey("user_bpm")
    }
    
    // 读取保存的 BPM
    val userBpm: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[BPM_KEY] ?: BpmConstants.DEFAULT_BPM
    }
    
    // 保存 BPM
    suspend fun saveBpm(bpm: Int) {
        context.dataStore.edit { preferences ->
            preferences[BPM_KEY] = bpm
        }
    }
}
```

### 3. MetronomeEngine.kt - 节拍器引擎

```kotlin
package com.jia.dida.domain

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MetronomeEngine {
    
    private var toneGenerator: ToneGenerator? = null
    private var beatJob: Job? = null
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying
    
    init {
        // 初始化音频生成器
        toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
    }
    
    /**
     * 开始播放节拍
     * @param bpm 每分钟节拍数
     * @param onBeat 每次节拍时的回调
     */
    fun start(bpm: Int, scope: CoroutineScope, onBeat: () -> Unit) {
        stop() // 先停止之前的任务
        
        _isPlaying.value = true
        val intervalMs = (60_000 / bpm).toLong()
        
        beatJob = scope.launch {
            while (isActive && _isPlaying.value) {
                playBeat()
                onBeat()
                delay(intervalMs)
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
     */
    private fun playBeat() {
        toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
    }
    
    /**
     * 释放资源
     */
    fun release() {
        stop()
        toneGenerator?.release()
        toneGenerator = null
    }
}
```

### 4. MetronomeViewModel.kt - 状态管理

```kotlin
package com.jia.dida.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jia.dida.data.model.BpmConstants
import com.jia.dida.data.model.MetronomeState
import com.jia.dida.data.repository.PreferencesRepository
import com.jia.dida.domain.MetronomeEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MetronomeViewModel(
    private val repository: PreferencesRepository,
    private val engine: MetronomeEngine
) : ViewModel() {
    
    private val _state = MutableStateFlow(MetronomeState())
    val state: StateFlow<MetronomeState> = _state.asStateFlow()
    
    init {
        // 加载保存的 BPM 设置
        loadSavedBpm()
    }
    
    /**
     * 加载保存的 BPM
     */
    private fun loadSavedBpm() {
        viewModelScope.launch {
            repository.userBpm.collect { bpm ->
                _state.update { it.copy(bpm = bpm) }
            }
        }
    }
    
    /**
     * 设置 BPM
     */
    fun setBpm(bpm: Int) {
        val validBpm = bpm.coerceIn(BpmConstants.MIN_BPM, BpmConstants.MAX_BPM)
        _state.update { it.copy(bpm = validBpm) }
        
        // 保存到 DataStore
        viewModelScope.launch {
            repository.saveBpm(validBpm)
        }
        
        // 如果正在播放，重启以更新速度
        if (_state.value.isPlaying) {
            startMetronome()
        }
    }
    
    /**
     * 增加 BPM
     */
    fun increaseBpm() {
        val newBpm = (_state.value.bpm + BpmConstants.BPM_STEP)
            .coerceAtMost(BpmConstants.MAX_BPM)
        setBpm(newBpm)
    }
    
    /**
     * 减少 BPM
     */
    fun decreaseBpm() {
        val newBpm = (_state.value.bpm - BpmConstants.BPM_STEP)
            .coerceAtLeast(BpmConstants.MIN_BPM)
        setBpm(newBpm)
    }
    
    /**
     * 切换播放状态
     */
    fun togglePlayback() {
        if (_state.value.isPlaying) {
            stopMetronome()
        } else {
            startMetronome()
        }
    }
    
    /**
     * 开始节拍器
     */
    private fun startMetronome() {
        engine.start(
            bpm = _state.value.bpm,
            scope = viewModelScope,
            onBeat = {
                // 每次节拍时更新计数（用于动画）
                _state.update { it.copy(beatCount = it.beatCount + 1) }
            }
        )
        _state.update { it.copy(isPlaying = true) }
    }
    
    /**
     * 停止节拍器
     */
    private fun stopMetronome() {
        engine.stop()
        _state.update { it.copy(isPlaying = false, beatCount = 0) }
    }
    
    override fun onCleared() {
        super.onCleared()
        engine.release()
    }
}
```

## UI 设计

### 主界面布局

```
┌─────────────────────────┐
│      Dida 步频器         │  <- TopAppBar
├─────────────────────────┤
│                         │
│         ⚪              │  <- 节拍指示器 (圆形，节拍时动画)
│                         │
│        180             │  <- 超大字体 BPM 显示 (80sp)
│        BPM             │
│                         │
│    [−]  ━━━○━━  [+]    │  <- 步频调节 (滑块 + 按钮)
│      (120 ~ 240)        │
│                         │
│      [▶️ 开始]           │  <- 播放按钮 (FAB)
│                         │
└─────────────────────────┘
```

### UI 组件说明

1. **BeatIndicator** - 节拍指示器
   - 圆形图形，直径 80dp
   - 默认状态：半透明
   - 节拍时：缩放动画 + 颜色变化（主题色）

2. **BpmDisplay** - BPM 显示
   - 超大字体（80sp）显示数字
   - 中等字体（24sp）显示 "BPM" 单位
   - 居中对齐

3. **BpmControl** - 步频调节
   - Slider：范围 120-240，步长 1
   - 按钮：- 减少 5 BPM，+ 增加 5 BPM
   - 显示当前范围提示

4. **PlayButton** - 播放/停止按钮
   - Material 3 FloatingActionButton
   - 图标：播放 ▶️ / 停止 ⏹️
   - 位置：底部居中，距离底部 32dp

### Material 3 设计特点

- **色彩系统**：使用动态色彩（Android 12+）或预设主题色
- **圆角**：组件使用大圆角（16dp+）
- **层次**：使用 Surface 和 elevation 创建层次感
- **动画**：流畅的状态转换动画
- **深色模式**：自动适配系统主题

## 实施步骤

### 阶段 1：基础架构 ✅

1. ✅ 创建项目文档
2. ⏳ 添加 DataStore 依赖到 build.gradle.kts
3. ⏳ 检查并添加必要权限（音频播放无需额外权限）
4. ⏳ 创建数据模型 (MetronomeState.kt)
5. ⏳ 创建数据存储层 (PreferencesRepository.kt)

### 阶段 2：核心功能

6. ⏳ 实现音频节拍生成器 (MetronomeEngine.kt)
7. ⏳ 创建 ViewModel (MetronomeViewModel.kt)
8. ⏳ 集成数据持久化逻辑

### 阶段 3：UI 开发

9. ⏳ 创建 BeatIndicator 组件（节拍指示器）
10. ⏳ 创建 BpmDisplay 组件（BPM 显示）
11. ⏳ 创建 BpmControl 组件（步频调节）
12. ⏳ 创建 PlayButton 组件（播放按钮）
13. ⏳ 集成到 MetronomeScreen.kt
14. ⏳ 更新 MainActivity.kt

### 阶段 4：优化与测试

15. ⏳ 添加节拍动画效果
16. ⏳ 优化 UI 样式和间距
17. ⏳ 测试播放功能
18. ⏳ 测试数据持久化
19. ⏳ 测试边界情况（最大/最小 BPM）

## 技术要点

### 精确计时

使用 Kotlin Coroutines 的 `delay()` 函数：
```kotlin
val intervalMs = (60_000 / bpm).toLong()
while (isActive) {
    playBeat()
    delay(intervalMs)
}
```

**优点**：
- 足够精确（误差 < 10ms）
- 与协程生命周期绑定
- 易于取消和控制

### 音频低延迟

使用 `ToneGenerator`：
```kotlin
ToneGenerator(AudioManager.STREAM_MUSIC, 80).apply {
    startTone(ToneGenerator.TONE_PROP_BEEP, 50)
}
```

**参数说明**：
- `STREAM_MUSIC`：音乐流类型
- `80`：音量（0-100）
- `TONE_PROP_BEEP`：短促提示音
- `50`：持续时间 50ms

### 状态持久化

使用 DataStore Preferences：
```kotlin
context.dataStore.edit { preferences ->
    preferences[BPM_KEY] = bpm
}
```

**优势**：
- 异步操作，不阻塞 UI
- 类型安全
- 协程友好

### 生命周期管理

- ViewModel：管理 UI 状态，配置变更时保持
- Engine：在 ViewModel 清理时释放资源
- Coroutines：使用 `viewModelScope` 自动取消

## 权限需求

### AndroidManifest.xml

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    
    <!-- 无需额外权限，音频播放不需要权限 -->
    
    <application
        ...>
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:screenOrientation="portrait"
            android:label="@string/app_name">
            ...
        </activity>
    </application>
</manifest>
```

**注意**：
- 音频播放（ToneGenerator）无需任何权限
- 如果未来需要后台运行，需要添加 `FOREGROUND_SERVICE` 权限

## 测试清单

### 功能测试
- [ ] BPM 调节（滑块和按钮）
- [ ] 播放/停止切换
- [ ] 节拍音正常播放
- [ ] 节拍速度准确
- [ ] BPM 设置保存
- [ ] 应用重启后恢复设置

### 边界测试
- [ ] 最小 BPM (120) 正常播放
- [ ] 最大 BPM (240) 正常播放
- [ ] 快速切换播放状态
- [ ] 播放时调整 BPM

### UI 测试
- [ ] 界面布局正确
- [ ] 动画流畅
- [ ] 深色模式适配
- [ ] 不同屏幕尺寸适配

### 性能测试
- [ ] 长时间播放无卡顿
- [ ] 内存占用正常
- [ ] 电量消耗合理
- [ ] 音频无延迟

## 未来增强功能

如果后续有需求，可以添加：

1. **多种节拍音**
   - 不同音调选择（高音/低音）
   - 不同音色选择（哔哔声/鼓点声/木鱼声）

2. **节拍可视化**
   - 波形动画
   - 圆形扩散动画
   - 进度条显示

3. **强弱拍**
   - 每 4 拍一个重音（1-2-3-4）
   - 可自定义拍子（3/4, 4/4, 6/8）

4. **训练计时器**
   - 记录跑步时长
   - 统计总节拍数
   - 历史记录

5. **后台运行**
   - Foreground Service
   - 通知栏控制
   - 锁屏显示

6. **高级设置**
   - 音量调节
   - 渐强渐弱
   - 延迟启动

7. **数据分析**
   - 训练历史图表
   - 平均步频统计
   - 训练趋势分析

## 参考资料

### 官方文档
- [Jetpack Compose](https://developer.android.com/jetpack/compose)
- [Material Design 3](https://m3.material.io/)
- [DataStore](https://developer.android.com/topic/libraries/architecture/datastore)
- [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)

### 音频开发
- [ToneGenerator](https://developer.android.com/reference/android/media/ToneGenerator)
- [AudioManager](https://developer.android.com/reference/android/media/AudioManager)

### 跑步步频参考
- 理想步频：180 步/分钟（90 次/每侧）
- 新手范围：160-170 步/分钟
- 进阶范围：180-190 步/分钟
- 精英范围：190-200 步/分钟

---

**文档版本**：1.0  
**创建日期**：2026-01-13  
**作者**：OpenCode AI Assistant  
**项目状态**：开发中 🚧
