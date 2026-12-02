# 02 – Requisitos

Prioridade: **M** = Must (obrigatório), **S** = Should (deveria ter), **C** = Could (se sobrar tempo).

> Esta versão reflete o app como ele existe hoje (Jetpack Compose, 3 categorias fixas de 8 pares) mais os requisitos novos da Avaliação Final (RF19 em diante). A tabela de rastreabilidade (§5) separa o que já está implementado do que é a sprint atual.

## 1. Requisitos funcionais

| ID | Requisito | Prioridade | Critério de aceite | Status |
|---|---|---|---|---|
| RF01 | O usuário escolhe uma categoria (Frutas, Animais ou Objetos) | M | Cada categoria abre um tabuleiro de 16 cartas (8 pares) com a arte correspondente | Pronto |
| RF02 | O app gera um tabuleiro com pares embaralhados a cada partida | M | Cada imagem aparece exatamente 2 vezes; a ordem muda entre partidas | Pronto |
| RF03 | Ao tocar em uma carta virada para baixo, ela é revelada | M | A imagem da carta aparece imediatamente | Pronto |
| RF04 | Ao revelar duas cartas, o app verifica se formam um par | M | Iguais: ficam reveladas e vibram. Diferentes: viram de volta após ~1 s | Pronto |
| RF05 | Durante a comparação, novos toques em cartas já viradas/combinadas são ignorados | M | Não é possível interferir na comparação em andamento | Pronto |
| RF06 | O app exibe o contador de tentativas em tempo real | M | Incrementa a cada par de cartas virado | Pronto |
| RF07 | O app exibe um cronômetro da partida | M | Formato mm:ss; conta desde a primeira carta virada | Pronto |
| RF08 | O usuário pode pausar e retomar o cronômetro | S | Botão alterna entre "Pausar" e "Retomar"; o tempo para de contar quando pausado | Pronto |
| RF09 | O usuário pode reiniciar a categoria atual | M | Gera um novo tabuleiro e zera tentativas/tempo | Pronto |
| RF10 | Ao encontrar todos os pares, o app abre a tela de vitória | M | Mostra tentativas, tempo e estrelas | Pronto |
| RF11 | O app toca uma música tema em loop, com opção de mutar | S | Música inicia na tela de categorias; o botão de som alterna mudo/com som | Pronto |
| RF12 | O app vibra ao formar um par | C | Vibração curta a cada acerto | Pronto |
| RF13 | Pressionar "voltar" navega para a tela anterior | M | Categoria → Início; Jogo/Ranking → Categoria | Pronto |
| **RF14** | **O usuário salva seu nome e o resultado da partida no ranking, na tela de vitória** | **M** | **Nome não pode ficar em branco; ao salvar, o resultado aparece no ranking da categoria jogada** | **Novo** |
| **RF15** | **O app impede salvar um resultado sem nome preenchido** | **M** | **Campo exibe erro e o botão "Salvar" fica desabilitado enquanto o nome estiver vazio** | **Novo** |
| **RF16** | **O usuário consulta o ranking de melhores tempos** | **M** | **Tela própria, acessível pelo ícone de estrela na tela de categorias, com filtro por categoria** | **Novo** |
| **RF17** | **O usuário edita o nome de um registro já salvo no ranking** | **M** | **Diálogo de edição; a lista reflete o novo nome imediatamente** | **Novo** |
| **RF18** | **O usuário exclui um registro do ranking** | **M** | **Diálogo de confirmação antes de excluir; o item some da lista** | **Novo** |
| **RF19** | **O usuário limpa o ranking inteiro** | **S** | **Diálogo de confirmação antes de apagar todos os registros** | **Novo** |
| **RF20** | **Os dados do ranking persistem após fechar e reabrir o app** | **M** | **Banco local (Room); os registros continuam lá na próxima abertura** | **Novo** |

## 2. Requisitos não funcionais

| ID | Categoria | Requisito | Status |
|---|---|---|---|
| RNF01 | Desempenho | Animações de virar carta fluidas, sem travamentos perceptíveis | Pronto |
| RNF02 | Usabilidade | Uma partida pode ser iniciada em até 2 toques a partir da tela de categorias | Pronto |
| RNF03 | Compatibilidade | Android 7.0 (API 24) ou superior | Pronto |
| RNF04 | Privacidade | Sem permissões de internet; nenhum dado sai do aparelho | Pronto |
| RNF05 | Manutenibilidade | Lógica do jogo (`MemoryGame`) separada da interface | Pronto |
| RNF06 | Originalidade | Código próprio; fontes externas citadas (ver [06](06-padroes-de-codigo-e-originalidade.md)) | Pronto |
| **RNF07** | **Persistência** | **Banco de dados local obrigatório (Room/SQLite), sem depender de internet** | **Novo** |
| **RNF08** | **Usabilidade** | **Toda operação que altera dados (salvar, editar, excluir) dá feedback visual (mensagem de sucesso) ou pede confirmação (exclusão)** | **Novo** |
| **RNF09** | **Confiabilidade** | **Nenhuma operação de banco trava a interface (uso de corrotinas/`Flow`)** | **Novo** |

## 3. Regras de negócio

| ID | Regra |
|---|---|
| RN01 | Cada categoria tem exatamente 8 pares (16 cartas) |
| RN02 | Uma **tentativa** é a revelação de duas cartas em sequência, acertando ou não |
| RN03 | O cronômetro conta o tempo de partida e pode ser pausado pelo jogador |
| RN04 | Estrelas: **3★** com até 15 tentativas; **2★** com até 20; **1★** acima disso (ver `VictoryScreen.kt`) |
| RN05 | Uma carta já revelada ou já combinada não pode ser virada de novo |
| RN06 | A partida só termina quando todos os pares foram encontrados; não há derrota por tempo |
| **RN07** | **O ranking de uma categoria é ordenado por tempo (menor primeiro); em empate, por menos tentativas** |
| **RN08** | **O nome do jogador não pode ser vazio nem conter apenas espaços** |
| **RN09** | **Um resultado só pode ser salvo uma vez por partida concluída (o botão "Salvar" fica desabilitado depois de salvar)** |
| **RN10** | **Excluir um registro, ou limpar o ranking, exige confirmação explícita do usuário** |

## 4. Casos de uso resumidos

| ID | Caso de uso | Ator | Fluxo principal |
|---|---|---|---|
| CU01 | Jogar uma partida | Jogador | Início → Categoria → escolhe Frutas/Animais/Objetos → vira cartas até acabar os pares → vê o resultado |
| CU02 | Pausar/retomar | Jogador | Durante o jogo → toca em Pausar → tempo para → toca em Retomar → tempo volta a contar |
| **CU03** | **Salvar resultado no ranking** | **Jogador** | **Vitória → digita o nome → toca em Salvar → vê confirmação** |
| **CU04** | **Consultar ranking** | **Jogador** | **Categoria → toca na estrela → filtra por categoria → vê a lista ordenada por tempo** |
| **CU05** | **Editar nome no ranking** | **Jogador** | **Ranking → toca em editar → corrige o nome → confirma** |
| **CU06** | **Excluir registro ou limpar ranking** | **Jogador** | **Ranking → toca em excluir (ou "Limpar ranking") → confirma no diálogo → registro(s) removido(s)** |

## 5. Rastreabilidade (requisito → funcionalidade → tela)

| Requisitos | Funcionalidade | Tela |
|---|---|---|
| RF01, RF02 | F1 | Category |
| RF03–RF07, RF09, RF13 | F2–F6 | Game |
| RF10 | F7 | Victory |
| RF11, RF12 | F8 | Category, Game |
| RF14, RF15 | F9 | Victory |
| RF16, RF20 | F10 | Ranking |
| RF17 | F11 | Ranking |
| RF18, RF19 | F12 | Ranking |

Detalhamento técnico do ranking (entidade, DAO, repositório): [10 – Ranking e banco de dados](10-ranking-e-banco-de-dados.md).
