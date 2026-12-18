$(document).ready(function () {

    let produtos = obterDados("produtos");

    let vendaPendente = JSON.parse(
        sessionStorage.getItem("vendaEmAndamento")
    );

    let carrinho = vendaPendente ? vendaPendente.itens : [];

    // Carrega os produtos disponíveis
    function carregarProdutos() {

        $("#produtoVenda").empty();

        $("#produtoVenda").append(
            $("<option>")
                .val("")
                .text("Selecione um produto")
        );

        produtos.forEach(function (produto) {

            if (produto.estoque > 0) {

                $("#produtoVenda").append(
                    $("<option>")
                        .val(produto.id)
                        .text(
                            produto.nome + " - " +
                            formatarMoeda(produto.preco) +
                            " | Estoque: " + produto.estoque
                        )
                );

            }

        });

    }

    // Calcula o subtotal
    function calcularSubtotal() {

        let subtotal = 0;

        carrinho.forEach(function (item) {

            subtotal += item.preco * item.quantidade;

        });

        return Math.round(subtotal * 100) / 100;

    }

    // Atualiza os valores da venda
    function atualizarTotais() {

        let subtotal = calcularSubtotal();

        $("#subtotalVenda").text(formatarMoeda(subtotal));
        $("#freteVenda").text(formatarMoeda(0));
        $("#totalVenda").text(formatarMoeda(subtotal));

    }

    // Atualiza a tabela do carrinho
    function listarCarrinho() {

        $("#listaItensVenda").empty();

        carrinho.forEach(function (item) {

            let linha = $("<tr>");

            linha.append($("<td>").text(item.nome));
            linha.append($("<td>").text(item.quantidade));

            linha.append(
                $("<td>").text(formatarMoeda(item.preco))
            );

            linha.append(
                $("<td>").text(
                    formatarMoeda(item.preco * item.quantidade)
                )
            );

            linha.append(`
                <td>
                    <button type="button"
                        class="btn btn-outline-danger btn-sm btn-remover"
                        data-id="${item.produtoId}">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            `);

            $("#listaItensVenda").append(linha);

        });

        if (carrinho.length === 0) {

            $("#listaItensVenda").append(`
                <tr>
                    <td colspan="5" class="text-center text-muted">
                        Nenhum produto adicionado.
                    </td>
                </tr>
            `);

        }

        atualizarTotais();

    }

    // Adiciona um produto ao carrinho
    $("#formItem").submit(function (event) {

        event.preventDefault();

        produtos = obterDados("produtos");

        let produtoId = Number($("#produtoVenda").val());
        let quantidade = Number($("#quantidadeVenda").val());

        let produto = produtos.find(function (item) {

            return item.id === produtoId;

        });

        if (!produto) {

            exibirMensagem("Selecione um produto.", "danger");
            return;

        }

        if (!Number.isInteger(quantidade) || quantidade <= 0) {

            exibirMensagem("Informe uma quantidade válida.", "danger");
            return;

        }

        let itemExistente = carrinho.find(function (item) {

            return item.produtoId === produtoId;

        });

        let quantidadeAtual = itemExistente
            ? itemExistente.quantidade
            : 0;

        if (quantidadeAtual + quantidade > produto.estoque) {

            exibirMensagem("Estoque insuficiente.", "danger");
            return;

        }

        if (itemExistente) {

            itemExistente.quantidade += quantidade;

        } else {

            carrinho.push({
                produtoId: produto.id,
                nome: produto.nome,
                preco: produto.preco,
                quantidade: quantidade
            });

        }

        $("#formItem")[0].reset();
        $("#quantidadeVenda").val(1);

        listarCarrinho();

        exibirMensagem("Produto adicionado à venda.", "success");

    });

    // Remove um item do carrinho
    $("#listaItensVenda").on("click", ".btn-remover", function () {

        let id = Number($(this).data("id"));

        carrinho = carrinho.filter(function (item) {

            return item.produtoId !== id;

        });

        listarCarrinho();

    });

    // Atualiza o botão conforme o tipo de venda
    function atualizarTipoVenda() {

        let tipo = $("input[name='tipoVenda']:checked").val();

        if (tipo === "entrega") {

            $("#btnFinalizarVenda").text("Continuar para entrega");

        } else {

            $("#btnFinalizarVenda").text("Finalizar venda");

        }

    }

    $("input[name='tipoVenda']").change(atualizarTipoVenda);

    // Cancela a venda
    $("#btnCancelarVenda").click(function () {

        if (!confirm("Deseja cancelar esta venda?")) {
            return;
        }

        carrinho = [];

        sessionStorage.removeItem("vendaEmAndamento");

        $("#vendaBalcao").prop("checked", true);

        listarCarrinho();
        atualizarTipoVenda();

        exibirMensagem("Venda cancelada.", "success");

    });

    // Finaliza ou encaminha a venda
    $("#btnFinalizarVenda").click(function () {

        if (carrinho.length === 0) {

            exibirMensagem("Adicione produtos à venda.", "danger");
            return;

        }

        produtos = obterDados("produtos");

        // Confere novamente o estoque
        for (let item of carrinho) {

            let produto = produtos.find(function (p) {

                return p.id === item.produtoId;

            });

            if (!produto || produto.estoque < item.quantidade) {

                exibirMensagem(
                    "Estoque insuficiente para " + item.nome,
                    "danger"
                );

                return;

            }

        }

        let tipo = $("input[name='tipoVenda']:checked").val();

        let subtotal = calcularSubtotal();

        let venda = {
            id: Date.now(),
            data: new Date().toISOString(),
            funcionario: obterUsuario().nome,
            tipo: tipo,
            itens: carrinho,
            subtotal: subtotal,
            frete: 0,
            total: subtotal
        };

        // Venda para entrega
        if (tipo === "entrega") {

            if (!possuiPermissao("entregas")) {

                exibirMensagem(
                    "Você não possui permissão para registrar entregas.",
                    "danger"
                );

                return;

            }

            sessionStorage.setItem(
                "vendaEmAndamento",
                JSON.stringify(venda)
            );

            window.location.href = "nova-entrega.html";

            return;

        }

        // Venda de balcão
        if (!confirm("Confirmar venda de " +
            formatarMoeda(venda.total) + "?")) {

            return;

        }

        // Atualiza o estoque
        carrinho.forEach(function (item) {

            let produto = produtos.find(function (p) {

                return p.id === item.produtoId;

            });

            produto.estoque -= item.quantidade;

        });

        let vendas = obterDados("vendas");

        vendas.push(venda);

        salvarDados("produtos", produtos);
        salvarDados("vendas", vendas);

        carrinho = [];

        sessionStorage.removeItem("vendaEmAndamento");

        carregarProdutos();
        listarCarrinho();

        exibirMensagem("Venda finalizada com sucesso!", "success");

    });

    function exibirMensagem(mensagem, tipo) {

        $("#mensagemCaixa")
            .removeClass("d-none alert-success alert-danger")
            .addClass("alert-" + tipo)
            .text(mensagem);

    }

    // Recupera a venda ao voltar da tela de entrega
    if (vendaPendente) {

        $("#vendaEntrega").prop("checked", true);

    }

    carregarProdutos();
    listarCarrinho();
    atualizarTipoVenda();

});