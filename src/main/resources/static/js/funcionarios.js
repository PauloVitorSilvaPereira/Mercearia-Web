$(document).ready(function () {

    let funcionarios = obterDados("funcionarios");
    let cargos = obterDados("cargos");
    let idExclusao = null;

    // Carrega os cargos no select
    function carregarCargos() {

        $("#cargoFuncionario").empty();

        $("#cargoFuncionario").append(
            $("<option>")
                .val("")
                .text("Selecione um cargo")
                .prop("disabled", true)
                .prop("selected", true)
        );

        cargos.forEach(function (cargo) {

            $("#cargoFuncionario").append(
                $("<option>")
                    .val(cargo.id)
                    .text(cargo.nome)
            );

        });

    }

    // Lista os funcionários
    function listarFuncionarios() {

        let pesquisa = $("#pesquisaFuncionario")
            .val().toLowerCase();

        $("#listaFuncionarios").empty();

        let filtrados = funcionarios.filter(function (funcionario) {

            return funcionario.nome.toLowerCase().includes(pesquisa) ||
                funcionario.cpf.includes(pesquisa) ||
                funcionario.login.toLowerCase().includes(pesquisa);

        });

        filtrados.forEach(function (funcionario) {

            let cargo = cargos.find(function (item) {

                return item.id === funcionario.cargoId;

            });

            let nomeCargo = cargo ? cargo.nome : "Sem cargo";

            let linha = $("<tr>");

            linha.append($("<td>").text(funcionario.id));
            linha.append($("<td>").text(funcionario.nome));
            linha.append($("<td>").text(funcionario.cpf));
            linha.append($("<td>").text(nomeCargo));

            linha.append(`
                <td>
                    <button type="button"
                        class="btn btn-outline-warning btn-sm btn-editar"
                        data-id="${funcionario.id}">
                        <i class="bi bi-pencil"></i>
                    </button>

                    <button type="button"
                        class="btn btn-outline-danger btn-sm btn-excluir"
                        data-id="${funcionario.id}">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>
            `);

            $("#listaFuncionarios").append(linha);

        });

        if (filtrados.length === 0) {

            $("#listaFuncionarios").append(`
                <tr>
                    <td colspan="5" class="text-center text-muted">
                        Nenhum funcionário encontrado.
                    </td>
                </tr>
            `);

        }

        $("#totalFuncionarios").text(funcionarios.length);

    }

    // Máscara de CPF
    $("#cpfFuncionario").on("input", function () {

        let cpf = $(this).val().replace(/\D/g, "");

        cpf = cpf.substring(0, 11);

        cpf = cpf.replace(/(\d{3})(\d)/, "$1.$2");
        cpf = cpf.replace(/(\d{3})(\d)/, "$1.$2");
        cpf = cpf.replace(/(\d{3})(\d{1,2})$/, "$1-$2");

        $(this).val(cpf);

    });

    // Máscara de telefone
    $("#telefoneFuncionario").on("input", function () {

        let telefone = $(this).val().replace(/\D/g, "");

        telefone = telefone.substring(0, 11);

        telefone = telefone.replace(/^(\d{2})(\d)/, "($1) $2");
        telefone = telefone.replace(/(\d)(\d{4})$/, "$1-$2");

        $(this).val(telefone);

    });

    // Validação do CPF
    function validarCPF(cpf) {

        cpf = cpf.replace(/\D/g, "");

        if (cpf.length !== 11 || /^(\d)\1{10}$/.test(cpf)) {

            return false;

        }

        for (let tamanho = 9; tamanho <= 10; tamanho++) {

            let soma = 0;

            for (let i = 0; i < tamanho; i++) {

                soma += Number(cpf[i]) * (tamanho + 1 - i);

            }

            let digito = (soma * 10) % 11;

            if (digito === 10) {
                digito = 0;
            }

            if (digito !== Number(cpf[tamanho])) {

                return false;

            }

        }

        return true;

    }

    // Cadastro e atualização
    $("#formFuncionario").submit(function (event) {

        event.preventDefault();

        let id = $("#idFuncionario").val();
        let nome = $("#nomeFuncionario").val().trim();
        let cpf = $("#cpfFuncionario").val();
        let telefone = $("#telefoneFuncionario").val();
        let email = $("#emailFuncionario").val().trim();
        let cargoId = Number($("#cargoFuncionario").val());
        let login = $("#loginFuncionario").val().trim();
        let senha = $("#senhaFuncionario").val();

        if (nome === "" || login === "" || email === "") {

            alert("Preencha todos os campos obrigatórios.");
            return;

        }

        if (!validarCPF(cpf)) {

            alert("Informe um CPF válido.");
            return;

        }

        let numerosTelefone = telefone.replace(/\D/g, "");

        if (numerosTelefone.length < 10 ||
            numerosTelefone.length > 11) {

            alert("Informe um telefone válido.");
            return;

        }

        if (!cargos.some(cargo => cargo.id === cargoId)) {

            alert("Selecione um cargo válido.");
            return;

        }

        if (login.toLowerCase() === "admin") {

            alert("Este login está reservado.");
            return;

        }

        let duplicado = funcionarios.some(function (funcionario) {

            return funcionario.id !== Number(id) &&
                (funcionario.cpf === cpf ||
                funcionario.login.toLowerCase() === login.toLowerCase());

        });

        if (duplicado) {

            alert("CPF ou login já cadastrado.");
            return;

        }

        if ((!id || senha !== "") && senha.length < 6) {

            alert("A senha deve possuir pelo menos seis caracteres.");
            return;

        }

        let funcionario = {
            id: id ? Number(id) : Date.now(),
            nome: nome,
            cpf: cpf,
            telefone: telefone,
            email: email,
            cargoId: cargoId,
            login: login
        };

        // Credencial fictícia, exclusiva para o protótipo
        if (id === "") {

            funcionario.senha = senha;

            funcionarios.push(funcionario);

            exibirMensagem(
                "Funcionário cadastrado com sucesso!", "success"
            );

        } else {

            let indice = funcionarios.findIndex(function (item) {

                return item.id === Number(id);

            });

            if (indice === -1) {
                return;
            }

            funcionario.senha = senha !== ""
                ? senha
                : funcionarios[indice].senha;

            funcionarios[indice] = funcionario;

            exibirMensagem(
                "Funcionário atualizado com sucesso!", "success"
            );

        }

        salvarDados("funcionarios", funcionarios);

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalFuncionario")
        ).hide();

        listarFuncionarios();
        limparFormulario();

    });

    // Novo funcionário
    $("#btnNovoFuncionario").click(function () {

        limparFormulario();
        carregarCargos();

    });

    // Edição
    $("#listaFuncionarios").on("click", ".btn-editar", function () {

        let id = Number($(this).data("id"));

        let funcionario = funcionarios.find(function (item) {

            return item.id === id;

        });

        if (!funcionario) {
            return;
        }

        limparFormulario();
        carregarCargos();

        $("#idFuncionario").val(funcionario.id);
        $("#nomeFuncionario").val(funcionario.nome);
        $("#cpfFuncionario").val(funcionario.cpf);
        $("#telefoneFuncionario").val(funcionario.telefone);
        $("#emailFuncionario").val(funcionario.email);
        $("#cargoFuncionario").val(funcionario.cargoId);
        $("#loginFuncionario").val(funcionario.login);

        // A senha antiga não será exibida
        $("#senhaFuncionario")
            .val("")
            .prop("required", false)
            .attr("placeholder", "Preencha apenas para alterar");

        $("#tituloModalFuncionario").text("Editar funcionário");

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalFuncionario")
        ).show();

    });

    // Solicita exclusão
    $("#listaFuncionarios").on("click", ".btn-excluir", function () {

        idExclusao = Number($(this).data("id"));

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalExcluirFuncionario")
        ).show();

    });

    // Confirma exclusão
    $("#btnConfirmarExclusao").click(function () {

        funcionarios = funcionarios.filter(function (funcionario) {

            return funcionario.id !== idExclusao;

        });

        salvarDados("funcionarios", funcionarios);

        bootstrap.Modal.getOrCreateInstance(
            document.getElementById("modalExcluirFuncionario")
        ).hide();

        listarFuncionarios();

        exibirMensagem(
            "Funcionário excluído com sucesso!", "success"
        );

        idExclusao = null;

    });

    // Pesquisa dinâmica
    $("#pesquisaFuncionario").on("input", listarFuncionarios);

    function limparFormulario() {

        $("#formFuncionario")[0].reset();
        $("#idFuncionario").val("");

        $("#senhaFuncionario")
            .prop("required", true)
            .attr("placeholder", "Digite a senha");

        $("#tituloModalFuncionario").text("Cadastrar funcionário");

    }

    function exibirMensagem(mensagem, tipo) {

        $("#mensagemFuncionario")
            .removeClass("d-none alert-success alert-danger")
            .addClass("alert-" + tipo)
            .text(mensagem);

    }

    carregarCargos();
    listarFuncionarios();

});