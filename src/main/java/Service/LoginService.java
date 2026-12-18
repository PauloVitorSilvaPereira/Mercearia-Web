package Service;

import DAO.LoginDAO;
import Models.Funcionarios;
import Models.SenhaSegura;
import DAO.ConectaDAO;
import java.sql.SQLException;

public class LoginService {

    private final LoginDAO dao = new LoginDAO();

    public Funcionarios autenticarFuncionario(String login, String senha)
            throws SQLException {

        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException("O login é obrigatório!");
        }

        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException("A senha é obrigatória!");
        }

        Funcionarios funcionario = dao.buscarFuncionario(login);

        if (funcionario == null) {
            throw new IllegalArgumentException("Login ou senha incorretos!");
        }

        if (!SenhaSegura.verificar(senha, funcionario.getSenha())) {
            throw new IllegalArgumentException("Login ou senha incorretos!");
        }

        if (!funcionario.getSenha().startsWith("pbkdf2:")) {
            try (var conn = new ConectaDAO().connectDB();
                 var stmt = conn.prepareStatement("UPDATE usuarios SET senha=? WHERE id=? AND senha=?")) {
                stmt.setString(1, SenhaSegura.hash(senha));
                stmt.setInt(2, funcionario.getUsuariosId());
                stmt.setString(3, funcionario.getSenha());
                stmt.executeUpdate();
            }
        }
        funcionario.setSenha(null);

        return funcionario;
    }
}