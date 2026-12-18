// Recupera o usuário conectado
function obterUsuario() {

    return JSON.parse(sessionStorage.getItem("usuario"));

}

// Verifica se o usuário possui determinada permissão
function possuiPermissao(permissao) {

    let usuario = obterUsuario();

    if (!usuario) {
        return false;
    }

    return usuario.permissoes.includes(permissao);

}

// Recupera uma lista armazenada
function obterDados(chave) {

    return JSON.parse(localStorage.getItem(chave)) || [];

}

// Armazena uma lista
function salvarDados(chave, dados) {

    localStorage.setItem(chave, JSON.stringify(dados));

}

// Formata valores monetários
function formatarMoeda(valor) {

    return Number(valor).toLocaleString("pt-BR", {
        style: "currency",
        currency: "BRL"
    });

}

$(document).ready(function () {

    let usuario = obterUsuario();

    // Verifica se existe uma sessão
    if (!usuario) {

        window.location.replace("index.html");

        return;

    }

    // Identifica o usuário
    $("#nomeUsuario").text(usuario.nome);
    $("#saudacaoUsuario").text(", " + usuario.nome);

    // Identifica a página atual
    let paginaAtual = window.location.pathname.split("/").pop();

    // Relaciona páginas e permissões
    let paginas = {
        "produtos.html": "produtos",
        "funcionarios.html": "funcionarios",
        "cargos.html": "cargos",
        "caixa.html": "caixa",
        "entregas.html": "entregas",
        "nova-entrega.html": "entregas"
    };

    // Verifica a permissão da página atual
    let permissaoAtual = paginas[paginaAtual];

    if (permissaoAtual && !possuiPermissao(permissaoAtual)) {

        alert("Você não possui permissão para acessar esta página.");

        window.location.replace("menu.html");

        return;

    }

    // Esconde links de páginas não permitidas
    $.each(paginas, function (pagina, permissao) {

        if (!possuiPermissao(permissao)) {

            $(".sidebar a[href='" + pagina + "']").hide();

            $(".card-modulo a[href='" + pagina + "']")
                .closest(".card-modulo")
                .parent()
                .hide();

        }

    });

    // Encerra a sessão
    $("#btnSair").click(function (event) {

        event.preventDefault();

        sessionStorage.removeItem("usuario");
        sessionStorage.removeItem("vendaEmAndamento");

        window.location.replace("index.html");

    });

});