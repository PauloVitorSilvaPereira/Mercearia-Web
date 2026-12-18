$(document).ready(function () {

    let cargos = obterDados("cargos");
    let idExclusao = null;

    // Lista os cargos cadastrados
    function listarCargos() {

        let pesquisa = $("#pesquisaCargo").val().toLowerCase();

        $("#listaCargos").empty();

        let filtrados = cargos.filter(function (cargo) {

            return cargo.nome.toLowerCase().includes(pesquisa) ||
                cargo.descricao.toLowerCase().includes(pesquisa);

        });

        filtrados.forEach(function (cargo) {

            let linha = $("<tr>");

            linha.append($("<td>").text(cargo.id));
            linha.append($("<td>").text(cargo.nome));
            linha.append($("<td>").text(cargo.descricao));
            linha.append($("<td>").text(formatarMoeda(cargo.salario)));

            linha.append(`
                <td>
                    <button type="button"
                        class="btn btn-outline-warning btn-sm btn-editar"
                        data-id="${cargo.id}">
                        <i class="bi bi-pencil"></i>
                    </button>

                    <button type="button"
                        class="btn btn-outline-danger btn-sm btn-excluir"
                        data-id="${cargo.id}">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            `);

            $("#listaCargos").append(linha);

        });

        if (filtrados.length === 0) {

            $("#listaCargos").append(`
                <tr>
                    <td colspan="5" class="text-center text-muted">
                        Nenhum cargo encontrado.
                    </td>
                </tr>
            `);

        }

        $("#totalCargos").text(cargos.length);

    }

    // Cadastro e atualização
    $("#formCargo").submit(function (event) {

        event.preventDefault();

        let id = $("#idCargo").val();
        let nome = $("#nomeCargo").val().trim();
        let descricao = $("#descricaoCargo").val().trim();
        let salario = Number($("#salarioCargo").val());

        let permissoes = [];

        $("input[name='permissoes']:checked").each(function () {

            permissoes.push($(this).val());

        });

        if (nome === "" || descricao === "" ||
            !Number.isFinite(salario) || salario < 0) {

            exibirMensagem("Preencha os campos corretamente.", "danger");
            return;

        }

        // Verifica nomes duplicados
        let duplicado = cargos.some(function (cargo) {

            return cargo.nome.toLowerCase() === nome.toLowerCase() &&
                cargo.id !== Number(id);

        });

        if (duplicado) {

            exibirMensagem("Este cargo já está cadastrado.", "danger");
            return;

        }

        let cargo = {
            id: id ? Number(id) : Date.now(),
            nome: nome,
            descricao: descricao,
            salario: salario,
            permissoes: permissoes
        };

        if (id === "") {

            cargos.push(cargo);

            exibirMensagem("Cargo cadastrado com sucesso!", "success");

        } else {

            let indice = cargos.findIndex(function (item) {

                return item.id === Number(id);

            });

            cargos[indice] = cargo;

            exibirMensagem("Cargo atualizado com sucesso!", "success");

        }

        salvarDados("cargos", cargos);

        limparFormulario();
        listarCargos();

    });

    // Preenche o formulário para edição
    $("#listaCargos").on("click", ".btn-editar", function () {

        let id = Number($(this).data("id"));

        let cargo = cargos.find(function (item) {

            return item.id === id;

        });

        if (!cargo) {
            return;
        }

        $("#idCargo").val(cargo.id);
        $("#nomeCargo").val(cargo.nome);
        $("#descricaoCargo").val(cargo.descricao);
        $("#salarioCargo").val(cargo.salario);

        $("input[name='permissoes']").each(function () {

            $(this).prop("checked",
                cargo.permissoes.includes($(this).val()));

        });

        $("#tituloFormCargo").text("Editar cargo");
        $("#btnSalvarCargo").html(
            '<i class="bi bi-check-lg"></i> Atualizar'
        );

        $("#nomeCargo").focus();

    });

    // Abre a confirmação de exclusão
    $("#listaCargos").on("click", ".btn-excluir", function () {

        idExclusao = Number($(this).data("id"));

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalExcluirCargo")
        ).show();

    });

    // Confirma a exclusão
    $("#btnConfirmarExclusao").click(function () {

        let funcionarios = obterDados("funcionarios");

        let cargoUtilizado = funcionarios.some(function (funcionario) {

            return funcionario.cargoId === idExclusao;

        });

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalExcluirCargo")
        ).hide();

        if (cargoUtilizado) {

            exibirMensagem(
                "Não é possível excluir um cargo associado a funcionários.",
                "danger"
            );

            return;

        }

        cargos = cargos.filter(function (cargo) {

            return cargo.id !== idExclusao;

        });

        salvarDados("cargos", cargos);

        limparFormulario();
        listarCargos();

        exibirMensagem("Cargo excluído com sucesso!", "success");

        idExclusao = null;

    });

    // Pesquisa dinâmica
    $("#pesquisaCargo").on("input", listarCargos);

    // Botão limpar
    $("#btnLimparCargo").click(function (event) {

        event.preventDefault();
        limparFormulario();

    });

    function limparFormulario() {

        $("#formCargo")[0].reset();
        $("#idCargo").val("");
        $("#tituloFormCargo").text("Cadastrar cargo");

        $("#btnSalvarCargo").html(
            '<i class="bi bi-check-lg"></i> Salvar'
        );

    }

    function exibirMensagem(mensagem, tipo) {

        $("#mensagemCargo")
            .removeClass("d-none alert-success alert-danger")
            .addClass("alert-" + tipo)
            .text(mensagem);

    }

    listarCargos();

});