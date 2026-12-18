package Service;

import DAO.CargosDAO;
import Models.Cargos;
import Models.Sessao;
import java.sql.SQLException;

public class CargosService {

    private final CargosDAO dao = new CargosDAO();
    private final PermissoesService permissoes = new PermissoesService();

    public void cadastrarCargo(Sessao sessao, Cargos cargo)
            throws SQLException {

        if (!permissoes.podeAcessarCargos(sessao)) {
            throw new IllegalArgumentException("Funcionario sem permissao!");
        }

        validar(cargo);
        dao.cadastrarCargo(cargo);
    }

    public void validar(Cargos cargo) {
        if (cargo == null) {
            throw new IllegalArgumentException("Cargo inválido!");
        }

        if (cargo.getCargo() == null || cargo.getCargo().isBlank()) {
            throw new IllegalArgumentException("O nome do cargo é obrigatório!");
        }

        if (cargo.getDescricao() == null || cargo.getDescricao().isBlank()) {
            throw new IllegalArgumentException("A descrição do cargo é obrigatória!");
        }

        if (!Double.isFinite(cargo.getSalario()) || cargo.getSalario() <= 0 || cargo.getSalario() > 99999.99) {
            throw new IllegalArgumentException("O salário deve ser um número maior que zero!");
        }

    }
}
