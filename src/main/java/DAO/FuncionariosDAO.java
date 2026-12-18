package DAO;

import Models.Funcionarios;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class FuncionariosDAO {

    public void cadastrarFuncionarios(Connection conn, Funcionarios funcionarios)
            throws SQLException {

        String sql = "INSERT INTO funcionarios (nome, cpf, telefone, usuarios_id, cargos_id, email) VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, funcionarios.getNome());
            stmt.setString(2, funcionarios.getCpf());
            stmt.setString(3, funcionarios.getTelefone());
            stmt.setInt(4, funcionarios.getUsuariosId());
            stmt.setInt(5, funcionarios.getCargosId());
            stmt.setString(6, funcionarios.getEmail());

            stmt.executeUpdate();
        }
    }
}
