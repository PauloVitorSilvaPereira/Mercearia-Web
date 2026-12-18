$(async function(){
    $("#listaItensVenda").empty();
    if(!await iniciarSistema())return;
    let produtos=[],carrinho=[];
    try{carrinho=JSON.parse(sessionStorage.getItem("vendaEmAndamento"))?.itens||[];}catch{}
    async function carregar(){
        produtos=await api("/produtos");$("#produtoVenda").empty().append($("<option>",{value:"",text:"Selecione um produto"}));
        produtos.filter(p=>p.estoque>0).forEach(p=>$("#produtoVenda").append($("<option>",{value:p.id,text:p.nome+" — "+formatarMoeda(p.valor)+" | Estoque: "+p.estoque})));
        carrinho=carrinho.filter(i=>produtos.some(p=>p.id===i.idProduto)).map(i=>({...i,...{nome:produtos.find(p=>p.id===i.idProduto).nome,preco:produtos.find(p=>p.id===i.idProduto).valor}}));
        listar();
    }
    function subtotal(){return Math.round(carrinho.reduce((a,i)=>a+i.preco*i.quantidade,0)*100)/100;}
    function listar(){
        $("#listaItensVenda").empty();carrinho.forEach(i=>{const tr=linha([i.nome,i.quantidade,formatarMoeda(i.preco),formatarMoeda(i.preco*i.quantidade)]);tr.append($("<td>").append($("<button>",{type:"button",class:"btn btn-outline-danger btn-sm btn-remover","data-id":i.idProduto}).html('<i class="bi bi-trash"></i>')));$("#listaItensVenda").append(tr);});vazio("#listaItensVenda",5);
        $("#subtotalVenda,#totalVenda").text(formatarMoeda(subtotal()));$("#freteVenda").text(formatarMoeda(0));
    }
    $("#formItem").on("submit",e=>{e.preventDefault();const p=produtos.find(p=>p.id===Number($("#produtoVenda").val()));const n=Number($("#quantidadeVenda").val());const i=carrinho.find(i=>i.idProduto===p?.id);if(!p||!Number.isInteger(n)||n<=0||n+(i?.quantidade||0)>p.estoque){mensagem("#mensagemCaixa","Quantidade inválida ou estoque insuficiente.","danger");return;}if(i)i.quantidade+=n;else carrinho.push({idProduto:p.id,quantidade:n,nome:p.nome,preco:p.valor});listar();});
    $("#listaItensVenda").on("click",".btn-remover",function(){carrinho=carrinho.filter(i=>i.idProduto!==Number($(this).data("id")));listar();});
    $("#btnCancelarVenda").on("click",()=>{if(confirm("Cancelar venda?")){carrinho=[];sessionStorage.removeItem("vendaEmAndamento");listar();}});
    if(!possuiPermissao("entregas"))$("#vendaEntrega").prop("disabled",true);
    $("#btnFinalizarVenda").on("click",async function(){
        if(!carrinho.length){mensagem("#mensagemCaixa","Adicione produtos.","danger");return;}
        if($("#vendaEntrega").is(":checked")){sessionStorage.setItem("vendaEmAndamento",JSON.stringify({itens:carrinho,subtotal:subtotal()}));location.href="nova-entrega.html";return;}
        if(!confirm("Confirmar venda de "+formatarMoeda(subtotal())+"?"))return;
        $(this).prop("disabled",true);
        try{const venda=await api("/vendas","POST",{itens:carrinho.map(i=>({idProduto:i.idProduto,quantidade:i.quantidade}))});carrinho=[];sessionStorage.removeItem("vendaEmAndamento");await carregar();mensagem("#mensagemCaixa","Venda #"+venda.id+" concluída: "+formatarMoeda(venda.total));}catch(err){mensagem("#mensagemCaixa",err.message,"danger");}finally{$(this).prop("disabled",false);}
    });
    try{await carregar();}catch(e){mensagem("#mensagemCaixa",e.message,"danger");}
});
