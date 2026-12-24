<div align="center">

# 🏭 Capaciv Indústria

**Identifique lacunas de competências industriais e receba um plano de capacitação priorizado.**

![Mendix](https://img.shields.io/badge/Mendix-11.18-16181B)
![Interface](https://img.shields.io/badge/interface-pt--BR-CDA962)
![Integração](https://img.shields.io/badge/integra%C3%A7%C3%A3o-REST-3A3F47)
![Pessoas](https://img.shields.io/badge/pessoas-fict%C3%ADcias-1f8a5b)

<img src="docs/img/painel.png" alt="Painel do Capaciv Indústria" width="820">

</div>

**[▶ Abrir a demonstração](https://capacivindustria-sandbox.mxapps.io)**

> MVP desenvolvido como projeto de portfólio para uma entrevista de estágio em desenvolvimento front-end.
> Pessoas, cargos, níveis e a trilha interna são fictícios. Os cursos do SENAI são reais, extraídos de páginas públicas.
> Projeto independente, sem vínculo com o SENAI.

## O problema

Equipes industriais mudam mais rápido do que os planos de treinamento. Sem uma visão clara de quem sabe o quê, a capacitação vira lista genérica de cursos, e lacunas críticas (segurança, automação, qualidade) ficam invisíveis.

## A solução

O Capaciv Indústria compara o nível atual de cada profissional com o exigido pela função desejada, calcula a compatibilidade e, para cada lacuna, indica cursos reais do SENAI Pernambuco, videoaulas gratuitas selecionadas e uma trilha interna demonstrativa, do mais urgente ao menos urgente.

## Acessos

| Perfil | Como entra | O que faz |
|---|---|---|
| **Visitante** | sem login | consulta a demonstração, simula e responde o questionário demonstrativo, sem gravar nada |
| **Colaborador** (`ana.moura`) | login | Meu Desenvolvimento: próximas ações, conteúdos, avaliações, feedback, histórico, simulador e status das validações |
| **Gestor** (`gestor.capaciv`) | login | painel, profissionais, matriz, capacitações, questionários, aprovação ou rejeição de níveis, histórico de validações, contas de colaboradores e integrações |

As senhas não fazem parte do repositório, do modelo nem do `.mpk`.

![Demonstração em GIF](docs/img/demo.gif)

## Área do colaborador

- **Meu Desenvolvimento, Visão geral:** compatibilidade, próximas ações na ordem de prioridade, níveis por competência e evolução.
- **Aprender:** videoaulas, cursos do SENAI e trilha interna, agrupados por competência, com filtro por tipo.
- **Avaliações:** recomendadas primeiro, depois as demais e o histórico.
- **Três etapas por competência:** estudar, avaliar e gestor valida. Assistir a um vídeo ou abrir um curso não conclui etapa, não é registrado e não muda nível.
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
- **Cursos do SENAI:** até dois cursos reais por lacuna, com justificativa, link oficial e filtros por profissional, competência, área e modalidade.
- **Videoaulas:** seleção própria por competência, com player oficial do YouTube e aceite de privacidade antes do primeiro acesso.
- **Perfil do profissional:** abas de análise e de desenvolvimento. O gestor acompanha, mas não responde avaliações por ninguém.
- **Trilha interna (demonstrativa):** um curso fictício por lacuna, que alimenta o simulador, as turmas e a carga horária.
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
| Curso da trilha interna | O de menor nível que já atinge o exigido; se não houver, o mais avançado disponível |
| Cursos do SENAI | Até dois por lacuna: nível atual de 0 a 2 começa por Fundamentos; de 3 em diante, por Aprofundamento |

As recomendações são **regras determinísticas em microflows**. Não há IA nesta versão.

## Arquitetura

```mermaid
flowchart LR
    subgraph N[Navegador]
        T[Telas do Capaciv]
        Y[Capas e player oficial<br/>só após o aceite]
    end
    subgraph X[Mendix Cloud]
        S[Microflows e<br/>segurança por perfil]
        D[(Banco<br/>pessoas, níveis, avaliações<br/>e cópia dos cursos)]
        K[Memória do servidor<br/>dados dos vídeos, 24 h]
    end
    P[GitHub Pages<br/>catálogo JSON curado]
    W[Cloudflare Worker<br/>cofre da chave, só 14 vídeos]
    G[YouTube Data API v3]
    T <-->|sessão| S
    S <--> D
    S <--> K
    S -->|"GET, sem dados de pessoas"| P
    S -->|"GET + token do serviço"| W
    W -->|chave da API| G
    Y -.->|youtube-nocookie.com e i.ytimg.com| V[YouTube]
```

As duas integrações são independentes: se uma falhar, a outra, as avaliações e os cálculos continuam funcionando. Nenhuma recebe nomes, níveis ou lacunas.

## Integração com o catálogo de cursos do SENAI

Não encontrei uma API pública e documentada de cursos do SENAI. A solução foi uma **integração REST com um catálogo JSON estático externo**, montado por curadoria manual a partir de páginas públicas do [SENAI Pernambuco](https://www.pe.senai.br/) e mantido em um repositório separado: [capaciv-catalogo-senai](https://github.com/vini-c-m/capaciv-catalogo-senai). **Não é uma API oficial nem um backend dinâmico.**

```mermaid
flowchart LR
    S[Páginas públicas<br/>do SENAI-PE] -->|curadoria manual| R[Repositório<br/>capaciv-catalogo-senai]
    R -->|GitHub Actions valida| P[GitHub Pages<br/>GET /v1/cursos.json]
    P -->|HTTPS, sem dados de pessoas| M[Call REST e<br/>Import Mapping]
    M --> V{Resposta<br/>válida?}
    V -- sim --> C[(CursoExterno<br/>cópia local)]
    V -- não --> K[Mantém a<br/>cópia anterior]
    C --> X[Cruzamento com as<br/>lacunas, no servidor]
    K --> X
    X --> T[Capacitações e<br/>portal do colaborador]
```

| Decisão | Como funciona |
|---|---|
| Relação por código | `Competencia.Codigo` e o código do curso são estáveis; renomear não quebra a relação |
| Atualização atômica | A resposta inteira é validada em memória e gravada em uma única transação. Em erro, nada muda |
| Sem simultaneidade | `SUB_Catalogo_Sincronizar` não admite execução concorrente; os demais acessos usam a cópia local |
| Quando atualiza | Ao abrir a tela, se a cópia tem mais de 24 h. No máximo uma tentativa a cada 15 min, somando todos os usuários |
| Atualização manual | Só o gestor, com intervalo mínimo de 2 min. O visitante não consegue forçar chamadas |
| API fora do ar | Limite de 5 s; a tela usa a cópia salva e avisa. O restante do app não depende da API |
| Privacidade | Requisição `GET` fixa: nenhum dado de pessoa, lacuna ou perfil sai do app |
| Links | Só são aceitos endereços de `https://www.pe.senai.br/cursos/` |

**Catálogo não é turma aberta.** As páginas do SENAI-PE não informam unidade e quase nunca informam carga horária ou modalidade. Quando faltam, esses campos ficam ocultos, nunca estimados. As fotos dos cards são ilustrativas, com créditos no app. Datas, vagas e valores devem ser confirmados na página oficial.

Fazer um curso não altera nenhum nível: a mudança continua dependendo de avaliação e validação do gestor.

| Cursos no portal do colaborador | No celular |
|---|---|
| ![Cursos do SENAI no portal do colaborador](docs/img/colaborador-cursos.png) | <img src="docs/img/cursos-mobile.png" alt="Cursos do SENAI no celular" width="240"> |

## Videoaulas do YouTube

Os vídeos são escolhidos à mão, por competência. A **YouTube Data API v3** fornece título, canal, duração, capa e disponibilidade; não há busca automática.

```mermaid
sequenceDiagram
    participant N as Navegador
    participant M as Servidor Mendix
    participant W as Cloudflare Worker
    participant Y as YouTube Data API v3
    N->>M: Abre Meu Desenvolvimento e aceita o aviso
    alt cópia em memória com menos de 24 h
        M->>M: Usa a cópia
    else sem cópia válida
        M->>W: GET /v1/videos + token
        W->>W: Limite de requisições e autenticação
        W->>Y: Só os vídeos selecionados + chave
        Y-->>W: Título, canal, duração, capa e disponibilidade
        W-->>M: Lista validada, sem a chave
    end
    M-->>N: Vídeos das competências a desenvolver
    N->>N: Player oficial, sem reprodução automática
```

| Decisão | Como funciona |
|---|---|
| Chave da API | Fica só no Cloudflare Workers Secrets. Não está no navegador, no modelo, no `.mpk` nem no repositório |
| Endpoint restrito | Um único endereço, sem parâmetros, que só devolve os vídeos selecionados, com autenticação e limite de requisições (aproximado, por região da Cloudflare). O teto final é a cota gratuita do YouTube, sem cobrança |
| Token do Mendix | Cifrado com AES-256-GCM antes de ir para o banco; a chave de cifra é gerada no ambiente e guardada à parte. Só o gestor informa o token, em **Integrações** |
| Dados do YouTube | Só na memória do servidor, renovados a cada 24 h, nunca no banco |
| Falhas | Cópia válida primeiro; sem ela, um aviso e nova tentativa após 15 min. SENAI e avaliações continuam funcionando |
| Privacidade | Nenhuma conexão do navegador com o YouTube antes do aceite. Nomes, níveis e lacunas nunca são enviados |

**Limite conhecido:** quem tiver acesso administrativo ao ambiente inteiro (banco e arquivos) consegue recuperar o token do serviço, mas não a chave do YouTube.

As videoaulas são de terceiros e não substituem treinamento obrigatório, como o de NR-12. Projeto sem vínculo com o YouTube, o Google ou o SENAI.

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
- **Integração REST:** Call REST, JSON Structure e Import Mapping
- **Java Actions** para a cifra do token e a cópia temporária em memória
- **Cloudflare Workers** (plano gratuito) como ponte para a YouTube Data API v3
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
    CursoExterno }o--o{ Competencia : "relacionado por código"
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
    Competencia {
        string Codigo
        string Nome
    }
    CursoExterno {
        string Codigo UK
        string Nome
        string Etapa
        string Link
        boolean Ativo
    }
    CatalogoEstado {
        string Versao
        datetime SincronizadoEm
        datetime TentativaEm
        boolean Falhou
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

`Curso` é a trilha interna fictícia; `CursoExterno` é a cópia local dos cursos do SENAI. Painéis, matriz, simulador, portal, Meu Desenvolvimento, execução da prova, respostas das APIs e cards usam entidades não persistentes. `VideoConexao`, `ChaveCifra` e `AceiteVideos` guardam só a conexão cifrada, a chave de cifra e o aceite de cada conta.

## Microflows principais

| Microflow | Responsabilidade |
|---|---|
| `SUB_Analise_Calcular` | Refaz a análise de um profissional e grava a compatibilidade |
| `SUB_ItemAnalise_Criar` | Compara uma competência com o requisito e define a prioridade |
| `SUB_Recomendacao_Criar` | Escolhe o curso da trilha interna para a lacuna |
| `SUB_Indicadores_Atualizar` | Atualiza os totais usados nos gráficos |
| `VAL_Profissional`, `VAL_CompetenciaProfissional` | Validações de formulário |
| `ASU_DadosDemonstrativos` | Cria os dados fictícios na primeira execução |
| `ACT_Prova_Concluir` | Corrige no servidor e sugere o nível teórico; grava só para colaborador autenticado |
| `ACT_Tentativa_Validar` | Valida o nível e recalcula compatibilidade e recomendações |
| `SUB_Operacional` | Define no servidor se a sessão enxerga a demonstração pública ou os registros autenticados |
| `SUB_Catalogo_Garantir` | Decide se é hora de atualizar o catálogo e trata qualquer falha |
| `SUB_Catalogo_Sincronizar` | Chama a API, valida e grava a cópia local em uma única transação |
| `SUB_Catalogo_Indicar` | Escolhe até dois cursos do SENAI para cada lacuna |
| `SUB_Desenvolvimento_Carregar` | Monta Meu Desenvolvimento e define a pessoa pelo usuário da sessão |
| `SUB_Passo_Criar` | Define a etapa e a orientação de cada competência |
| `SUB_Videos_Obter` | Lê a cópia em memória ou consulta o serviço de videoaulas e trata qualquer falha |
| `ACT_Integracao_SalvarVideos` | Valida, cifra e testa a conexão; restrito ao gestor |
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
5. O catálogo do SENAI é carregado na primeira visita a **Capacitações** ou **Colaborador**, com acesso à internet. O endereço fica na constante `Capaciv.CatalogoUrl`.
6. As videoaulas são opcionais. Sem o serviço configurado em **Capacitações > Integrações** (perfil Gestor), o restante do app funciona normalmente.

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

Sem login: use o alternador **Visão do gestor / Visão do colaborador**. O botão **Entrar** leva aos perfis autenticados. O ambiente gratuito do Mendix hiberna sem uso e pode levar alguns segundos para acordar. As videoaulas dependem da conexão com o serviço externo; sem ela, a tela avisa e mantém cursos e avaliações.

## Estrutura

| Caminho | Conteúdo |
|---|---|
| `Capaciv Industria.mpr`, `mprcontents/` | Modelo Mendix (módulo `Capaciv`) |
| `theme/web/_capaciv.scss` | Identidade visual e ajustes responsivos |
| `theme/web/fotos/` | Fotos ilustrativas dos cursos (CC0, domínio público e CC BY-SA), com créditos no app |
| `javasource/capaciv/videos/` | Cifra do token e cópia temporária das videoaulas |
| `theme/web/login.html` | Tela de login em português |
| `docs/img/` | Capturas e GIF |
| `dist/` | Pacote exportável `.mpk` |

## Limitações do MVP

- O catálogo do SENAI é curado à mão (23 cursos) e pode ficar defasado; uma verificação semanal aponta páginas alteradas ou fora do ar.
- As videoaulas são poucas (14) e escolhidas à mão; NR-12 tem só uma, introdutória.
- Setores, funções, requisitos, competências e a trilha interna vêm dos dados demonstrativos e não têm telas de cadastro.
- A conta do gestor é única e não há recuperação de senha por e-mail.
- Refazer um questionário após o feedback é possível; por isso o nível depende da validação do gestor.
- Não há testes unitários automatizados; a validação foi feita pelos fluxos na aplicação.

## Evolução futura

- Cadastro de funções, competências e trilha interna.
- Troca do catálogo estático por uma API oficial do SENAI, se for disponibilizada.
- Banco de questões com sorteio e histórico de compatibilidade para medir o efeito das capacitações.
- Importação de equipes por planilha e exportação do plano de capacitação.
- Trilhas com pré-requisitos entre cursos e aprovação pelo gestor.
- Sugestões assistidas por IA, mantendo as regras atuais como referência auditável.
