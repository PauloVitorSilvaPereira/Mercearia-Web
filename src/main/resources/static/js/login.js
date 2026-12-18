$(function(){
    $("#formLogin").on("submit", async function(e){
        e.preventDefault();
        $("#btnEntrar").prop("disabled",true);
        try {
            await api("/login","POST",{login:$("#login").val().trim(),senha:$("#senha").val()});
            sessionStorage.removeItem("vendaEmAndamento");
            location.href="menu.html";
        } catch(err) { $("#mensagemLogin").text(err.message).removeClass("d-none"); }
        finally { $("#btnEntrar").prop("disabled",false); }
    });
});
