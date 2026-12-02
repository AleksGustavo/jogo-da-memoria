# 03 – Design e usabilidade

> Esta versão descreve as telas como elas realmente existem no código (Jetpack Compose), e acrescenta as telas novas do ranking. A versão anterior deste documento descrevia um design em Views/XML que não chegou a ser construído — o grupo migrou para Compose já na Avaliação I.

## 1. Princípios de design

1. **Clareza:** uma ação principal por tela.
2. **Feedback imediato:** toque, acerto e erro têm resposta visual e, nos acertos, tátil (vibração).
3. **Identidade visual própria:** arte ilustrada (não ícones genéricos), com paisagem e placas de madeira na tela de categorias.
4. **Consistência:** Material 3 para os componentes (botões, diálogos), paleta própria (`ui/theme/Color.kt`) para o restante.

## 2. Mapa de telas

| Tela | Composable | Função |
|---|---|---|
| Splash | `SplashScreen` | Logo animado por ~1,1 s, abre direto na Home |
| Início | `HomeScreen` | Boas-vindas e estatísticas (3 categorias, 16 cartas, 8 pares); botão Jogar |
| Categoria | `CategoryScreen` | Arte ilustrada com 3 botões de categoria + ícone de som; a estrela abre o Ranking |
| Jogo | `GameScreen` | Tabuleiro, tentativas, cronômetro, pausar/reiniciar |
| Vitória | `VictoryScreen` | Resumo da partida, estrelas e, agora, salvar no ranking |
| **Ranking** *(nova)* | `RankingScreen` | Lista dos melhores tempos por categoria, editar/excluir |

## 3. Fluxo de navegação

```mermaid
flowchart LR
    SP[Splash] -->|~1.1s| H[Início]
    H -->|Jogar| C[Categoria]
    C -->|Frutas / Animais / Objetos| J[Jogo]
    C -->|ícone de estrela| RK[Ranking]
    C -->|ícone de som| C
    J -->|todos os pares| V[Vitória]
    J -->|voltar| C
    V -->|Salvar no ranking| V
    V -->|Jogar de novo| J
    V -->|Escolher outra categoria| C
    V -->|Voltar ao início| H
    RK -->|editar nome| RK
    RK -->|excluir / limpar| RK
    RK -->|voltar| C
```

A navegação é controlada por um `enum Screen` dentro de `AppNavigation.kt` (sem Jetpack Navigation/rotas), com `BackHandler` tratando o botão físico/gestual de voltar.

## 4. Telas em detalhe

### 4.1 Splash

Círculo com gradiente (roxo → azul), ícone de "psicologia" (cérebro), nome do app. Anima uma escala de 0,7 para 1,0 e navega sozinho após ~1,1 s.

### 4.2 Início (Home)

```
+----------------------------------+
|                                  |
|         (ícone cérebro)          |
|                                  |
|        Jogo da Memória           |
|  Teste sua memória e encontre    |
|      todos os pares!             |
|                                  |
|  +----------------------------+  |
|  | 3          24         8    |  |
|  | categ.    cartas    pares  |  |
|  +----------------------------+  |
|                                  |
|  +----------------------------+  |
|  |        ▶ JOGAR              |  |
|  +----------------------------+  |
|   3 categorias • 8 pares •       |
|        muita diversão            |
+----------------------------------+
```

### 4.3 Categoria

Tela ilustrada (arte `bg_menu.jpg`): paisagem com placa de madeira "Memory Game" e três botões ("Frutas", "Animais", "Objetos") desenhados na própria imagem. No canto superior direito, dois ícones também desenhados na arte: uma **estrela** e um **alto-falante**.

```
+----------------------------------+
|                      (★)  (🔊)   |
|        MEMORY GAME               |
|        Escolha o tema            |
|  +----------------------------+  |
|  |  🍎  Frutas                 |  |
|  +----------------------------+  |
|  |  🐵  Animais                |  |
|  +----------------------------+  |
|  |  🏐  Objetos                |  |
|  +----------------------------+  |
+----------------------------------+
```

Tecnicamente, o Composable sobrepõe áreas clicáveis invisíveis (`Hotspot`) nas coordenadas exatas de cada botão desenhado na imagem, recalculadas conforme o tamanho da tela. **A estrela já existe na arte e já tem um `onStarClick` no código — hoje sem destino.** Com o ranking, ela passa a abrir a `RankingScreen`.

### 4.4 Jogo

```
+----------------------------------+
| (←)      [img] Animais     (⟳)   |
|          Tentativas: 7           |
|----------------------------------|
|  +----------------------------+  |
|  |  ?? ?? ?? ??                |  |
|  |  ?? ?? ?? ??                |  |
|  |  ?? ?? ?? ??                |  |
|  |  ?? ?? ?? ??                |  |
|  |  Encontre os 8 pares!       |  |
|  |       Tempo: 00:42          |  |
|  +----------------------------+  |
|  +----------------------------+  |
|  |     ⏸ Pausar                |  |
|  +----------------------------+  |
+----------------------------------+
```

Tabuleiro fixo em 4 colunas (`LazyVerticalGrid`, `userScrollEnabled = false`), cartas com proporção 2:3. Botões circulares amarelos no cabeçalho (`GameHeader`) para voltar e reiniciar.

### 4.5 Vitória (alterada)

```
+----------------------------------+
|           🏆                     |
|          ★ ★ ★                   |
|         Parabéns!                |
| Você encontrou todos os pares!   |
|                                  |
|      Tentativas: 11              |
|      Tempo total: 01:05          |
|                                  |
|  Seu nome                        |
|  [________________________]     |
|  +----------------------------+  |
|  |   💾 Salvar no ranking       |  |
|  +----------------------------+  |
|  (mensagem: "Pontuação salva!")  |
|                                  |
|  [ Jogar novamente ]             |
|  [ Escolher outra categoria ]    |
|  [ Voltar ao início ]            |
+----------------------------------+
```

- Campo de nome com validação: vazio → borda/texto de erro "Digite seu nome para salvar" e botão desabilitado.
- Depois de salvar, o botão muda para "Salvo ✓" (desabilitado) e aparece uma confirmação curta, para não deixar salvar o mesmo resultado duas vezes.

### 4.6 Ranking (nova)

```
+----------------------------------+
| (←)  Ranking          🗑 Limpar  |
|  [ Frutas | Animais | Objetos ] |
|----------------------------------|
|  1º  Lucas      00:38  9  ★★★ ✎🗑|
|  2º  Marina     00:45 11  ★★★ ✎🗑|
|  3º  Pedro      00:52 13  ★★☆ ✎🗑|
|  ...                             |
|                                  |
|  (vazio: "Nenhuma pontuação      |
|   salva ainda. Jogue uma         |
|   partida!")                     |
+----------------------------------+
```

- Abas/chips por categoria (reaproveita as cores de `GameCategory`).
- Cada linha tem ícone de **editar** (✎) e **excluir** (🗑).
- Botão **"Limpar ranking"** no topo direito, com diálogo de confirmação.

### 4.7 Diálogos novos

| Diálogo | Quando aparece | Conteúdo |
|---|---|---|
| Renomear registro | Toque no ✎ de um item do ranking | Campo com o nome atual, validação de não-vazio, botões Cancelar/Salvar |
| Confirmar exclusão | Toque no 🗑 de um item, ou em "Limpar ranking" | Texto de confirmação ("Excluir este registro?" / "Limpar todo o ranking?"), botões Cancelar/Confirmar |

## 5. Identidade visual

### 5.1 Paleta (`ui/theme/Color.kt`)

| Nome | Valor | Uso |
|---|---|---|
| `Purple` | `#7357D5` | Destaques, gradiente da Home/Splash |
| `Blue` | `#4D9DE0` | Categoria Animais |
| `Green` | `#59C36A` | Categoria Frutas |
| `Yellow` | `#FFD166` | Troféu da Vitória |
| `Orange` | `#FF8C42` | Categoria Objetos |
| `Brown` | `#795548` | Botão de pausar |
| `Bg` | `#F8F7FF` | Fundo padrão |

As cores por categoria (`GameCategory.color`) já conectam cada tela de jogo e o cabeçalho ao tema escolhido — a tela de Ranking deve reaproveitar essas mesmas cores nas abas/chips, para manter consistência.

### 5.2 Cartas e imagens

Cada categoria usa 8 fotos próprias (`res/drawable-nodpi/*.jpg`), nunca repetidas entre categorias. Isso já evita o problema de direitos autorais de bancos de imagem de terceiros — mas vale confirmar a origem/licença de cada imagem e registrar em [06](06-padroes-de-codigo-e-originalidade.md) §4.5.

## 6. Experiência do usuário

### 6.1 Feedback já implementado

| Evento | Feedback |
|---|---|
| Par encontrado | Vibração curta (`HapticFeedbackType.LongPress`) |
| Fim da partida | Pequeno atraso (450 ms) antes de ir para a Vitória, para o jogador ver o último par |
| Pausar/retomar | Texto do botão alterna "Pausar"/"Retomar" |
| Música | Toca em loop; ícone de som alterna mudo/com som |

### 6.2 Feedback a implementar com o ranking (RNF08)

| Evento | Feedback esperado |
|---|---|
| Nome vazio ao tentar salvar | Campo com erro visível; botão "Salvar" desabilitado |
| Salvar com sucesso | Mensagem de confirmação + botão muda para "Salvo ✓" |
| Editar nome com sucesso | Diálogo fecha e a lista atualiza na hora |
| Excluir / limpar | Diálogo de confirmação sempre antes; some da lista após confirmar |
| Ranking vazio | Mensagem amigável, não uma tela em branco |

### 6.3 Adaptabilidade

- `GameScreen` já rola verticalmente (`verticalScroll`) para caber em telas pequenas.
- `CategoryScreen` recalcula as áreas clicáveis proporcionalmente ao tamanho real da tela (`BoxWithConstraints` + escala). A `RankingScreen` deve seguir o mesmo cuidado de testar em telas pequenas e grandes.
- Sem modo escuro dedicado ainda (tema único) — ficou fora do escopo desta entrega.
