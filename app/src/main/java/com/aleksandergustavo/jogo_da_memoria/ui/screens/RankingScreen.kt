package com.aleksandergustavo.jogo_da_memoria.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aleksandergustavo.jogo_da_memoria.R
import com.aleksandergustavo.jogo_da_memoria.model.GameCategory
import com.aleksandergustavo.jogo_da_memoria.model.ScoreUi
import com.aleksandergustavo.jogo_da_memoria.ui.components.ConfirmDeleteDialog
import com.aleksandergustavo.jogo_da_memoria.ui.components.RenameScoreDialog
import com.aleksandergustavo.jogo_da_memoria.ui.components.RoundYellowButton
import com.aleksandergustavo.jogo_da_memoria.ui.theme.Yellow
import com.aleksandergustavo.jogo_da_memoria.util.formatDate
import com.aleksandergustavo.jogo_da_memoria.util.formatTime
import com.aleksandergustavo.jogo_da_memoria.viewmodel.RankingViewModel

private val WoodBrown = Color(0xFFA9683A)
private val BoardCream = Color(0xFFFBF3E3)
private val BoardBorder = Color(0xFFB8702F)
private val TextBrown = Color(0xFF5A3A0A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RankingScreen(onBack: () -> Unit, rankingViewModel: RankingViewModel = viewModel()) {
    var selected by rememberSaveable { mutableStateOf(GameCategory.FRUITS) }
    val scores by rankingViewModel.scoresOf(selected).collectAsState()
    var editing by remember { mutableStateOf<ScoreUi?>(null) }
    var deleting by remember { mutableStateOf<ScoreUi?>(null) }
    var clearing by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RoundYellowButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Color.White) }
                Surface(shape = RoundedCornerShape(20.dp), color = WoodBrown, shadowElevation = 6.dp) {
                    Row(
                        Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.EmojiEvents, null, tint = Yellow, modifier = Modifier.size(28.dp))
                        Text(
                            "Ranking",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
                RoundYellowButton({ if (scores.isNotEmpty()) clearing = true }) {
                    Icon(Icons.Filled.DeleteSweep, "Limpar ranking", tint = Color.White)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GameCategory.entries.forEach { category ->
                    FilterChip(
                        selected = category == selected,
                        onClick = { selected = category },
                        label = {
                            Text(
                                "${category.emoji} ${category.title}",
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            selectedContainerColor = category.color,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = BoardCream,
                border = BorderStroke(4.dp, BoardBorder),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (scores.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Nenhuma pontuação salva ainda. Jogue uma partida!",
                            color = TextBrown,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(scores, key = { _, score -> score.id }) { index, score ->
                            ScoreItem(
                                position = index + 1,
                                score = score,
                                onEdit = { editing = score },
                                onDelete = { deleting = score }
                            )
                        }
                    }
                }
            }
        }
    }

    editing?.let { score ->
        RenameScoreDialog(
            currentName = score.playerName,
            onConfirm = { newName ->
                rankingViewModel.renameScore(score.id, newName)
                editing = null
            },
            onDismiss = { editing = null }
        )
    }
    deleting?.let { score ->
        ConfirmDeleteDialog(
            message = "Excluir este registro do ranking?",
            onConfirm = {
                rankingViewModel.deleteScore(score.id)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
    if (clearing) {
        ConfirmDeleteDialog(
            message = "Limpar todo o ranking desta categoria? Essa ação não pode ser desfeita.",
            onConfirm = {
                rankingViewModel.clearRanking(selected)
                clearing = false
            },
            onDismiss = { clearing = false }
        )
    }
}

private fun medalColor(position: Int): Color = when (position) {
    1 -> Color(0xFFFFD166)
    2 -> Color(0xFFD0D5DD)
    3 -> Color(0xFFE2A56F)
    else -> Color(0xFFEFE7FF)
}

@Composable
private fun ScoreItem(position: Int, score: ScoreUi, onEdit: () -> Unit, onDelete: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(36.dp).background(medalColor(position), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("$position", color = TextBrown, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    score.playerName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${formatTime(score.timeSeconds)}  •  ${score.attempts} tentativas",
                    fontSize = 13.sp,
                    color = Color(0xFF6B6478)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(3) { i ->
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (i < score.stars) Yellow else Color(0xFFE0DAD0),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        formatDate(score.createdAt),
                        fontSize = 12.sp,
                        color = Color(0xFF6B6478),
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Editar nome", tint = Color(0xFF4D9DE0)) }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "Excluir registro", tint = Color(0xFFD9534F)) }
        }
    }
}
