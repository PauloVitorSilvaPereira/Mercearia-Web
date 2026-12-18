package DAO;

import Models.Entregas;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class EntregasDAO {

    public void cadastrarCliente(Entregas entregas) throws SQLException {

        ConectaDAO conecta = new ConectaDAO();

        try (Connection conn = conecta.connectDB()) {

            int id = cadastrarCliente(conn, entregas);

            entregas.setId(id);
        }
    }

    public int cadastrarCliente(Connection conn, Entregas entregas)
            throws SQLException {

        String sql = "INSERT INTO entregas (nomeCliente, ruaCliente, numeroCliente, bairroCliente, telefoneCliente, frete, funcionarios_id) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, entregas.getNome());
            stmt.setString(2, entregas.getRua());
            stmt.setInt(3, entregas.getNumeroDaCasa());
            stmt.setString(4, entregas.getBairro());
            stmt.setString(5, entregas.getTelefone());
            stmt.setDouble(6, entregas.getFrete());
            stmt.setInt(7, entregas.getFuncionariosId());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }

                throw new SQLException("Erro ao recuperar o ID da entrega!");
            }
        }
    }
}
