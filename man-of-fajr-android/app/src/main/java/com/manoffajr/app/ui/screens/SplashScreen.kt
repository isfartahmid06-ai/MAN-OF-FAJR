package com.manoffajr.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.manoffajr.app.ui.components.MosqueBackgroundCanvas
import com.manoffajr.app.ui.theme.GoldAccent
import com.manoffajr.app.ui.theme.PureWhite
import com.manoffajr.app.ui.theme.SoftWhite
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        alpha.animateTo(1f, animationSpec = tween(900))
        delay(1100)
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MosqueBackgroundCanvas(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .alpha(alpha.value),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.NightsStay,
                contentDescription = "MAN OF FAJR",
                tint = GoldAccent,
                modifier = Modifier.size(84.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "MAN OF FAJR",
                color = PureWhite,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Pray on Time • Remember Allah",
                color = GoldAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "সময়মতো নামাজ পড়ুন • আল্লাহকে স্মরণ করুন",
                color = SoftWhite.copy(alpha = 0.8f),
                fontSize = 13.sp
            )
        }
    }
}
