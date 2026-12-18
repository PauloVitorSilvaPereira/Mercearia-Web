package DAO;
import Models.*;
import java.sql.*;
import java.util.*;

public class ConsultaDAO {
    private final ConectaDAO db = new ConectaDAO();

    // Mapeia os resultados SQL para objetos JSON; nunca recebe SQL do navegador.
    public List<Map<String,Object>> listar(String sql, Object... params) throws SQLException {
        try (var c = db.connectDB(); var p = c.prepareStatement(sql)) {
            parametros(p,params);
            try (var r = p.executeQuery()) {
                var lista = new ArrayList<Map<String,Object>>();
                var meta = r.getMetaData();
                while (r.next()) {
                    var linha = new LinkedHashMap<String,Object>();
                    for (int i=1;i<=meta.getColumnCount();i++) linha.put(meta.getColumnLabel(i),r.getObject(i));
                    lista.add(linha);
                }
                return lista;
            }
        }
    }
    private void parametros(PreparedStatement p,Object... args) throws SQLException {
        for(int i=0;i<args.length;i++) p.setObject(i+1,args[i]);
    }
    private void executar(Connection c,String sql,Object... args) throws SQLException {
        try(var p=c.prepareStatement(sql)) {
            parametros(p,args);
            if(p.executeUpdate()==0) throw new NoSuchElementException("Registro não encontrado.");
        }
    }
    private void executar(String sql,Object... args) throws SQLException {
        try(var c=db.connectDB()) { executar(c,sql,args); }
    }
    public List<Map<String,Object>> produtos() throws SQLException {
        return listar("SELECT id AS `id`,nome AS `nome`,dataDeVencimento AS `dataDeVencimento`,peso AS `peso`,marca AS `marca`,fornecedor AS `fornecedor`,estoque AS `estoque`,valor AS `valor` FROM produtos ORDER BY id");
    }
    public List<Map<String,Object>> cargos() throws SQLException {
        return listar("SELECT id AS `id`,cargo AS `cargo`,descricao AS `descricao`,salario AS `salario`,permissoes AS `permissoes` FROM cargos ORDER BY id");
    }
    public List<Map<String,Object>> funcionarios() throws SQLException {
        return listar("SELECT f.id AS `id`,f.nome AS `nome`,f.cpf AS `cpf`,f.telefone AS `telefone`,f.email AS `email`,f.cargos_id AS `cargosId`,u.login AS `login`,c.cargo AS `cargo` FROM funcionarios f JOIN usuarios u ON f.usuarios_id=u.id JOIN cargos c ON f.cargos_id=c.id ORDER BY f.id");
    }
    public Sessao sessao(int id) throws SQLException {
        var dados=listar("SELECT f.id AS `id`, f.nome AS `nome`,f.usuarios_id AS `uid`,f.cargos_id AS `cid`,c.cargo AS `cargo`,c.permissoes AS `permissoes` FROM funcionarios f JOIN cargos c ON c.id=f.cargos_id WHERE f.id=?",id);
        if(dados.isEmpty()) return null;
        var d=dados.getFirst();
        Funcionarios f=new Funcionarios();
        f.setId(id); f.setNome((String)d.get("nome")); f.setUsuariosId(((Number)d.get("uid")).intValue()); f.setCargosId(((Number)d.get("cid")).intValue()); f.setCargo((String)d.get("cargo")); f.setPermissoes((String)d.get("permissoes"));
        return new Sessao(f);
    }
    public void editarProduto(int id, Produtos p) throws SQLException {
        executar("UPDATE produtos SET nome=?,dataDeVencimento=?,peso=?,marca=?,fornecedor=?,estoque=?,valor=? WHERE id=?",p.getNome(),p.getDataDeVencimento(),p.getPeso(),p.getMarca(),p.getFornecedor(),p.getEstoque(),p.getValor(),id);
    }
    public void excluirProduto(int id) throws SQLException { executar("DELETE FROM produtos WHERE id=?",id); }
    public void editarCargo(int id, Cargos c) throws SQLException {
        executar("UPDATE cargos SET cargo=?,descricao=?,salario=?,permissoes=? WHERE id=?",c.getCargo(),c.getDescricao(),c.getSalario(),c.getPermissoes(),id);
    }
    public void excluirCargo(int id) throws SQLException { executar("DELETE FROM cargos WHERE id=?",id); }
    public void editarFuncionario(int id, Funcionarios f) throws SQLException {
        try(var c=db.connectDB()) {
            c.setAutoCommit(false);
            try {
                int uid=idUsuario(c,id);
                executar(c,"UPDATE funcionarios SET nome=?,cpf=?,telefone=?,email=?,cargos_id=? WHERE id=?",f.getNome(),f.getCpf(),f.getTelefone(),f.getEmail(),f.getCargosId(),id);
                if(f.getSenha()!=null&&!f.getSenha().isBlank()) executar(c,"UPDATE usuarios SET login=?,senha=? WHERE id=?",f.getLogin(),SenhaSegura.hash(f.getSenha()),uid);
                else executar(c,"UPDATE usuarios SET login=? WHERE id=?",f.getLogin(),uid);
                c.commit();
            } catch(SQLException|RuntimeException e) { c.rollback(); throw e; }
        }
    }
    private int idUsuario(Connection c,int id) throws SQLException {
        try(var p=c.prepareStatement("SELECT usuarios_id FROM funcionarios WHERE id=? FOR UPDATE")) {
            p.setInt(1,id); try(var r=p.executeQuery()) { if(r.next()) return r.getInt(1); }
        }
        throw new NoSuchElementException("Funcionário não encontrado.");
    }
    public void excluirFuncionario(int id) throws SQLException {
        try(var c=db.connectDB()) { c.setAutoCommit(false);
            try { int uid=idUsuario(c,id); executar(c,"DELETE FROM funcionarios WHERE id=?",id); executar(c,"DELETE FROM usuarios WHERE id=?",uid); c.commit(); }
            catch(SQLException|RuntimeException e) { c.rollback(); throw e; }
        }
    }
    public List<Map<String,Object>> entregas(Sessao sessao) throws SQLException {
        String sql="SELECT e.id AS `id`, v.id AS `vendaId`, e.nomeCliente AS `nome`,e.ruaCliente AS `rua`,e.numeroCliente AS `numero`,e.bairroCliente AS `bairro`,e.telefoneCliente AS `telefone`,e.frete AS `frete`,v.valorTotal AS `total` FROM entregas e JOIN entregasvendas ev ON e.id=ev.entregas_id JOIN vendas v ON v.id=ev.vendas_id";
        // Quem tem permissão de gerência pode consultar todas; demais, só suas entregas.
        boolean gerente = new Service.PermissoesService().podeAcessarFuncionarios(sessao);
        return gerente ? listar(sql+" ORDER BY e.id DESC") : listar(sql+" WHERE e.funcionarios_id=? ORDER BY e.id DESC",sessao.getIdFuncionario());
    }
    public List<Map<String,Object>> itensEntrega(int id) throws SQLException {
        return listar("SELECT p.nome AS `nome`,pe.quantidade AS `quantidade`,pe.subTotal AS `subtotal` FROM produtosentregas pe JOIN produtos p ON p.id=pe.produtos_id WHERE pe.entregas_id=?",id);
    }
}
