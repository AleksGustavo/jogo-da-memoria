# 11 – Checklist de entrega (Avaliação Final)

Conferência contra o enunciado da **Avaliação Final – Programação para Dispositivos Móveis** (Prof. Jonas Bodê). Este projeto é continuidade da Avaliação I (ver [01](01-proposta-do-aplicativo.md) §1.1).

## 1. Entregáveis

| Item exigido | Formato | Pronto? |
|---|---|---|
| Código-fonte completo do projeto | Pasta do Android Studio, por Teams | ☐ |
| Documento com nome/descrição, objetivo, público-alvo, funcionalidades, tecnologia de BD, explicação do CRUD e capturas de tela | `docs/` (ver §4) | ☐ |
| Demonstração funcional (se solicitada) | App rodando no aparelho/emulador | ☐ |

## 2. Rubrica × evidências

### 2.1 Funcionalidade Geral (20%)

| Critério | Evidência | Conferido |
|---|---|---|
| Funcionamento correto | Testes manuais TM01–TM19 em [05](05-plano-de-testes.md) | ☐ |
| Navegação entre telas | Fluxo completo em [03](03-design-e-usabilidade.md) §3, incluindo a nova tela de Ranking | ☐ |
| Funcionalidades propostas implementadas | Tabela F1–F12 em [01](01-proposta-do-aplicativo.md) §5 | ☐ |

### 2.2 Integração com Banco de Dados (35%)

| Critério | Evidência | Conferido |
|---|---|---|
| Create implementado e funcionando | Salvar no ranking (RF14) — [10](10-ranking-e-banco-de-dados.md) §4.1 | ☐ |
| Read implementado e funcionando | Consultar ranking por categoria (RF16) — [10](10-ranking-e-banco-de-dados.md) §4.2 | ☐ |
| Update implementado e funcionando | Editar nome de um registro (RF17) | ☐ |
| Delete implementado e funcionando | Excluir registro e limpar ranking (RF18, RF19) | ☐ |
| Armazenamento persistente | TM18 — fechar e reabrir o app de verdade, dados continuam lá | ☐ |
| Integração com a interface | Toda operação acontece a partir de uma tela, nunca só no código | ☐ |

**Atenção:** o enunciado é explícito — "a simples apresentação das telas, sem funcionamento efetivo das operações de banco de dados, não será considerada implementação completa". TM18 é o teste que comprova isso; não pule esse teste.

### 2.3 Interface do Usuário e Usabilidade (20%)

| Critério | Evidência | Conferido |
|---|---|---|
| Organização visual | [03](03-design-e-usabilidade.md) | ☐ |
| Navegação funcional | Estrela na tela de Categoria leva ao Ranking | ☐ |
| Mensagens de confirmação | Diálogos de exclusão ([03](03-design-e-usabilidade.md) §4.7) | ☐ |
| Avisos de erro | Validação do nome vazio (RF15) | ☐ |
| Feedback visual das operações | Confirmação ao salvar/editar ([03](03-design-e-usabilidade.md) §6.2) | ☐ |

### 2.4 Qualidade do Código (15%)

| Critério | Evidência | Conferido |
|---|---|---|
| Organização do projeto | [04](04-arquitetura-e-implementacao.md) §2 | ☐ |
| Estruturação do código Kotlin | `ScoreRepository` isola o Room do `ViewModel` | ☐ |
| Tratamento de eventos e erros | §2.3 acima (validação, confirmação) | ☐ |
| Itens de limpeza resolvidos | `MemoryGame.kt` com pacote correto, `CategoryCard.kt` removido/justificado — [04](04-arquitetura-e-implementacao.md) §6 | ☐ |

### 2.5 Documentação do Projeto (10%)

| Critério | Evidência | Conferido |
|---|---|---|
| Nome e descrição do app | [01](01-proposta-do-aplicativo.md) §1 | ☐ |
| Objetivo e público-alvo | [01](01-proposta-do-aplicativo.md) §2, §3 | ☐ |
| Funcionalidades implementadas | [01](01-proposta-do-aplicativo.md) §5 | ☐ |
| Tecnologia de banco de dados identificada | [10](10-ranking-e-banco-de-dados.md) §2 | ☐ |
| Explicação de como o CRUD foi implementado | [10](10-ranking-e-banco-de-dados.md) §3–§4 | ☐ |
| **Capturas de tela** | **Pendente — ver §3 abaixo** | ☐ |

## 3. Capturas de tela (pendente)

O enunciado pede capturas de tela demonstrando o funcionamento. Sugestão de conjunto mínimo:

1. Tela de Categoria (com a estrela visível).
2. Tela de Jogo em andamento.
3. Tela de Vitória com o campo de nome preenchido, antes de salvar.
4. Tela de Vitória após salvar (mensagem de confirmação).
5. Tela de Ranking com pelo menos 2 registros.
6. Diálogo de edição de nome aberto.
7. Diálogo de confirmação de exclusão aberto.
8. Ranking depois de excluir um item (prova de que a exclusão funcionou).

Guarde as imagens em `docs/screenshots/` e referencie-as no documento final enviado ao professor.

## 4. Originalidade (nota importante do enunciado)

| Item | Conferido |
|---|---|
| Código do Room (entidade, DAO, repositório) escrito pelo grupo, com eventuais trechos de tutorial citados ([06](06-padroes-de-codigo-e-originalidade.md) §4) | ☐ |
| Origem das imagens e da música registrada ([06](06-padroes-de-codigo-e-originalidade.md) §4.5) | ☐ |
| Nenhum trecho copiado de outros grupos | ☐ |
| Cada integrante consegue explicar a parte do CRUD que implementou | ☐ |

## 5. Verificações técnicas finais

- [ ] `./gradlew build` passa com o Room configurado (KSP sem erros).
- [ ] App instala e roda em emulador/aparelho com Android 7.0+.
- [ ] TM18 (persistência real, app fechado e reaberto) executado e confirmado.
- [ ] `AndroidManifest.xml` segue sem permissões desnecessárias (Room não exige nenhuma).
- [ ] `docs/` batida com o que foi de fato implementado (comparar com [01](01-proposta-do-aplicativo.md) §5 e marcar o status de cada funcionalidade).
