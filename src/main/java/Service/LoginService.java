package Service;

import DAO.LoginDAO;
import Models.Funcionarios;
import Models.CriptografiaMD5;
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

        String senhaHash = CriptografiaMD5.criptografar(senha);

        if (!senhaHash.equals(funcionario.getSenha())) {
            throw new IllegalArgumentException("Login ou senha incorretos!");
        }

        funcionario.setSenha(null);

        return funcionario;
    }
}