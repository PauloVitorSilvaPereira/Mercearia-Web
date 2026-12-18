package Models;

public class Entregas {
    
    private int id;
    private String nome;
    private String rua;
    private int numeroDaCasa;
    private String bairro;
    private String telefone;
    private double frete;
    private int funcionariosId;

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

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        this.rua = rua;
    }

    public int getNumeroDaCasa() {
        return numeroDaCasa;
    }

    public void setNumeroDaCasa(int numeroDaCasa) {
        this.numeroDaCasa = numeroDaCasa;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }
    
    public double getFrete() {
    return frete;
    }

    public void setFrete(double frete) {
        this.frete = frete;
    }

    public int getFuncionariosId() {
        return funcionariosId;
    }

    public void setFuncionariosId(int funcionariosId) {
        this.funcionariosId = funcionariosId;
    }
}
