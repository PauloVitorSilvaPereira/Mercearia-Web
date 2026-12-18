$(document).ready(function () {

    // Identifica a página atual
    if ($("#formEntrega").length > 0) {

        cadastrarEntrega();

    }

    if ($("#listaEntregas").length > 0) {

        consultarEntregas();

    }

    // =====================================
    // CADASTRO DE ENTREGA
    // =====================================

    function cadastrarEntrega() {

        let venda = JSON.parse(
            sessionStorage.getItem("vendaEmAndamento")
        );

        if (!venda || venda.itens.length === 0) {

            alert("Nenhuma venda em andamento.");

            window.location.replace("caixa.html");

            return;

        }

        // Atualiza o resumo financeiro
        function atualizarResumo() {

            let frete = Number($("#freteEntrega").val());

            if (!Number.isFinite(frete) || frete < 0) {

                frete = 0;

            }

            let total = venda.subtotal + frete;

            $("#subtotalEntrega").text(
                formatarMoeda(venda.subtotal)
            );

            $("#valorFreteEntrega").text(
                formatarMoeda(frete)
            );

            $("#totalEntrega").text(
                formatarMoeda(total)
            );

        }

        $("#freteEntrega").on("input", atualizarResumo);

        // Máscara de telefone
        $("#telefoneCliente").on("input", function () {

            let telefone = $(this).val().replace(/\D/g, "");

            telefone = telefone.substring(0, 11);

            telefone = telefone.replace(
                /^(\d{2})(\d)/, "($1) $2"
            );

            telefone = telefone.replace(
                /(\d)(\d{4})$/, "$1-$2"
            );

            $(this).val(telefone);

        });

        // Confirma a entrega
        $("#formEntrega").submit(function (event) {

            event.preventDefault();

            let nome = $("#nomeCliente").val().trim();
            let telefone = $("#telefoneCliente").val();
            let rua = $("#ruaEntrega").val().trim();
            let numero = $("#numeroEntrega").val().trim();
            let bairro = $("#bairroEntrega").val().trim();
            let frete = Number($("#freteEntrega").val());

            if (nome === "" || rua === "" ||
                numero === "" || bairro === "") {

                exibirErro("Preencha todos os campos.");
                return;

            }

            let numerosTelefone = telefone.replace(/\D/g, "");

            if (numerosTelefone.length < 10 ||
                numerosTelefone.length > 11) {

                exibirErro("Informe um telefone válido.");
                return;

            }

            if ($("#freteEntrega").val() === "" ||
                !Number.isFinite(frete) || frete < 0) {

                exibirErro("Informe um valor de frete válido.");
                return;

            }

            let produtos = obterDados("produtos");

            // Confere a disponibilidade dos produtos
            for (let item of venda.itens) {

                let produto = produtos.find(function (p) {

                    return p.id === item.produtoId;

                });

                if (!produto ||
                    produto.estoque < item.quantidade) {

                    exibirErro(
                        "Estoque insuficiente para " + item.nome
                    );

                    return;

                }

            }

            venda.frete = frete;

            venda.total = Math.round(
                (venda.subtotal + frete) * 100
            ) / 100;

            venda.cliente = {
                nome: nome,
                telefone: telefone,
                rua: rua,
                numero: numero,
                bairro: bairro
            };

            if (!confirm("Confirmar entrega de " +
                formatarMoeda(venda.total) + "?")) {

                return;

            }

            // Realiza a baixa no estoque
            venda.itens.forEach(function (item) {

                let produto = produtos.find(function (p) {

                    return p.id === item.produtoId;

                });

                produto.estoque -= item.quantidade;

            });

            let vendas = obterDados("vendas");

            vendas.push(venda);

            salvarDados("produtos", produtos);
            salvarDados("vendas", vendas);

            sessionStorage.removeItem("vendaEmAndamento");

            alert("Entrega cadastrada com sucesso!");

            window.location.replace("entregas.html");

        });

        function exibirErro(mensagem) {

            $("#mensagemEntrega")
                .removeClass("d-none alert-success")
                .addClass("alert-danger")
                .text(mensagem);

        }

        atualizarResumo();

    }

    // =====================================
    // CONSULTA DE ENTREGAS
    // =====================================

    function consultarEntregas() {

        let vendas = obterDados("vendas");

        let entregas = vendas.filter(function (venda) {

            return venda.tipo === "entrega";

        });

        // Lista as entregas
        function listarEntregas() {

            let pesquisa = $("#pesquisaEntrega")
                .val().toLowerCase();

            $("#listaEntregas").empty();

            let filtradas = entregas.filter(function (entrega) {

                return entrega.cliente.nome
                    .toLowerCase().includes(pesquisa) ||

                    String(entrega.id).includes(pesquisa);

            });

            filtradas.forEach(function (entrega) {

                let linha = $("<tr>");

                linha.append($("<td>").text(entrega.id));

                linha.append(
                    $("<td>").text(entrega.cliente.nome)
                );

                linha.append(
                    $("<td>").text(entrega.cliente.bairro)
                );

                linha.append(
                    $("<td>").text(entrega.cliente.telefone)
                );

                linha.append(
                    $("<td>").text(formatarMoeda(entrega.total))
                );

                linha.append(`
                    <td>
                        <button type="button"
                            class="btn btn-outline-success btn-sm btn-detalhes"
                            data-id="${entrega.id}"
                            title="Visualizar detalhes">
                            <i class="bi bi-eye"></i>
                        </button>
                    </td>
                `);

                $("#listaEntregas").append(linha);

            });

            if (filtradas.length === 0) {

                $("#listaEntregas").append(`
                    <tr>
                        <td colspan="6" class="text-center text-muted">
                            Nenhuma entrega encontrada.
                        </td>
                    </tr>
                `);

            }

            $("#totalEntregas").text(entregas.length);

        }

        // Visualiza os detalhes de uma entrega
        $("#listaEntregas").on("click", ".btn-detalhes", function () {

            let id = Number($(this).data("id"));

            let entrega = entregas.find(function (item) {

                return item.id === id;

            });

            if (!entrega) {
                return;
            }

            $("#detalheCliente").text(entrega.cliente.nome);

            $("#detalheTelefone").text(
                entrega.cliente.telefone
            );

            $("#detalheEndereco").text(
                entrega.cliente.rua + ", " +
                entrega.cliente.numero + " - " +
                entrega.cliente.bairro
            );

            $("#detalheFrete").text(
                formatarMoeda(entrega.frete)
            );

            $("#detalheTotal").text(
                formatarMoeda(entrega.total)
            );

            $("#listaDetalhesEntrega").empty();

            entrega.itens.forEach(function (item) {

                let linha = $("<tr>");

                linha.append($("<td>").text(item.nome));

                linha.append(
                    $("<td>").text(item.quantidade)
                );

                linha.append(
                    $("<td>").text(formatarMoeda(item.preco))
                );

                linha.append(
                    $("<td>").text(
                        formatarMoeda(
                            item.preco * item.quantidade
                        )
                    )
                );

                $("#listaDetalhesEntrega").append(linha);

            });

            bootstrap.Modal.getOrCreateInstance(
                document.getElementById("modalDetalhesEntrega")
            ).show();

        });

        $("#pesquisaEntrega").on("input", listarEntregas);

        listarEntregas();

    }

});