# Sprint – Frontend: telas do Ranking

> Pode ser dividida entre uma ou mais pessoas (ex.: uma pega a tela de Ranking, outra os diálogos e o ajuste da tela de Vitória).

## Contexto

Para a Avaliação Final, o app precisa de um banco de dados com CRUD completo. A gente decidiu resolver isso com um **ranking de tempo**: ao vencer uma partida, o jogador digita o nome e salva o resultado; uma tela nova mostra os melhores tempos por categoria, com opção de editar o nome ou excluir um registro.

Esta sprint é só de **telas (Compose)**. Quem está no [sprint de backend](sprint-backend-ranking.md) está cuidando do banco de dados (Room) e do `RankingViewModel` ao mesmo tempo — veja o contrato combinado em §2 abaixo para já montar a tela certa, sem precisar esperar o banco ficar pronto.

Documentação de referência (ler antes de começar):
- [`docs/10-ranking-e-banco-de-dados.md`](../10-ranking-e-banco-de-dados.md) — visão geral da funcionalidade
- [`docs/03-design-e-usabilidade.md`](../03-design-e-usabilidade.md) §4.5–§4.7 — wireframes das telas desta sprint

## 1. O que já existe no projeto (não mexer na lógica, só reaproveitar o estilo)

- `app/src/main/java/com/aleksandergustavo/jogo_da_memoria/ui/screens/VictoryScreen.kt` — tela que você vai alterar.
- `app/src/main/java/com/aleksandergustavo/jogo_da_memoria/ui/screens/CategoryScreen.kt` — já tem um ícone de estrela desenhado na arte (`bg_menu.jpg`) e um parâmetro `onStarClick` que hoje não vai a lugar nenhum. É a porta de entrada do Ranking.
- `app/src/main/java/com/aleksandergustavo/jogo_da_memoria/ui/theme/Color.kt` — paleta do app (`Purple`, `Blue`, `Green`, `Yellow`, `Orange`, `Brown`).
- `app/src/main/java/com/aleksandergustavo/jogo_da_memoria/model/GameCategory.kt` — enum com `title`, `color` e `emoji` de cada categoria; reaproveite essas cores nas abas do Ranking.
- `app/src/main/java/com/aleksandergustavo/jogo_da_memoria/navigation/AppNavigation.kt` — onde as telas são trocadas (`enum Screen`).

## 2. Contrato com o backend (`RankingViewModel`)

O backend vai entregar uma classe assim (pode já existir como *stub*/falsa quando você começar — confirme com quem está no backend):

```kotlin
data class ScoreUi(
    val id: Int,
    val playerName: String,
    val category: GameCategory,
    val attempts: Int,
    val timeSeconds: Int,
    val stars: Int,
    val createdAt: Long
)

class RankingViewModel(/* ... */) : ViewModel() {
    fun scoresOf(category: GameCategory): StateFlow<List<ScoreUi>>
    fun saveScore(name: String, category: GameCategory, attempts: Int, timeSeconds: Int, stars: Int)
    fun renameScore(id: Int, newName: String)
    fun deleteScore(id: Int)
    fun clearRanking(category: GameCategory? = null)
}
```

Monte suas telas contra essa interface. Se o Room ainda não estiver pronto, peça ao backend uma versão "falsa" (`FakeRankingViewModel`, lista em memória) para você conseguir testar a tela sem esperar.

## 3. Tarefas

### 3.1 Alterar `VictoryScreen.kt`

- [ ] Adicionar um `OutlinedTextField` com rótulo "Seu nome", abaixo dos textos de tentativas/tempo e acima dos botões existentes.
- [ ] Validação: se o campo estiver vazio (ou só espaços), mostrar `isError = true` e um texto de apoio "Digite seu nome para salvar". O botão de salvar fica desabilitado nesse caso.
- [ ] Adicionar um botão **"Salvar no ranking"** (estilo parecido com o botão "JOGAR NOVAMENTE" já existente).
- [ ] Ao tocar em salvar, chamar `rankingViewModel.saveScore(nome, category, attempts, timeSeconds, earnedStars)` (o `earnedStars` já é calculado nesta tela, reaproveitar a mesma variável).
- [ ] Depois de salvar: trocar o texto do botão para "Salvo ✓" e desabilitá-lo (não deixar salvar duas vezes o mesmo resultado). Mostrar uma confirmação curta (`Snackbar` ou um `Text` temporário — combine o estilo com o grupo).
- [ ] Os botões "Jogar novamente", "Escolher outra categoria" e "Voltar ao início" continuam exatamente como estão.

**Critério de pronto:** dá para vencer uma partida, digitar um nome, salvar, e tentar salvar de novo sem duplicar — e também tentar salvar sem nome e ver o erro.

### 3.2 Criar `RankingScreen.kt`

Novo arquivo em `ui/screens/RankingScreen.kt`.

- [ ] Receber `onBack: () -> Unit` e um `RankingViewModel` (via `viewModel()`, igual ao `GameScreen` já faz).
- [ ] Barra superior: botão de voltar (reaproveitar o estilo circular amarelo do `GameHeader`, se fizer sentido), título "Ranking", botão "Limpar ranking" à direita.
- [ ] Abas ou `FilterChip`s para as 3 categorias (usar `GameCategory.entries`, com a cor e o título de cada uma).
- [ ] Lista (`LazyColumn`) observando `rankingViewModel.scoresOf(categoriaSelecionada)`. Cada item mostra: posição (índice + 1), `playerName`, tempo formatado `mm:ss`, tentativas, estrelas (reaproveitar o mesmo ícone `Icons.Filled.Star` usado na `VictoryScreen`) e a data (formatar `createdAt`, que é um timestamp em milissegundos).
- [ ] Cada item tem dois ícones de ação: editar (abre o diálogo de renomear, §3.3) e excluir (abre o diálogo de confirmação, §3.4).
- [ ] Estado vazio: se a lista da categoria estiver vazia, mostrar um texto central "Nenhuma pontuação salva ainda. Jogue uma partida!" em vez de uma lista em branco.
- [ ] Botão "Limpar ranking" abre o diálogo de confirmação (§3.4) e, se confirmado, chama `clearRanking(categoriaSelecionada)`.

**Critério de pronto:** a tela mostra uma lista de pontuações de teste (ou do backend já pronto), filtra por categoria, e tem estado vazio funcionando.

### 3.3 Criar `RenameScoreDialog.kt`

Novo arquivo em `ui/components/RenameScoreDialog.kt`.

- [ ] `AlertDialog` do Material 3, com um campo de texto pré-preenchido com o nome atual.
- [ ] Mesma validação de nome vazio da tela de Vitória.
- [ ] Botões "Cancelar" e "Salvar". "Salvar" chama `rankingViewModel.renameScore(id, novoNome)` e fecha o diálogo.

### 3.4 Criar `ConfirmDeleteDialog.kt`

Novo arquivo em `ui/components/ConfirmDeleteDialog.kt`. Genérico o bastante para servir tanto para excluir um item quanto para "Limpar ranking" — recebe o texto da mensagem como parâmetro.

```kotlin
@Composable
fun ConfirmDeleteDialog(
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
)
```

- [ ] Mensagens sugeridas: "Excluir este registro do ranking?" / "Limpar todo o ranking desta categoria? Essa ação não pode ser desfeita."

### 3.5 Ligar a navegação

Em `AppNavigation.kt`:

- [ ] Adicionar `RANKING` ao `enum Screen`.
- [ ] Trocar `onStarClick = { isMuted = !isMuted }` *(conferir o nome exato do parâmetro que hoje está vazio)* por `onStarClick = { screen = Screen.RANKING }` na chamada de `CategoryScreen`.
- [ ] Adicionar o `when` para `Screen.RANKING -> RankingScreen(onBack = { screen = Screen.CATEGORY })`.
- [ ] Incluir `Screen.RANKING` no `BackHandler` (volta para `Screen.CATEGORY`).

**Critério de pronto:** da tela de Categoria, tocar na estrela abre o Ranking; o botão de voltar do Ranking volta para a Categoria.

## 4. O que NÃO é desta sprint

- Criar a entidade, o DAO ou o `AppDatabase` do Room — isso é do [sprint de backend](sprint-backend-ranking.md).
- Decidir a fórmula de estrelas — já existe em `VictoryScreen.kt`, só reaproveitar.

## 5. Como testar o que você fez

1. `Run ▶` no emulador ou aparelho.
2. Vencer uma partida → conferir o campo de nome, a validação de vazio, e o "Salvo ✓".
3. Categoria → tocar na estrela → conferir que o Ranking abre.
4. Testar editar e excluir um item (pode ser com dados falsos, se o backend ainda não estiver pronto).
5. Testar o estado vazio (ranking de uma categoria sem nenhum registro).

## 6. Estimativa

| Tarefa | Estimativa |
|---|---|
| 3.1 VictoryScreen | 2–3 h |
| 3.2 RankingScreen | 4–5 h |
| 3.3 + 3.4 Diálogos | 2 h |
| 3.5 Navegação | 30 min |
| Testes manuais | 1 h |
