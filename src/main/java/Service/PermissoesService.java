package Service;

import Models.Sessao;
import java.util.List;

public class PermissoesService {
    public List<String> permissoes(Sessao sessao) {
        if (sessao == null) return List.of();
        // Novos cargos podem definir permissões. Fallback preserva a regra da etapa 6.
        if (sessao.getPermissoes() != null) {
            return sessao.getPermissoes().isBlank() ? List.of() : List.of(sessao.getPermissoes().split(","));
        }
        return switch (sessao.getCargo()) {
            case "Gerente" -> List.of("produtos", "funcionarios", "cargos", "caixa", "entregas");
            case "Estoquista" -> List.of("produtos");
            case "Caixa", "Entregador" -> List.of("caixa", "entregas");
            default -> List.of();
        };
    }
    public boolean podeAcessarVendas(Sessao s) { return permissoes(s).contains("caixa"); }
    public boolean podeAcessarProdutos(Sessao s) { return permissoes(s).contains("produtos"); }
    public boolean podeAcessarFuncionarios(Sessao s) { return permissoes(s).contains("funcionarios"); }
    public boolean podeAcessarCargos(Sessao s) { return permissoes(s).contains("cargos"); }
}
