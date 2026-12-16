# Sistema de Ficha de EPI - CESMAC

## Integrantes
- Ramon Oliveira Barbosa
- Carlos Eduardo Lyra Rodrigues

## Links do Projeto

| Item | Link |
| :--- | :--- |
| Repositório público no GitHub | `https://github.com/RamonSoftware/EPI-CESMAC.02` |
| Site publicado no Render | `https://ficha-epi-cesmac.onrender.com` |

> Substitua os dois endereços acima pelos links reais após criar o repositório e publicar o serviço (passo a passo na seção [Publicação no Render](#publicação-no-render)).

---

## Descrição do Projeto
Sistema modular em Java 17 para controle de Fichas de EPI (Equipamento de Proteção Individual), estruturado em dois módulos Maven independentes:

- **`epi-core`** (`epi-core-1.0.0.jar`): biblioteca reutilizável sem dependências de Spring ou Thymeleaf, contendo modelos normalizados, DAOs em JDBC puro (`PreparedStatement`), camada de serviços/regras de negócio, tratamento de exceções e inicializador de banco.
- **`epi-web`** (`epi-web-1.0.0.jar`): aplicação Web em Spring Boot 3.2.5 + Thymeleaf que consome `epi-core` como dependência Maven.

---

## Como o JAR (`epi-core-1.0.0.jar`) substitui a DLL

Em projetos Java multiplataforma, bibliotecas reutilizáveis são distribuídas no formato **JAR** (Java Archive) em vez de DLLs nativas do Windows:

1. O módulo [`epi-core/pom.xml`](epi-core/pom.xml) empacota as camadas de domínio, persistência JDBC e regras de negócio em `epi-core/target/epi-core-1.0.0.jar`, sem nenhuma dependência de Spring Web ou Thymeleaf.
2. O módulo [`epi-web/pom.xml`](epi-web/pom.xml) declara `com.example:epi-core:1.0.0` como dependência e injeta seus serviços na classe [`CoreConfig.java`](epi-web/src/main/java/com/example/fichaepi/web/config/CoreConfig.java).
3. A classe [`MainConsole.java`](epi-core/src/main/java/com/example/fichaepi/core/MainConsole.java) demonstra o reuso da biblioteca via console, consumindo a fachada [`EpiFacade.java`](epi-core/src/main/java/com/example/fichaepi/core/service/EpiFacade.java) de forma totalmente independente da interface Web.

---

## Estrutura de Módulos

```text
epi-cesmac/
├── pom.xml                                        # POM pai (multi-módulo)
├── .gitignore
├── Dockerfile                                     # Build e execução em contêiner (usado no Render)
├── render.yaml                                    # Blueprint do serviço no Render
├── README.md
├── epi-core/                                      # Biblioteca reutilizável (JAR / "DLL" Java)
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/example/fichaepi/core/
│       │   │   ├── MainConsole.java               # Cliente console consumindo epi-core
│       │   │   ├── model/                         # EntidadeBase, StatusFicha, Cargo, Colaborador, Equipamento, FichaEpi, Usuario
│       │   │   ├── dao/                           # GenericDAO<T> e interfaces específicas
│       │   │   ├── dao/jdbc/                      # AbstractJdbcDAO<T> e implementações JDBC puro
│       │   │   ├── service/                       # Regras de negócio, validações e EpiFacade
│       │   │   ├── exception/                     # EpiException, ValidacaoException, RegistroNaoEncontradoException
│       │   │   └── util/                          # ConnectionFactory, DataUtil, DatabaseInitializer
│       │   └── resources/
│       │       ├── db.properties                  # URL, driver, usuário e senha do banco
│       │       └── db/
│       │           ├── schema.sql                 # DDL normalizado (3FN) - fonte única de verdade
│       │           └── data.sql                   # Carga inicial idempotente
│       └── test/java/com/example/fichaepi/core/   # Testes JUnit 5 (DAOs, validações e status)
└── epi-web/                                       # Aplicação Web Spring Boot + Thymeleaf
    ├── pom.xml
    └── src/
        ├── main/
        │   ├── java/com/example/fichaepi/web/
        │   │   ├── FichaEpiApplication.java
        │   │   ├── config/CoreConfig.java         # Declara os beans do epi-core no Spring
        │   │   └── controller/                    # GlobalExceptionHandler + 5 controllers (Auth + 4 entidades)
        │   └── resources/
        │       ├── application.properties
        │       ├── static/                        # CSS e JS
        │       └── templates/                     # Telas Thymeleaf (auth/login.html, auth/cadastro.html, etc.)
        └── test/java/com/example/fichaepi/web/    # Testes integrados com MockMvc
```

---

## Modelo de Banco de Dados (3FN)

O esquema é criado e populado de forma idempotente pela classe [`DatabaseInitializer.java`](epi-core/src/main/java/com/example/fichaepi/core/util/DatabaseInitializer.java) a partir dos scripts únicos [`schema.sql`](epi-core/src/main/resources/db/schema.sql) e [`data.sql`](epi-core/src/main/resources/db/data.sql).

Além das tabelas e restrições (`PRIMARY KEY`, `UNIQUE`, `FOREIGN KEY ... ON DELETE RESTRICT`, `CHECK`), o `schema.sql` cria índices nas chaves estrangeiras e na data de validade. A inicialização roda em uma única transação (se algo falhar, nada é aplicado pela metade).

> **Migração do esquema antigo:** caso possua uma pasta `./banco` gerada pela versão anterior do projeto, apague-a antes de iniciar a aplicação para que o novo esquema normalizado seja criado do zero.

```mermaid
erDiagram
    CARGO {
        int id PK
        varchar nome UK "NOT NULL"
        varchar departamento
    }
    COLABORADOR {
        int id PK
        varchar nome "NOT NULL"
        varchar matricula UK "NOT NULL"
        int cargo_id FK "NOT NULL"
    }
    EQUIPAMENTO {
        int id PK
        varchar nome "NOT NULL"
        varchar categoria
        varchar norma
        text descricao
        int validade_padrao_meses "NOT NULL, CHECK > 0"
    }
    USUARIO {
        int id PK
        varchar nome "NOT NULL"
        varchar email UK "NOT NULL"
        varchar senha_hash "NOT NULL"
        timestamp criado_em
    }
    FICHA_EPI {
        int id PK
        int colaborador_id FK "NOT NULL"
        int equipamento_id FK "NOT NULL"
        int usuario_id FK "quem cadastrou"
        date data_entrega "NOT NULL"
        date validade "NOT NULL, CHECK >= data_entrega"
    }

    CARGO ||--o{ COLABORADOR : "possui"
    COLABORADOR ||--o{ FICHA_EPI : "recebe"
    EQUIPAMENTO ||--o{ FICHA_EPI : "consta em"
    USUARIO ||--o{ FICHA_EPI : "cadastra"
```

---

## Como Executar

### 1. Compilar, rodar testes e gerar os JARs
```bash
mvn clean package
```
Artefatos gerados:
- Biblioteca reutilizável: `epi-core/target/epi-core-1.0.0.jar`
- Aplicação Web executável: `epi-web/target/epi-web-1.0.0.jar`

### 2. Executar a aplicação Web
```bash
java -jar epi-web/target/epi-web-1.0.0.jar
```
Ou via Maven:
```bash
mvn -pl epi-web spring-boot:run
```
Acesse no navegador: **http://localhost:8080**

Console H2 local (opcional): defina `H2_CONSOLE_ENABLED=true` e acesse **http://localhost:8080/h2-console**

### 3. Executar o cliente Console consumindo `epi-core-1.0.0.jar` (sem Web)
No Windows (PowerShell):
```powershell
java -cp "epi-core\target\epi-core-1.0.0.jar;$env:USERPROFILE\.m2\repository\com\h2database\h2\2.2.224\h2-2.2.224.jar" com.example.fichaepi.core.MainConsole
```
No Linux/macOS:
```bash
java -cp "epi-core/target/epi-core-1.0.0.jar:$HOME/.m2/repository/com/h2database/h2/2.2.224/h2-2.2.224.jar" com.example.fichaepi.core.MainConsole
```

---

## Banco de Dados e Configuração

Por padrão, [`db.properties`](epi-core/src/main/resources/db.properties) usa H2 em arquivo local com `MODE=PostgreSQL` (zero instalação). Os parâmetros de conexão podem ser sobrescritos **sem alterar o código**, nesta ordem de prioridade:

1. Propriedades de sistema: `-Depi.db.url`, `-Depi.db.user`, `-Depi.db.password`, `-Depi.db.driver`
2. Variáveis de ambiente: `EPI_DB_URL`, `EPI_DB_USER`, `EPI_DB_PASSWORD`, `EPI_DB_DRIVER` ou `DATABASE_URL`
3. Arquivo `db.properties`

Para usar um PostgreSQL real, basta definir a URL (o driver já está incluído no `epi-core`). Os dois formatos abaixo são aceitos:
```bash
export DATABASE_URL="postgres://usuario:senha@host:5432/epi_db"
# ou
export EPI_DB_URL="jdbc:postgresql://localhost:5432/epi_db"
export EPI_DB_USER="usuario"
export EPI_DB_PASSWORD="senha"
```
As tabelas e a carga inicial são criadas automaticamente na primeira execução.

Outras variáveis da aplicação Web: `PORT` (porta HTTP, padrão `8080`) e `H2_CONSOLE_ENABLED=true` (liga o console do H2, desativado por padrão).

---

## Publicação no Render

O repositório já contém o [`Dockerfile`](Dockerfile) e o blueprint [`render.yaml`](render.yaml).

1. Crie um repositório **público** no GitHub e envie o projeto:
   ```bash
   git init
   git add .
   git commit -m "Sistema de Ficha de EPI - CESMAC"
   git branch -M main
   git remote add origin https://github.com/RamonSoftware/EPI-CESMAC.02.git
   git push -u origin main
   ```
2. No [Render](https://render.com), escolha **New + > Blueprint** (ou **New + > Web Service**) e conecte o repositório. O Render detecta o `Dockerfile` automaticamente.
3. Aguarde o build. O endereço público `https://<nome-do-servico>.onrender.com` aparece no topo do painel do serviço.
4. Copie os links do GitHub e do Render para a seção **Links do Projeto** deste README.

> **Dados no plano gratuito:** o disco do Render gratuito é efêmero, então o H2 em arquivo volta à carga inicial a cada novo deploy ou reinício. Para dados permanentes, crie um banco PostgreSQL no Render e defina a variável `DATABASE_URL` com a *Internal Database URL* dele no serviço web.
> O plano gratuito também "adormece" o serviço após alguns minutos sem acesso; o primeiro acesso depois disso pode levar cerca de um minuto.

---

## Autenticação e Segurança

O sistema usa **Spring Security** com as seguintes características:

- **Cadastro de usuário** (`/auth/cadastro`): valida nome, e-mail único e senha mínima de 6 caracteres
- **Login** (`/auth/login`): autenticação por e-mail e senha
- **Logout** (`/auth/logout`): encerra a sessão via POST com token CSRF
- **Hash de senha**: BCrypt (`BCryptPasswordEncoder`) — senhas nunca são armazenadas em texto puro
- **Proteção de rotas**: todas as rotas (exceto `/auth/**` e recursos estáticos) exigem autenticação
- **Auditoria**: cada ficha de EPI registra o `usuario_id` de quem a cadastrou (chave estrangeira em `FICHA_EPI`)
- **CSRF**: habilitado por padrão em todos os formulários POST (injetado automaticamente pelo Thymeleaf)

### Credenciais de Teste

O `data.sql` insere um usuário administrador padrão na primeira execução:

| Campo | Valor |
| :--- | :--- |
| E-mail | `admin@cesmac.com` |
| Senha | `admin123` |

> Recomenda-se cadastrar um novo usuário em `/auth/cadastro` para testar o fluxo completo.

---

## Rotas do Sistema (CRUD Completo)

| Entidade | Rota | Método | Descrição |
| :--- | :--- | :--- | :--- |
| Auth | `/auth/login` | `GET` | Tela de login |
| Auth | `/auth/login` | `POST` | Autentica usuário (form login) |
| Auth | `/auth/cadastro` | `GET` | Formulário de cadastro de usuário |
| Auth | `/auth/cadastro` | `POST` | Cadastra novo usuário (valida senha e e-mail único) |
| Auth | `/auth/logout` | `POST` | Encerra sessão (requer CSRF) |
| Dashboard | `/` | `GET` | Indicadores das 4 tabelas, resumo por categoria e 5 fichas recentes |
| Fichas | `/fichas` | `GET` | Listagem de fichas (com parâmetro opcional `?busca=`) |
| Fichas | `/fichas/novo` | `GET` | Formulário de emissão com seleção de colaborador e EPI |
| Fichas | `/fichas` | `POST` | Valida e cadastra nova ficha (`validade >= data_entrega`) |
| Fichas | `/fichas/detalhes/{id}` | `GET` | Detalhes individuais da ficha e status calculado |
| Fichas | `/fichas/editar/{id}` | `GET` | Formulário de edição da ficha |
| Fichas | `/fichas/atualizar/{id}` | `POST` | Atualiza dados da ficha |
| Fichas | `/fichas/excluir/{id}` | `POST` | Remove a ficha (exclusão apenas via POST) |
| Colaboradores | `/colaboradores` | `GET` | Listagem e formulário de cadastro de colaboradores |
| Colaboradores | `/colaboradores/detalhes/{id}` | `GET` | Exibe detalhes do colaborador |
| Colaboradores | `/colaboradores` | `POST` | Cadastra colaborador validando cargo e matrícula única |
| Colaboradores | `/colaboradores/editar/{id}` | `GET` | Carrega colaborador no formulário para edição |
| Colaboradores | `/colaboradores/atualizar/{id}` | `POST` | Atualiza colaborador |
| Colaboradores | `/colaboradores/excluir/{id}` | `POST` | Exclui colaborador (bloqueado se houver fichas vinculadas) |
| Cargos | `/cargos` | `GET` | Listagem e formulário de cadastro de cargos |
| Cargos | `/cargos/detalhes/{id}` | `GET` | Exibe detalhes do cargo |
| Cargos | `/cargos` | `POST` | Cadastra cargo validando nome único |
| Cargos | `/cargos/editar/{id}` | `GET` | Carrega cargo para edição |
| Cargos | `/cargos/atualizar/{id}` | `POST` | Atualiza cargo |
| Cargos | `/cargos/excluir/{id}` | `POST` | Exclui cargo (bloqueado se houver colaboradores vinculados) |
| Equipamentos | `/equipamentos` | `GET` | Catálogo visual de EPIs e formulário de cadastro |
| Equipamentos | `/equipamentos/detalhes/{id}` | `GET` | Exibe detalhes do equipamento |
| Equipamentos | `/equipamentos` | `POST` | Cadastra novo EPI com validade padrão em meses |
| Equipamentos | `/equipamentos/editar/{id}` | `GET` | Carrega equipamento para edição |
| Equipamentos | `/equipamentos/atualizar/{id}` | `POST` | Atualiza equipamento |
| Equipamentos | `/equipamentos/excluir/{id}` | `POST` | Exclui equipamento (bloqueado se houver fichas vinculadas) |
