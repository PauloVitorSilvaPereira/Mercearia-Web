"""Empacota classes Java e recursos para execução sem Maven.
Uso: python tools/empacotar.py CAMINHO_CLASSES (de uma compilação Java 21).
Bibliotecas runtime/teste em executar/lib e executar/test-lib separadamente.
"""
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
import sys
root=Path(__file__).resolve().parents[1]
classes=Path(sys.argv[1]).resolve()
res=root/'src/main/resources'
def criar(nome,arquivos):
 with ZipFile(root/'executar'/nome,'w',ZIP_DEFLATED) as z:
  dirs=set()
  for f,n in arquivos:
   for pai in Path(n).parents:
    if str(pai)!='.' and pai.as_posix() not in dirs:
     z.writestr(pai.as_posix()+'/',b'');dirs.add(pai.as_posix())
   z.write(f,n)
arqs=[(f,f.relative_to(classes).as_posix()) for f in classes.rglob('*.class')]
testes=lambda f:f.name.startswith(('ApiIntegracaoTest','CalculoVendaTest'))
criar('mercearia.jar',[(f,n) for f,n in arqs if not testes(f) and not f.name.startswith('DemoLocal')]+[(f,f.relative_to(res).as_posix()) for f in res.rglob('*') if f.is_file()])
criar('testes.jar',[(f,n) for f,n in arqs if testes(f)])
