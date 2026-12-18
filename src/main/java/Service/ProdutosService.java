package Service;

import DAO.ProdutosDAO;
import Models.Produtos;
import Models.Sessao;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ProdutosService {

    private final ProdutosDAO dao = new ProdutosDAO();
    private final PermissoesService permissoes = new PermissoesService();

    public void cadastrarProdutos(Sessao sessao, Produtos produtos)
            throws SQLException {

        if (!permissoes.podeAcessarProdutos(sessao)) {
            throw new IllegalArgumentException("Funcionario sem permissao!");
        }

        validar(produtos);
        dao.cadastrarProdutos(produtos);
    }

    public void validar(Produtos produtos) {
        if (produtos == null) {
            throw new IllegalArgumentException("Produto inválido!");
        }

        if (produtos.getNome() == null || produtos.getNome().isBlank()) {
            throw new IllegalArgumentException("O nome é obrigatório!");
        }

        if (produtos.getDataDeVencimento() == null ||
            produtos.getDataDeVencimento().isBlank()) {
            throw new IllegalArgumentException("A data de vencimento é obrigatória!");
        }

        try {
            LocalDate.parse(produtos.getDataDeVencimento());
        } catch (DateTimeParseException erro) {
            throw new IllegalArgumentException("Data de vencimento inválida! Utilize AAAA-MM-DD.");
        }

        if (produtos.getPeso() == null || produtos.getPeso().isBlank()) {
            throw new IllegalArgumentException("O peso é obrigatório!");
        }

        if (produtos.getMarca() == null || produtos.getMarca().isBlank()) {
            throw new IllegalArgumentException("A marca é obrigatória!");
        }

        if (produtos.getFornecedor() == null || produtos.getFornecedor().isBlank()) {
            throw new IllegalArgumentException("O fornecedor é obrigatório!");
        }

        if (produtos.getNome().length() > 45 || produtos.getMarca().length() > 45 || produtos.getFornecedor().length() > 45 || produtos.getPeso().length() > 5) {
            throw new IllegalArgumentException("Nome, marca, fornecedor ou peso acima do tamanho permitido.");
        }
        if (produtos.getEstoque() < 0) {
            throw new IllegalArgumentException("O estoque não pode ser negativo!");
        }

        if (!Double.isFinite(produtos.getValor()) || produtos.getValor() <= 0 || produtos.getValor() > 99999.99) {
            throw new IllegalArgumentException("O valor deve ser maior que zero!");
        }

    }
}
