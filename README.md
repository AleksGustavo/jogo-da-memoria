# Jogo da Memória

Aplicativo Android nativo em Kotlin com Jetpack Compose, desenvolvido na **Avaliação I** e evoluído agora para a **Avaliação Final** — Programação para Dispositivos Móveis (Prof. Jonas Bodê).

- Três categorias ilustradas (Frutas, Animais, Objetos), cada uma com 8 pares.
- Música tema, vibração ao acertar pares, cronômetro com pausa e nota por estrelas.
- 100% offline: sem internet e sem permissões especiais.

## Status

| Área | Situação |
|---|---|
| Jogo (tabuleiro, tentativas, cronômetro, vitória) | ✅ Funcionando |
| **Ranking de tempo (Create/Read/Update/Delete, Room)** | 🔧 **Em desenvolvimento — ver sprints abaixo** |

## Documentação

Toda a documentação está em [`docs/`](docs/README.md). Comece pelo índice.

| Documento | O que contém |
|---|---|
| [01 – Proposta do aplicativo](docs/01-proposta-do-aplicativo.md) | Descrição, objetivo, público-alvo, funcionalidades |
| [02 – Requisitos](docs/02-requisitos.md) | Requisitos funcionais/não funcionais e regras de negócio |
| [03 – Design e usabilidade](docs/03-design-e-usabilidade.md) | Telas reais, navegação, wireframes, identidade visual |
| [04 – Arquitetura e implementação](docs/04-arquitetura-e-implementacao.md) | Estrutura real do código (Compose), recursos do Android SDK usados |
| [05 – Plano de testes](docs/05-plano-de-testes.md) | Testes unitários e casos de teste manuais |
| [06 – Padrões de código e originalidade](docs/06-padroes-de-codigo-e-originalidade.md) | Convenções, comentários, política de citação |
| [07 – Planejamento do grupo](docs/07-planejamento-do-grupo.md) | Divisão de tarefas, cronograma, riscos |
| [08 – Manual do usuário](docs/08-manual-do-usuario.md) | Como jogar e usar o app, incluindo o ranking |
| [09 – Checklist de entrega (Avaliação I)](docs/09-checklist-de-entrega.md) | Histórico da entrega anterior |
| [10 – Ranking e banco de dados](docs/10-ranking-e-banco-de-dados.md) | **Especificação da funcionalidade nova: ranking local com Room** |
| [11 – Checklist de entrega (Avaliação Final)](docs/11-checklist-avaliacao-final.md) | Conferência contra a rubrica atual |

## Sprints em andamento

Tarefas prontas para enviar a quem for implementar cada parte:

- [`docs/sprints/sprint-frontend-ranking.md`](docs/sprints/sprint-frontend-ranking.md) — telas e componentes do ranking
- [`docs/sprints/sprint-backend-ranking.md`](docs/sprints/sprint-backend-ranking.md) — Room, CRUD e integração com o jogo
