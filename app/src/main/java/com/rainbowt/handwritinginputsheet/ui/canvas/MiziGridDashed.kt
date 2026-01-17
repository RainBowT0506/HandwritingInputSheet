package com.rainbowt.handwritinginputsheet.ui.canvas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


@Composable
fun MiziGridDashed(
    modifier: Modifier = Modifier,
    color: Color = Color.Black,
    innerAlpha: Float = 0.25f,
    borderAlpha: Float = 0.55f,
    innerStrokePx: Float = 1f,
    borderStrokePx: Float = 1.6f,
    dashPx: FloatArray = floatArrayOf(6f, 6f),
    cornerRadiusDp: Dp = 10.dp,
    paddingDp: Dp = 4.dp,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = paddingDp.toPx()

        val dash = PathEffect.dashPathEffect(dashPx, 0f)
        val innerColor = color.copy(alpha = innerAlpha)
        val borderColor = color.copy(alpha = borderAlpha)

        fun dashedLine(a: Offset, b: Offset) {
            drawLine(
                color = innerColor,
                start = a,
                end = b,
                strokeWidth = innerStrokePx,
                pathEffect = dash,
                cap = StrokeCap.Round
            )
        }

        // inner dashed lines
        dashedLine(Offset(w / 2, pad), Offset(w / 2, h - pad))
        dashedLine(Offset(pad, h / 2), Offset(w - pad, h / 2))
        dashedLine(Offset(pad, pad), Offset(w - pad, h - pad))
        dashedLine(Offset(w - pad, pad), Offset(pad, h - pad))

        // outer rounded border (solid)
        drawRoundRect(
            color = borderColor,
            topLeft = Offset(1f, 1f),
            size = Size(w - 2f, h - 2f),
            cornerRadius = CornerRadius(cornerRadiusDp.toPx(), cornerRadiusDp.toPx()),
            style = Stroke(width = borderStrokePx, cap = StrokeCap.Round)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MiziGridPreview() {
    Box(Modifier.fillMaxSize()) {
        MiziGridDashed(
            modifier = Modifier.fillMaxSize(),
            innerAlpha = 0.25f,
            dashPx = floatArrayOf(6f, 6f),
            cornerRadiusDp = 12.dp
        )
    }
}
