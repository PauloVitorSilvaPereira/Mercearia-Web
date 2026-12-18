package DAO;

import Models.Produtos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ProdutosDAO {

    public void cadastrarProdutos(Produtos produtos) throws SQLException {

        ConectaDAO conecta = new ConectaDAO();

        String sql = "INSERT INTO produtos (nome, dataDeVencimento, peso, marca, fornecedor, estoque, valor) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = conecta.connectDB();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, produtos.getNome());
            stmt.setString(2, produtos.getDataDeVencimento());
            stmt.setString(3, produtos.getPeso());
            stmt.setString(4, produtos.getMarca());
            stmt.setString(5, produtos.getFornecedor());
            stmt.setInt(6, produtos.getEstoque());
            stmt.setDouble(7, produtos.getValor());

            stmt.executeUpdate();
        }
    }
}
