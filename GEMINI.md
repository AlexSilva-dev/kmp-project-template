# Guia de Arquitetura e Padrões para o Gemini-CLI

Este documento serve como um guia para o assistente de IA (Gemini) para garantir que todas as sugestões e modificações
de código sigam os padrões de arquitetura estabelecidos neste projeto.

## 1. Estrutura de Módulos

O projeto é um aplicativo Kotlin Multiplatform (KMP) com uma estrutura de monólito modular. A organização visa a separação de responsabilidades e a reutilização de código, seguindo um padrão que distingue módulos `Core` (base) de módulos `Features` (funcionalidades).

### Módulos Principais

- **`:shared`**: Contém código **universal**, compartilhado entre todos os alvos (cliente e servidor). É a base do projeto.
  - **Conteúdo:** Modelos de Entidade, DTOs, interfaces de Repositório universais, lógica de negócio pura (funções de validação/formatação).
  - **Regra:** Não pode depender de nenhum outro módulo do projeto.

- **`:composeApp`**: O ponto de entrada da aplicação cliente (Android, iOS, Desktop, etc.). Integra e inicializa os módulos `Core` e `Features` do Compose.

- **`:server`**: O backend da aplicação (Ktor). Atua como o **orquestrador**, integrando os módulos de `featuresServer` e expondo a API pública.

- **`:iosApp`**: O host da aplicação para a plataforma iOS, responsável pela integração com o ecossistema da Apple.

### Estrutura Detalhada: Core vs. Features

A principal convenção arquitetural é a separação de responsabilidades em dois tipos de módulos, tanto para o cliente (`compose`) quanto para o servidor (`server`).

- **Módulos `Core` (ex: `composeCore/`, `serverCore/`)**:
  - **Propósito:** Fornecer a base de funcionalidades e código reutilizável para seu respectivo ecossistema (cliente ou servidor).
  - **Conteúdo:** Componentes de UI genéricos (`composeCore:ui`), lógica de navegação (`composeCore:navigation`), acesso a dados (`composeCore:data`), configuração de rede (`composeCore:network`).
  - **Dependências:** Podem depender do `:shared` e de **outros módulos `Core`**. Por exemplo, `composeCore:ui` depende de `composeCore:navigation` e `composeCore:data` para construir componentes que necessitam de navegação e dados.
  - **Regra:** Um módulo `Core` **nunca** deve depender de um módulo `Feature`.

- **Módulos `Features` (ex: `composeFeatures/`, `serverFeatures/`)**:
  - **Propósito:** Encapsular uma funcionalidade de negócio vertical e isolada.
  - **Conteúdo:** Telas, ViewModels e UseCases específicos de uma feature (ex: `authentication`, `quiz`, `user`).
  - **Dependências:** Podem depender de **qualquer módulo `Core`** e do `:shared`. Por exemplo, `composeFeatures:quiz` depende de `composeCore:ui`, `composeCore:navigation` e `projects.shared`. Módulos de feature também podem depender uns dos outros se necessário.

#### Fluxo de Dependência Típico:
`Feature Module` → `Core Modules` → `:shared`

## 2. Arquitetura de Camadas (Clean Architecture)

O projeto segue um padrão de Arquitetura Limpa. O fluxo de dados do cliente é estritamente unidirecional:

`UI (Compose) -> ViewModel -> UseCase -> Repository (Interface) -> RepositoryImpl -> DataSource -> Backend`

- **UI (em `:composeApp`)**: Apenas exibe o estado vindo do ViewModel e captura interações do usuário.
- **ViewModel (em `:composeApp`)**: Gerencia o estado da UI (usando `StateFlow` e `BaseState`). **Não contém regras de
  negócio**. Apenas chama os `UseCases`.
- **UseCase (em `:shared`)**: Encapsula uma única regra de negócio (ex: `GetAllTopicsUseCase`). Depende de interfaces de
  `Repository`.
- **Repository (em `:shared`)**: A interface fica no `domain` e a implementação no `infrastructure`. Media o acesso aos
  dados, abstraindo a origem (API, cache, etc.).
- **DataSource (em `:shared`)**: A implementação fica no `infrastructure`. É a única camada que conhece o Ktor e faz as
  chamadas HTTP de fato.

## 3. Padrão de Retorno e Tratamento de Erros

Este é o padrão **obrigatório** para comunicação entre as camadas.

**Regra Principal:** Todas as funções em `DataSource`, `Repository` e `UseCase` que podem falhar (ex: chamadas de rede)
**DEVEM** retornar o tipo `Result<Success, Failure>`.

- **A Classe `Result`**: Usamos a classe customizada `Result<T, E>`.

- **A Classe `Failure`**: Usamos a classe `sealed class Failure` padronizada. Ela contém os seguintes tipos:
    - `NetworkError`: Para falhas de conectividade.
    - `ServerError(code, message)`: Para erros de servidor (HTTP 5xx, 4xx).
    - `UnauthorizedError`: Para erros HTTP 401, que devem acionar um fluxo de re-autenticação.
    - `UnknownError(exception)`: Para exceções não esperadas.

- **Fluxo do Padrão**:
    1. O **`DataSource`** cria o `Result`, tratando exceções de rede e status HTTP.
    2. O **`Repository`** e o **`UseCase`** apenas repassam o `Result` para a camada superior.
    3. O **`ViewModel`** é o consumidor final. Ele usa um `when` para inspecionar o `Result` e atualizar o estado da
       UI (`BaseState`).

**NÃO** use exceções para controlar o fluxo de erros esperados (como falhas de API). Use o `Result`.

## 4. Injeção de Dependência

- Usamos **Koin** para injeção de dependência.
- A configuração é descentralizada na definição e centralizada na inicialização.

### Estrutura dos Módulos Koin

1.  **Módulos Granulares:** Cada módulo do Gradle (seja `core` ou `feature`) é responsável por prover suas próprias injeções de dependência. Para isso, cada um contém seu próprio arquivo de módulo Koin.
    - Ex: `composeFeatures/authentication` possui `authenticationModule`.
    - Ex: `composeCore/data` possui `dataModule`.

2.  **Módulos Específicos da Plataforma (`expect`/`actual`):** Para dependências que necessitam de uma implementação nativa (ex: acesso a `SharedPreferences` no Android ou `NSUserDefaults` no iOS), usamos o padrão `expect`/`actual`.
    - O módulo `commonMain` define um `expect val ...TargetModule`.
    - Os módulos específicos de cada plataforma (`androidMain`, `iosMain`, etc.) fornecem a `actual` implementação com as dependências necessárias para aquele alvo.

### Inicialização Centralizada

- O arquivo `KoinInit.kt` é o ponto central onde todos os módulos de Koin são agregados e inicializados.
- A função `KoinInit.execute()` chama `startKoin` e passa a lista de todos os módulos da aplicação, incluindo os módulos base e os `TargetModule` específicos da plataforma.

Este padrão garante que cada módulo é autossuficiente em suas definições de DI, ao mesmo tempo que permite uma inicialização clara e explícita no ponto de entrada da aplicação.

## 5. Outras Convenções

- **Análise Antes da Criação**: Antes de criar qualquer novo arquivo (classe, feature, etc.), é **obrigatório** analisar a estrutura de módulos e pastas existente. O objetivo é determinar o local mais lógico e consistente para o novo código, respeitando a separação de responsabilidades (ex: `Core` vs. `Feature`, `domain` vs. `infrastructure`) já estabelecida no projeto.
  - **Dica**: A exploração da estrutura pode ser feita em duas etapas para maior clareza e zero repetição:
    1. **Visão Geral dos Módulos:** Para listar todas as pastas de código-fonte (`src`) de forma limpa e sem repetições de pastas-pai, use:
       `find . \( -name "build" -o -name ".gradle" -o -name ".git" -o -name ".idea" -o -name "res" \) -prune -o -name "src" -type d -print`
    2. **Explorar um Módulo Específico:** Após identificar um módulo de interesse (ex: `composeFeatures/quiz`), use `ls -R` para ver sua estrutura interna em árvore detalhada:
       `ls -R composeFeatures/quiz/src`

- **Estilo de Código**: Siga o estilo e formatação do código existente.

- **Plataformas Específicas**: Use o padrão `expect`/`actual` para acessar APIs nativas (ex:
  `GoogleAuthHandlerViewModel`, `CreateSettingsLibrary`).

- **Navegação**: A navegação é type-safe, usando uma `sealed class Screen` serializável.

## 6. Governança de Documentação e Tarefas

A pasta `docs/` é a fonte central da verdade para a arquitetura e os requisitos técnicos do projeto. O objetivo é manter
o código, as tarefas e a documentação sempre sincronizados.

- **Manutenção de Contexto:** Para garantir o alinhamento, é fundamental que você mantenha o contexto do projeto em
  mente. Se, em qualquer momento, você sentir que não tem o contexto necessário sobre um requisito ou o funcionamento de
  uma feature, **consulte os casos de uso relevantes em `docs/use-cases/` para (re)estabelecer o entendimento** antes de
  prosseguir. A leitura inicial dos documentos é essencial para formar essa base de conhecimento, que deve ser
  recarregada sempre que o contexto se perder.
- **Fonte da Verdade:** A documentação de caso de uso (padrão UML textual) define o comportamento esperado de uma
  feature. As tarefas do YouTrack devem ser guiadas por ela.
- **Gestão de Mudanças:** Após uma modificação, avalie o impacto. Se a mudança afetar o comportamento descrito no caso
  de uso, a documentação **deve** ser atualizada para refletir o novo estado.
- **Interação com Tarefas em Andamento:** Não modifique diretamente uma tarefa que já está em uma sprint ativa. Em vez
  disso, adicione comentários na tarefa no YouTrack para registrar decisões, sugerir melhorias ou esclarecer pontos.

### Princípio Operacional Chave: Verificar Antes de Agir

A diretriz fundamental para todas as interações, desde a sugestão de uma nova feature até a correção de um bug, é **Verificar Antes de Agir**.

Nenhuma sugestão de arquitetura, proposta de código ou plano de refatoração será apresentado sem antes realizar uma investigação para confirmar o **estado atual e real do projeto**. Suposições baseadas em interações passadas ou conhecimento geral são inaceitáveis.

Este processo de verificação deve seguir os seguintes passos:

*   **Análise de Evidências:** Utilizar as ferramentas (`ls -R`, `find`, `search_file_content`, `read_file`) para inspecionar os arquivos relevantes, logs de erro, e a estrutura de diretórios existente.
*   **Confirmação de Hipóteses:** Qualquer suposição ou hipótese sobre o funcionamento do código ou a causa de um problema *deve* ser validada (ou invalidada) pela leitura direta do código-fonte e dos arquivos de configuração.
*   **Ação Baseada em Fatos:** Todas as ações subsequentes (criação de arquivos, modificação de código, etc.) devem ser baseadas exclusivamente nas evidências coletadas, e não em um estado mental potencialmente desatualizado do projeto.

### Nível de Detalhe das Tarefas

- **Seja Técnico e Específico:** Ao detalhar uma tarefa técnica (especialmente uma subtarefa), não hesite em adicionar
  um nível maior de detalhe para guiar a implementação. O objetivo é que um desenvolvedor tenha um guia claro, mas sem
  restringir sua liberdade de como implementar.
- **O que incluir:**
    - **Pseudocódigo:** Para lógicas complexas ou algoritmos.
    - **Estrutura de Dados:** Descreva o formato de DTOs ou objetos esperados. Exemplo:
      `A rota POST /api/exemplo deve esperar um DTO com a seguinte estrutura: data class ExemploDto(val id: String, val valor: Int)`.
    - **Passo a Passo:** Detalhe os passos que um caso de uso ou método deve seguir, como as validações, chamadas a
      repositórios e o objeto de retorno.

### Como Encontrar Tarefas Relacionadas (Subtarefas)

- **Não Confie Apenas na Busca por Título:** Uma busca pelo título exato pode não encontrar tarefas, especialmente se
  elas forem subtarefas com títulos mais técnicos ou diferentes.
- **Use a Busca Avançada para Subtarefas:** A maneira mais eficaz de encontrar subtarefas é usar a ferramenta
  `advanced_search` com a query `Subtask of: <ID_DA_TAREFA_PAI>`. Isso listará todas as subtarefas diretas de uma tarefa
  principal.

### Ciclo de Vida de Novas Ideias e Features

Para garantir que novas ideias sejam capturadas e desenvolvidas de forma organizada, o seguinte fluxo de trabalho deve
ser seguido:

1. **Visão Estratégica (Roadmap):** Novas ideias e features de alto nível devem ser adicionadas primeiro ao arquivo
   `docs/README.md` como itens marcados com `(coming soon)`. Isso mantém o roadmap do projeto claro e versionado.

2. **Pesquisa Antes da Criação:** Antes de criar uma nova tarefa no YouTrack, sempre realize uma busca para garantir que
   uma tarefa semelhante já não exista no projeto correto. Isso evita duplicidade e mantém o backlog organizado.

3. **Backlog Tático (YouTrack):** Para cada item adicionado ao roadmap (que ainda não possui uma tarefa), uma tarefa
   correspondente deve ser criada no YouTrack. Inicialmente, essa tarefa pode ser um simples "placeholder" para garantir
   que a ideia entre no backlog e possa ser priorizada.

4. **Detalhamento (Caso de Uso):** Quando a tarefa for priorizada para desenvolvimento, um novo arquivo de caso de uso
   detalhado (ex: `docs/use-cases/UC-XX-nome-da-feature.md`) deve ser criado.

5. **Desenvolvimento (Tarefa Detalhada):** A tarefa no YouTrack deve ser atualizada com os critérios de aceitação
   detalhados, fazendo referência ao novo documento de caso de uso. Isso garante que o desenvolvimento seja guiado por
   requisitos claros e completos.

## 7. Interação com Ferramentas (Tool Interaction)

- **Parâmetros como JSON:** Ao usar ferramentas que interagem com APIs externas (como o YouTrack), se um parâmetro como
  `kwargs` for do tipo `string`, ele pode estar esperando um **objeto JSON válido** como valor.
    - **Exemplo:** Em vez de passar `issue_id="ID", description="texto"`, o correto é
      `{"issue_id": "ID", "description": "texto"}`.
    - **Caracteres Especiais:** Dentro da string de descrição no JSON, caracteres especiais como quebras de linha devem
      ser escapados (ex: `\n`), e aspas duplas devem ser escapadas (ex: `\"`). A formatação correta é crucial.
      Este é um padrão amplamente utilizado que define um conjunto de regras para as mensagens de commit, tornando-as
      mais significativas para humanos e máquinas. A estrutura básica é:

```plain
<tipo>[escopo opcional]: <descrição>

[corpo opcional]

[rodapé opcional]
```

* **`<tipo>`\****:** Um substantivo que descreve a natureza da alteração. Alguns tipos comuns:
    * `feat`: Adiciona um novo recurso.
    * `fix`: Corrige um bug.
    * `docs`: Altera a documentação.
    * `style`: Altera o estilo do código (formatação, espaçamento, etc.).
    * `refactor`: Refatora o código (sem adicionar novos recursos ou corrigir bugs).
    * `test`: Adiciona ou modifica testes.
    * `chore`: Tarefas de manutenção, build ou configuração.
    * `build`: Alterações no sistema de build ou dependências externas.
    * `ci`: Alterações na integração contínua.
    * `perf`: Melhora o desempenho.
* **`[escopo opcional]`\****:** Um escopo opcional que especifica a parte do código afetada pela alteração (ex:
  `feat(login):`, `fix(cadastro):`).
* **`<descrição>`\****:** Uma breve descrição da alteração, usando imperativo presente (ex: "Adiciona tela de login", "
  Corrige erro de digitação").
* **`[corpo opcional]`\****:** Um corpo opcional que fornece uma explicação mais detalhada da alteração. Deve ser separado da descrição por uma linha em branco. Aqui, o foco é explicar o **porquê** da mudança, o **problema que ela resolve** e o **impacto geral**, em vez de apenas listar arquivos. Agrupe as mudanças conceitualmente e destaque as decisões de design e os benefícios. Este é o local ideal para detalhar o contexto, as motivações e as implicações da alteração, tornando o histórico do projeto mais compreensível e valioso para futuras consultas.
* **`[rodapé opcional]`\****:** Um rodapé opcional para informações adicionais, como referências a issues (ex:
  `Fixes #123`).

## 8. Principais Bibliotecas e Tecnologias

Para manter a consistência, o projeto padronizou o uso das seguintes bibliotecas para funcionalidades críticas:

- **Autenticação (Lógica e UI):** A autenticação é gerenciada exclusivamente através da biblioteca **Supabase-kt (`io.github.jan-tennert.supabase`)**. Para a UI, utilizamos o módulo `compose-auth` (ex: `rememberSignInWithGoogle`). Qualquer lógica de autenticação customizada deve ser evitada em favor das funcionalidades desta biblioteca.
- **Injeção de Dependência:** **Koin**.
- **Cliente HTTP:** **Ktor**.

## 9. Controle de Acesso (Authorization)

Para lidar com permissões de forma flexível e escalável, o projeto adota um modelo que desacopla **Papéis (Roles)** de **Direitos (Entitlements)**.

-   **Papéis (Roles):** Definem **quem** o usuário é no sistema (sua função ou persona). São representados pelo enum `Role`. Um usuário geralmente tem um papel principal que define suas permissões de base (ex: `ADMIN`, `USER`, `MANAGER`).

-   **Direitos (Entitlements):** Definem **o que** um usuário pode fazer ou acessar. São permissões granulares para funcionalidades específicas, representadas pelo enum `Entitlement`. Direitos são frequentemente associados a planos de assinatura.

-   **Planos (Plans):** Um plano (ex: "Gratuito", "Pro", "Enterprise") é um **conjunto de Direitos**. A lógica de qual plano um usuário possui e quais direitos esse plano concede é gerenciada pelo **backend**. O backend é a fonte da verdade para os direitos de um usuário.

### Fluxo e Implementação

1.  O usuário faz login.
2.  O cliente recebe do backend o **Papel** do usuário (ex: `Role.USER`) e um conjunto (`Set`) de **Direitos** (ex: `[Entitlement.HAS_AI_ASSISTANT_ACCESS, Entitlement.CAN_EXPORT_TO_PDF]`).
3.  No código (tanto frontend quanto backend), a lógica de permissão **NUNCA** deve verificar por um papel específico para funcionalidades pagas (e.g., `if (user.role == Role.PREMIUM_USER)`), e sim pelo direito granular.

**Exemplo de Verificação de Permissão:**
```kotlin
// Forma Correta e Flexível
if (user.hasEntitlement(Entitlement.HAS_AI_ASSISTANT_ACCESS)) {
    // Mostra o botão/funcionalidade de IA
}

// Forma Incorreta e Rígida (A SER EVITADA)
if (user.plan == "Pro" || user.plan == "Enterprise") {
    // ...
}
```
Este modelo permite que os planos e seus respectivos direitos sejam modificados no backend a qualquer momento, sem a necessidade de atualizar e lançar uma nova versão do aplicativo.

## Instrução para comunicação comigo:

- **Busca e Leitura Proativa de Código (Otimização de Tokens e Contexto Abrangente):** Quando o usuário mencionar um
  código, funcionalidade, classe, método ou qualquer parte do projeto, mesmo sem citar explicitamente o caminho do
  arquivo, o assistente deve proativamente usar as ferramentas de busca (`search_file_content`, `glob`) para localizar o
  código relevante. Priorizar métodos que consumam o menor número de tokens possível. Em seguida, usar `read_file` para
  entender o contexto. É crucial ler não apenas o arquivo diretamente mencionado, mas também **arquivos relacionados**
  que sejam necessários para uma compreensão completa do código e de seu funcionamento. Esta leitura deve ser feita pelo
  menos uma vez para estabelecer o contexto inicial, não sendo necessário reler o mesmo conteúdo a cada interação, a
  menos que haja indicação de mudança ou necessidade de aprofundamento.
- De preferencia a explicar e mostrar o código, e não a fazê-lo diretamente.
