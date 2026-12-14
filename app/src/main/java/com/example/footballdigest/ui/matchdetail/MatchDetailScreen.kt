package com.example.footballdigest.ui.matchdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.footballdigest.domain.model.MatchDetail
import com.example.footballdigest.domain.model.MatchStatus
import com.example.footballdigest.ui.utils.formatMatchDate
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchDetailScreen(
    onBack: () -> Unit,
    viewModel: MatchDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Статистика матча") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
            }
            uiState.error != null -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Ошибка: ${uiState.error}")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { viewModel.onEvent(MatchDetailEvent.Retry) }) {
                        Text("Повторить")
                    }
                }
            }
            uiState.match != null -> {
                MatchDetailContent(uiState.match!!, Modifier.padding(padding))
            }
        }
    }
}

@Composable
private fun MatchDetailContent(match: MatchDetail, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Заголовок: лига + дата
        Text(
            text = match.competition,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = formatMatchDate(match.utcDate),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(24.dp))

        // Команды + счёт
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TeamBlock(
                crestUrl = match.homeTeam.crestUrl,
                name = match.homeTeam.name,
                modifier = Modifier.weight(1f)
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "${match.homeScore ?: "-"} : ${match.awayScore ?: "-"}",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (match.status == MatchStatus.LIVE) Color(0xFFD32F2F)
                    else MaterialTheme.colorScheme.onSurface
                )
                StatusBadge(match.status)
            }
            TeamBlock(
                crestUrl = match.awayTeam.crestUrl,
                name = match.awayTeam.name,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(24.dp))

        // Детали
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                match.venue?.let {
                    DetailRow("Стадион", it)
                }
                match.matchday?.let {
                    DetailRow("Тур", it.toString())
                }
                match.stage?.let {
                    DetailRow("Стадия", it)
                }
                if (match.referees.isNotEmpty()) {
                    DetailRow(
                        "Судья",
                        match.referees.firstOrNull { it.type == "REFEREE" }?.name
                            ?: match.referees.first().name
                    )
                }
            }
        }
    }
}

@Composable
private fun TeamBlock(
    crestUrl: String?,
    name: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AsyncImage(
            model = crestUrl,
            contentDescription = name,
            modifier = Modifier.size(72.dp).clip(CircleShape)
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun StatusBadge(status: MatchStatus) {
    val (text, color) = when (status) {
        MatchStatus.LIVE, MatchStatus.IN_PLAY -> "● В эфире" to Color(0xFFD32F2F)
        MatchStatus.PAUSED -> "Перерыв" to Color(0xFFF57C00)
        MatchStatus.FINISHED -> "Завершён" to MaterialTheme.colorScheme.onSurfaceVariant
        MatchStatus.SCHEDULED, MatchStatus.TIMED -> "Предстоит" to MaterialTheme.colorScheme.primary
        else -> status.name to MaterialTheme.colorScheme.onSurfaceVariant
    }
    Spacer(Modifier.height(4.dp))
    Surface(
        color = color.copy(alpha = 0.12f),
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