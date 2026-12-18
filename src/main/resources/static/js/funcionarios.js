$(async function(){
    $("#listaFuncionarios").empty();
    if(!await iniciarSistema())return;
    let funcionarios=[],cargos=[],excluir;
    function listar(){
        const b=$("#pesquisaFuncionario").val().toLowerCase();$("#listaFuncionarios").empty();
        funcionarios.filter(f=>[f.nome,f.cpf,f.login].some(v=>v.toLowerCase().includes(b))).forEach(f=>{let tr=linha([f.id,f.nome,f.cpf,f.cargo]);acoes(tr,f.id);$("#listaFuncionarios").append(tr);});
        vazio("#listaFuncionarios",5);$("#totalFuncionarios").text(funcionarios.length);
    }
    async function carregar(){funcionarios=await api("/funcionarios");cargos=await api("/cargos");$("#cargoFuncionario").empty().append($("<option>",{value:"",text:"Selecione um cargo"}));cargos.forEach(c=>$("#cargoFuncionario").append($("<option>",{value:c.id,text:c.cargo})));listar();}
    function limpar(){ $("#formFuncionario")[0].reset();$("#idFuncionario").val("");$("#senhaFuncionario").prop("required",true);$("#tituloModalFuncionario").text("Cadastrar funcionário");}
    $("#btnNovoFuncionario").on("click",limpar);$("#pesquisaFuncionario").on("input",listar);
    $("#listaFuncionarios").on("click",".btn-editar",function(){
        const f=funcionarios.find(f=>f.id===Number($(this).data("id")));if(!f)return;
        limpar();$("#idFuncionario").val(f.id);$("#nomeFuncionario").val(f.nome);$("#cpfFuncionario").val(f.cpf);$("#telefoneFuncionario").val(f.telefone);$("#emailFuncionario").val(f.email);$("#cargoFuncionario").val(f.cargosId);$("#loginFuncionario").val(f.login);$("#senhaFuncionario").prop("required",false);$("#tituloModalFuncionario").text("Editar funcionário");modal("#modalFuncionario",true);
    }).on("click",".btn-excluir",function(){excluir=Number($(this).data("id"));modal("#modalExcluirFuncionario",true);});
    $("#formFuncionario").on("submit",async function(e){
        e.preventDefault();const id=$("#idFuncionario").val();
        const f={nome:$("#nomeFuncionario").val().trim(),cpf:$("#cpfFuncionario").val(),telefone:$("#telefoneFuncionario").val(),email:$("#emailFuncionario").val(),cargosId:Number($("#cargoFuncionario").val()),login:$("#loginFuncionario").val().trim(),senha:$("#senhaFuncionario").val()};
        $("#btnSalvarFuncionario").prop("disabled",true);
        try{await api("/funcionarios"+(id?"/"+id:""),id?"PUT":"POST",f);modal("#modalFuncionario",false);await carregar();mensagem("#mensagemFuncionario","Funcionário salvo!");}catch(err){alert(err.message);}finally{$("#btnSalvarFuncionario").prop("disabled",false);}
    });
    $("#btnConfirmarExclusao").on("click",async function(){try{await api("/funcionarios/"+excluir,"DELETE");await carregar();mensagem("#mensagemFuncionario","Funcionário excluído!");}catch(err){mensagem("#mensagemFuncionario",err.message,"danger");}finally{modal("#modalExcluirFuncionario",false);}});
    try{await carregar();}catch(e){mensagem("#mensagemFuncionario",e.message,"danger");}
});
