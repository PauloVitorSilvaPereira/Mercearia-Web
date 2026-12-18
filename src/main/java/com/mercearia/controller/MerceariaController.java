package com.mercearia.controller;

import DAO.ConsultaDAO;
import Models.*;
import Service.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.sql.SQLException;
import java.util.*;

@RestController
@RequestMapping("/api")
public class MerceariaController {
    private final ConsultaDAO dao = new ConsultaDAO();
    private final PermissoesService permissoes = new PermissoesService();
    private final ProdutosService produtos = new ProdutosService();
    private final CargosService cargos = new CargosService();
    private final FuncionariosService funcionarios = new FuncionariosService();
    private final CaixaService caixa = new CaixaService();
    record Credenciais(String login, String senha) {}
    record VendaRequest(List<Comanda> itens, Entregas entrega) {}

    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody Credenciais dados,HttpServletRequest req) throws SQLException {
        Funcionarios f;
        try { f=new LoginService().autenticarFuncionario(dados.login(),dados.senha()); }
        catch(IllegalArgumentException e) { throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Login ou senha incorretos."); }
        HttpSession antiga=req.getSession(false); if(antiga!=null) antiga.invalidate();
        req.getSession(true).setAttribute("funcionarioId",f.getId());
        return usuario(new Sessao(f));
    }
    @GetMapping("/sessao")
    public Map<String,Object> sessao(HttpServletRequest req) throws SQLException { return usuario(autorizado(req)); }
    @PostMapping("/logout")
    public void logout(HttpServletRequest req) { var s=req.getSession(false); if(s!=null)s.invalidate(); }
    private Map<String,Object> usuario(Sessao s) {
        return Map.of("id",s.getIdFuncionario(),"nome",s.getNome(),"cargo",s.getCargo(),"permissoes",permissoes.permissoes(s));
    }
    private Sessao autorizado(HttpServletRequest req,String... permitidas) throws SQLException {
        HttpSession http=req.getSession(false);
        if(http==null || !(http.getAttribute("funcionarioId") instanceof Integer id)) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Entre no sistema.");
        Sessao s=dao.sessao(id);
        if(s==null) { http.invalidate(); throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Sessão encerrada."); }
        if(permitidas.length>0 && Arrays.stream(permitidas).noneMatch(permissoes.permissoes(s)::contains))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Você não possui permissão.");
        return s;
    }
    @GetMapping("/produtos")
    public List<Map<String,Object>> listarProdutos(HttpServletRequest req) throws SQLException { autorizado(req,"produtos","caixa"); return dao.produtos(); }
    @PostMapping("/produtos") @ResponseStatus(HttpStatus.CREATED)
    public void criarProduto(@RequestBody Produtos p,HttpServletRequest req) throws SQLException { produtos.cadastrarProdutos(autorizado(req,"produtos"),p); }
    @PutMapping("/produtos/{id}")
    public void editarProduto(@PathVariable int id,@RequestBody Produtos p,HttpServletRequest req) throws SQLException { autorizado(req,"produtos"); produtos.validar(p); dao.editarProduto(id,p); }
    @DeleteMapping("/produtos/{id}")
    public void excluirProduto(@PathVariable int id,HttpServletRequest req) throws SQLException { autorizado(req,"produtos"); dao.excluirProduto(id); }

    @GetMapping("/cargos")
    public List<Map<String,Object>> listarCargos(HttpServletRequest req) throws SQLException { autorizado(req,"cargos","funcionarios"); return dao.cargos(); }
    private void validarPermissoes(Cargos c) {
        Set<String> validas=Set.of("produtos","funcionarios","cargos","caixa","entregas");
        if(c.getPermissoes()==null) c.setPermissoes("");
        if(!c.getPermissoes().isBlank() && !validas.containsAll(Arrays.asList(c.getPermissoes().split(",")))) throw new IllegalArgumentException("Permissões inválidas.");
    }
    @PostMapping("/cargos") @ResponseStatus(HttpStatus.CREATED)
    public void criarCargo(@RequestBody Cargos c,HttpServletRequest req) throws SQLException { var s=autorizado(req,"cargos"); validarPermissoes(c); cargos.cadastrarCargo(s,c); }
    @PutMapping("/cargos/{id}")
    public void editarCargo(@PathVariable int id,@RequestBody Cargos c,HttpServletRequest req) throws SQLException {
        autorizado(req,"cargos"); validarPermissoes(c); cargos.validar(c);
        if(id==1 && !new HashSet<>(Arrays.asList(c.getPermissoes().split(","))).containsAll(Set.of("produtos","funcionarios","cargos","caixa","entregas"))) throw new IllegalArgumentException("O cargo Gerente inicial deve manter todos os acessos.");
        dao.editarCargo(id,c);
    }
    @DeleteMapping("/cargos/{id}")
    public void excluirCargo(@PathVariable int id,HttpServletRequest req) throws SQLException { autorizado(req,"cargos"); if(id==1)throw new IllegalArgumentException("Cargo principal protegido."); dao.excluirCargo(id); }

    @GetMapping("/funcionarios")
    public List<Map<String,Object>> listarFuncionarios(HttpServletRequest req) throws SQLException { autorizado(req,"funcionarios"); return dao.funcionarios(); }
    @PostMapping("/funcionarios") @ResponseStatus(HttpStatus.CREATED)
    public void criarFuncionario(@RequestBody Funcionarios f,HttpServletRequest req) throws SQLException { funcionarios.cadastrarFuncionarios(autorizado(req,"funcionarios"),f); }
    @PutMapping("/funcionarios/{id}")
    public void editarFuncionario(@PathVariable int id,@RequestBody Funcionarios f,HttpServletRequest req) throws SQLException {
        autorizado(req,"funcionarios"); funcionarios.validar(f,false);
        if(id==1 && f.getCargosId()!=1) throw new IllegalArgumentException("O gerente inicial deve manter o cargo.");
        dao.editarFuncionario(id,f);
    }
    @DeleteMapping("/funcionarios/{id}")
    public void excluirFuncionario(@PathVariable int id,HttpServletRequest req) throws SQLException { var s=autorizado(req,"funcionarios"); if(id==1||id==s.getIdFuncionario())throw new IllegalArgumentException("Funcionário protegido."); dao.excluirFuncionario(id); }

    @PostMapping("/vendas") @ResponseStatus(HttpStatus.CREATED)
    public Map<String,Object> vender(@RequestBody VendaRequest pedido,HttpServletRequest req) throws SQLException {
        var s=autorizado(req,"caixa");
        if(pedido.entrega()!=null && !permissoes.permissoes(s).contains("entregas")) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Sem permissão para entregas.");
        Vendas v=pedido.entrega()==null?caixa.realizarVenda(s,pedido.itens()):caixa.realizarVendaComEntrega(s,pedido.itens(),pedido.entrega());
        return Map.of("id",v.getId(),"total",v.getValorTotal());
    }
    @GetMapping("/entregas")
    public List<Map<String,Object>> listarEntregas(HttpServletRequest req) throws SQLException {
        return dao.entregas(autorizado(req,"entregas"));
    }
    @GetMapping("/entregas/{id}/itens")
    public List<Map<String,Object>> itensEntrega(@PathVariable int id,HttpServletRequest req) throws SQLException {
        var s=autorizado(req,"entregas");
        if(dao.entregas(s).stream().noneMatch(e->((Number)e.get("id")).intValue()==id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Entrega não encontrada.");
        return dao.itensEntrega(id);
    }
}
