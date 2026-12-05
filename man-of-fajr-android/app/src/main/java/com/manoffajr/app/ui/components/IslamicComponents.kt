package com.manoffajr.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.manoffajr.app.ui.theme.DarkNavy
import com.manoffajr.app.ui.theme.EmeraldGreen
import com.manoffajr.app.ui.theme.GoldAccent
import com.manoffajr.app.ui.theme.NavyCard

@Composable
fun LuxuryIslamicCard(
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlightGold) Color(0xFF1A2B52) else NavyCard
        ),
        border = BorderStroke(
            width = if (highlightGold) 1.4.dp else 0.8.dp,
            color = if (highlightGold) GoldAccent.copy(alpha = 0.75f) else GoldAccent.copy(alpha = 0.22f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun MosqueBackgroundCanvas(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(DarkNavy, Color(0xFF0E1B3A), Color(0xFF0A2229))
                )
            )

            val starColor = GoldAccent.copy(alpha = 0.08f)
            for (i in 1..12) {
                val x = (w * ((i * 37) % 100) / 100f)
                val y = (h * ((i * 53) % 45) / 100f)
                drawCircle(color = starColor, radius = 3.5f, center = Offset(x, y))
            }

            val silhouetteColor = EmeraldGreen.copy(alpha = 0.14f)
            val domePath = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.78f)
                lineTo(w * 0.14f, h * 0.78f)
                lineTo(w * 0.14f, h * 0.56f)
                lineTo(w * 0.17f, h * 0.50f)
                lineTo(w * 0.20f, h * 0.56f)
                lineTo(w * 0.20f, h * 0.78f)
                lineTo(w * 0.34f, h * 0.78f)
                cubicTo(
                    w * 0.38f, h * 0.52f,
                    w * 0.62f, h * 0.52f,
                    w * 0.66f, h * 0.78f
                )
                lineTo(w * 0.80f, h * 0.78f)
                lineTo(w * 0.80f, h * 0.56f)
                lineTo(w * 0.83f, h * 0.50f)
                lineTo(w * 0.86f, h * 0.56f)
                lineTo(w * 0.86f, h * 0.78f)
                lineTo(w, h * 0.78f)
                lineTo(w, h)
                close()
            }
            drawPath(path = domePath, color = silhouetteColor)
        }
    }
}
