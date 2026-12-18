# Mercearia — Etapa 9
Projeto Integrador | Senac | Paulo Vitor Silva Pereira

## Executar rapidamente no Windows

1. Extraia todo o ZIP em `C:\Projetos\Etapa9` (fora do OneDrive). Entre na pasta MerceariaEtapa9.
2. Confirme que o Java 21 ou superior está no PATH: `java -version`. O pacote foi compilado para Java 21.
3. Abra o MySQL Workbench, conecte ao MySQL local e execute **database/mercearia.sql**. Isso cria a base separada `mercearia_web`, sem apagar a base antiga `mercearia`. Execute em uma instalação local de teste.
4. Clique duas vezes em **iniciar.bat**. Informe a senha do MySQL quando solicitado; não é a senha do sistema. Se a variável MYSQL_SENHA já estiver definida, ela será utilizada. O padrão de usuário é root.
5. Aguarde a mensagem Tomcat started on port 8080 e acesse http://localhost:8080/.
6. Entre com o usuário de demonstração **admin** e senha **Admin123!** (gerente). Alternativamente, **funcionario_teste** / **Teste123** (caixa). São contas fictícias exclusivamente para o ambiente local. Altere a senha pelo cadastro de funcionários antes de usar dados reais.
7. Encerre com Ctrl+C no terminal. Use **testar.bat** para reproduzir os 18 testes, sem usar/modificar o MySQL.

A pasta executar contém os JARs pré-compilados e bibliotecas para executar sem Maven; ela não é a fonte oficial e deve ser regenerada após editar código.

## Abrir e modificar no NetBeans

File > Open Project, selecione a pasta MerceariaEtapa9 que contém pom.xml.
JDK 21 (ou 23) compatível; projeto Maven; Spring Boot 3.5.8.
Configure a variável MYSQL_SENHA no ambiente e reinicie a IDE se necessário.
Execute pelo CMD (a partir desta pasta):
```bat
mvnw.cmd clean test
mvnw.cmd spring-boot:run
mvnw.cmd clean package
java -jar target\mercearia-1.0.0.jar
```
O Maven Wrapper baixa Maven e dependências na primeira execução.
No NetBeans, Clean and Build executa o Maven; se Run não estiver disponível, use o comando acima. Não é necessário abrir os HTML diretamente.
Se a porta 8080 estiver ocupada, encerre o outro projeto ou altere server.port em application.properties.
Se o banco estiver em outro endereço/usuário, defina MYSQL_URL e MYSQL_USUARIO antes de executar. Não inclua senhas no Git.

## Estrutura e funcionalidades

- src/main/java/Models: dados da aplicação.
- DAO: comandos SQL preparados, leitura e escrita do banco.
- Service: validação, permissões, cálculo, autenticação e transações.
- com/mercearia/controller: API REST e tratamento centralizado de erros.
- src/main/resources/static: as oito páginas da etapa 8, JavaScript integrado e bibliotecas locais.
- src/test/java: CalculoVendaTest (5 testes originais) e ApiIntegracaoTest (13 casos HTTP/JDBC).
- database: schema e script de instalação MySQL.
- docs: ticket de bugtracking local e evidências de compilação e testes.
- tools/bugtracker.py: CLI para registrar/listar/encerrar bugs com evidências.

A sessão é mantida no servidor (cookie HttpOnly); o servidor valida permissões a cada operação.
O carrinho ainda pode ser temporariamente armazenado no sessionStorage, sem senha nem autorização.
Os preços são buscados no banco, e a venda/estoque/itens/entrega são confirmados em uma única transação.
As operações de exclusão respeitam chaves estrangeiras. Gerente inicial protegido. Entregas de outros funcionários não ficam visíveis para o caixa.
Senhas novas e as contas demo utilizam PBKDF2; senhas MD5 legadas são atualizadas em login válido.
O sistema é acadêmico, local; não foi preparado para exposição pública (HTTPS, proteção anti-tentativas, auditoria, segurança adicional).

## API
| Método | Rota | Ação |
|---|---|---|
| POST | /api/login | autentica e cria sessão |
| GET | /api/sessao | informações e permissões |
| POST | /api/logout | encerra sessão |
| GET/POST | /api/produtos | lista/cadastra |
| PUT/DELETE | /api/produtos/{id} | edita/exclui |
| GET/POST | /api/cargos | lista/cadastra |
| PUT/DELETE | /api/cargos/{id} | edita/exclui |
| GET/POST | /api/funcionarios | lista/cadastra |
| PUT/DELETE | /api/funcionarios/{id} | edita/exclui |
| POST | /api/vendas | fecha venda, opcionalmente entrega |
| GET | /api/entregas | consulta entregas permitidas |
| GET | /api/entregas/{id}/itens | consulta itens |

## Testes e versionamento
Os 18 testes foram executados com JUnit, Spring Boot e H2 em modo MySQL (JDBC real).
Os 12 cenários do plano anterior foram convertidos em testes HTTP automatizados.
O cenário adicional CT13 revelou um erro de quantidade fracionária, corrigido e retestado. Um segundo bug de empacotamento, que gerava HTTP 404, também foi corrigido.
O navegador Chromium foi automatizado em uma base H2 isolada: login, cadastros, venda, entrega e logout. O MySQL nativo e a execução no Windows do aluno ainda precisam de validação local.
A compilação foi feita via ECJ para Java 21; a execução direta dos testes e sua repetição com os JARs portáteis retornaram OK (18 tests).
Maven convencional necessita acesso às dependências e JDK completo. Não se declara build Maven concluído.
O repositório Git local foi iniciado e tem commits reais. Não há remoto GitHub configurado.
Abra o terminal e execute `git log --oneline` e `git status` para evidências.
Para publicar, crie um repositório vazio privado no GitHub, copie a URL e use:
```bat
git remote add origin URL_DO_SEU_REPOSITORIO
git push -u origin main
```
O bugtracker local funciona com Python 3: `python tools/bugtracker.py listar`.
O histórico do ticket está em docs/bugs.json; as saídas estão em docs/evidencias.
