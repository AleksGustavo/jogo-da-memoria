# 10 – Ranking local e banco de dados

Especificação da funcionalidade nova pedida na **Avaliação Final**: banco de dados obrigatório + as quatro operações CRUD. A escolha do grupo foi resolver os dois ao mesmo tempo com um **ranking de tempo por jogador**.

## 1. Ideia

Ao terminar uma partida, o jogador digita seu nome e salva o resultado (tempo, tentativas, categoria) em um ranking guardado no aparelho. Uma tela nova lista os melhores tempos, por categoria, e permite **editar o nome** de um registro ou **excluir** registros — cobrindo Create, Read, Update e Delete dentro de uma única funcionalidade coesa, sem inventar uma tela de cadastro genérica e deslocada do restante do app.

> **"Particular para cada usuário"** aqui significa: cada registro do ranking tem o nome que a pessoa digitou na hora — várias pessoas podem jogar no mesmo aparelho e aparecer separadas no ranking pelo nome. Não é um sistema de contas/login (e-mail, senha), o que manteria o app preso a uma identidade só, exigiria autenticação e fugiria do estilo 100% offline que o grupo já construiu (música local, zero permissões, zero tela de login). Se no futuro vocês quiserem ranking compartilhado entre aparelhos, aí sim entra Firebase — ver §7.

## 2. Tecnologia escolhida: Room (SQLite)

O enunciado permite SQLite, Room, Firebase Realtime Database, Cloud Firestore "ou outra solução compatível", e recomenda Firebase. O grupo optou por **Room** pelos motivos abaixo — registrar isso na documentação final conforme pedido ("identificação da tecnologia de banco de dados utilizada").

| Critério | Room (escolhido) | Firebase |
|---|---|---|
| Internet necessária | Não | Sim (ou cache offline a configurar) |
| Conta de desenvolvedor / projeto externo | Não | Sim (console Firebase, `google-services.json`) |
| Combina com o app atual | Sim — já é 100% offline, sem permissões | Quebraria essa característica |
| Esforço de configuração para o prazo que resta | Baixo | Médio/alto |
| Atende "banco de dados obrigatório" e CRUD | Sim, integralmente | Sim |

Room é a camada "oficial" do Android sobre SQLite: menos código do que SQLite puro, e o enunciado o cita nominalmente como opção válida.

## 3. Modelo de dados

### 3.1 Entidade `ScoreEntity`

Tabela `scores`.

| Campo | Tipo | Observação |
|---|---|---|
| `id` | `Int` | Chave primária, autogerada |
| `playerName` | `String` | Nome digitado pelo jogador (1 a 20 caracteres, nunca vazio) |
| `category` | `String` | Nome do enum `GameCategory` (`FRUITS`, `ANIMALS`, `OBJECTS`) |
| `attempts` | `Int` | Tentativas da partida (vem de `GameViewModel.attempts`) |
| `timeSeconds` | `Int` | Tempo total em segundos (vem de `GameViewModel.timeSeconds`) |
| `stars` | `Int` | 1 a 3, mesmo cálculo já usado em `VictoryScreen` |
| `createdAt` | `Long` | `System.currentTimeMillis()`, para mostrar a data e como critério de desempate |

### 3.2 DAO `ScoreDao`

| Operação CRUD | Método | Retorno |
|---|---|---|
| Create | `insert(score: ScoreEntity)` | `Long` (id gerado) |
| Read | `observeByCategory(category: String)` | `Flow<List<ScoreEntity>>`, ordenado por `timeSeconds ASC, attempts ASC` |
| Read | `observeAll()` | `Flow<List<ScoreEntity>>`, todas as categorias |
| Update | `updateName(id: Int, newName: String)` | — |
| Delete | `deleteById(id: Int)` | — |
| Delete | `deleteAll()` | — ("Limpar ranking") |

### 3.3 `AppDatabase`

`RoomDatabase` abstrata com a entidade `ScoreEntity` e o `ScoreDao`, versão 1, instanciada como *singleton* (`AppDatabase.getInstance(context)`), para existir uma única conexão aberta no app.

### 3.4 `ScoreRepository`

Camada entre o banco e o `ViewModel`, no mesmo espírito do `ScoreRepository` já previsto no documento [04](04-arquitetura-e-implementacao.md) — só que agora com Room no lugar de `SharedPreferences`. Expõe funções `suspend` para escrita e `Flow` para leitura, assim a tela se atualiza sozinha quando um registro muda.

### 3.5 Contrato entre frontend e backend (`RankingViewModel`)

Este é o contrato que as duas sprints (frontend e backend) combinam entre si **antes** de começar, para trabalharem em paralelo sem travar um no outro. O frontend pode construir a tela contra uma implementação falsa (`fake`) deste `ViewModel` enquanto o backend termina o Room de verdade — no final, troca-se uma pela outra sem mudar a tela.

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
    // Read — já filtrado e ordenado por tempo (RN07)
    fun scoresOf(category: GameCategory): StateFlow<List<ScoreUi>>

    // Create — valida nome não-vazio (RN08) antes de chamar o repositório
    fun saveScore(name: String, category: GameCategory, attempts: Int, timeSeconds: Int, stars: Int)

    // Update
    fun renameScore(id: Int, newName: String)

    // Delete — individual ou em massa
    fun deleteScore(id: Int)
    fun clearRanking(category: GameCategory? = null) // null = limpa tudo
}
```

Qualquer um dos dois lados que mudar essa assinatura **avisa o outro antes**, para não quebrar a integração na hora de juntar o trabalho.

## 4. Telas novas ou alteradas

### 4.1 `VictoryScreen` (alterada)

Hoje mostra tentativas, tempo e estrelas. Passa a ganhar:

- Um campo de texto **"Seu nome"**.
- Um botão **"Salvar no ranking"**.
- **Validação:** campo vazio → o campo mostra erro ("Digite seu nome para salvar") e o botão fica desabilitado. Sem isso, nenhuma chamada ao banco acontece.
- **Feedback:** ao salvar com sucesso, uma mensagem curta confirma ("Pontuação salva!") e o botão muda para um estado "Salvo ✓", para não gerar registros duplicados da mesma partida.

### 4.2 `RankingScreen` (nova)

- Abas ou chips para filtrar por categoria (Frutas, Animais, Objetos, Todas).
- Lista (`LazyColumn`) com: posição, nome, tempo (`mm:ss`), tentativas, estrelas e data.
- Cada item tem um ícone de **editar** (abre diálogo para renomear) e um de **excluir** (abre diálogo de confirmação).
- Botão **"Limpar ranking"** no topo, com diálogo de confirmação antes de apagar tudo.
- **Estado vazio:** "Nenhuma pontuação salva ainda. Jogue uma partida!"

### 4.3 Diálogos novos (componentes reutilizáveis)

- `RenameScoreDialog`: campo de texto com o nome atual, mesma validação de não-vazio, botões Cancelar/Salvar.
- `ConfirmDeleteDialog`: diálogo genérico de confirmação, reaproveitado tanto para excluir um registro quanto para "Limpar ranking".

### 4.4 Entrada para a tela de Ranking

A arte de fundo da tela de categorias (`bg_menu.jpg`) **já tem uma estrela desenhada** no canto superior direito, e o código de `CategoryScreen` já define uma área clicável sobre ela (`StarArea`) com um parâmetro `onStarClick`. Hoje esse clique não vai a lugar nenhum (`AppNavigation` passa `{}`). Ele é o ponto de entrada natural para o Ranking — **não é preciso desenhar nada novo, só conectar a navegação.**

## 5. Fluxo de navegação atualizado

```mermaid
flowchart LR
    SP[Splash] --> H[Home]
    H --> C[Category]
    C -->|toca em Frutas/Animais/Objetos| G[Game]
    C -->|toca na estrela| RK[Ranking]
    G -->|todos os pares| V[Victory]
    V -->|Salvar no ranking| V
    V -->|Jogar de novo| G
    V -->|Escolher categoria| C
    V -->|Voltar ao início| H
    RK -->|editar nome| RK
    RK -->|excluir / limpar| RK
    RK -->|voltar| C
```

## 6. Mapeamento para os critérios da Avaliação Final

| Critério (peso) | Como esta funcionalidade atende |
|---|---|
| Integração com Banco de Dados (35%) | Room configurado, CRUD completo (§3.2), dados persistem após fechar o app |
| Funcionalidade Geral (20%) | Navegação nova (estrela → Ranking) funcionando de ponta a ponta |
| Interface e Usabilidade (20%) | Campo de nome, mensagens de erro e confirmação, diálogos de exclusão ([03](03-design-e-usabilidade.md) §4.6–§4.7) |
| Qualidade do Código (15%) | `ScoreRepository` isola o Room do `ViewModel` ([04](04-arquitetura-e-implementacao.md)); ver também a limpeza de código listada no sprint de backend |
| Documentação (10%) | Este documento + capturas de tela do ranking |

## 7. Fora do escopo desta entrega

- Login/contas de usuário — contradiria o estilo offline do app e não foi pedido.
- Sincronizar o ranking entre aparelhos diferentes (exigiria Firebase e internet — ver comparação em §2). Fica registrado como evolução futura, não como pendência desta entrega.
- Paginação da lista do ranking (não é necessária na escala de um app de uso pessoal/grupo).
