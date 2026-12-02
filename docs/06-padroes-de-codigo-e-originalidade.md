# 06 – Padrões de código e originalidade

Serve ao critério **Qualidade do Código** (25% na Avaliação I, **15% na Avaliação Final**): organização, padrões de projeto, comentários e documentação. Também trata da **originalidade**, que ambos os enunciados penalizam com zero em caso de cópia.

> Atualizado para o projeto real em Jetpack Compose (não Views/XML). Os itens de limpeza encontrados durante a revisão da Avaliação Final estão listados em [04 – Arquitetura](04-arquitetura-e-implementacao.md) §6 e no sprint de backend.

## 1. Convenções de código (Kotlin)

Seguir o [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html) e o guia de estilo do Android para Kotlin.

| Item | Regra |
|---|---|
| Nomes de classes | `PascalCase` (`GameViewModel`) |
| Funções e variáveis | `camelCase` (`onCardClicked`) |
| Constantes | `UPPER_SNAKE_CASE` (`EXTRA_MOVES`) |
| Recursos (`res/`) | `snake_case`: `bg_menu.jpg`, `happy_adventure.mp3`, `ic_launcher_foreground.xml` |
| Composables | `PascalCase` como qualquer função que retorna UI: `GameHeader`, `RankingScreen`; parâmetro de clique como `onXxx: () -> Unit` |
| Idioma do código | Identificadores em **inglês**; textos para o usuário em **português** (em `strings.xml`) |
| Idioma dos comentários | Português (o grupo escolhe uma língua e mantém) |
| Tamanho | Funções curtas (ideal < 30 linhas) e classes com uma responsabilidade |
| `val` × `var` | Preferir `val` e coleções imutáveis |
| Nulos | Evitar `!!`; usar `?.`, `?:` e `let` |
| Texto fixo | Proibido no código e nos layouts: sempre `@string/...` |
| Números "mágicos" | Extrair para constantes (`MISMATCH_DELAY_MS = 800`) |
| Formatação | `Code > Reformat Code` do Android Studio antes de cada commit |
| Imports | Sem imports não usados (`Code > Optimize Imports`) |

## 2. Padrões de projeto e princípios aplicados

| Padrão / princípio | Onde aparece |
|---|---|
| **MVVM** | Composables (View) ↔ `GameViewModel` ↔ `MemoryGame` (Model) |
| **Repository** *(novo)* | `ScoreRepository` isola o `ViewModel` dos detalhes do Room ([10](10-ranking-e-banco-de-dados.md)) |
| **Observer** | `StateFlow`/`Flow` notificam a interface sobre mudanças de estado e do banco |
| **Composição de funções** | Telas montadas a partir de componentes pequenos (`GameHeader`, `MemoryCard`) |
| **Callback (lambda)** | Componentes recebem `onClick`/`onBack`/`onRestart` e não conhecem o `ViewModel` diretamente |
| **Single Responsibility** | Cada classe/composable tem um motivo para mudar |
| **Separation of Concerns** | `ui`, `model` e `data` em pacotes distintos |
| **Função pura** *(a extrair)* | Cálculo de estrelas, hoje dentro de `VictoryScreen`, deveria virar uma função isolada e testável (ver [04](04-arquitetura-e-implementacao.md) §6) |

## 3. Comentários e documentação do código

- **KDoc** (`/** ... */`) em toda classe pública e nas funções não triviais. Explicar o **porquê** e o **contrato**, não repetir o óbvio.
- Comentário de arquivo no topo das classes principais, indicando a responsabilidade.
- Comentário de linha só onde a intenção não é evidente (ex.: por que existe o atraso de 800 ms).
- Sem código comentado "esquecido" e sem `TODO` sem dono.

Exemplo de padrão desejado:

```kotlin
/**
 * Regras do jogo da memória. Não depende de nada do Android,
 * o que permite testá-la com JUnit puro.
 *
 * @param images imagens da categoria escolhida; cada uma vira um par de cartas
 */
class MemoryGame(private val images: List<Int>) { /* ... */ }
```

## 4. Originalidade e citação de fontes

O enunciado diz que o código deve ser **original** e que cópias sem citação, ou de outros alunos, geram **penalidades severas, inclusive zero**.

### 4.1 Regras do grupo

1. Escrever o código do grupo. Consultar documentação e tutoriais para **aprender** é permitido; colar código pronto sem citar não é.
2. Se um trecho for adaptado de uma fonte (site, documentação, livro, IA, colega), **citar no comentário do código** e na tabela abaixo.
3. Nunca copiar código de projetos de outros alunos, atuais ou anteriores.
4. Bibliotecas oficiais do AndroidX/Material usadas como dependência **não** contam como cópia, mas devem constar na tabela de dependências.
5. Imagens, ícones, fontes e sons: usar apenas material próprio ou de licença livre, e registrar a licença.
6. Ferramentas de IA: se forem usadas para gerar ou revisar trechos, registrar isso, e o grupo deve ser capaz de **explicar cada linha** na apresentação.
7. Cada integrante deve conseguir explicar qualquer parte do código.

### 4.2 Formato de citação no código

```kotlin
// Fonte: https://developer.android.com/develop/ui/views/layout/recyclerview
// Adaptado de: exemplo de RecyclerView.Adapter (documentação oficial). Acesso em 18/09/2026.
```

### 4.3 Registro de referências e créditos (preencher ao longo do projeto)

| Nº | Trecho / arquivo | Fonte (URL, livro, pessoa, ferramenta) | O que foi aproveitado | Data de acesso |
|---|---|---|---|---|
| 1 | *(ex.: `CardAdapter.kt`)* | *(ex.: developer.android.com)* | *(ex.: estrutura básica do adapter, adaptada)* | *(preencher)* |
| — | — | — | — | — |

### 4.4 Dependências de terceiros

| Biblioteca | Versão | Licença | Uso |
|---|---|---|---|
| AndroidX Core/Activity/AppCompat | 1.15.0 / 1.10.1 / 1.7.0 | Apache 2.0 | Base da interface |
| Jetpack Compose (BOM) | 2026.06.01 | Apache 2.0 | Toda a interface |
| Material3 / Material Icons Extended | via BOM | Apache 2.0 | Componentes visuais e ícones |
| Lifecycle ViewModel Compose | 2.6.2 | Apache 2.0 | `GameViewModel` |
| Kotlin Coroutines | via Kotlin 2.0.21 | Apache 2.0 | Cronômetro e atrasos |
| **Room** *(novo)* | *(preencher ao adicionar)* | Apache 2.0 | Banco de dados do ranking ([10](10-ranking-e-banco-de-dados.md)) |
| JUnit 4 | 4.13.2 | EPL 1.0 | Testes |

### 4.5 Materiais visuais

| Recurso | Origem | Licença |
|---|---|---|
| Fotos das cartas (`drawable-nodpi/*.jpg`) | *(preencher: banco de imagens usado por categoria)* | *(preencher a licença de cada fonte)* |
| Arte de fundo (`bg_menu.jpg`, `bg_game.jpg`) | *(preencher)* | *(preencher)* |
| Música tema (`happy_adventure.mp3`) | *(preencher)* | *(preencher)* |
| Ícone do app | Criado pelo grupo | Própria |
| Ícones de interface (pausar, reiniciar, troféu, estrela) | Material Icons (Google) | Apache 2.0 |

> **Pendência real:** as imagens e a música já estão no projeto (`app/src/main/res/drawable-nodpi/` e `res/raw/happy_adventure.mp3`), mas a origem/licença de cada uma não está registrada em lugar nenhum. Preencher esta tabela antes da entrega — é exatamente o tipo de lacuna que o enunciado trata como originalidade não comprovada.

## 5. Fluxo de trabalho em grupo

| Tópico | Prática sugerida |
|---|---|
| Controle de versão | Git (repositório privado do grupo, ex.: GitHub) |
| Branches | `main` (estável) e `feature/<nome>` por tarefa |
| Mensagens de commit | Curtas e no imperativo: `Adiciona cálculo de estrelas` |
| Revisão | Todo Pull Request revisado por outro integrante antes do *merge* |
| Autoria | Manter o histórico do Git; ele comprova quem escreveu o quê |
| `.gitignore` | Incluir `build/`, `.gradle/`, `local.properties`, `.idea/` |

## 6. Checklist de qualidade de código (antes de cada entrega parcial)

- [ ] Sem avisos (*warnings*) do compilador nem do *Lint* que sejam relevantes.
- [ ] Sem textos fixos nas telas novas de ranking (usar `strings.xml` ou constantes).
- [ ] Sem código morto, sem `!!` desnecessário e sem `println` de depuração.
- [ ] `MemoryGame.kt` com `package` correto ([04](04-arquitetura-e-implementacao.md) §6).
- [ ] `CategoryCard.kt` removido ou justificado ([04](04-arquitetura-e-implementacao.md) §6).
- [ ] KDoc nas classes públicas, especialmente `ScoreEntity`, `ScoreDao` e `ScoreRepository`.
- [ ] Testes unitários passando (`MemoryGame` e `ScoreDao`).
- [ ] Todas as fontes externas citadas (§4.3), incluindo imagens e música (§4.5).
- [ ] Código formatado e imports otimizados.
