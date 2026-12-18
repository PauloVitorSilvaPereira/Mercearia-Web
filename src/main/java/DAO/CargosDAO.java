package DAO;

import Models.Cargos;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class CargosDAO {

    public void cadastrarCargo(Cargos cargo) throws SQLException {

        ConectaDAO conecta = new ConectaDAO();

        String sql = "INSERT INTO cargos (cargo, descricao, salario, permissoes) VALUES (?, ?, ?, ?)";

        try (Connection conn = conecta.connectDB();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, cargo.getCargo());
            stmt.setString(2, cargo.getDescricao());
            stmt.setDouble(3, cargo.getSalario());
            stmt.setString(4, cargo.getPermissoes());

            stmt.executeUpdate();
        }
    }
}
