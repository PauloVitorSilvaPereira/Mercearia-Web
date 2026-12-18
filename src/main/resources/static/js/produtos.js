$(document).ready(function () {

    let produtos = obterDados("produtos");
    let idExclusao = null;

    // Lista os produtos cadastrados
    function listarProdutos() {

        let pesquisa = $("#pesquisaProduto").val().toLowerCase();

        $("#listaProdutos").empty();

        let filtrados = produtos.filter(function (produto) {

            return produto.nome.toLowerCase().includes(pesquisa);

        });

        filtrados.forEach(function (produto) {

            let linha = $("<tr>");

            linha.append($("<td>").text(produto.id));
            linha.append($("<td>").text(produto.nome));
            linha.append($("<td>").text(formatarMoeda(produto.preco)));

            // Identifica a situação do estoque
            let classeEstoque = "text-success";

            if (produto.estoque === 0) {

                classeEstoque = "text-danger";

            } else if (produto.estoque <= 5) {

                classeEstoque = "text-warning";

            }

            linha.append(
                $("<td>")
                    .addClass(classeEstoque + " fw-bold")
                    .text(produto.estoque)
            );

            linha.append(`
                <td>
                    <button type="button"
                        class="btn btn-outline-warning btn-sm btn-editar"
                        data-id="${produto.id}"
                        title="Editar">
                        <i class="bi bi-pencil"></i>
                    </button>

                    <button type="button"
                        class="btn btn-outline-danger btn-sm btn-excluir"
                        data-id="${produto.id}"
                        title="Excluir">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            `);

            $("#listaProdutos").append(linha);

        });

        if (filtrados.length === 0) {

            $("#listaProdutos").append(`
                <tr>
                    <td colspan="5" class="text-center text-muted">
                        Nenhum produto encontrado.
                    </td>
                </tr>
            `);

        }

        $("#totalProdutos").text(produtos.length);

    }

    // Cadastro e atualização
    $("#formProduto").submit(function (event) {

        event.preventDefault();

        let id = $("#idProduto").val();
        let nome = $("#nomeProduto").val().trim();
        let preco = Number($("#precoProduto").val());
        let estoque = Number($("#estoqueProduto").val());

        // Validação dos campos
        if (nome === "" ||
            $("#precoProduto").val() === "" ||
            $("#estoqueProduto").val() === "" ||
            !Number.isFinite(preco) ||
            preco <= 0 ||
            !Number.isInteger(estoque) ||
            estoque < 0) {

            alert("Preencha os campos corretamente.");
            return;

        }

        // Verifica produtos duplicados
        let duplicado = produtos.some(function (produto) {

            return produto.nome.toLowerCase() === nome.toLowerCase() &&
                produto.id !== Number(id);

        });

        if (duplicado) {

            alert("Este produto já está cadastrado.");
            return;

        }

        let produto = {
            id: id ? Number(id) : Date.now(),
            nome: nome,
            preco: preco,
            estoque: estoque
        };

        if (id === "") {

            produtos.push(produto);

            exibirMensagem(
                "Produto cadastrado com sucesso!", "success"
            );

        } else {

            let indice = produtos.findIndex(function (item) {

                return item.id === Number(id);

            });

            if (indice === -1) {
                return;
            }

            produtos[indice] = produto;

            exibirMensagem(
                "Produto atualizado com sucesso!", "success"
            );

        }

        salvarDados("produtos", produtos);

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalProduto")
        ).hide();

        limparFormulario();
        listarProdutos();

    });

    // Novo produto
    $("#btnNovoProduto").click(function () {

        limparFormulario();

    });

    // Editar produto
    $("#listaProdutos").on("click", ".btn-editar", function () {

        let id = Number($(this).data("id"));

        let produto = produtos.find(function (item) {

            return item.id === id;

        });

        if (!produto) {
            return;
        }

        $("#idProduto").val(produto.id);
        $("#nomeProduto").val(produto.nome);
        $("#precoProduto").val(produto.preco);
        $("#estoqueProduto").val(produto.estoque);

        $("#tituloModalProduto").text("Editar produto");

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalProduto")
        ).show();

    });

    // Solicita a exclusão
    $("#listaProdutos").on("click", ".btn-excluir", function () {

        idExclusao = Number($(this).data("id"));

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalExcluirProduto")
        ).show();

    });

    // Confirma a exclusão
    $("#btnConfirmarExclusao").click(function () {

        produtos = produtos.filter(function (produto) {

            return produto.id !== idExclusao;

        });

        salvarDados("produtos", produtos);

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalExcluirProduto")
        ).hide();

        listarProdutos();

        exibirMensagem(
            "Produto excluído com sucesso!", "success"
        );

        idExclusao = null;

    });

    // Pesquisa dinâmica
    $("#pesquisaProduto").on("input", listarProdutos);

    // Limpa o formulário
    function limparFormulario() {

        $("#formProduto")[0].reset();
        $("#idProduto").val("");

        $("#tituloModalProduto").text("Cadastrar produto");

    }

    // Exibe mensagens de retorno
    function exibirMensagem(mensagem, tipo) {

        $("#mensagemProduto")
            .removeClass("d-none alert-success alert-danger")
            .addClass("alert-" + tipo)
            .text(mensagem);

    }

    listarProdutos();

});