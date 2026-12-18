package DAO;

import Models.Comanda;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CaixaDAO {

    public double buscarPreco(Connection conn, int idProduto)
            throws SQLException {

        String sql = "SELECT valor FROM produtos WHERE id = ? FOR UPDATE";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idProduto);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return rs.getDouble("valor");
                }

                throw new IllegalArgumentException(
                        "Produto inexistente! ID: " + idProduto
                );
            }
        }
    }

    public int cadastrarVenda(Connection conn, double valorTotal,
            int idFuncionario) throws SQLException {

        String sql = "INSERT INTO vendas (dataDeCompra, valorTotal, funcionarios_id) VALUES (NOW(), ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setDouble(1, valorTotal);
            stmt.setInt(2, idFuncionario);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException("Erro ao recuperar o ID da venda!");
            }
        }
    }

    public void cadastrarComanda(Connection conn, Comanda comanda)
            throws SQLException {

        String sql = "INSERT INTO comanda (produtos_id, vendas_id, quantidade, subTotal) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, comanda.getIdProduto());
            stmt.setInt(2, comanda.getIdVenda());
            stmt.setInt(3, comanda.getQuantidade());
            stmt.setDouble(4, comanda.getSubTotal());

            stmt.executeUpdate();
        }
    }

    public void atualizarEstoque(Connection conn, int idProduto,
            int quantidade) throws SQLException {

        String sql = "UPDATE produtos SET estoque = estoque - ? WHERE id = ? AND estoque >= ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, quantidade);
            stmt.setInt(2, idProduto);
            stmt.setInt(3, quantidade);

            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new IllegalArgumentException(
                        "Estoque insuficiente! Produto ID: " + idProduto
                );
            }
        }
    }
    public void vincularEntregaVenda(Connection conn, int idEntrega,
            int idVenda) throws SQLException {

        String sql = "INSERT INTO entregasvendas (entregas_id, vendas_id) VALUES (?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idEntrega);
            stmt.setInt(2, idVenda);

            stmt.executeUpdate();
        }
    }
    public void cadastrarProdutoEntrega(Connection conn, int idEntrega,
            Comanda produto) throws SQLException {

        String sql = "INSERT INTO produtosentregas (produtos_id, entregas_id, quantidade, subTotal) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, produto.getIdProduto());
            stmt.setInt(2, idEntrega);
            stmt.setInt(3, produto.getQuantidade());
            stmt.setDouble(4, produto.getSubTotal());

            stmt.executeUpdate();
        }
    }
}
