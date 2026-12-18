package DAO;

import Models.Funcionarios;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginDAO {

    public Funcionarios buscarFuncionario(String login)
            throws SQLException {

        ConectaDAO conecta = new ConectaDAO();

        String sql = """
            SELECT
                f.id,
                f.nome,
                f.cpf,
                f.telefone,
                f.usuarios_id,
                f.cargos_id,
                u.login,
                u.senha,
                c.cargo, c.permissoes
            FROM funcionarios f
            INNER JOIN usuarios u ON f.usuarios_id = u.id
            INNER JOIN cargos c ON f.cargos_id = c.id
            WHERE u.login = ?
            """;

        try (Connection conn = conecta.connectDB();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, login);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    Funcionarios funcionario = new Funcionarios();

                    funcionario.setId(rs.getInt("id"));
                    funcionario.setNome(rs.getString("nome"));
                    funcionario.setCpf(rs.getString("cpf"));
                    funcionario.setTelefone(rs.getString("telefone"));
                    funcionario.setUsuariosId(rs.getInt("usuarios_id"));
                    funcionario.setCargosId(rs.getInt("cargos_id"));
                    funcionario.setLogin(rs.getString("login"));
                    funcionario.setSenha(rs.getString("senha"));
                    funcionario.setCargo(rs.getString("cargo"));
                    funcionario.setPermissoes(rs.getString("permissoes"));

                    if (rs.next()) {
                        throw new SQLException("Login duplicado no banco!");
                    }

                    return funcionario;
                }

                return null;
            }
        }
    }
}