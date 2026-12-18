package Service;

import DAO.ConectaDAO;
import DAO.FuncionariosDAO;
import DAO.UsuariosDAO;
import Models.Funcionarios;
import Models.SenhaSegura;
import Models.Sessao;
import java.sql.Connection;
import java.sql.SQLException;

public class FuncionariosService {

    private final FuncionariosDAO funcionariosDAO = new FuncionariosDAO();
    private final UsuariosDAO usuariosDAO = new UsuariosDAO();
    private final PermissoesService permissoes = new PermissoesService();

    public void cadastrarFuncionarios(Sessao sessao, Funcionarios funcionarios)
            throws SQLException {

        if (!permissoes.podeAcessarFuncionarios(sessao)) {
            throw new IllegalArgumentException("Funcionario sem permissao!");
        }

        validar(funcionarios, true);
        String senhaHash = SenhaSegura.hash(funcionarios.getSenha());

        ConectaDAO conecta = new ConectaDAO();

        try (Connection conn = conecta.connectDB()) {

            conn.setAutoCommit(false);

            try {

                int usuarioId = usuariosDAO.cadastrarUsuario(
                        conn,
                        funcionarios.getLogin(),
                        senhaHash
                );

                funcionarios.setUsuariosId(usuarioId);

                funcionariosDAO.cadastrarFuncionarios(conn, funcionarios);

                conn.commit();

            } catch (SQLException | RuntimeException erro) {

                conn.rollback();
                throw erro;
            }
        }
    }
    public void validar(Funcionarios funcionarios, boolean novo) {
        if (funcionarios == null) {
            throw new IllegalArgumentException("Funcionário inválido!");
        }

        if (funcionarios.getNome() == null ||
            funcionarios.getNome().isBlank() ||
            funcionarios.getNome().length() > 100) {
            throw new IllegalArgumentException("Nome inválido!");
        }

        if (funcionarios.getCpf() == null) {
            throw new IllegalArgumentException("O CPF é obrigatório!");
        }

        String cpf = funcionarios.getCpf().replaceAll("[.\\s-]", "");

        if (!cpf.matches("[0-9]{11}")) {
            throw new IllegalArgumentException("O CPF deve possuir 11 dígitos!");
        }

        if (funcionarios.getTelefone() == null) {
            throw new IllegalArgumentException("O telefone é obrigatório!");
        }

        String telefone = funcionarios.getTelefone().replaceAll("[()\\s-]", "");

        if (!telefone.matches("[0-9]{10,11}")) {
            throw new IllegalArgumentException("Telefone inválido!");
        }

        if (funcionarios.getCargosId() <= 0) {
            throw new IllegalArgumentException("Cargo inválido!");
        }

        if (funcionarios.getLogin() == null ||
            funcionarios.getLogin().isBlank()) {
            throw new IllegalArgumentException("O login é obrigatório!");
        }

        if ((novo || (funcionarios.getSenha() != null && !funcionarios.getSenha().isEmpty())) &&
            (funcionarios.getSenha() == null || funcionarios.getSenha().isBlank() || funcionarios.getSenha().length() < 8)) {
            throw new IllegalArgumentException("A senha deve possuir pelo menos 8 caracteres!");
        }

        funcionarios.setCpf(cpf);
        funcionarios.setTelefone(telefone);

    }
}
