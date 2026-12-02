# 01 – Proposta do aplicativo

## 1. Visão geral

**Jogo da Memória** é um aplicativo Android nativo, escrito em Kotlin com Jetpack Compose, em que o jogador vira cartas duas a duas para encontrar todos os pares no menor número de tentativas e no menor tempo possível.

O app funciona 100% offline: sem internet, sem permissões especiais, sem anúncios. Música tema própria e vibração nos acertos complementam a experiência.

## 1.1 Continuidade do projeto

Este aplicativo é a **evolução direta** do projeto entregue na **Avaliação I** (mesmo repositório, mesmo grupo). Da versão anterior, o jogo foi **reconstruído em Jetpack Compose** (a Avaliação I havia sido planejada em Views/XML) e ganhou: três categorias ilustradas com arte própria, música tema, cronômetro com pausa, vibração ao acertar pares e cálculo de estrelas. Para a **Avaliação Final**, a evolução acrescenta a exigência desta etapa — um banco de dados local com as quatro operações de CRUD — na forma de um **ranking de tempo por jogador** (ver [10 – Ranking e banco de dados](10-ranking-e-banco-de-dados.md)).

## 2. Objetivo

- **Objetivo do aplicativo:** oferecer um jogo de memória rápido, acessível e visualmente agradável, com categorias temáticas ilustradas e um ranking de melhores tempos.
- **Objetivo acadêmico:** demonstrar design de interface em Jetpack Compose, programação em Kotlin, uso de recursos do Android SDK (`ViewModel`, corrotinas, `MediaPlayer`, haptics) e, nesta etapa, integração com banco de dados local (Room) com CRUD completo.

## 3. Público-alvo

| Segmento | Descrição | O que o app oferece a ele |
|---|---|---|
| Crianças (a partir de ~6 anos, com apoio de um adulto) | Estão desenvolvendo atenção e memória visual | Cartas grandes e ilustradas, categorias familiares (frutas, animais, objetos), feedback por vibração |
| Jovens e adultos | Querem uma pausa curta durante o dia | Partidas de 1 a 3 minutos, cronômetro, estrelas e ranking para se superar |
| Idosos | Buscam exercitar a memória de forma leve | Cartas grandes, contraste alto, pausa sem limite de tempo |

**Contexto de uso:** celular na vertical, em filas, transporte ou intervalos. Funciona sem internet.

## 4. Problema e necessidade atendida

- **Problema:** muitos jogos de memória gratuitos têm anúncios, exigem cadastro, pedem conexão ou têm interface poluída.
- **Necessidade:** um jogo simples e leve, que abre e joga na hora, sem cadastro, sem anúncios e sem internet, mas que ainda assim guarda o progresso do jogador (ranking).
- **Benefício adicional:** treino de memória de curto prazo e atenção visual, com motivo para voltar a jogar (aparecer no ranking, bater o próprio tempo).

## 5. Funcionalidades principais

| Nº | Funcionalidade | Descrição | Status |
|---|---|---|---|
| F1 | Escolha de categoria | Frutas, Animais ou Objetos, cada uma com 8 pares (16 cartas) e arte própria | Pronta |
| F2 | Tabuleiro embaralhado | A cada partida as cartas são sorteadas em posições diferentes | Pronta |
| F3 | Virar carta | Toque na carta revela a imagem | Pronta |
| F4 | Verificação de pares | Par igual: cartas ficam reveladas, com vibração. Par diferente: viram de volta após ~1 s | Pronta |
| F5 | Contador de tentativas e cronômetro | Exibidos durante toda a partida. O cronômetro conta o tempo de partida | Pronta |
| F6 | Pausar e reiniciar | Botão de pausa/retomada do cronômetro; botão de reiniciar a categoria atual | Pronta |
| F7 | Tela de vitória | Tentativas, tempo total e nota de 1 a 3 estrelas ao encontrar todos os pares | Pronta |
| F8 | Música tema | Toca em loop desde a tela de categorias; botão para mutar/desmutar | Pronta |
| F9 | **Salvar no ranking** | Na tela de vitória, o jogador digita o nome e salva o resultado (tempo, tentativas, categoria) | **Nova — Avaliação Final** |
| F10 | **Consultar ranking** | Tela própria com os melhores tempos, filtrável por categoria | **Nova — Avaliação Final** |
| F11 | **Editar nome no ranking** | Corrigir o nome digitado em um registro salvo | **Nova — Avaliação Final** |
| F12 | **Excluir do ranking** | Remover um registro, ou limpar o ranking inteiro, com confirmação | **Nova — Avaliação Final** |

> Requisitos detalhados, com identificadores, estão em [02 – Requisitos](02-requisitos.md). O desenho completo do ranking e do banco de dados está em [10 – Ranking e banco de dados](10-ranking-e-banco-de-dados.md).

## 6. Diferenciais (concepção e criatividade)

- **Sem fricção:** abrir → escolher categoria → jogar em 2 toques.
- **Arte própria por categoria**, com tela de seleção ilustrada (não é um menu genérico de botões).
- **Nota por estrelas** calculada pela eficiência (tentativas), não só pelo tempo.
- **Ranking pessoal e local:** qualquer pessoa pode jogar no mesmo aparelho e aparecer separada no ranking pelo nome, sem precisar de conta nem internet.
- **Privacidade:** sem rede, sem anúncios, sem coleta de dados fora do aparelho.

## 7. Fora do escopo desta versão

- Login/contas de usuário com e-mail e senha (ver justificativa em [10](10-ranking-e-banco-de-dados.md) §1 e §7).
- Ranking compartilhado entre aparelhos diferentes (exigiria Firebase e internet — evolução futura).
- Modo de dois jogadores no mesmo aparelho.

## 8. Restrições assumidas

- Banco de dados local obrigatório (exigência da Avaliação Final), implementado com Room — ver [10](10-ranking-e-banco-de-dados.md).
- Sem APIs externas nem internet, para manter a filosofia 100% offline do app.
- Trabalho em grupo, com código original e citação de qualquer fonte externa (ver [06](06-padroes-de-codigo-e-originalidade.md)).

## 9. Identificação técnica

| Item | Valor |
|---|---|
| Pacote (namespace) | `com.aleksandergustavo.jogo_da_memoria` |
| Repositório | [github.com/AleksGustavo/jogo-da-memoria](https://github.com/AleksGustavo/jogo-da-memoria) |
| Interface | Jetpack Compose (não Views/XML) |
