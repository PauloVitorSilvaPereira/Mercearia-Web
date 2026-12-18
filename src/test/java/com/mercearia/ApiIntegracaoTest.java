package com.mercearia;
import DAO.ConectaDAO;
import Models.SenhaSegura;
import org.junit.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.servlet.context.ServletWebServerApplicationContext;
import com.fasterxml.jackson.databind.*;
import java.net.*;
import java.net.http.*;
import java.nio.file.*;
import static org.junit.Assert.*;

// Exercita HTTP real, Spring Boot, Services e JDBC em banco H2 isolado (modo MySQL).
public class ApiIntegracaoTest {
    static ServletWebServerApplicationContext app;
    static String base;
    static ObjectMapper json=new ObjectMapper();
    HttpClient http;
    static String seedHash=SenhaSegura.hash("Teste123");
    @BeforeClass public static void iniciar(){
        app=(ServletWebServerApplicationContext)SpringApplication.run(MerceariaApplication.class,"--server.port=0","--spring.main.banner-mode=off");
        base="http://127.0.0.1:"+app.getWebServer().getPort();
    }
    @AfterClass public static void encerrar(){if(app!=null)app.close();System.clearProperty("MYSQL_URL"); System.clearProperty("MYSQL_USUARIO");System.clearProperty("MYSQL_SENHA");}
    @Before public void banco() throws Exception{
        System.setProperty("MYSQL_URL","jdbc:h2:mem:teste_"+System.nanoTime()+";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1");
        System.setProperty("MYSQL_USUARIO","sa");System.setProperty("MYSQL_SENHA","");
        String sql=Files.readString(Path.of("database/schema.sql")).replaceAll("(?m)^--.*$","").replaceAll("(?i)CREATE DATABASE[^;]+;","").replaceAll("(?i)USE mercearia_web;","").replace(" ENGINE=InnoDB","");
        try(var c=new ConectaDAO().connectDB();var st=c.createStatement()){
            for(String cmd:sql.split(";"))if(!cmd.isBlank())st.execute(cmd);
            st.execute("INSERT INTO cargos(id,cargo,descricao,salario,permissoes) VALUES (1,'Gerente','Gerente',3500,'produtos,funcionarios,cargos,caixa,entregas'),(2,'Caixa','Caixa',1800,'caixa,entregas')");
            try(var p=c.prepareStatement("INSERT INTO usuarios(id,login,senha) VALUES (1,'admin',?),(2,'caixa',?)")){p.setString(1,seedHash);p.setString(2,seedHash);p.executeUpdate();}
            st.execute("INSERT INTO funcionarios(id,nome,cpf,telefone,usuarios_id,cargos_id,email) VALUES(1,'Gerente','00000000000','21900000000',1,1,'a@example.invalid'),(2,'Caixa','00000000001','21900000001',2,2,'b@example.invalid')");
            st.execute("INSERT INTO produtos(id,nome,dataDeVencimento,peso,marca,fornecedor,estoque,valor) VALUES (1,'Arroz','2027-12-31','1kg','Teste','Teste',20,5.99),(2,'Feijao','2027-12-31','1kg','Teste','Teste',16,6.99)");
            for(String tabela:new String[]{"cargos","usuarios","funcionarios","produtos"}) st.execute("ALTER TABLE "+tabela+" ALTER COLUMN id RESTART WITH 10");
        }
        http=HttpClient.newBuilder().cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).build();
    }
    HttpResponse<String> req(String metodo,String rota,String body,int status)throws Exception{
        var b=HttpRequest.newBuilder(URI.create(base+rota)).header("Content-Type","application/json");
        var r=http.send(b.method(metodo,body==null?HttpRequest.BodyPublishers.noBody():HttpRequest.BodyPublishers.ofString(body)).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(rota+" resposta: "+r.body(),status,r.statusCode());return r;
    }
    void login(String user)throws Exception {req("POST","/api/login","{\"login\":\""+user+"\",\"senha\":\"Teste123\"}",200);}
    int numero(String sql)throws Exception{try(var c=new ConectaDAO().connectDB();var st=c.createStatement();var r=st.executeQuery(sql)){r.next();return r.getInt(1);}}
    String produto(double preco){return "{\"nome\":\"Cafe\",\"dataDeVencimento\":\"2027-12-31\",\"peso\":\"500g\",\"marca\":\"Teste\",\"fornecedor\":\"Teste\",\"estoque\":10,\"valor\":"+preco+"}";}
    String itens="{\"itens\":[{\"idProduto\":1,\"quantidade\":2},{\"idProduto\":2,\"quantidade\":3}]}";
    String entrega(double frete,String telefone){return itens.substring(0,itens.length()-1)+",\"entrega\":{\"nome\":\"Cliente Teste\",\"rua\":\"Rua A\",\"numeroDaCasa\":12,\"bairro\":\"Centro\",\"telefone\":\""+telefone+"\",\"frete\":"+frete+"}}";}
    @Test public void CT01_loginValidoESessao()throws Exception{login("admin");assertEquals("Gerente",json.readTree(req("GET","/api/sessao",null,200).body()).get("cargo").asText());req("GET","/index.html",null,200);req("POST","/api/logout",null,200);req("GET","/api/sessao",null,401);}
    @Test public void CT02_loginInvalido()throws Exception{req("POST","/api/login","{\"login\":\"admin\",\"senha\":\"errada\"}",401);}
    @Test public void CT03_permissoes()throws Exception{req("GET","/api/produtos",null,401);login("caixa");req("POST","/api/produtos",produto(10),403);req("GET","/api/produtos",null,200);}
    @Test public void CT04_produtoValido()throws Exception{login("admin");req("POST","/api/produtos",produto(10),201);assertEquals(1,numero("SELECT COUNT(*) FROM produtos WHERE nome='Cafe'"));assertTrue(req("GET","/api/produtos",null,200).body().contains("Cafe"));req("PUT","/api/produtos/10",produto(12),200);assertEquals(12,numero("SELECT valor FROM produtos WHERE id=10"));req("DELETE","/api/produtos/10",null,200);}
    @Test public void CT05_produtoInvalido()throws Exception{login("admin");req("POST","/api/produtos",produto(-1),400);assertEquals(2,numero("SELECT COUNT(*) FROM produtos"));}
    @Test public void CT06_funcionario()throws Exception{login("admin");req("POST","/api/funcionarios","{\"nome\":\"Novo\",\"cpf\":\"52998224725\",\"telefone\":\"21911111111\",\"email\":\"novo@example.invalid\",\"cargosId\":2,\"login\":\"novo\",\"senha\":\"Teste123\"}",201);assertEquals(1,numero("SELECT COUNT(*) FROM funcionarios f JOIN usuarios u ON f.usuarios_id=u.id WHERE u.login='novo' AND f.cargos_id=2"));assertFalse(req("GET","/api/funcionarios",null,200).body().contains("senha"));}
    @Test public void CT07_cargo()throws Exception{login("admin");req("POST","/api/cargos","{\"cargo\":\"Auxiliar\",\"descricao\":\"Apoio\",\"salario\":2000,\"permissoes\":\"produtos\"}",201);assertTrue(req("GET","/api/cargos",null,200).body().contains("Auxiliar"));}
    @Test public void CT08_venda()throws Exception{login("caixa");assertEquals(32.95,json.readTree(req("POST","/api/vendas",itens,201).body()).get("total").asDouble(),.001);assertEquals(18,numero("SELECT estoque FROM produtos WHERE id=1"));assertEquals(13,numero("SELECT estoque FROM produtos WHERE id=2"));}
    @Test public void CT09_estoqueInsuficiente()throws Exception{login("caixa");req("POST","/api/vendas",itens.replace("\"quantidade\":3","\"quantidade\":999"),400);assertEquals(20,numero("SELECT estoque FROM produtos WHERE id=1"));assertEquals(16,numero("SELECT estoque FROM produtos WHERE id=2"));assertEquals(0,numero("SELECT COUNT(*) FROM vendas"));}
    @Test public void CT10_entrega()throws Exception{login("caixa");assertEquals(40.45,json.readTree(req("POST","/api/vendas",entrega(7.5,"21999999999"),201).body()).get("total").asDouble(),.001);assertEquals(1,numero("SELECT COUNT(*) FROM entregasvendas"));var e=json.readTree(req("GET","/api/entregas",null,200).body()).get(0);assertEquals("Cliente Teste",e.get("nome").asText());assertEquals(2,json.readTree(req("GET","/api/entregas/"+e.get("id").asInt()+"/itens",null,200).body()).size());}
    @Test public void CT11_entregaInvalida()throws Exception{login("caixa");req("POST","/api/vendas",entrega(-1,"21999999999"),400);req("POST","/api/vendas",entrega(7.5,"123"),400);assertEquals(0,numero("SELECT COUNT(*) FROM vendas"));}
    @Test public void CT12_rollbackFalha()throws Exception{login("caixa");try(var c=new ConectaDAO().connectDB();var st=c.createStatement()){st.execute("ALTER TABLE produtosentregas ADD CONSTRAINT falha_teste CHECK (quantidade<3)");}req("POST","/api/vendas",entrega(7.5,"21999999999"),409);for(String t:new String[]{"vendas","comanda","entregas","entregasvendas","produtosentregas"})assertEquals(t,0,numero("SELECT COUNT(*) FROM "+t));assertEquals(20,numero("SELECT estoque FROM produtos WHERE id=1"));assertEquals(16,numero("SELECT estoque FROM produtos WHERE id=2"));}

    @Test public void CT13_quantidadeFracionaria()throws Exception{
        login("caixa");
        req("POST","/api/vendas","{\"itens\":[{\"idProduto\":1,\"quantidade\":1.5}]}",400);
        assertEquals(20,numero("SELECT estoque FROM produtos WHERE id=1"));
    }
}
