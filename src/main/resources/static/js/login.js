$(document).ready(function () {

    $("#formLogin").submit(function (event) {

        event.preventDefault();

        let login = $("#login").val().trim();
        let senha = $("#senha").val();

        $("#mensagemLogin").addClass("d-none");

        if (login === "" || senha === "") {

            exibirErro("Preencha todos os campos.");
            return;

        }

        let usuario = null;

        // Administrador padrão
        if (login === "admin" && senha === "admin123") {

            usuario = {
                id: 1,
                nome: "Administrador",
                cargo: "Administrador",
                permissoes: [
                    "produtos",
                    "funcionarios",
                    "cargos",
                    "caixa",
                    "entregas"
                ]
            };

        } else {

            // Recupera os funcionários e cargos
            let funcionarios = JSON.parse(
                localStorage.getItem("funcionarios")
            ) || [];

            let cargos = JSON.parse(
                localStorage.getItem("cargos")
            ) || [];

            // Procura o funcionário
            let funcionario = funcionarios.find(function (item) {

                return item.login === login &&
                    item.senha === senha;

            });

            if (funcionario) {

                let cargo = cargos.find(function (item) {

                    return item.id === funcionario.cargoId;

                });

                if (cargo) {

                    usuario = {
                        id: funcionario.id,
                        nome: funcionario.nome,
                        cargo: cargo.nome,
                        permissoes: cargo.permissoes
                    };

                }

            }

        }

        if (usuario) {

            sessionStorage.setItem(
                "usuario", JSON.stringify(usuario)
            );

            window.location.href = "menu.html";

        } else {

            exibirErro("Login ou senha incorretos.");

        }

    });

    $("#login, #senha").on("input", function () {

        $("#mensagemLogin").addClass("d-none");

    });

    function exibirErro(mensagem) {

        $("#mensagemLogin")
            .text(mensagem)
            .removeClass("d-none");

    }

});