package Service;

import Models.Sessao;

public class PermissoesService {

    public boolean podeAcessarVendas(Sessao sessao) {

        if (sessao == null) {
            return false;
        }

        return "Caixa".equals(sessao.getCargo())
                || "Gerente".equals(sessao.getCargo())
                || "Entregador".equals(sessao.getCargo());
    }

    public boolean podeAcessarProdutos(Sessao sessao) {

        if (sessao == null) {
            return false;
        }

        return "Estoquista".equals(sessao.getCargo())
                || "Gerente".equals(sessao.getCargo());
    }

    public boolean podeAcessarFuncionarios(Sessao sessao) {

        if (sessao == null) {
            return false;
        }

        return "Gerente".equals(sessao.getCargo());
    }

    public boolean podeAcessarCargos(Sessao sessao) {

        if (sessao == null) {
            return false;
        }

        return "Gerente".equals(sessao.getCargo());
    }
}
