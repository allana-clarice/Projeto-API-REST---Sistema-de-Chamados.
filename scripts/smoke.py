"""Teste HTTP da API em execução. Usa apenas a biblioteca padrão do Python."""
import json
import time
import urllib.request
import urllib.error
import os

BASE_URL = os.environ.get("API_URL", "http://localhost:8080")
HTTP = urllib.request.build_opener(urllib.request.ProxyHandler({}))
contagem = 0

def chamar(metodo, rota, esperado, token=None, corpo=None):
    global contagem
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    data = json.dumps(corpo).encode() if corpo is not None else None
    req = urllib.request.Request(BASE_URL + rota, data=data, headers=headers, method=metodo)
    try:
        with HTTP.open(req, timeout=20) as r:
            status, raw = r.status, r.read()
    except urllib.error.HTTPError as e:
        status, raw = e.code, e.read()
    assert status == esperado, f"{metodo} {rota}: esperado {esperado}; recebido {status}: {raw.decode(errors='replace')}"
    resposta = json.loads(raw) if raw else None
    if status >= 400:
        assert all(k in resposta for k in ("timestamp", "status", "mensagem", "caminho")), resposta
    contagem += 1
    print(f"OK {status:3} {metodo:6} {rota}")
    return resposta

def login(email, senha):
    return chamar("POST", "/auth/login", 200, corpo={"email":email,"senha":senha})["token"]

sufixo = str(time.time_ns())
admin = login("admin@ifrn.edu.br", "Admin@123")
tecnico = login("tecnico.cotic@ifrn.edu.br", "Tecnico@123")
outro_tecnico = login("tecnico.manut@ifrn.edu.br", "Tecnico@123")
outro_aluno = login("solicitante@ifrn.edu.br", "Solicitante@123")
email = f"smoke-{sufixo}@ifrn.edu.br"
registro = {"nome":"Aluno Smoke","email":email,"senha":"Solicitante@123","matricula":"SMOKE","tipo":"ADMIN"}
aluno = chamar("POST","/auth/registrar",201,corpo=registro)
assert aluno["tipo"]=="SOLICITANTE" and "senha" not in aluno
chamar("POST","/auth/registrar",409,corpo=registro)
token = login(email,"Solicitante@123")
chamar("GET","/chamados",401)
chamar("GET","/chamados",401,"token-invalido")
chamar("POST","/setores",403,token,{"nome":"Teste","sigla":"TESTE"})
chamar("POST","/chamados",400,token,{"titulo":"","descricao":"","local":"","categoriaId":1})
pedido = {"titulo":"Teste smoke","descricao":"Teste de integração","local":"Laboratório","categoriaId":1}
chamado = chamar("POST","/chamados",201,token,pedido)
assert chamado["status"]=="ABERTO" and chamado["prioridade"]=="MEDIA" and chamado["solicitanteId"]==aluno["id"]
id_chamado = chamado["id"]
rota=f"/chamados/{id_chamado}"
chamar("GET",rota,403,outro_aluno)
chamar("PATCH",rota+"/assumir",403,outro_tecnico)
chamar("PATCH",rota+"/assumir",200,tecnico)
chamar("PATCH",rota+"/assumir",409,tecnico)
chamar("POST",rota+"/interacoes",201,tecnico,{"texto":"Análise realizada."})
chamar("PATCH",rota+"/resolver",400,tecnico,{"solucao":""})
resolvido=chamar("PATCH",rota+"/resolver",200,tecnico,{"solucao":"Resolvido."})
assert resolvido["status"]=="RESOLVIDO" and resolvido["dataFechamento"]
detalhe=chamar("GET",rota,200,token)
assert detalhe["interacoes"][0]["texto"]=="Análise realizada."
chamar("POST",rota+"/interacoes",409,token,{"texto":"Não permitido"})
pagina=chamar("GET","/chamados?status=RESOLVIDO&setorId=1&size=200",200,admin)
assert pagina["size"]==50 and pagina["totalElements"]>=1
chamar("GET",f"/usuarios/{aluno['id']}/chamados?status=RESOLVIDO",200,token)
chamar("GET","/chamados?setorId=2",403,tecnico)
chamar("DELETE","/categorias/1",409,admin)
segundo=chamar("POST","/chamados",201,token,pedido)
chamar("PATCH",f"/chamados/{segundo['id']}/cancelar",200,token)
chamar("GET","/chamados/99999999",404,admin)
setor = chamar("POST","/setores",201,admin,{"nome":"Setor Smoke","sigla":"S"+sufixo[-14:]})
chamar("GET","/setores?nome=smoke",200,admin)
chamar("GET",f"/setores/{setor['id']}",200,admin)
chamar("PUT",f"/setores/{setor['id']}",200,admin,{"nome":"Setor editado","sigla":"S"+sufixo[-14:]})
categoria = chamar("POST","/categorias",201,admin,{"nome":"Categoria Smoke","descricao":"Teste","setorId":setor["id"]})
chamar("GET",f"/setores/{setor['id']}/categorias",200,token)
chamar("GET",f"/categorias?setorId={setor['id']}",200,token)
chamar("GET",f"/categorias/{categoria['id']}",200,admin)
chamar("PUT",f"/categorias/{categoria['id']}",200,admin,{"nome":"Editada","descricao":"Teste","setorId":setor["id"]})
chamar("DELETE",f"/categorias/{categoria['id']}",204,admin)
chamar("DELETE",f"/setores/{setor['id']}",204,admin)
email_tec=f"tecnico-{sufixo}@ifrn.edu.br"
novo=chamar("POST","/usuarios",201,admin,{"nome":"Técnico Smoke","email":email_tec,"senha":"Tecnico@123","matricula":"TEC-SMOKE","setorId":1})
assert novo["tipo"]=="TECNICO" and "senha" not in novo
novo_token=login(email_tec,"Tecnico@123")
chamar("GET","/usuarios?tipo=TECNICO&setorId=1",200,admin)
chamar("GET",f"/usuarios/{novo['id']}",200,admin)
alterado=chamar("PUT",f"/usuarios/{novo['id']}",200,admin,{"nome":"Técnico atualizado"})
assert alterado["email"]==email_tec and alterado["nome"]=="Técnico atualizado"
chamar("PATCH",f"/usuarios/{novo['id']}/desativar",200,admin)
chamar("GET","/chamados",401,novo_token)
chamar("POST","/auth/login",401,corpo={"email":email_tec,"senha":"Tecnico@123"})
print(f"\n{contagem} verificações HTTP concluídas.")
