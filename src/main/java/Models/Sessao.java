
package Models;

public class Sessao {

    private final int idFuncionario;
    private final int idUsuario;
    private final int idCargo;
    private final String cargo;
    private final String nome;
    private final String permissoes;

    public Sessao(Funcionarios funcionario) {

        this.idFuncionario = funcionario.getId();
        this.idUsuario = funcionario.getUsuariosId();
        this.idCargo = funcionario.getCargosId();
        this.cargo = funcionario.getCargo();
        this.nome = funcionario.getNome();
        this.permissoes = funcionario.getPermissoes();
    }

    public int getIdFuncionario() {
        return idFuncionario;
    }

    public int getIdUsuario() {
        return idUsuario;
    }

    public int getIdCargo() {
        return idCargo;
    }

    public String getCargo() {
        return cargo;
    }

    public String getNome() {
        return nome;
    }
    public String getPermissoes() { return permissoes; }
}
