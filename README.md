# compatibilidade-api

Repositório: [github.com/RaphaelStark/compatibilidadeapi-teste](https://github.com/RaphaelStark/compatibilidadeapi-teste)

Exemplo de testes de **compatibilidade entre APIs** com **Rest Assured**, **Cucumber** (Gherkin em português), **JUnit Platform** e **Allure Report**.

## Pré-requisitos

- **JDK 17+** (o projeto compila com bytecode 17; o Gradle usa o JDK do ambiente).
- Conexão com a internet para chamar as APIs públicas de exemplo e para baixar o Allure na primeira execução do relatório.

### Docker (opcional, recomendado para o mesmo resultado em qualquer SO)

Com **Docker** e **Docker Compose**, o projeto roda em **Linux** com a imagem oficial [**gradle:8.11.1-jdk17**](https://hub.docker.com/_/gradle) (Gradle **8.11.1** + **JDK 17**). O container usa o comando `gradle` da imagem — não o `./gradlew` 9.x — para evitar falhas do Kotlin DSL (`ClasspathEntrySnapshotter`) que podem aparecer com Gradle 9 em ambiente containerizado. No seu Mac, continue usando **`./gradlew`** (Gradle 9.1) normalmente.

**Requisito:** [Docker Desktop](https://www.docker.com/products/docker-desktop/) (ou Docker Engine + Compose plugin).

Na raiz do repositório:

| Comando | Descrição |
|--------|-----------|
| `docker compose build` | Constrói a imagem `compatibilidade-api-tests:latest`. |
| `docker compose run --rm tests` | Executa `cleanAllure`, testes e `allureReport`. Os artefatos ficam em **`./build`** no seu computador (volume montado), inclusive `build/reports/allure-report/allureReport`. |

Equivalente em duas etapas sem Compose:

```bash
docker build -t compatibilidade-api-tests .
docker run --rm \
  -v "$(pwd)/build:/workspace/build" \
  -v gradle-home:/home/gradle/.gradle \
  compatibilidade-api-tests
```

No **Windows (PowerShell)** use `${PWD}` ou o caminho completo em vez de `$(pwd)` no bind de `build`.

**Nota:** o primeiro uso pode demorar (download de dependências Maven). O volume `gradle-home` no Compose guarda o cache do Gradle (`~/.gradle` do usuário `gradle` na imagem) entre execuções.

#### Consultar o relatório Allure após rodar no Docker

O relatório **não fica “dentro” do container de forma isolada**: o diretório `./build` do projeto é montado no container, então, ao terminar `docker compose run --rm tests`, o HTML já está na **sua máquina**, em:

`build/reports/allure-report/allureReport/`

| Forma | O que fazer |
|--------|----------------|
| **Abrir o arquivo** | Abra `index.html` nessa pasta no navegador (duplo clique). Se o Allure estiver com `singleFile`, use o `.html` principal gerado na mesma pasta. |
| **macOS (Terminal)** | `open build/reports/allure-report/allureReport/index.html` |
| **Servidor HTTP simples** | Na pasta do relatório: `python3 -m http.server 8080` — depois acesse `http://localhost:8080` no navegador. |
| **Allure via Gradle (no host)** | Com o `build/` já gerado pelo Docker, na raiz do projeto: `./gradlew allureServe` — sobe o servidor do Allure e abre o navegador (usa o JDK/Gradle do Mac, não exige abrir arquivo manualmente). |

**Windows:** abra o `index.html` pelo Explorer ou use `start build\reports\allure-report\allureReport\index.html` no **cmd**.

## Comandos principais

Na raiz do projeto:

| Comando | Descrição |
|--------|-----------|
| `./gradlew test` | Executa apenas a suíte de testes (Cucumber via `CucumberTest`). |
| `./gradlew test allureReport` | Roda os testes e gera o **relatório HTML do Allure** em `build/reports/allure-report/allureReport`. |
| `./gradlew cleanAllure test allureReport` | **Limpa** resultados e relatório Allure anteriores, executa os testes e gera o relatório de novo (útil quando o HTML ficou desatualizado ou vazio). |
| `./gradlew clean test allureReport` | **Limpa todo o diretório `build/`** (inclui compilação), depois testes e relatório Allure. |
| `./gradlew allureServe` | Sobe um servidor local e abre o relatório Allure no navegador. **Não executa os testes sozinho**; use depois de `./gradlew test` ou combine com o fluxo acima. |
| `./gradlew cleanAllure` | Remove só artefatos do Allure: `build/allure-results`, `build/reports/allure-report`, `build/copy-categories` e `allure-results` na raiz (se existir). |

### Onde abrir o relatório

- Pasta gerada: **`build/reports/allure-report/allureReport`**
- Abra o `index.html` (ou o relatório em arquivo único, conforme a configuração `singleFile` do Allure).
- Se os testes rodaram **no Docker**, use a subseção **Consultar o relatório Allure após rodar no Docker** acima (mesma pasta no host).

### Atalho recomendado para relatório “limpo”

```bash
./gradlew cleanAllure test allureReport
```

Depois abra o HTML em `build/reports/allure-report/allureReport` ou use `./gradlew allureServe` para visualizar no navegador.

## Executar na IDE

1. Abra a pasta do projeto como projeto **Gradle** (importação automática do wrapper em IDEs como IntelliJ IDEA ou VS Code / Cursor com **Extension Pack for Java**).
2. Localize a classe **`src/test/java/br/com/exemplo/compat/CucumberTest.java`** — é a suíte JUnit que inclui o engine **Cucumber** e carrega os `.feature` em `src/test/resources/features/`.
3. Execute com **Run Test** / **Debug** na classe ou no ícone ao lado do nome da classe.

**Observação:** os `systemProperty` definidos no `build.gradle.kts` (Allure e plugin do Cucumber) aplicam-se quando os testes rodam pela tarefa **`test` do Gradle**. Se rodar só pela IDE e o relatório Allure ficar incompleto, use `./gradlew test` ou `./gradlew cleanAllure test allureReport` para o mesmo comportamento da linha de comando.

## Estrutura relevante

- Features: `src/test/resources/features/`
- Step definitions: `src/test/java/br/com/exemplo/compat/steps/`
- Configuração Cucumber / Allure: `src/test/resources/cucumber.properties`, `src/test/resources/allure.properties`, `src/test/resources/categories.json`
- Container: `Dockerfile`, `docker-compose.yml`, `.dockerignore`
