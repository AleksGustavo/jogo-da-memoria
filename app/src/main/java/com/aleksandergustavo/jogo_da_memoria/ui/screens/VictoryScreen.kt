package com.aleksandergustavo.jogo_da_memoria.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.aleksandergustavo.jogo_da_memoria.model.GameCategory
import com.aleksandergustavo.jogo_da_memoria.ui.theme.Green
import com.aleksandergustavo.jogo_da_memoria.ui.theme.MemoryGameTheme
import com.aleksandergustavo.jogo_da_memoria.ui.theme.Yellow
import com.aleksandergustavo.jogo_da_memoria.util.formatTime
import kotlinx.coroutines.delay

@Composable
fun VictoryScreen(
    category: GameCategory,
    attempts: Int,
    timeSeconds: Int,
    onReplay: () -> Unit,
    onCategories: () -> Unit,
    onHome: () -> Unit,
    rankingViewModel: com.aleksandergustavo.jogo_da_memoria.ui.viewmodel.RankingViewModel = viewModel()
) {
    var start by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (start) 1f else .55f, spring(), label = "victory")
    LaunchedEffect(Unit) { start = true }
    val earnedStars = when {
        attempts <= 15 -> 3
        attempts <= 20 -> 2
        else -> 1
    }
    var name by rememberSaveable { mutableStateOf("") }
    var saved by rememberSaveable { mutableStateOf(false) }
    var showConfirmation by remember { mutableStateOf(false) }
    LaunchedEffect(showConfirmation) {
        if (showConfirmation) {
            delay(2500)
            showConfirmation = false
        }
    }
    var isSaving by rememberSaveable { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFFFFBDF), Color(0xFFF3EDFF))))
    ) {
        val minHeight = maxHeight
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .scale(scale)
                        .background(Yellow, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(52.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text("Parabéns!", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(6.dp))
                Text("Você encontrou todos os pares!", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Row {
                    repeat(3) { i ->
                        Icon(
                            Icons.Filled.Star,
                            contentDescription = null,
                            tint = if (i < earnedStars) Yellow else Color(0xFFE0DAD0),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Tentativas: $attempts", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text("Tempo: ${formatTime(timeSeconds)}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(18.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (!saved && it.length <= 20) name = it },
                    label = { Text("Seu nome") },
                    singleLine = true,
                    enabled = !saved,
                    isError = name.isBlank(),
                    supportingText = { if (name.isBlank()) Text("Digite seu nome para salvar") },
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        if (!saved && !isSaving && name.isNotBlank()) {
                            isSaving = true
                            saveError = null
                            rankingViewModel.saveScore(
                                name.trim(),
                                category,
                                attempts,
                                timeSeconds,
                                earnedStars
                            ) { result ->
                                isSaving = false

                                result.onSuccess {
                                    saved = true
                                    showConfirmation = true
                                }

                                result.onFailure { error ->
                                    saveError = error.message ?: "Não foi possivel salvar a pontuação."
                                }
                            }
                        }
                    },
                    enabled = !saved && name.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(18.dp)
                ) { Text(
                    when {
                        saved -> "Salvo"
                        isSaving -> "Salvando..."
                        else -> "Salvar no ranking"
                    }
                ) }
                AnimatedVisibility(showConfirmation) {
                    Text(
                        "Pontuação salva no ranking!",
                        color = Green,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                saveError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Spacer(Modifier.height(22.dp))
                Button(onClick = onReplay, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp)) { Text("JOGAR NOVAMENTE") }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = onCategories, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(18.dp)) { Text("ESCOLHER OUTRA CATEGORIA") }
                TextButton(onClick = onHome) { Text("VOLTAR AO INÍCIO") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VictoryPreview() { MemoryGameTheme { VictoryScreen(GameCategory.ANIMALS, 12, 75, {}, {}, {}) } }
