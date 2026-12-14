package com.example.footballdigest.ui.matches

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.footballdigest.domain.model.Match
import com.example.footballdigest.domain.model.MatchStatus
import com.example.footballdigest.ui.utils.formatMatchDate

@Composable
fun MatchCard(
    match: Match,
    modifier: Modifier = Modifier,
    isFavorite: Boolean = match.isFavorite,
    onFavoriteClick: () -> Unit = {},
    onClick: () -> Unit = {}
) {
    val statusColor = when (match.status) {
        MatchStatus.LIVE, MatchStatus.IN_PLAY -> Color(0xFFD32F2F)
        MatchStatus.FINISHED -> Color(0xFF2E7D32)
        MatchStatus.SCHEDULED, MatchStatus.TIMED -> Color(0xFF1976D2)
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Цветная полоса слева
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(140.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .then(Modifier) // placeholder
            ) {
                Surface(
                    color = statusColor,
                    modifier = Modifier.fillMaxWidth().height(140.dp)
                ) {}
            }

            // Основной контент
            Column(modifier = Modifier.padding(12.dp).weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = match.competition,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = formatMatchDate(match.utcDate),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite
                            else Icons.Filled.FavoriteBorder,
                            contentDescription = if (isFavorite) "Убрать из избранного"
                            else "Добавить в избранное",
                            tint = if (isFavorite) Color(0xFFD32F2F)
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TeamBlock(
                        crestUrl = match.homeTeam.crestUrl,
                        name = match.homeTeam.shortName ?: match.homeTeam.name,
                        modifier = Modifier.weight(1f),
                        alignment = Alignment.Start
                    )
                    ScoreBlock(match)
                    TeamBlock(
                        crestUrl = match.awayTeam.crestUrl,
                        name = match.awayTeam.shortName ?: match.awayTeam.name,
                        modifier = Modifier.weight(1f),
                        alignment = Alignment.End
                    )
                }

                Spacer(Modifier.height(8.dp))

                StatusBadge(match.status)
            }
        }
    }
}

@Composable
private fun TeamBlock(
    crestUrl: String?,
    name: String,
    modifier: Modifier = Modifier,
    alignment: Alignment.Horizontal
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment
    ) {
        AsyncImage(
            model = crestUrl,
            contentDescription = name,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            textAlign = if (alignment == Alignment.Start) TextAlign.Start else TextAlign.End,
            maxLines = 2
        )
    }
}

@Composable
private fun ScoreBlock(match: Match) {
    val scoreText = if (match.homeScore != null && match.awayScore != null) {
        "${match.homeScore} : ${match.awayScore}"
    } else {
        "—"
    }
    val scoreColor = when (match.status) {
        MatchStatus.LIVE, MatchStatus.IN_PLAY -> Color(0xFFD32F2F)
        MatchStatus.FINISHED -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(
        text = scoreText,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        color = scoreColor,
        modifier = Modifier.padding(horizontal = 8.dp)
    )
}

@Composable
private fun StatusBadge(status: MatchStatus) {
    val (text, color) = when (status) {
        MatchStatus.LIVE, MatchStatus.IN_PLAY -> "● В эфире" to Color(0xFFD32F2F)
        MatchStatus.PAUSED -> "Перерыв" to Color(0xFFF57C00)
        MatchStatus.FINISHED -> "Завершён" to Color(0xFF2E7D32)
        MatchStatus.SCHEDULED, MatchStatus.TIMED -> "Предстоит" to Color(0xFF1976D2)
        MatchStatus.POSTPONED -> "Отложен" to Color(0xFFF57C00)
        MatchStatus.SUSPENDED -> "Приостановлен" to Color(0xFFF57C00)
        MatchStatus.CANCELED -> "Отменён" to Color(0xFFD32F2F)
        MatchStatus.UNKNOWN -> "—" to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}