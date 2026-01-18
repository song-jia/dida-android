package com.jia.dida.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jia.dida.data.model.BpmConstants

/**
 * BPM 控制组件
 * 包含滑块和微调按钮
 * 
 * @param bpm 当前 BPM 值
 * @param onBpmChange 滑块拖动时的回调（自动四舍五入到 5 的倍数）
 * @param onIncreaseByOne 点击 +1 按钮的回调
 * @param onDecreaseByOne 点击 -1 按钮的回调
 */
@Composable
fun BpmControl(
    bpm: Int,
    onBpmChange: (Int) -> Unit,
    onIncreaseByOne: () -> Unit,
    onDecreaseByOne: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 滑块和按钮行
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 减少按钮（-1，用于精确微调）
            FilledTonalIconButton(
                onClick = onDecreaseByOne,
                enabled = bpm > BpmConstants.MIN_BPM
            ) {
                Text(
                    text = "-1",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // 滑块（步进为 5 的倍数，用于快速粗调）
            Slider(
                value = bpm.toFloat(),
                onValueChange = { 
                    val roundedValue = ((it.toInt() + 2) / 5) * 5
                    onBpmChange(roundedValue) 
                },
                valueRange = BpmConstants.MIN_BPM.toFloat()..BpmConstants.MAX_BPM.toFloat(),
                steps = (BpmConstants.MAX_BPM - BpmConstants.MIN_BPM) / 5 - 1,
                modifier = Modifier.weight(1f)
            )
            
            // 增加按钮（+1，用于精确微调）
            FilledTonalIconButton(
                onClick = onIncreaseByOne,
                enabled = bpm < BpmConstants.MAX_BPM
            ) {
                Text(
                    text = "+1",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        // 范围提示
        Text(
            text = "${BpmConstants.MIN_BPM} - ${BpmConstants.MAX_BPM}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
