# Documentação – Jogo da Memória

## Identificação

| Campo | Valor |
|---|---|
| Disciplina | Programação para Dispositivos Móveis |
| Avaliação atual | **Avaliação Final** (continuidade da Avaliação I) |
| Professor | Jonas Bodê |
| Grupo | *(preencher: nome do grupo)* |
| Integrantes | *(preencher: nomes completos)* |
| Pacote (namespace) | `com.aleksandergustavo.jogo_da_memoria` |
| Repositório | [github.com/AleksGustavo/jogo-da-memoria](https://github.com/AleksGustavo/jogo-da-memoria) |
| Data de entrega | *(preencher)* |
| Plataforma de entrega | Microsoft Teams |

## Índice

1. [Proposta do aplicativo](01-proposta-do-aplicativo.md)
2. [Requisitos](02-requisitos.md)
3. [Design e usabilidade](03-design-e-usabilidade.md)
4. [Arquitetura e implementação](04-arquitetura-e-implementacao.md)
5. [Plano de testes](05-plano-de-testes.md)
6. [Padrões de código e originalidade](06-padroes-de-codigo-e-originalidade.md)
7. [Planejamento do grupo](07-planejamento-do-grupo.md)
8. [Manual do usuário](08-manual-do-usuario.md)
9. [Checklist de entrega (Avaliação I)](09-checklist-de-entrega.md)
10. **[Ranking e banco de dados](10-ranking-e-banco-de-dados.md)** — funcionalidade nova da Avaliação Final
11. **[Checklist de entrega (Avaliação Final)](11-checklist-avaliacao-final.md)**

### Sprints em andamento

- [`sprints/sprint-frontend-ranking.md`](sprints/sprint-frontend-ranking.md) — telas do ranking
- [`sprints/sprint-backend-ranking.md`](sprints/sprint-backend-ranking.md) — banco de dados (Room) e lógica

## Como esta documentação atende ao enunciado da Avaliação Final

| Pedido no enunciado | Onde está |
|---|---|
| Descrição, objetivo, público-alvo | [01](01-proposta-do-aplicativo.md) §2–§4 |
| Continuidade ou novo desenvolvimento | [01](01-proposta-do-aplicativo.md) §1.1 |
| Funcionalidades principais | [01](01-proposta-do-aplicativo.md) §5 e [02](02-requisitos.md) |
| Interface do usuário, navegação, feedback | [03](03-design-e-usabilidade.md) |
| Funcionalidades implementadas com Kotlin/Android SDK | [04](04-arquitetura-e-implementacao.md) |
| Integração obrigatória com banco de dados | [10](10-ranking-e-banco-de-dados.md) |
| Operações CRUD (Create/Read/Update/Delete) | [10](10-ranking-e-banco-de-dados.md) §3–§4 |
| Validação e tratamento de eventos | [02](02-requisitos.md) RF15, RNF08; [03](03-design-e-usabilidade.md) §6.2 |
| Persistência após fechar/reabrir | [05](05-plano-de-testes.md) TM18 |
| Tecnologia de banco de dados identificada | [10](10-ranking-e-banco-de-dados.md) §2 |
| Capturas de tela | [11](11-checklist-avaliacao-final.md) §3 |
| Qualidade do código | [04](04-arquitetura-e-implementacao.md) §6, [06](06-padroes-de-codigo-e-originalidade.md) |
| Originalidade do código | [06](06-padroes-de-codigo-e-originalidade.md) §4 |

## Glossário

| Termo | Significado neste projeto |
|---|---|
| Carta | Cada peça do tabuleiro; tem uma imagem e um verso |
| Par | Duas cartas com a mesma imagem |
| Tentativa | Ato de virar **duas** cartas em sequência (conta 1 tentativa) |
| Categoria | Tema do tabuleiro: Frutas, Animais ou Objetos — sempre 8 pares |
| Estrelas | Nota de 1 a 3 calculada a partir das tentativas |
| Ranking | Lista local dos melhores tempos, por categoria, com nome digitado pelo jogador |
| CRUD | Create, Read, Update, Delete — as quatro operações obrigatórias sobre o banco de dados |
| Room | Biblioteca do Android sobre SQLite usada para o banco de dados local |

## Controle de versões do documento

| Versão | Data | Descrição | Autor |
|---|---|---|---|
| 0.1 | 2026-09-18 | Primeira versão da documentação (pré-implementação, Avaliação I) | *(preencher)* |
| 0.2 | 2026-12-01 | Documentação corrigida para o app real (Jetpack Compose) e atualizada para a Avaliação Final (ranking + banco de dados) | *(preencher)* |
