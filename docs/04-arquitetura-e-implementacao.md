# 04 – Arquitetura e implementação

> Reescrito para refletir o projeto real. A versão anterior descrevia uma arquitetura em Views/XML com `RecyclerView` e `SharedPreferences` que não chegou a ser construída: o grupo foi direto para Jetpack Compose. Esta versão documenta o que existe hoje e o que a Avaliação Final acrescenta (banco de dados).

## 1. Visão geral técnica

| Item | Realidade do projeto |
|---|---|
| Linguagem | Kotlin |
| UI | **Jetpack Compose** (`setContent { }`), não Views/XML |
| Arquitetura | `ViewModel` (`GameViewModel`) + classe de domínio pura (`MemoryGame`); navegação por estado (`enum Screen`), sem Jetpack Navigation |
| SDK | `compileSdk 36`, `minSdk 24`, `targetSdk 35` |
| Assíncrono | Corrotinas (`viewModelScope`) para cronômetro e atraso de comparação |
| Estado observável | `StateFlow` (não `LiveData`) |
| Persistência atual | **Nenhuma** — nada sobrevive ao fechar o app |
| Persistência nova (Avaliação Final) | **Room** (SQLite) — ver [10](10-ranking-e-banco-de-dados.md) |
| Bibliotecas | AndroidX Core/Activity/AppCompat, Material3, Compose BOM, `lifecycle-viewmodel-compose` |
| Pacote (namespace) | `com.aleksandergustavo.jogo_da_memoria` |
| Permissões | Nenhuma |

## 2. Organização do código (real)

```
app/src/main/java/com/aleksandergustavo/jogo_da_memoria/
├── MainActivity.kt              activity única; só chama AppNavigation()
├── navigation/
│   └── AppNavigation.kt         enum Screen + troca de tela + música tema
├── model/
│   ├── Card.kt                  carta usada por MemoryGame (id, imageResId, isFlipped, isMatched)
│   ├── GameCategory.kt          enum: FRUITS, ANIMALS, OBJECTS (título, cor, emoji)
│   ├── MemoryCardUi.kt          modelo alternativo de carta (não usado por GameScreen — ver §7)
│   └── MemoryGame.kt            regras do jogo — ⚠ sem "package", fica no pacote padrão (ver §7)
├── data/
│   └── FakeGameData.kt          nomes/imagens por categoria, usado pelo GameHeader (thumbnail)
├── ui/
│   ├── components/
│   │   ├── CategoryCard.kt      não usado (ver §7)
│   │   ├── GameHeader.kt        cabeçalho da tela de Jogo (voltar, categoria, tentativas, reiniciar)
│   │   └── MemoryCard.kt        carta visual (vira com animação)
│   ├── screens/
│   │   ├── SplashScreen.kt
│   │   ├── HomeScreen.kt
│   │   ├── CategoryScreen.kt    arte com hotspots clicáveis
│   │   ├── GameScreen.kt
│   │   └── VictoryScreen.kt
│   ├── theme/                   Color.kt, Theme.kt, Type.kt
│   └── viewmodel/
│       └── GameViewModel.kt     estado da partida + cronômetro
```

**Pastas novas da Avaliação Final** (ver [10](10-ranking-e-banco-de-dados.md) para o detalhamento completo):

```
├── data/
│   └── db/
│       ├── ScoreEntity.kt       @Entity da tabela "scores"
│       ├── ScoreDao.kt          @Dao: insert, observeByCategory, updateName, deleteById, deleteAll
│       └── AppDatabase.kt       @Database, singleton
│   └── ScoreRepository.kt       expõe Flow<List<ScoreEntity>> e funções suspend para o ViewModel
├── ui/
│   ├── screens/
│   │   └── RankingScreen.kt     nova tela
│   ├── components/
│   │   ├── RenameScoreDialog.kt     novo
│   │   └── ConfirmDeleteDialog.kt   novo
│   └── viewmodel/
│       └── RankingViewModel.kt  (ou funções novas dentro do GameViewModel — ver sprint de backend)
```

### 2.1 Diagrama de classes (estado atual + ranking)

```mermaid
classDiagram
    class MemoryGame {
        -cards: List~Card~
        -indexOfSingleSelectedCard: Int?
        +isTouchBlocked: Boolean
        +isGameOver: Boolean
        +attempts: Int
        +chooseCard(index)
        +resolveTurn()
    }
    class Card {
        +id: Int
        +imageResId: Int
        +isFlipped: Boolean
        +isMatched: Boolean
    }
    class GameCategory {
        <<enumeration>>
        FRUITS
        ANIMALS
        OBJECTS
    }
    class GameViewModel {
        +cards: StateFlow
        +attempts: StateFlow
        +timeSeconds: StateFlow
        +isPaused: StateFlow
        +isGameOver: StateFlow
        +onCardClicked(index)
        +toggleTimer()
        +restartGame(category)
    }
    class ScoreEntity {
        +id: Int
        +playerName: String
        +category: String
        +attempts: Int
        +timeSeconds: Int
        +stars: Int
        +createdAt: Long
    }
    class ScoreDao {
        +insert(score) Long
        +observeByCategory(category) Flow
        +updateName(id, newName)
        +deleteById(id)
        +deleteAll()
    }
    class ScoreRepository {
        +save(...) 
        +scoresOf(category) Flow
        +rename(id, name)
        +delete(id)
        +clear()
    }
    GameViewModel --> MemoryGame
    MemoryGame o-- Card
    GameViewModel --> GameCategory
    ScoreRepository --> ScoreDao
    ScoreDao --> ScoreEntity
```

### 2.2 Estados de uma carta

```mermaid
stateDiagram-v2
    [*] --> HIDDEN
    HIDDEN --> REVEALED: chooseCard (jogo não bloqueado)
    REVEALED --> MATCHED: segunda carta forma par
    REVEALED --> HIDDEN: resolveTurn (não formou par)
    MATCHED --> [*]
```

## 3. Lógica do jogo (`MemoryGame`, já implementada)

### 3.1 Criação do tabuleiro

`setupGame()` duplica a lista de imagens da categoria (`images + images`), embaralha (`shuffled()`) e cria um `Card` por posição.

### 3.2 Virar carta (`chooseCard(index)`)

```
se isTouchBlocked, ou a carta já está isFlipped/isMatched  → ignora
se não há 1ª carta escolhida:
    marca isFlipped = true; guarda o índice
senão:
    marca isFlipped = true; attempts++; isTouchBlocked = true
    checkForMatch(índice1, índice2)
```

`checkForMatch` compara `imageResId`: se igual, marca `isMatched` nas duas e libera o toque na hora; se diferente, o jogo fica bloqueado até o `GameViewModel` chamar `resolveTurn()` após um atraso.

### 3.3 Cronômetro e pausa (`GameViewModel`)

- `startTime()` lança uma corrotina em `viewModelScope` que incrementa `timeSeconds` a cada 1 s.
- `toggleTimer()` alterna entre `startTime()` e `stopTimer()` (que cancela o `Job` e marca `isPaused = true`).
- O cronômetro começa (de novo) a cada toque em carta (`onCardClicked` chama `startTime()`), o que faz sentido para o fluxo atual, mas é algo a revisar se o grupo quiser um comportamento "só inicia na 1ª carta da partida" mais estrito.

### 3.4 Cálculo de estrelas

Hoje vive dentro de `VictoryScreen.kt` (não é uma função separada e testável):

```kotlin
val earnedStars = when {
    attempts <= 15 -> 3
    attempts <= 20 -> 2
    else -> 1
}
```

Ao implementar o ranking, este cálculo deve ser **reaproveitado** (não duplicado) para preencher `ScoreEntity.stars` — ver tarefa específica no sprint de backend.

## 4. Recursos do Android SDK utilizados

| Recurso | Onde é usado |
|---|---|
| Jetpack Compose (`setContent`) | Toda a interface |
| `ViewModel` + `StateFlow` | Estado da partida (`GameViewModel`) |
| Corrotinas (`viewModelScope`, `delay`) | Cronômetro, atraso de comparação de cartas |
| `MediaPlayer` | Música tema em loop (`AppNavigation`) |
| `LocalHapticFeedback` | Vibração ao formar par |
| `BackHandler` | Botão/gesto de voltar do sistema |
| `LazyVerticalGrid` | Tabuleiro de cartas |
| `BoxWithConstraints` | Hotspots proporcionais na tela de Categoria |
| **Room** *(novo)* | Banco de dados local do ranking |
| **KSP** *(novo)* | Processamento de anotações do Room em tempo de compilação |

### 4.1 O que a Avaliação Final exige e ainda falta

| Exigência do enunciado | Situação |
|---|---|
| Banco de dados obrigatório | **Faltando** — nenhuma dependência de persistência no projeto hoje |
| CRUD completo (Create/Read/Update/Delete) | **Faltando** — nenhuma operação de dados existe |
| Validação de dados obrigatórios | **Faltando** — nenhuma tela tem campo de formulário hoje |
| Mensagens de confirmação/erro/feedback visual | **Parcial** — só o feedback de jogo (vibração) existe; nada de diálogos ou mensagens de sucesso/erro |
| Persistência após fechar/reabrir o app | **Faltando** — hoje tudo é perdido ao fechar o app |

Tudo isso é coberto pela funcionalidade de ranking — ver [10 – Ranking e banco de dados](10-ranking-e-banco-de-dados.md), e dividido em tarefas nos sprints de frontend e backend.

## 5. Decisões técnicas registradas

| Nº | Decisão | Motivo |
|---|---|---|
| D1 | Jetpack Compose (não Views/XML, como planejado na Avaliação I) | Migração feita pelo grupo durante a implementação; documentação agora corrigida para refletir isso |
| D2 | `StateFlow` (não `LiveData`) | Já é a recomendação atual do Android para Compose |
| D3 | Navegação por `enum Screen` (não Jetpack Navigation) | Simples o bastante para 5–6 telas; sem necessidade de back stack complexo |
| D4 | **Room para o banco de dados (não Firebase)** | Mantém o app 100% offline; ver comparação completa em [10](10-ranking-e-banco-de-dados.md) §2 |
| D5 | Ranking como única funcionalidade de CRUD (não uma tela de cadastro genérica à parte) | CRUD nasce de uma necessidade real do app, não de um requisito artificial |
| D6 | Estrelas calculadas uma única vez e reaproveitadas no ranking | Evita duas fórmulas divergentes (víria uma inconsistência jogo vs. ranking) |

## 6. Itens de qualidade de código identificados (para corrigir durante o sprint)

| Item | Onde | Observação |
|---|---|---|
| `MemoryGame.kt` está fisicamente em `model/`, mas **não declara `package`** | `model/MemoryGame.kt` | Compila (import feito como `import MemoryGame`, pacote padrão), mas quebra a convenção Kotlin de pacote = pasta. Ajustar para `package com.aleksandergustavo.jogo_da_memoria.model` e corrigir o import em `GameViewModel.kt` |
| `CategoryCard.kt` não é usado em lugar nenhum | `ui/components/CategoryCard.kt` | Resquício de uma versão anterior da tela de Categoria (hoje usa arte com hotspots). Remover, ou documentar por que foi mantido |
| `MemoryCardUi.kt` e `FakeGameData.cards()` não são usados pelo fluxo real do jogo | `model/MemoryCardUi.kt`, `data/FakeGameData.kt` | `GameScreen` usa `Card`/`MemoryGame`, não `MemoryCardUi`. `FakeGameData.cards()` parece ter sido a primeira versão do tabuleiro, hoje só `FakeGameData.thumbnail()` é usado (pelo `GameHeader`). Avaliar se vale remover o que sobrou |
| Cálculo de estrelas duplicável | `VictoryScreen.kt` | Ver D6 acima — extrair para uma função reaproveitada pelo ranking |

Nenhum destes é um defeito que impede o funcionamento do app, mas pesam no critério **Qualidade do Código (15%)** da Avaliação Final. Ficaram como tarefas no sprint de backend (ver `docs/sprints/sprint-backend-ranking.md`).

## 7. Como compilar e executar

1. Abrir a pasta do projeto no Android Studio e aguardar o *Gradle Sync*.
2. Selecionar um emulador (API 24+) ou um aparelho com depuração USB.
3. Executar `Run > Run 'app'`.
4. Após adicionar o Room: `./gradlew build` deve continuar passando (o KSP roda durante o build; qualquer erro de anotação aparece ali).
