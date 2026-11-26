package com.example.flashcards.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.flashcards.ui.theme.*

@Composable
fun GlassBox(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.background(
            brush = Brush.verticalGradient(
                colors = listOf(Slate950, Slate900, Indigo950)
            )
        )
    ) {
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shapeRadius: Dp = 20.dp,
    borderColor: Color = GlassBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardShape = RoundedCornerShape(shapeRadius)
    val border = BorderStroke(1.dp, borderColor)

    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier,
            shape = cardShape,
            border = border,
            colors = CardDefaults.cardColors(
                containerColor = GlassPanelBg,
                contentColor = Slate100
            )
        ) {
            content()
        }
    } else {
        Card(
            modifier = modifier,
            shape = cardShape,
            border = border,
            colors = CardDefaults.cardColors(
                containerColor = GlassPanelBg,
                contentColor = Slate100
            )
        ) {
            content()
        }
    }
}

enum class GlassPillType { BLUE, EMERALD, AMBER, ROSE, SLATE }

@Composable
fun GlassPill(
    text: String,
    type: GlassPillType = GlassPillType.BLUE,
    modifier: Modifier = Modifier
) {
    val (bgColor, borderColor, textColor) = when (type) {
        GlassPillType.BLUE -> Triple(GlassBluePillBg, GlassBluePillBorder, NeonBlue)
        GlassPillType.EMERALD -> Triple(GlassEmeraldPillBg, GlassEmeraldPillBorder, NeonEmerald)
        GlassPillType.AMBER -> Triple(GlassAmberPillBg, GlassAmberPillBorder, NeonAmber)
        GlassPillType.ROSE -> Triple(GlassRosePillBg, GlassRosePillBorder, NeonRose)
        GlassPillType.SLATE -> Triple(Slate800, GlassBorder, Slate400)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun GlassStatCounter(
    count: Int,
    label: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(dotColor, CircleShape)
        )
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall,
            color = Slate400
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = dotColor
        )
    }
}
