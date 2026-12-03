package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import com.example.ui.theme.AshokaNavy
import com.example.ui.theme.IndiaGreenBrand
import com.example.ui.theme.SaffronBrand

@Composable
fun TricolourAccentStrip(
    modifier: Modifier = Modifier,
    height: Dp = 3.5.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(SaffronBrand)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(height.coerceAtLeast(3.dp))
                    .clip(CircleShape)
                    .background(AshokaNavy)
            )
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(IndiaGreenBrand)
        )
    }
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
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(SaffronBrand)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFEAF0FF))
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(IndiaGreenBrand)
        )
    }
}

@Composable
fun tirangaHeaderBrush(isDark: Boolean): Brush {
    return if (isDark) {
        Brush.horizontalGradient(
            colors = listOf(
                SaffronBrand.copy(alpha = 0.16f),
                MaterialTheme.colorScheme.surface,
                IndiaGreenBrand.copy(alpha = 0.16f)
            )
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(
                SaffronBrand.copy(alpha = 0.12f),
                Color.White,
                IndiaGreenBrand.copy(alpha = 0.12f)
            )
        )
    }
}

@Composable
fun IaioChakraAvatar(
    modifier: Modifier = Modifier,
    size: Dp = 34.dp
) {
    val ringBrush = Brush.sweepGradient(
        colors = listOf(
            SaffronBrand,
            Color.White,
            IndiaGreenBrand,
            AshokaNavy,
            SaffronBrand
        )
    )

    Surface(
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.5.dp, ringBrush),
        shadowElevation = 1.dp,
        modifier = modifier.size(size)
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_iaio_tiranga_fg),
            contentDescription = stringResource(R.string.cd_iaio_logo),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .padding(1.5.dp)
                .clip(CircleShape)
        )
    }
}
