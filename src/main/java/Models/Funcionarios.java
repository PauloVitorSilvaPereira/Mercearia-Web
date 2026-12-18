package Models;


public class Funcionarios {
    private String email;
    private String permissoes;
    
    private int id;
    private String nome;
    private String cpf;
    private String telefone;
    private String cargo;
    private String login;
    private String senha;
    private int usuariosId;
    private int cargosId;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
    
    public int getUsuariosId() {
    return usuariosId;
}

    public void setUsuariosId(int usuariosId) {
        this.usuariosId = usuariosId;
    }

    public int getCargosId() {
        return cargosId;
    }

    public void setCargosId(int cargosId) {
        this.cargosId = cargosId;
    }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPermissoes() { return permissoes; }
    public void setPermissoes(String permissoes) { this.permissoes = permissoes; }
}
