$(async function(){
    $("#listaCargos").empty();
    if(!await iniciarSistema())return;
    let cargos=[],excluir;
    function listar(){
        $("#listaCargos").empty(); const b=$("#pesquisaCargo").val().toLowerCase();
        cargos.filter(c=>c.cargo.toLowerCase().includes(b)).forEach(c=>{const tr=linha([c.id,c.cargo,c.descricao,formatarMoeda(c.salario)]); acoes(tr,c.id); $("#listaCargos").append(tr);});
        vazio("#listaCargos",5); $("#totalCargos").text(cargos.length);
    }
    async function carregar(){ cargos=await api("/cargos"); listar(); }
    function limpar(){ $("#formCargo")[0].reset(); $("#idCargo").val(""); $("#tituloFormCargo").text("Cadastrar cargo"); }
    $("#btnLimparCargo").on("click",e=>{e.preventDefault();limpar();});
    $("#pesquisaCargo").on("input",listar);
    $("#listaCargos").on("click",".btn-editar",function(){
        const c=cargos.find(c=>c.id===Number($(this).data("id"))); if(!c)return;
        $("#idCargo").val(c.id);$("#nomeCargo").val(c.cargo);$("#descricaoCargo").val(c.descricao);$("#salarioCargo").val(c.salario);
        $("input[name=permissoes]").each(function(){$(this).prop("checked",c.permissoes.split(",").includes(this.value));});
        $("#tituloFormCargo").text("Editar cargo");
    }).on("click",".btn-excluir",function(){excluir=Number($(this).data("id"));modal("#modalExcluirCargo",true);});
    $("#formCargo").on("submit",async function(e){
        e.preventDefault();const id=$("#idCargo").val();
        const c={cargo:$("#nomeCargo").val().trim(),descricao:$("#descricaoCargo").val().trim(),salario:Number($("#salarioCargo").val()),permissoes:$("input[name=permissoes]:checked").map((_,el)=>el.value).get().join(",")};
        $("#btnSalvarCargo").prop("disabled",true);
        try{await api("/cargos"+(id?"/"+id:""),id?"PUT":"POST",c);limpar();await carregar();mensagem("#mensagemCargo","Cargo salvo!");}catch(err){mensagem("#mensagemCargo",err.message,"danger");}finally{$("#btnSalvarCargo").prop("disabled",false);}
    });
    $("#btnConfirmarExclusao").on("click",async function(){try{await api("/cargos/"+excluir,"DELETE"); await carregar(); mensagem("#mensagemCargo","Cargo excluído!");}catch(err){mensagem("#mensagemCargo",err.message,"danger");}finally{modal("#modalExcluirCargo",false);}});
    try{await carregar();}catch(e){mensagem("#mensagemCargo",e.message,"danger");}
});
