package com.rainbowt.handwritinginputsheet.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rainbowt.handwritinginputsheet.R
import com.rainbowt.handwritinginputsheet.ui.theme.HandwritingInputSheetTheme

@Composable
fun EraserButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large.copy(all = CornerSize(9.dp)),
        color = MaterialTheme.colorScheme.primary,
        contentColor = Color.White, // icon 預設顏色（若 Icon 不手動 tint）
        modifier = modifier
            .size(width = 90.dp, height = 45.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize().padding(5.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_eraser),
                contentDescription = "Clear handwriting",
                tint = Color.White
            )
        }
    }
}


@Preview(showBackground = true, widthDp = 240, heightDp = 180)
@Composable
private fun EraserButtonPreview() {
    HandwritingInputSheetTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Box(contentAlignment = Alignment.Center) {
                EraserButton(
                    onClick = {},
                    modifier = Modifier
                )
            }
        }
    }
}