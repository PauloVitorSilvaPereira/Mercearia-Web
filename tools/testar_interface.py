"""Smoke test de navegador; use SOMENTE em base nova de demonstração. Requer playwright. Modifica dados.
Os testes executados na evidência usaram uma base H2 isolada.
"""
from playwright.sync_api import sync_playwright
from pathlib import Path
import os
p=Path("docs/evidencias")
with sync_playwright() as w:
 browser=w.chromium.launch(executable_path=os.getenv("CHROMIUM_EXECUTABLE") or None,headless=True,args=["--no-sandbox","--disable-dev-shm-usage"])
 page=browser.new_page(viewport={"width":1440,"height":900},device_scale_factor=1)
 errors=[]
 page.on("pageerror",lambda e:errors.append(str(e)))
 page.on("dialog",lambda d:d.accept())
 base=os.getenv("MERCEARIA_BASE","http://localhost:8080/")
 def shot(name): page.screenshot(path=str(p/name),full_page=True)
 def go(name,selector): page.goto(base+name);page.locator(selector).wait_for()
 go("index.html","#btnEntrar");shot("00-login.png");page.fill("#login","admin");page.fill("#senha",os.getenv("MERCEARIA_DEMO_SENHA","Admin123!"));page.click("#btnEntrar");page.wait_for_url("**/menu.html");page.locator("#nomeUsuario").wait_for();page.wait_for_function("document.querySelector('#nomeUsuario').textContent.includes('Gerente')");shot("01-menu.png");print("OK login e menu",flush=True)
 go("produtos.html","#listaProdutos");page.get_by_text("Arroz",exact=True).wait_for();page.click("#btnNovoProduto");page.fill("#nomeProduto","Cafe UI");page.fill("#precoProduto","12.50");page.fill("#estoqueProduto","10");page.fill("#vencimentoProduto","2027-12-31");page.fill("#pesoProduto","500g");page.fill("#marcaProduto","Teste");page.fill("#fornecedorProduto","Teste");page.click("#btnSalvarProduto");page.get_by_text("Cafe UI",exact=True).wait_for();page.locator("#modalProduto").wait_for(state="hidden");shot("02-produtos.png");print("OK cadastro de produto",flush=True)
 go("cargos.html","#listaCargos");page.get_by_text("Gerente",exact=True).first.wait_for();page.fill("#nomeCargo","Auxiliar UI");page.fill("#descricaoCargo","Apoio");page.fill("#salarioCargo","1900");page.check("#permprodutos");page.click("#btnSalvarCargo");page.get_by_text("Auxiliar UI",exact=True).wait_for();shot("03-cargos.png");print("OK cadastro de cargo",flush=True)
 go("funcionarios.html","#listaFuncionarios");page.get_by_text("Caixa",exact=True).first.wait_for();page.click("#btnNovoFuncionario");page.fill("#nomeFuncionario","Funcionario UI");page.fill("#cpfFuncionario","52998224725");page.fill("#telefoneFuncionario","21999999999");page.fill("#emailFuncionario","ui@example.invalid");page.select_option("#cargoFuncionario",label="Auxiliar UI");page.fill("#loginFuncionario","teste_ui");page.fill("#senhaFuncionario","Teste321");page.click("#btnSalvarFuncionario");page.get_by_text("Funcionario UI",exact=True).wait_for();page.locator("#modalFuncionario").wait_for(state="hidden");shot("04-funcionarios.png");print("OK cadastro de funcionário",flush=True)
 go("caixa.html","#produtoVenda");page.wait_for_function("document.querySelector('#produtoVenda').options.length > 2");page.select_option("#produtoVenda","1");page.fill("#quantidadeVenda","2");page.click("#btnAdicionarItem");page.select_option("#produtoVenda","2");page.fill("#quantidadeVenda","3");page.click("#btnAdicionarItem");shot("05-caixa.png");page.click("#btnFinalizarVenda");page.get_by_text("Venda #",exact=False).wait_for();print("OK venda balcão",flush=True)
 page.select_option("#produtoVenda","1");page.fill("#quantidadeVenda","2");page.click("#btnAdicionarItem");page.select_option("#produtoVenda","2");page.fill("#quantidadeVenda","3");page.click("#btnAdicionarItem");page.check("#vendaEntrega");page.click("#btnFinalizarVenda");page.wait_for_url("**/nova-entrega.html");page.fill("#nomeCliente","Cliente UI");page.fill("#telefoneCliente","21999999999");page.fill("#ruaEntrega","Rua Teste");page.fill("#numeroEntrega","15");page.fill("#bairroEntrega","Centro");page.fill("#freteEntrega","7.50");shot("06-nova-entrega.png");page.click("#btnConfirmarEntrega");page.wait_for_url("**/entregas.html");page.get_by_text("Cliente UI",exact=True).wait_for();page.locator(".btn-detalhes").first.click();page.locator("#modalDetalhesEntrega").wait_for(state="visible");page.wait_for_timeout(450);shot("07-entregas.png");print("OK venda entrega e detalhes",flush=True)
 page.goto(base+"menu.html");page.click("#btnSair");page.wait_for_url("**/index.html");print("OK logout",flush=True)
 print("Erros de JavaScript:",errors,flush=True);assert not errors
 browser.close()
