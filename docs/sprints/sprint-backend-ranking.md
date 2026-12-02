# Sprint – Backend: banco de dados e CRUD do Ranking

> Pode ser dividida entre uma ou mais pessoas (ex.: uma monta o Room, outra o `ViewModel` e a integração com a tela de Jogo).

## Contexto

Para a Avaliação Final, o app precisa de um banco de dados obrigatório, com as quatro operações de CRUD (Create, Read, Update, Delete), funcionando de verdade — "a simples apresentação das telas, sem funcionamento efetivo das operações de banco de dados, não será considerada implementação completa" (trecho do próprio enunciado). A gente decidiu implementar isso como um **ranking de tempo**: o jogador salva seu nome e resultado ao vencer, e pode consultar, editar e excluir depois.

Esta sprint é a parte de **dados** (Room): criar o banco, o CRUD, e entregar um `RankingViewModel` que a tela (sprint de frontend) consome. Documentação de referência (ler antes de começar):

- [`docs/10-ranking-e-banco-de-dados.md`](../10-ranking-e-banco-de-dados.md) — especificação completa da entidade, DAO e repositório
- [`docs/04-arquitetura-e-implementacao.md`](../04-arquitetura-e-implementacao.md) §6 — itens de limpeza de código encontrados no projeto, incluídos nesta sprint (§5 abaixo)

## 1. Contrato com o frontend

Quem está no [sprint de frontend](sprint-frontend-ranking.md) vai montar as telas contra esta interface. Combine com essa pessoa **antes de mudar a assinatura**, para não quebrar o trabalho dela.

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

class RankingViewModel(/* repository injetado */) : ViewModel() {
    fun scoresOf(category: GameCategory): StateFlow<List<ScoreUi>>
    fun saveScore(name: String, category: GameCategory, attempts: Int, timeSeconds: Int, stars: Int)
    fun renameScore(id: Int, newName: String)
    fun deleteScore(id: Int)
    fun clearRanking(category: GameCategory? = null)
}
```

**Dica de trabalho em paralelo:** assim que você tiver essa interface definida (mesmo sem implementação), avise a pessoa do frontend e, se possível, entregue uma versão falsa (`FakeRankingViewModel`, com uma lista em memória) para ela não precisar esperar o Room ficar pronto.

## 2. Configuração do projeto (fazer primeiro, antes do código)

### 2.1 Adicionar o Room

Em `gradle/libs.versions.toml`, dentro de `[versions]`:

```toml
room = "2.6.1"
ksp = "2.0.21-1.0.28"
```

> Confira no [site oficial do Room](https://developer.android.com/jetpack/androidx/releases/room) se há uma versão mais recente estável no momento em que você for implementar, e ajuste. O `ksp` precisa casar com a versão do Kotlin do projeto (hoje `2.0.21`).

Em `[libraries]`:

```toml
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }
```

Em `[plugins]`:

```toml
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

### 2.2 Aplicar o plugin KSP

Em `app/build.gradle.kts`, no bloco `plugins { }` do topo:

```kotlin
alias(libs.plugins.ksp)
```

E nas `dependencies { }`:

```kotlin
implementation(libs.androidx.room.runtime)
implementation(libs.androidx.room.ktx)
ksp(libs.androidx.room.compiler)
```

### 2.3 Testar a configuração

- [ ] Rodar **Sync Now** no Android Studio. Se der erro de versão incompatível entre AGP/Kotlin/KSP, ajuste a versão do `ksp` no `libs.versions.toml` (ver nota em 2.1).
- [ ] Rodar `./gradlew build` uma vez, mesmo sem nenhuma classe do Room ainda, só para confirmar que o plugin foi aplicado sem erro.

## 3. Tarefas de banco de dados

### 3.1 `ScoreEntity.kt`

Novo arquivo em `data/db/ScoreEntity.kt`.

```kotlin
@Entity(tableName = "scores")
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,
    val category: String,
    val attempts: Int,
    val timeSeconds: Int,
    val stars: Int,
    val createdAt: Long
)
```

### 3.2 `ScoreDao.kt`

Novo arquivo em `data/db/ScoreDao.kt`. Ver a tabela completa de operações em [10](../10-ranking-e-banco-de-dados.md) §3.2:

- [ ] `insert` (Create) — `@Insert`, retorna `Long`.
- [ ] `observeByCategory` (Read filtrado) — `@Query` com `WHERE category = :category ORDER BY timeSeconds ASC, attempts ASC`, retorno `Flow<List<ScoreEntity>>`.
- [ ] `observeAll` (Read geral) — mesma ordenação, sem o `WHERE`.
- [ ] `updateName` (Update) — `@Query("UPDATE scores SET playerName = :newName WHERE id = :id")`.
- [ ] `deleteById` (Delete individual) — `@Query("DELETE FROM scores WHERE id = :id")`.
- [ ] `deleteAll` (Delete em massa) — pode receber uma categoria opcional (para "limpar só esta categoria") ou apagar tudo; decidir com o frontend qual comportamento o botão "Limpar ranking" deve ter (sugestão: limpar só a categoria que está sendo visualizada).

### 3.3 `AppDatabase.kt`

Novo arquivo em `data/db/AppDatabase.kt`. `RoomDatabase` abstrata, versão 1, com um *singleton* (`getInstance(context)`) para não abrir mais de uma conexão.

### 3.4 `ScoreRepository.kt`

Novo arquivo em `data/ScoreRepository.kt`. Recebe o `ScoreDao` e expõe:

- [ ] `suspend fun save(name: String, category: GameCategory, attempts: Int, timeSeconds: Int, stars: Int)` — **valida aqui** que `name.isNotBlank()` antes de montar o `ScoreEntity` e chamar `dao.insert(...)` (RN08). Se o nome for inválido, decidir se a função lança exceção, retorna um `Boolean`, ou retorna um `Result` — e documentar a escolha em [10](../10-ranking-e-banco-de-dados.md) (ela ainda está em aberto, ver TU23 em [05](../05-plano-de-testes.md)).
- [ ] `fun scoresOf(category: GameCategory): Flow<List<ScoreEntity>>` — chama `dao.observeByCategory(category.name)`.
- [ ] `suspend fun rename(id: Int, newName: String)` — mesma validação de nome não-vazio.
- [ ] `suspend fun delete(id: Int)`.
- [ ] `suspend fun clear(category: GameCategory? = null)`.

### 3.5 `RankingViewModel.kt`

Novo arquivo em `ui/viewmodel/RankingViewModel.kt`. Implementa exatamente o contrato do §1, chamando o `ScoreRepository` e convertendo `ScoreEntity` ↔ `ScoreUi` (o `category: String` do banco vira `GameCategory` via `GameCategory.valueOf(...)`, e vice-versa).

- [ ] `saveScore(...)` dispara `viewModelScope.launch { repository.save(...) }`.
- [ ] `scoresOf(category)` expõe um `StateFlow` (converter o `Flow` do repositório com `.stateIn(viewModelScope, ...)`).
- [ ] Erros de validação (nome vazio) não devem travar o app — ver como a tela vai reagir a isso e alinhar com o frontend (ex.: um `StateFlow<String?>` de mensagem de erro, que a tela observa e limpa depois de mostrar).

### 3.6 Reaproveitar o cálculo de estrelas

Hoje, o cálculo de estrelas está hardcoded dentro de `VictoryScreen.kt`:

```kotlin
val earnedStars = when {
    attempts <= 15 -> 3
    attempts <= 20 -> 2
    else -> 1
}
```

- [ ] Extrair essa lógica para uma função isolada e testável, por exemplo `fun starsFor(attempts: Int): Int` em `model/MemoryGame.kt` (depois de corrigido o pacote, ver §5) ou em um novo arquivo `model/StarRating.kt`.
- [ ] Usar essa função tanto na `VictoryScreen` (exibição) quanto no `RankingViewModel.saveScore(...)` (quando o frontend não repassar o valor já calculado — combine qual lado calcula, para não haver duas fórmulas divergentes).

## 4. Integração com o jogo existente

- [ ] Nenhuma mudança é necessária em `MemoryGame.kt` nem em `GameViewModel.kt` além da extração do cálculo de estrelas (§3.6) — o ranking é alimentado pelos valores que a `VictoryScreen` já recebe (`attempts`, `timeSeconds`).
- [ ] Testar que iniciar e terminar partidas repetidas vezes não deixa conexões do Room abertas nem vaza memória (o `AppDatabase` singleton já evita isso, mas vale conferir no Logcat).

## 5. Itens de limpeza de código (aproveitar a sprint para arrumar)

Encontrados durante a revisão da documentação — ver [04](../04-arquitetura-e-implementacao.md) §6:

- [ ] `model/MemoryGame.kt` não declara `package`, embora esteja fisicamente na pasta `model/`. Adicionar `package com.aleksandergustavo.jogo_da_memoria.model` no topo do arquivo e corrigir o `import MemoryGame` em `GameViewModel.kt` para `import com.aleksandergustavo.jogo_da_memoria.model.MemoryGame`.
- [ ] `ui/components/CategoryCard.kt` não é usado em lugar nenhum (a tela de Categoria usa a arte com hotspots). Remover o arquivo, ou deixar um comentário explicando por que ele continua no projeto.
- [ ] Avaliar se `model/MemoryCardUi.kt` e `FakeGameData.cards()` ainda são necessários (parecem ser de uma versão anterior do tabuleiro). Se não forem usados por nada além de testes/preview, documentar isso ou remover.

## 6. Testes

Ver [05 – Plano de testes](../05-plano-de-testes.md) §2.3 (TU16–TU23) para os testes unitários do DAO/repositório com Room em memória (`Room.inMemoryDatabaseBuilder`). Adicionar a dependência de teste:

```toml
androidx-room-testing = { group = "androidx.room", name = "room-testing", version.ref = "room" }
```

```kotlin
testImplementation(libs.androidx.room.testing)
```

## 7. Critério de pronto

- [ ] Salvar, consultar, editar e excluir funcionam de ponta a ponta (testados manualmente, não só os testes unitários).
- [ ] **Fechar o app de verdade (não só minimizar) e reabrir — o ranking continua lá.** Este é o teste que prova que o banco de dados está funcionando (TM18 em [05](../05-plano-de-testes.md)).
- [ ] Nome vazio nunca chega a virar um registro salvo.
- [ ] Os itens de limpeza do §5 resolvidos.

## 8. Estimativa

| Tarefa | Estimativa |
|---|---|
| 2. Configurar Room/KSP | 1–2 h |
| 3.1–3.4 Entidade, DAO, Database, Repository | 3–4 h |
| 3.5 RankingViewModel | 2 h |
| 3.6 Extrair cálculo de estrelas | 1 h |
| 5. Limpeza de código | 1 h |
| 6. Testes unitários | 2–3 h |
