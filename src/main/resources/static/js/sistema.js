// Toda comunicação passa pela API. Somente o carrinho temporário fica no navegador.
let usuarioAtual = null;
async function api(caminho, metodo = "GET", dados) {
    const opcoes = {method: metodo, credentials: "same-origin", headers: {"Accept": "application/json"}};
    if (dados !== undefined) {
        opcoes.headers["Content-Type"] = "application/json";
        opcoes.body = JSON.stringify(dados);
    }
    const resposta = await fetch("/api" + caminho, opcoes);
    const texto = await resposta.text();
    let resultado = {};
    if (texto) { try { resultado = JSON.parse(texto); } catch { resultado = {}; } }
    if (!resposta.ok) {
        if (resposta.status === 401 && caminho !== "/login") location.replace("index.html");
        throw new Error(resultado.mensagem || "Não foi possível concluir a operação (" + resposta.status + ").");
    }
    return resultado;
}
function formatarMoeda(valor) { return Number(valor).toLocaleString("pt-BR",{style:"currency",currency:"BRL"}); }
function mensagem(id, texto, tipo = "success") {
    $(id).removeClass("d-none alert-success alert-danger").addClass("alert-" + tipo).text(texto);
}
function possuiPermissao(p) { return usuarioAtual?.permissoes.includes(p) || false; }
function modal(id, abrir) { const m=bootstrap.Modal.getOrCreateInstance(document.querySelector(id)); abrir?m.show():m.hide(); }
function linha(valores) { const tr=$("<tr>"); valores.forEach(v=>tr.append($("<td>").text(v ?? ""))); return tr; }
function acoes(tr,id) {
    tr.append($("<td>").append($("<button>",{type:"button",class:"btn btn-outline-warning btn-sm btn-editar me-1",title:"Editar","data-id":id}).html('<i class="bi bi-pencil"></i>'), $("<button>",{type:"button",class:"btn btn-outline-danger btn-sm btn-excluir",title:"Excluir","data-id":id}).html('<i class="bi bi-trash"></i>')));
}
function vazio(id,colunas) { if(!$(id).children().length) $(id).append($("<tr>").append($("<td>",{colspan:colunas,class:"text-center text-muted"}).text("Nenhum registro encontrado."))); }
const paginas={"produtos.html":"produtos","funcionarios.html":"funcionarios","cargos.html":"cargos","caixa.html":"caixa","entregas.html":"entregas","nova-entrega.html":"entregas"};
let inicializacao;
function iniciarSistema() {
    if(!inicializacao) inicializacao=(async()=>{
        try { usuarioAtual=await api("/sessao"); }
        catch(e) { if(!location.pathname.endsWith("index.html")) { alert(e.message); location.replace("index.html"); } return false; }
        const pagina=location.pathname.split("/").pop();
        if(paginas[pagina]&&!possuiPermissao(paginas[pagina])) { location.replace("menu.html"); return false; }
        $("#nomeUsuario").text(usuarioAtual.nome+" | "+usuarioAtual.cargo);
        $("#saudacaoUsuario").text(", "+usuarioAtual.nome);
        $.each(paginas,(p,perm)=>{
            if(!possuiPermissao(perm)){
                $(".sidebar a[href='"+p+"']").hide();
                $(".card-modulo a[href='"+p+"']").closest(".card-modulo").parent().hide();
            }
        });
        $("#btnSair").on("click",async e=>{
            e.preventDefault();
            try { await api("/logout","POST"); sessionStorage.removeItem("vendaEmAndamento"); location.replace("index.html"); }
            catch(err){ alert(err.message); }
        });
        return true;
    })();
    return inicializacao;
}
$(function(){ if(!$("#formLogin").length) iniciarSistema(); });
