$(async function(){
    $("#listaProdutos").empty();
    if(!await iniciarSistema()) return;
    let produtos=[], excluir;
    function listar(){
        const busca=$("#pesquisaProduto").val().toLowerCase();
        $("#listaProdutos").empty();
        produtos.filter(p=>p.nome.toLowerCase().includes(busca)).forEach(p=>{
            const tr=linha([p.id,p.nome,formatarMoeda(p.valor),p.estoque]); acoes(tr,p.id); $("#listaProdutos").append(tr);
        });
        vazio("#listaProdutos",5); $("#totalProdutos").text(produtos.length);
    }
    async function carregar(){ produtos=await api("/produtos"); listar(); }
    function limpar(){ $("#formProduto")[0].reset(); $("#idProduto").val(""); $("#tituloModalProduto").text("Cadastrar produto"); }
    $("#btnNovoProduto").on("click",limpar);
    $("#pesquisaProduto").on("input",listar);
    $("#listaProdutos").on("click",".btn-editar",function(){
        const p=produtos.find(p=>p.id===Number($(this).data("id"))); if(!p)return;
        $("#idProduto").val(p.id); $("#nomeProduto").val(p.nome); $("#precoProduto").val(p.valor); $("#estoqueProduto").val(p.estoque);
        $("#vencimentoProduto").val(String(p.dataDeVencimento).slice(0,10)); $("#pesoProduto").val(p.peso); $("#marcaProduto").val(p.marca); $("#fornecedorProduto").val(p.fornecedor);
        $("#tituloModalProduto").text("Editar produto"); modal("#modalProduto",true);
    }).on("click",".btn-excluir",function(){ excluir=Number($(this).data("id")); modal("#modalExcluirProduto",true); });
    $("#formProduto").on("submit",async function(e){
        e.preventDefault(); const id=$("#idProduto").val();
        const p={nome:$("#nomeProduto").val().trim(),valor:Number($("#precoProduto").val()),estoque:Number($("#estoqueProduto").val()),dataDeVencimento:$("#vencimentoProduto").val(),peso:$("#pesoProduto").val(),marca:$("#marcaProduto").val(),fornecedor:$("#fornecedorProduto").val()};
        $("#btnSalvarProduto").prop("disabled",true);
        try{ await api("/produtos"+(id?"/"+id:""),id?"PUT":"POST",p); modal("#modalProduto",false); await carregar(); mensagem("#mensagemProduto","Produto salvo com sucesso!"); }
        catch(err){ alert(err.message); } finally { $("#btnSalvarProduto").prop("disabled",false); }
    });
    $("#btnConfirmarExclusao").on("click",async function(){ try { await api("/produtos/"+excluir,"DELETE"); await carregar(); mensagem("#mensagemProduto","Produto excluído!"); } catch(err){ mensagem("#mensagemProduto",err.message,"danger"); } finally {modal("#modalExcluirProduto",false);} });
    try { await carregar(); } catch(e){ mensagem("#mensagemProduto",e.message,"danger"); }
});
