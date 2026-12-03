package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.NexonBlackBg
import com.example.ui.theme.NexonBlackSurface
import com.example.ui.theme.NexonCyanBlue
import com.example.ui.theme.NexonDeepBlue
import com.example.ui.theme.NexonElectricBlue

@Composable
fun TricolourAccentStrip(
    modifier: Modifier = Modifier,
    height: Dp = 2.5.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        NexonDeepBlue.copy(alpha = 0.2f),
                        NexonElectricBlue,
                        NexonCyanBlue,
                        NexonElectricBlue,
                        NexonDeepBlue.copy(alpha = 0.2f)
                    )
                )
            )
    )
}

@Composable
fun TirangaVerticalAccent(
    modifier: Modifier = Modifier,
    width: Dp = 4.dp
) {
    Column(
        modifier = modifier
            .width(width)
            .clip(RoundedCornerShape(width))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        NexonCyanBlue,
                        NexonElectricBlue,
                        NexonDeepBlue
                    )
                )
            )
    ) {}
}

@Composable
fun tirangaHeaderBrush(isDark: Boolean = true): Brush {
    return Brush.verticalGradient(
        colors = listOf(
            NexonBlackBg,
            NexonBlackSurface,
            NexonDeepBlue.copy(alpha = 0.24f)
        )
    )
}

@Composable
fun IaioChakraAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val ringBrush = Brush.sweepGradient(
        colors = listOf(
            NexonCyanBlue,
            NexonElectricBlue,
            NexonDeepBlue,
            NexonElectricBlue,
            NexonCyanBlue
        )
    )

    Surface(
        shape = CircleShape,
        color = Color(0xFF01040D),
        border = BorderStroke(1.5.dp, ringBrush),
        shadowElevation = 2.dp,
        modifier = modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_nexon_logo),
            contentDescription = stringResource(R.string.cd_iaio_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(1.5.dp)
                .clip(CircleShape)
        )
    }
}
