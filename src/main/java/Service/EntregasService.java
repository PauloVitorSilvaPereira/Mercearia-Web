package Service;

import DAO.EntregasDAO;
import Models.Entregas;
import Models.Sessao;
import java.sql.SQLException;

public class EntregasService {

    private final EntregasDAO dao = new EntregasDAO();
    private final PermissoesService permissoes = new PermissoesService();

    public void cadastrarCliente(Sessao sessao, Entregas entregas)
            throws SQLException {

        if (!permissoes.podeAcessarVendas(sessao)) {
            throw new IllegalArgumentException("Funcionario sem permissao!");
        }

        if (entregas == null) {
            throw new IllegalArgumentException("Entrega invalida!");
        }

        entregas.setFuncionariosId(sessao.getIdFuncionario());

        validarEntrega(entregas);

        dao.cadastrarCliente(entregas);
    }

    public void validarEntrega(Entregas entregas) {

        if (entregas == null) {
            throw new IllegalArgumentException("Entrega invalida!");
        }

        if (entregas.getNome() == null || entregas.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome e obrigatorio!");
        }

        if (entregas.getRua() == null || entregas.getRua().isBlank()) {
            throw new IllegalArgumentException("A rua e obrigatoria!");
        }

        if (entregas.getNumeroDaCasa() < 0) {
            throw new IllegalArgumentException("O numero da casa nao pode ser negativo!");
        }

        if (entregas.getBairro() == null || entregas.getBairro().isBlank()) {
            throw new IllegalArgumentException("O bairro e obrigatorio!");
        }

        if (entregas.getTelefone() == null || entregas.getTelefone().isBlank()) {
            throw new IllegalArgumentException("O telefone e obrigatorio!");
        }

        String telefone = entregas.getTelefone().replaceAll("[()\\s-]", "");

        if (!telefone.matches("[0-9]{10,11}")) {
            throw new IllegalArgumentException("O telefone deve possuir 10 ou 11 digitos!");
        }

        if (!Double.isFinite(entregas.getFrete()) ||
                entregas.getFrete() < 0 ||
                entregas.getFrete() > 999.99) {

            throw new IllegalArgumentException("O frete deve estar entre 0 e 999,99!");
        }

        if (entregas.getFuncionariosId() <= 0) {
            throw new IllegalArgumentException("Funcionario invalido!");
        }

        entregas.setTelefone(telefone);
    }
}
