$(async function(){
    $("#listaEntregas").empty();
    if(!await iniciarSistema())return;
    if($("#formEntrega").length){
        if(!possuiPermissao("caixa")){location.replace("entregas.html");return;}
        let venda;try{venda=JSON.parse(sessionStorage.getItem("vendaEmAndamento"));}catch{}
        if(!venda?.itens?.length){alert("Nenhuma venda em andamento.");location.replace("caixa.html");return;}
        function resumo(){const frete=Number($("#freteEntrega").val());$("#subtotalEntrega").text(formatarMoeda(venda.subtotal));$("#valorFreteEntrega").text(formatarMoeda(frete));$("#totalEntrega").text(formatarMoeda(venda.subtotal+frete));}
        $("#freteEntrega").on("input",resumo);resumo();
        $("#formEntrega").on("submit",async function(e){
            e.preventDefault();$("#btnConfirmarEntrega").prop("disabled",true);
            const entrega={nome:$("#nomeCliente").val().trim(),telefone:$("#telefoneCliente").val(),rua:$("#ruaEntrega").val().trim(),numeroDaCasa:Number($("#numeroEntrega").val()),bairro:$("#bairroEntrega").val().trim(),frete:Number($("#freteEntrega").val())};
            try { const r=await api("/vendas","POST",{itens:venda.itens.map(i=>({idProduto:i.idProduto,quantidade:i.quantidade})),entrega});sessionStorage.removeItem("vendaEmAndamento");alert("Venda #"+r.id+" concluída: "+formatarMoeda(r.total));location.href="entregas.html"; }catch(err){mensagem("#mensagemEntrega",err.message,"danger");}finally{$("#btnConfirmarEntrega").prop("disabled",false);}
        });return;
    }
    let entregas=[];
    function listar(){
        const b=$("#pesquisaEntrega").val().toLowerCase();$("#listaEntregas").empty();
        entregas.filter(e=>e.nome.toLowerCase().includes(b)||String(e.id).includes(b)).forEach(e=>{const tr=linha([e.id,e.nome,e.bairro,e.telefone,formatarMoeda(e.total)]);tr.append($("<td>").append($("<button>",{type:"button",class:"btn btn-outline-success btn-sm btn-detalhes","data-id":e.id}).html('<i class="bi bi-eye"></i>')));$("#listaEntregas").append(tr);});vazio("#listaEntregas",6);$("#totalEntregas").text(entregas.length);
    }
    $("#pesquisaEntrega").on("input",listar);
    $("#listaEntregas").on("click",".btn-detalhes",async function(){
        const e=entregas.find(e=>e.id===Number($(this).data("id")));if(!e)return;
        try{const itens=await api("/entregas/"+e.id+"/itens");$("#detalheCliente").text(e.nome);$("#detalheEndereco").text(e.rua+", "+e.numero+" — "+e.bairro);$("#detalheTelefone").text(e.telefone);$("#detalheFrete").text(formatarMoeda(e.frete));$("#detalheTotal").text(formatarMoeda(e.total));$("#listaDetalhesEntrega").empty();itens.forEach(i=>$("#listaDetalhesEntrega").append(linha([i.nome,i.quantidade,formatarMoeda(i.subtotal/i.quantidade),formatarMoeda(i.subtotal)])));modal("#modalDetalhesEntrega",true);}catch(err){mensagem("#mensagemEntregas",err.message,"danger");}
    });
    try{entregas=await api("/entregas");listar();}catch(e){mensagem("#mensagemEntregas",e.message,"danger");}
});
