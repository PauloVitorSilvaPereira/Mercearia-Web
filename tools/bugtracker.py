"""Bugtracker local versionado: registra, lista e encerra tickets com evidências."""
import argparse,json,datetime
from pathlib import Path
ARQ=Path(__file__).resolve().parents[1]/"docs"/"bugs.json"
def ler():
    return json.loads(ARQ.read_text(encoding="utf-8")) if ARQ.exists() else []
def salvar(items):
    ARQ.write_text(json.dumps(items,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
p=argparse.ArgumentParser(); sub=p.add_subparsers(dest="acao",required=True)
n=sub.add_parser("abrir");n.add_argument("titulo");n.add_argument("reproducao");n.add_argument("esperado");n.add_argument("obtido");n.add_argument("evidencia")
f=sub.add_parser("fechar");f.add_argument("id",type=int);f.add_argument("correcao");f.add_argument("evidencia")
sub.add_parser("listar");a=p.parse_args();items=ler()
agora=datetime.datetime.now(datetime.timezone(datetime.timedelta(hours=-3))).isoformat(timespec="seconds")
if a.acao=="abrir":
    ticket={"id":max([x["id"] for x in items],default=0)+1,"titulo":a.titulo,"status":"ABERTO","aberto_em":agora,"reproducao":a.reproducao,"esperado":a.esperado,"obtido":a.obtido,"evidencia_antes":a.evidencia}
    items.append(ticket);salvar(items);print("ABERTO #"+str(ticket["id"])+": "+ticket["titulo"])
elif a.acao=="fechar":
    t=next((x for x in items if x["id"]==a.id),None)
    if t is None or t["status"]!="ABERTO":p.error("Ticket aberto inexistente.")
    t.update(status="FECHADO",fechado_em=agora,correcao=a.correcao,evidencia_depois=a.evidencia);salvar(items);print("FECHADO #"+str(a.id)+": "+t["titulo"])
else:
    for t in items:print("#"+str(t["id"])+" ["+t["status"]+"] "+t["titulo"])
