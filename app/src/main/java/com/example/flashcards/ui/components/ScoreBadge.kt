package com.example.flashcards.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashcards.domain.model.ScoreCategory
import com.example.flashcards.ui.theme.*

@Composable
fun ScoreBadge(score: Int, modifier: Modifier = Modifier) {
    val category = ScoreCategory.fromScore(score)
    val color = scoreColor(category)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$score%",
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
fun ScoreCategoryLabel(score: Int, modifier: Modifier = Modifier) {
    val category = ScoreCategory.fromScore(score)
    val color = scoreColor(category)
    Text(
        text = category.label,
        color = color,
        fontWeight = FontWeight.Medium,
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier
    )
}

fun scoreColor(category: ScoreCategory): Color = when (category) {
    ScoreCategory.CORRECT        -> ScoreCorrect
    ScoreCategory.MOSTLY_CORRECT -> ScoreMostlyCorrect
    ScoreCategory.PARTIAL        -> ScorePartial
    ScoreCategory.INCORRECT      -> ScoreIncorrect
}

@Composable
fun LinearProgressWithLabel(progress: Float, label: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("%.0f%%".format(progress * 100), style = MaterialTheme.typography.labelMedium)
        }
        androidx.compose.material3.LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = MaterialTheme.colorScheme.primary
        )
    }
}
