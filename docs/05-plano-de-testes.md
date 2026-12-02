# 05 – Plano de testes

O critério **Integração com Banco de Dados (35%)** e o critério **Funcionalidade Geral (20%)** da Avaliação Final exigem que o CRUD funcione de verdade, não só apareça na tela. Este plano garante e comprova isso.

> Atualizado para o app real (Compose, categorias fixas de 8 pares) e para os testes novos do ranking/CRUD.

## 1. Estratégia

| Nível | O que testa | Ferramenta | Quando |
|---|---|---|---|
| Unitário | Regras do jogo (`MemoryGame`), estrelas, DAO do Room | JUnit 4 + `kotlinx-coroutines-test` + `room-testing` | A cada mudança na lógica |
| Instrumentado (opcional) | Fluxo de telas (Categoria → Jogo → Vitória → Ranking) | Espresso/Compose Test | Antes da entrega |
| Manual | Aparência, animações, rotação, persistência real no aparelho | Roteiro da seção 3 | Antes da entrega |

## 2. Testes unitários planejados

### 2.1 `MemoryGame` (já implementável hoje)

| ID | Cenário | Resultado esperado |
|---|---|---|
| TU01 | Criar jogo com 8 imagens | 16 cartas; cada imagem aparece 2 vezes |
| TU02 | Criar dois jogos seguidos | Ordem das cartas difere |
| TU03 | Virar 1ª carta | `isFlipped = true`; `attempts` continua 0 |
| TU04 | Virar 2ª carta igual | Ambas `isMatched`; `attempts = 1` |
| TU05 | Virar 2ª carta diferente | `isTouchBlocked = true`; `attempts = 1` |
| TU06 | Virar carta durante o bloqueio | Ignorado; nada muda |
| TU07 | `resolveTurn()` após erro | Cartas não combinadas voltam a `isFlipped = false`; `isTouchBlocked = false` |
| TU08 | Virar a mesma carta duas vezes | 2º toque ignorado |
| TU09 | Virar carta já `isMatched` | Ignorado |
| TU10 | Encontrar o último par | `isGameOver = true` |

### 2.2 Cálculo de estrelas (após extrair de `VictoryScreen` — ver [04](04-arquitetura-e-implementacao.md) §6)

| ID | Tentativas | Esperado |
|---|---|---|
| TU11 | 8 | 3★ |
| TU12 | 15 (limite) | 3★ |
| TU13 | 16 | 2★ |
| TU14 | 20 (limite) | 2★ |
| TU15 | 21 | 1★ |

### 2.3 `ScoreDao` / `ScoreRepository` (novo — Room)

Usar banco Room em memória (`Room.inMemoryDatabaseBuilder`) para os testes, conforme descrito em [10](10-ranking-e-banco-de-dados.md).

| ID | Cenário | Resultado esperado |
|---|---|---|
| TU16 | Inserir um resultado | `observeByCategory` emite uma lista com 1 item |
| TU17 | Inserir dois resultados na mesma categoria, tempos diferentes | Lista ordenada por tempo crescente |
| TU18 | Inserir resultados de categorias diferentes | `observeByCategory("FRUITS")` não traz resultados de `ANIMALS` |
| TU19 | Empate no tempo | Desempate por menos tentativas (RN07) |
| TU20 | `updateName(id, "Novo Nome")` | O registro passa a ter o novo nome; os demais campos não mudam |
| TU21 | `deleteById(id)` | O registro some da lista; os demais continuam |
| TU22 | `deleteAll()` | Lista fica vazia |
| TU23 | Inserir nome com espaços em branco (`"   "`) | Repositório rejeita antes de chegar ao DAO (RN08), ou o DAO nunca recebe essa chamada — decidir no sprint de backend e documentar aqui qual caminho foi escolhido |

## 3. Casos de teste manuais

Marcar **OK/Falhou** e anotar o aparelho (ou emulador) usado.

### 3.1 Jogo (já existente)

| ID | Requisito | Passos | Resultado esperado | Status |
|---|---|---|---|---|
| TM01 | RF01 | Abrir o app, tocar em Jogar, escolher Frutas | Tabuleiro 4×4 com frutas | ☐ |
| TM02 | RF02 | Jogar, voltar, jogar de novo na mesma categoria | Posições das cartas diferentes | ☐ |
| TM03 | RF03, RF04 | Virar duas cartas iguais, depois duas diferentes | Iguais ficam reveladas e vibram; diferentes voltam sozinhas | ☐ |
| TM04 | RF06, RF07 | Jogar uma partida inteira | Tentativas e cronômetro corretos ao final | ☐ |
| TM05 | RF08 | Tocar em Pausar/Retomar | Tempo para e volta a contar | ☐ |
| TM06 | RF09 | Tocar em Reiniciar | Novo tabuleiro, tentativas e tempo zerados | ☐ |
| TM07 | RF11 | Entrar na tela de Categoria, tocar no ícone de som | Música muta/desmuta | ☐ |

### 3.2 Ranking (novo)

| ID | Requisito | Passos | Resultado esperado | Status |
|---|---|---|---|---|
| TM08 | RF14 | Concluir uma partida, digitar um nome, tocar em Salvar | Confirmação aparece; botão vira "Salvo ✓" | ☐ |
| TM09 | RF15 | Concluir uma partida, deixar o nome vazio, tentar salvar | Botão desabilitado / erro exibido; nada é salvo | ☐ |
| TM10 | RF16 | Tela de Categoria → tocar na estrela | Abre o Ranking | ☐ |
| TM11 | RF16 | Ranking → trocar de aba/categoria | Lista filtra corretamente | ☐ |
| TM12 | RN07 | Salvar dois resultados na mesma categoria, tempos diferentes | O de menor tempo aparece primeiro | ☐ |
| TM13 | RF17 | Ranking → tocar em editar → mudar o nome → confirmar | Lista atualiza com o novo nome | ☐ |
| TM14 | RF17 | Tentar salvar edição com nome vazio | Bloqueado, mesma validação do RF15 | ☐ |
| TM15 | RF18 | Ranking → tocar em excluir um item → confirmar | Item some da lista | ☐ |
| TM16 | RF18 | Tocar em excluir → cancelar no diálogo | Item continua na lista | ☐ |
| TM17 | RF19 | Ranking → "Limpar ranking" → confirmar | Lista fica vazia, com mensagem de estado vazio | ☐ |
| TM18 | RF20 | Salvar um resultado, **fechar o app completamente** (não só minimizar), reabrir e entrar no Ranking | O resultado continua lá | ☐ |
| TM19 | RNF09 | Salvar/editar/excluir repetidamente, rápido | Interface não trava nem duplica registros | ☐ |

## 4. Matriz de aparelhos sugerida

| Tipo | Exemplo | Testado? |
|---|---|---|
| Emulador, tela pequena | Pixel 4a (API 24 ou 28) | ☐ |
| Emulador, tela recente | Pixel 8 (API 35/36) | ☐ |
| Aparelho físico | *(preencher modelo e versão do Android)* | ☐ |

**TM18 (persistência) precisa ser testado em aparelho físico ou emulador, nunca só "Apply Changes" do Android Studio** — reinicie o processo do app de verdade (force stop ou feche o app pelos recentes) para garantir que não é só memória em cache.

## 5. Registro de defeitos

| ID | Data | Descrição | Passos para reproduzir | Gravidade (alta/média/baixa) | Status | Responsável |
|---|---|---|---|---|---|---|
| — | — | — | — | — | — | — |

## 6. Critério de "pronto para entregar"

- 100% dos requisitos **M** do [02 – Requisitos](02-requisitos.md) passando, incluindo RF14–RF20 (ranking/CRUD).
- Testes unitários de `MemoryGame` e `ScoreDao` passando.
- TM18 (persistência real) confirmado em aparelho físico.
- Nenhum defeito de gravidade alta aberto.
- Capturas de tela das telas de Vitória (salvando) e Ranking (lista + edição + exclusão) anexadas à documentação final.
