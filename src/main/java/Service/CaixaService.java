package Service;

import DAO.CaixaDAO;
import DAO.ConectaDAO;
import DAO.EntregasDAO;
import Models.Comanda;
import Models.Entregas;
import Models.Sessao;
import Models.Vendas;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class CaixaService {

    private final CaixaDAO dao = new CaixaDAO();
    private final EntregasDAO entregasDAO = new EntregasDAO();

    private final PermissoesService permissoes = new PermissoesService();
    private final EntregasService entregasService = new EntregasService();

    // Venda comum
    public Vendas realizarVenda(Sessao sessao, List<Comanda> produtos)
            throws SQLException {

        return processarVenda(sessao, produtos, null);
    }

    // Venda com entrega
    public Vendas realizarVendaComEntrega(Sessao sessao,
            List<Comanda> produtos, Entregas entrega)
            throws SQLException {

        if (entrega == null) {
            throw new IllegalArgumentException("Entrega invalida!");
        }

        return processarVenda(sessao, produtos, entrega);
    }

    private Vendas processarVenda(Sessao sessao,
            List<Comanda> produtos, Entregas entrega)
            throws SQLException {

        if (!permissoes.podeAcessarVendas(sessao)) {
            throw new IllegalArgumentException("Funcionario sem permissao!");
        }

        if (sessao.getIdFuncionario() <= 0) {
            throw new IllegalArgumentException("Funcionario invalido!");
        }

        validarProdutos(produtos);

        if (entrega != null) {

            entrega.setFuncionariosId(sessao.getIdFuncionario());

            entregasService.validarEntrega(entrega);

            entrega.setFrete(arredondar(entrega.getFrete()));
        }

        ConectaDAO conecta = new ConectaDAO();

        try (Connection conn = conecta.connectDB()) {

            conn.setAutoCommit(false);

            try {

                double valorTotal = calcularTotal(conn, produtos);

                // Adiciona o frete caso seja uma entrega
                if (entrega != null) {

                    valorTotal += entrega.getFrete();

                    valorTotal = arredondar(valorTotal);
                }

                if (valorTotal > 99999.99) {
                    throw new IllegalArgumentException("Valor da venda acima do limite!");
                }

                int idVenda = dao.cadastrarVenda(
                        conn,
                        valorTotal,
                        sessao.getIdFuncionario()
                );

                for (Comanda produto : produtos) {

                    produto.setIdVenda(idVenda);

                    dao.cadastrarComanda(conn, produto);

                    dao.atualizarEstoque(
                            conn,
                            produto.getIdProduto(),
                            produto.getQuantidade()
                    );
                }

                int idEntrega = 0;

                // Registra a entrega, caso exista
                if (entrega != null) {

                    idEntrega = registrarEntrega(
                            conn, entrega, produtos, idVenda
                    );
                }

                conn.commit();

                if (entrega != null) {
                    entrega.setId(idEntrega);
                }

                Vendas venda = new Vendas();

                venda.setId(idVenda);
                venda.setValorTotal(valorTotal);
                venda.setFuncionario(sessao.getNome());

                return venda;

            } catch (SQLException | RuntimeException erro) {

                conn.rollback();

                throw erro;
            }
        }
    }

    private void validarProdutos(List<Comanda> produtos) {

        if (produtos == null || produtos.isEmpty()) {
            throw new IllegalArgumentException("A venda deve possuir produtos!");
        }

        Set<Integer> ids = new HashSet<>();

        for (Comanda produto : produtos) {

            if (produto == null || produto.getIdProduto() <= 0) {
                throw new IllegalArgumentException("Produto invalido!");
            }

            if (produto.getQuantidade() <= 0) {
                throw new IllegalArgumentException("Quantidade invalida!");
            }

            if (!ids.add(produto.getIdProduto())) {
                throw new IllegalArgumentException("Produto repetido na comanda!");
            }
        }
    }

    private double calcularTotal(Connection conn, List<Comanda> produtos)
            throws SQLException {

        double valorTotal = 0;

        for (Comanda produto : produtos) {

            double preco = dao.buscarPreco(
                    conn, produto.getIdProduto()
            );

            if (!Double.isFinite(preco) || preco < 0) {
                throw new IllegalArgumentException("Preco invalido!");
            }

            double subTotal = arredondar(
                    preco * produto.getQuantidade()
            );

            if (subTotal > 99999.99) {
                throw new IllegalArgumentException("Subtotal acima do limite!");
            }

            produto.setSubTotal(subTotal);

            valorTotal += subTotal;
        }

        return arredondar(valorTotal);
    }

    private int registrarEntrega(Connection conn, Entregas entrega,
            List<Comanda> produtos, int idVenda)
            throws SQLException {

        int idEntrega = entregasDAO.cadastrarCliente(conn, entrega);

        dao.vincularEntregaVenda(conn, idEntrega, idVenda);

        for (Comanda produto : produtos) {

            dao.cadastrarProdutoEntrega(conn, idEntrega, produto);
        }

        return idEntrega;
    }

    private double arredondar(double valor) {

        return Math.round(valor * 100.0) / 100.0;
    }
}
