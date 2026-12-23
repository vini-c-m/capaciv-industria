<div align="center">

# 🏭 Capaciv Indústria

**Identifique lacunas de competências industriais e receba um plano de capacitação priorizado.**

![Mendix](https://img.shields.io/badge/Mendix-11.18-16181B)
![Interface](https://img.shields.io/badge/interface-pt--BR-CDA962)
![Dados](https://img.shields.io/badge/dados-100%25%20fict%C3%ADcios-1f8a5b)

<img src="docs/img/painel.png" alt="Painel do Capaciv Indústria" width="820">

</div>

**[▶ Abrir a demonstração](https://capacivindustria-sandbox.mxapps.io)**

> MVP desenvolvido como projeto de portfólio para uma entrevista de estágio em desenvolvimento front-end.
> Todas as pessoas, cargos, cursos e números são fictícios.

## O problema

Equipes industriais mudam mais rápido do que os planos de treinamento. Sem uma visão clara de quem sabe o quê, a capacitação vira lista genérica de cursos, e lacunas críticas (segurança, automação, qualidade) ficam invisíveis.

## A solução

O Capaciv Indústria compara o nível atual de cada profissional com o exigido pela função desejada, calcula a compatibilidade e recomenda um curso para cada lacuna, do mais urgente ao menos urgente.

## Acessos

| Perfil | Como entra | O que faz |
|---|---|---|
| **Visitante** | sem login | consulta a demonstração, simula e responde o questionário demonstrativo, sem gravar nada |
| **Colaborador** (`ana.moura`) | login | painel próprio, avaliações, feedback, histórico, recomendações, simulador e status das validações |
| **Gestor** (`gestor.capaciv`) | login | painel, profissionais, matriz, capacitações, questionários, aprovação ou rejeição de níveis, histórico de validações e contas de colaboradores |

As senhas não fazem parte do repositório, do modelo nem do `.mpk`.

![Demonstração em GIF](docs/img/demo.gif)

## Área do colaborador

- **Painel individual:** compatibilidade, lacunas, níveis por competência, cursos recomendados e histórico comparado com a tentativa anterior.
- **Questionários:** múltipla escolha, progresso, correção automática e feedback por questão.
- **Simulador próprio:** o profissional é definido no servidor pela sessão, nunca pelo navegador.
- **Teoria não é prática:** o questionário sugere no máximo o nível 3, não é certificação e só altera o nível após validação do gestor. Níveis 4 e 5 exigem registro de evidência prática.

| Portal | Resultado |
|---|---|
| ![Portal](docs/img/colaborador.png) | ![Resultado](docs/img/resultado.png) |

| Simulador do colaborador | Login |
|---|---|
| ![Simulador](docs/img/simulador-colaborador.png) | ![Login](docs/img/login.png) |

## Área do gestor

| Painel | Validações |
|---|---|
| ![Painel do gestor](docs/img/painel-gestor.png) | ![Validações](docs/img/validacoes.png) |

![Contas de colaboradores](docs/img/contas.png)

## Funcionalidades

- **Painel:** filtros por setor e função, compatibilidade média, lacunas de alta prioridade, carga horária, distribuição, prioridades e capacitações mais demandadas.
- **Matriz e simulador:** mapa de calor de competências e projeção de evolução sem gravar dados.
- **Profissionais:** cadastro com nome, cargo, setor, função-alvo e nível (0 a 5) por competência, com busca.
- **Análise de compatibilidade:** percentual calculado automaticamente e comparação visual "atual x exigido".
- **Capacitações:** um curso por lacuna, classificado em prioridade Alta, Média ou Baixa.
- **Validações:** campos obrigatórios, nível entre 0 e 5 e competência sem duplicidade.
- **Acesso:** login nativo do Mendix, página inicial por perfil, logout e troca de senha.
- **Identidade própria:** grafite e latão sobre o Atlas UI, tipografia Inter, indicadores reunidos em um painel, níveis de competência em blocos e respeito a *reduzir movimento*.
- **Responsivo:** no celular, a navegação vira barra inferior e as tabelas viram cartões.

### Regras de negócio

| Regra | Cálculo |
|---|---|
| Compatibilidade | `Σ peso × min(atual, exigido) / exigido  ÷  Σ peso` |
| Pontuação da lacuna | `peso × (exigido − atual)` |
| Prioridade | **Alta** ≥ 8 · **Média** ≥ 4 · **Baixa** abaixo disso |
| Curso recomendado | O de menor nível que já atinge o exigido; se não houver, o mais avançado disponível |

As recomendações são **regras determinísticas em microflows**. Não há IA nesta versão.

## Telas

| Painel | Profissionais |
|---|---|
| ![Painel](docs/img/painel.png) | ![Profissionais](docs/img/profissionais.png) |

| Análise de compatibilidade | Capacitações |
|---|---|
| ![Análise](docs/img/analise.png) | ![Capacitações](docs/img/capacitacoes.png) |

![Matriz de competências](docs/img/matriz.png)

<p align="center"><img src="docs/img/mobile.png" alt="Versão para celular" width="300"></p>

## Tecnologias

- **Mendix Studio Pro 11.18:** Domain Model, Microflows, páginas e segurança por papéis
- **Atlas UI** com tema próprio em SCSS (`theme/web/_capaciv.scss`)
- Widgets nativos: Data Grid 2, List View, Combo Box, Progress Bar, e HTML Element
- Fonte [Inter](https://github.com/rsms/inter), servida localmente (licença SIL OFL em `theme/web/fonts/OFL.txt`)

## Domain Model

```mermaid
erDiagram
    Setor ||--o{ Profissional : agrupa
    Funcao ||--o{ Profissional : "é alvo de"
    Funcao ||--o{ Requisito : exige
    Competencia ||--o{ Requisito : "é exigida em"
    Profissional ||--o{ CompetenciaProfissional : possui
    Competencia ||--o{ CompetenciaProfissional : avaliada
    Competencia ||--o{ Curso : "desenvolvida por"
    Profissional ||--o{ ItemAnalise : analisado
    Competencia ||--o{ ItemAnalise : compara
    ItemAnalise ||--o| Recomendacao : gera
    Curso ||--o{ Recomendacao : indicado
    Profissional ||--o{ Recomendacao : recebe
    Profissional {
        string Nome
        string Cargo
        int Compatibilidade
        int TotalLacunas
    }
    Requisito {
        int NivelExigido
        int Peso
    }
    CompetenciaProfissional {
        int Nivel
    }
    ItemAnalise {
        int NivelAtual
        int Atendimento
        int Pontuacao
        enum Prioridade
    }
    Curso {
        string Nome
        string Modalidade
        int CargaHoraria
        int NivelAlvo
    }
```

```mermaid
erDiagram
    Competencia ||--o{ Questionario : avalia
    Questionario ||--o{ Questao : contem
    Questionario ||--o{ Tentativa : respondido
    Profissional ||--o{ Tentativa : realiza
```

Painéis, matriz, simulador, portal e execução da prova usam entidades não persistentes.

## Microflows principais

| Microflow | Responsabilidade |
|---|---|
| `SUB_Analise_Calcular` | Refaz a análise de um profissional e grava a compatibilidade |
| `SUB_ItemAnalise_Criar` | Compara uma competência com o requisito e define a prioridade |
| `SUB_Recomendacao_Criar` | Escolhe o curso adequado para a lacuna |
| `SUB_Indicadores_Atualizar` | Atualiza os totais usados nos gráficos |
| `VAL_Profissional`, `VAL_CompetenciaProfissional` | Validações de formulário |
| `ASU_DadosDemonstrativos` | Cria os dados fictícios na primeira execução |
| `ACT_Prova_Concluir` | Corrige no servidor e sugere o nível teórico; grava só para colaborador autenticado |
| `ACT_Tentativa_Validar` | Valida o nível e recalcula compatibilidade e recomendações |
| `SUB_Operacional` | Define no servidor se a sessão enxerga a demonstração pública ou os registros autenticados |
| `ACT_Conta_Criar`, `ACT_Conta_Redefinir`, `ACT_Linha_Bloquear` | Gestão de contas, restrita ao perfil Colaborador |

```mermaid
flowchart TD
    A([Salvar competência]) --> B{Dados válidos?}
    B -- não --> X([Mostra mensagens no formulário])
    B -- sim --> C[Limpa a análise anterior]
    C --> D[Para cada requisito da função]
    D --> E[Compara nível atual x exigido]
    E --> F{Há lacuna?}
    F -- sim --> G[Prioriza e recomenda um curso]
    F -- não --> H[Marca como atendida]
    G --> I[Grava compatibilidade e indicadores]
    H --> I
```

## Como executar

**Pré-requisito:** Mendix Studio Pro 11.18 ou superior (versão gratuita).

1. Obtenha o projeto de uma das formas:
   - `git clone` deste repositório e abra `Capaciv Industria.mpr`; ou
   - importe o pacote [`dist/CapacivIndustria.mpk`](dist/CapacivIndustria.mpk) em *File > Import App Package*.
2. Clique em **Run Locally** (`F5`).
3. Acesse <http://localhost:8080>. Os dados de demonstração são criados automaticamente.
4. Sem login, o app é somente leitura.

### Contas no ambiente local

Nenhuma conta acompanha o projeto. Para testar os perfis localmente, em *App Security > Demo users*, crie `gestor.capaciv` com o perfil **Gestor** e `ana.moura` com o perfil **Colaborador**; o Mendix gera as senhas. Desative os demo users antes de publicar.

### Segurança e isolamento

- Permissões aplicadas no servidor: entidades (com restrição XPath), páginas e microflows.
- **Dois espaços de dados:** o visitante só enxerga os registros demonstrativos; contas autenticadas trabalham em uma cópia separada. Nada do que gestor ou colaborador gravam muda o que o visitante vê.
- O colaborador acessa apenas o próprio profissional, identificado pelo usuário da sessão.
- A gestão de contas só cria e altera contas do perfil Colaborador; o gestor não tem papel administrativo do Mendix.
- Gabarito das avaliações lido somente no servidor.

A licença local de avaliação limita o número de sessões simultâneas. Se o acesso parar de responder depois de muitas abas, reinicie a aplicação.

## Demonstração online

🔗 **https://capacivindustria-sandbox.mxapps.io**

Sem login: use o alternador **Visão do gestor / Visão do colaborador**. O botão **Entrar** leva aos perfis autenticados. O ambiente gratuito do Mendix hiberna sem uso e pode levar alguns segundos para acordar.

## Estrutura

| Caminho | Conteúdo |
|---|---|
| `Capaciv Industria.mpr`, `mprcontents/` | Modelo Mendix (módulo `Capaciv`) |
| `theme/web/_capaciv.scss` | Identidade visual e ajustes responsivos |
| `theme/web/login.html` | Tela de login em português |
| `docs/img/` | Capturas e GIF |
| `dist/` | Pacote exportável `.mpk` |

## Limitações do MVP

- Setores, funções, requisitos, competências e cursos vêm dos dados demonstrativos e não têm telas de cadastro.
- A conta do gestor é única e não há recuperação de senha por e-mail.
- Refazer um questionário após o feedback é possível; por isso o nível depende da validação do gestor.
- Não há testes unitários automatizados; a validação foi feita pelos fluxos na aplicação.

## Evolução futura

- Cadastro de funções, matriz de competências e catálogo de cursos.
- Banco de questões com sorteio e histórico de compatibilidade para medir o efeito das capacitações.
- Importação de equipes por planilha e exportação do plano de capacitação.
- Trilhas com pré-requisitos entre cursos e aprovação pelo gestor.
- Sugestões assistidas por IA, mantendo as regras atuais como referência auditável.
