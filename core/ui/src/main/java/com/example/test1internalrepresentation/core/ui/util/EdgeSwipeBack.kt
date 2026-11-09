package com.example.test1internalrepresentation.core.ui.util

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Модификатор для обработки жеста свайпа от левого края экрана назад.
 * Срабатывает, если касание началось в пределах [edgeWidth] от левого края
 * и сместилось вправо более чем на [threshold].
 */
fun Modifier.edgeSwipeBack(
    enabled: Boolean = true,
    edgeWidth: Dp = 40.dp,
    threshold: Dp = 80.dp,
    onBack: () -> Unit
): Modifier {
    if (!enabled) return this
    return this.pointerInput(enabled) {
        val edgeWidthPx = edgeWidth.toPx()
        val thresholdPx = threshold.toPx()
        var isFromEdge = false
        var totalDragX = 0f

        detectHorizontalDragGestures(
            onDragStart = { offset ->
                isFromEdge = offset.x <= edgeWidthPx
                totalDragX = 0f
            },
            onDragEnd = {
                if (isFromEdge && totalDragX >= thresholdPx) {
                    onBack()
                }
                isFromEdge = false
                totalDragX = 0f
            },
            onDragCancel = {
                isFromEdge = false
                totalDragX = 0f
            },
            onHorizontalDrag = { change, dragAmount ->
                if (isFromEdge) {
                    totalDragX += dragAmount
                    if (totalDragX < 0f) totalDragX = 0f
                    change.consume()
                }
            }
        )
    }
}
