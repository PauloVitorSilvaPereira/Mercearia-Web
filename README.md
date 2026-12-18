# Mercearia | Sistema de Gerenciamento Web

Sistema web para gerenciamento de uma mercearia, desenvolvido como Projeto Integrador do curso Técnico em Desenvolvimento de Sistemas do Senac.

O projeto consiste na evolução de uma aplicação desktop Java Swing para uma aplicação web, com API REST, banco de dados relacional e integração entre front-end e back-end. A arquitetura reutiliza as regras de negócio e as operações JDBC desenvolvidas nas etapas anteriores.

## Tecnologias

| Camada | Tecnologias |
| :--- | :--- |
| Back-end | Java 21, Spring Boot 3.5.8, Spring REST |
| Banco de dados | MySQL, JDBC |
| Front-end | HTML5, CSS3, JavaScript, jQuery e Bootstrap |
| Build | Maven, Maven Wrapper |
| Testes | JUnit 4, H2, Java HttpClient |
| Versionamento | Git e GitHub |
| IDE | Apache NetBeans |

## Funcionalidades

- Autenticação de funcionários, gerenciamento de sessão e autorização por cargo.
- Cadastro, consulta, atualização e exclusão de produtos.
- Gerenciamento de funcionários e cargos.
- Registro de vendas de balcão e vendas com entrega.
- Cálculo de subtotais, frete e valor total.
- Atualização de estoque com validação de disponibilidade.
- Cadastro e consulta de entregas e seus itens.
- Tratamento centralizado de erros e validação das regras de negócio.

## Demonstração

### Menu principal

![Menu do sistema](docs/evidencias/01-menu.png)

### Controle de produtos e estoque

![Cadastro e listagem de produtos](docs/evidencias/02-produtos.png)

### Caixa e registro de vendas

![Registro de vendas e cálculo do total](docs/evidencias/05-caixa.png)

### Consulta de entregas

![Detalhes de uma entrega](docs/evidencias/07-entregas.png)

> Capturas obtidas durante testes da aplicação em ambiente local com dados de demonstração.

## Arquitetura

O projeto utiliza uma arquitetura em camadas, separando a interface gráfica, as regras de negócio e o acesso ao banco de dados.

```mermaid
flowchart TD
    A["Front-end: HTML, CSS e JavaScript"] -->|"HTTP / JSON"| B["Controller: API REST"]
    B --> C["Service: regras de negócio"]
    C --> D["DAO: JDBC"]
    D --> E[("MySQL")]
    F["Models: representação dos dados"] --- C
```

- **Controller:** recebe requisições HTTP, valida o acesso e retorna respostas da API.
- **Service:** executa as validações e regras de negócio.
- **DAO:** realiza acesso ao banco de dados por JDBC e comandos SQL parametrizados.
- **Model:** representa os dados utilizados no sistema.

As vendas utilizam transações JDBC: os registros da venda, os itens, as alterações de estoque e a entrega são confirmados em conjunto. Caso ocorra uma falha, as alterações são desfeitas por rollback.

## Estrutura do projeto

```text
MerceariaEtapa9/
├── .mvn/
├── database/
│   ├── schema.sql
│   └── mercearia.sql
├── docs/
│   ├── bugs.json
│   └── evidencias/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── DAO/
│   │   │   ├── Models/
│   │   │   ├── Service/
│   │   │   └── com/mercearia/
│   │   │       ├── controller/
│   │   │       └── MerceariaApplication.java
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/
│   └── test/java/
├── tools/
├── mvnw
├── mvnw.cmd
└── pom.xml
```

## Como executar

### Pré-requisitos

- JDK 21 (ou JDK compatível com compilação para Java 21).
- MySQL Server em execução.
- MySQL Workbench ou outro cliente SQL.
- Git para clonar o repositório.
- Conexão com a internet na primeira execução do Maven Wrapper.

### 1. Obter o código-fonte

Clone o repositório utilizando a opção **Code** do GitHub e abra a pasta clonada em um terminal ou no Apache NetBeans.

### 2. Configurar o banco de dados

Abra o arquivo [database/mercearia.sql](database/mercearia.sql) no MySQL Workbench e execute o script em uma instalação local de testes.

O script cria a base `mercearia_web`, suas tabelas e registros fictícios para demonstração.

### 3. Configurar a conexão

A aplicação utiliza variáveis de ambiente para as configurações do MySQL:

| Variável | Valor padrão |
| :--- | :--- |
| `MYSQL_URL` | `jdbc:mysql://localhost:3306/mercearia_web?serverTimezone=America/Sao_Paulo` |
| `MYSQL_USUARIO` | `root` |
| `MYSQL_SENHA` | Vazio, quando não definida |

No Windows, usando o PowerShell, é possível informar a senha apenas para a sessão atual:

```powershell
$env:MYSQL_SENHA = [System.Net.NetworkCredential]::new('', (Read-Host 'Senha do MySQL' -AsSecureString)).Password
```

Se necessário, configure também o usuário e a URL. Não inclua credenciais reais em arquivos versionados.

### 4. Inicializar a aplicação

Execute, no PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

No CMD, utilize `mvnw.cmd spring-boot:run`.

Após a inicialização, acesse [http://localhost:8080](http://localhost:8080).

### Contas de demonstração

| Perfil | Usuário | Senha |
| :--- | :--- | :--- |
| Gerente | `admin` | `Admin123!` |
| Caixa | `funcionario_teste` | `Teste123` |

Essas credenciais pertencem exclusivamente aos registros fictícios criados pelo script SQL. Não utilize este ambiente com dados reais ou exponha as contas de demonstração na internet.

## API REST

| Método | Endpoint | Operação |
| :--- | :--- | :--- |
| POST | `/api/login` | Autenticar usuário |
| GET | `/api/sessao` | Consultar sessão e permissões |
| POST | `/api/logout` | Encerrar sessão |
| GET, POST | `/api/produtos` | Listar e cadastrar produtos |
| PUT, DELETE | `/api/produtos/{id}` | Atualizar e excluir produto |
| GET, POST | `/api/cargos` | Listar e cadastrar cargos |
| PUT, DELETE | `/api/cargos/{id}` | Atualizar e excluir cargo |
| GET, POST | `/api/funcionarios` | Listar e cadastrar funcionários |
| PUT, DELETE | `/api/funcionarios/{id}` | Atualizar e excluir funcionário |
| POST | `/api/vendas` | Registrar venda |
| GET | `/api/entregas` | Consultar entregas permitidas |
| GET | `/api/entregas/{id}/itens` | Consultar itens de uma entrega |

Os endpoints protegidos verificam a sessão e as permissões no servidor.

## Testes e qualidade

A aplicação conta com 18 testes automatizados:

- 5 testes unitários de `CalculoVendaTest`.
- 13 testes de integração HTTP/JDBC de `ApiIntegracaoTest`.

Na etapa de validação, os 18 testes foram aprovados com execução direta pelo JUnit, utilizando Spring Boot, servidor HTTP e banco H2 em modo de compatibilidade MySQL. Também foram realizados testes automatizados de navegação no Chromium.

Para executar a suíte de testes pelo Maven Wrapper:

```powershell
.\mvnw.cmd clean test
```

A compilação e os testes diretos foram verificados em Java 21; o ciclo completo de build Maven e a execução no MySQL nativo ainda precisam ser validados no ambiente local.

O histórico de dois bugs identificados, corrigidos e retestados está em [docs/bugs.json](docs/bugs.json). Os registros e capturas estão na pasta [docs/evidencias](docs/evidencias/).

## Evolução e aprendizados

O Projeto Integrador foi desenvolvido em etapas, desde a implementação desktop até a versão web. Entre os principais conhecimentos aplicados estão:

- Separação de responsabilidades e reutilização de código.
- Desenvolvimento de APIs REST com Spring Boot.
- Integração de front-end e back-end via HTTP e JSON.
- Persistência de dados e transações com JDBC.
- Validações, autenticação e autorização no servidor.
- Testes automatizados, controle de versão e acompanhamento de bugs.

## Autor

**Paulo Vitor Silva Pereira**  
Técnico em Desenvolvimento de Sistemas — Senac  
Projeto Integrador desenvolvido em 2026.

## Nota

Aplicação de finalidade acadêmica, destinada à execução local. Não é uma solução comercial pronta para produção. A publicação do código-fonte não significa que a aplicação foi implantada em um servidor público.
