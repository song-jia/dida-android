# 滴答步频器 (Dida Metronome)

一个简洁实用的跑步步频提示器 Android 应用，帮助你保持理想的跑步步频。

## 功能特性

- ⏱️ **精准节拍**：提供 120-240 BPM 范围内的精确节拍音
- 🎚️ **灵活调节**：支持滑块和按钮两种方式调节步频
- 💾 **自动保存**：自动记住你上次使用的步频设置
- 🎨 **Material 3 设计**：现代化、美观的用户界面
- 📱 **简单易用**：一键开始/停止，操作直观

## 使用方法

### 基本操作

1. **设置步频**
   - 使用滑块拖动调整步频（120-240 BPM）
   - 或点击 "−" / "+" 按钮精细调节（每次 ±5 BPM）

2. **开始训练**
   - 点击屏幕底部的播放按钮 ▶️
   - 应用会按照设定的步频播放节拍音
   - 顶部的指示器会随节拍闪烁

3. **停止训练**
   - 再次点击按钮（现在显示为 ■）即可停止

### 步频参考

| 级别 | 推荐步频 (BPM) | 说明 |
|------|---------------|------|
| 新手 | 160-170 | 适合初学者，较为舒适 |
| 进阶 | 180 | 理想步频，减少受伤风险 |
| 精英 | 190-200 | 专业跑者常用步频 |

## 技术实现

### 架构

- **UI 层**：Jetpack Compose + Material Design 3
- **状态管理**：ViewModel + StateFlow
- **数据持久化**：DataStore Preferences
- **音频生成**：Android ToneGenerator
- **定时器**：Kotlin Coroutines

### 项目结构

```
com.jia.dida/
├── data/
│   ├── model/          # 数据模型
│   └── repository/     # 数据存储
├── domain/             # 业务逻辑（节拍器引擎）
├── ui/
│   ├── components/     # 可复用组件
│   ├── screen/         # 主界面
│   ├── viewmodel/      # 状态管理
│   └── theme/          # 主题配置
└── MainActivity.kt
```

## 构建说明

### 环境要求

- Android Studio Hedgehog | 2023.1.1 或更高版本
- JDK 11 或更高版本
- Android SDK 36
- Gradle 8.13

### 构建步骤

1. 克隆或打开项目：
   ```bash
   cd /Users/jia/AndroidStudioProjects/dida
   ```

2. 使用 Gradle 构建：
   ```bash
   JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
   ./gradlew assembleDebug
   ```

3. APK 位置：
   ```
   app/build/outputs/apk/debug/app-debug.apk
   ```

### 安装到设备

```bash
# 通过 ADB 安装
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 依赖项

主要依赖库：

```kotlin
// Jetpack Compose
implementation("androidx.compose.ui")
implementation("androidx.compose.material3")
implementation("androidx.activity:activity-compose")

// DataStore
implementation("androidx.datastore:datastore-preferences:1.0.0")

// ViewModel
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
```

## 开发文档

详细的实施计划和技术文档请参考：
- [实施计划](docs/implementation-plan.md)

## 常见问题

### Q: 为什么听不到节拍音？
A: 请检查：
1. 手机音量是否打开
2. 是否有其他应用占用音频
3. 尝试重启应用

### Q: 节拍不准确怎么办？
A: 节拍精度在正常情况下误差小于 10ms。如果感觉不准：
1. 确保手机性能良好，没有后台耗资源应用
2. 尝试关闭省电模式
3. 重启应用

### Q: 支持后台播放吗？
A: 当前版本不支持后台播放。切换应用会停止节拍器。这是设计上的选择，确保训练时专注。

### Q: 可以自定义节拍音吗？
A: 当前版本使用系统默认的提示音。自定义音色功能已列入未来增强计划。

## 未来计划

- [ ] 多种节拍音选择（不同音调/音色）
- [ ] 强弱拍功能（如 1-2-3-4 节奏）
- [ ] 训练计时器和历史记录
- [ ] 后台运行支持（通知栏控制）
- [ ] 节拍可视化增强

## 许可证

本项目仅供学习和个人使用。

## 联系方式

如有问题或建议，欢迎反馈。

---

**版本**：1.0  
**更新日期**：2026-01-13  
**作者**：Jia
