package com.jia.dida.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
 * 包含滑块和增减按钮
 * 
 * @param bpm 当前 BPM 值
 * @param onBpmChange 滑块拖动时的回调
 * @param onIncrease 点击增加按钮的回调
 * @param onDecrease 点击减少按钮的回调
 */
@Composable
fun BpmControl(
    bpm: Int,
    onBpmChange: (Int) -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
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
            // 减少按钮
            FilledTonalIconButton(
                onClick = onDecrease,
                enabled = bpm > BpmConstants.MIN_BPM
            ) {
                Text(
                    text = "−",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // 滑块
            Slider(
                value = bpm.toFloat(),
                onValueChange = { onBpmChange(it.toInt()) },
                valueRange = BpmConstants.MIN_BPM.toFloat()..BpmConstants.MAX_BPM.toFloat(),
                steps = (BpmConstants.MAX_BPM - BpmConstants.MIN_BPM) - 1,
                modifier = Modifier.weight(1f)
            )
            
            // 增加按钮
            FilledTonalIconButton(
                onClick = onIncrease,
                enabled = bpm < BpmConstants.MAX_BPM
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "增加 BPM",
                    modifier = Modifier.size(24.dp)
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
