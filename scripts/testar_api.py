"""Teste integrado contra uma instalação local descartável, com duas contas exclusivas."""
import concurrent.futures
import json
import os
import secrets
import unittest
import urllib.error
import urllib.request
import uuid

BASE = os.environ.get("AGROFLOW_TEST_URL", "http://localhost:8088") + "/api/v1/"


def requisicao(rota, metodo="GET", dados=None, token=None):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(BASE + rota, data=None if dados is None else json.dumps(dados).encode(), headers=headers, method=metodo)
    try:
        with urllib.request.urlopen(req, timeout=20) as resposta:
            return resposta.status, json.loads(resposta.read() or b"null")
    except urllib.error.HTTPError as erro:
        return erro.code, erro.read().decode()


class TestFluxo(unittest.TestCase):
    def test_ciclo_agricola(self):
        def conta():
            dados = {"nome":"Teste integrado", "email":uuid.uuid4().hex+"@example.invalid", "senha":secrets.token_urlsafe(16)}
            codigo, resultado = requisicao("auth/register","POST",dados)
            self.assertEqual(codigo, 201, resultado)
            login = {k:dados[k] for k in ("email","senha")}
            self.assertEqual(requisicao("auth/login","POST",login)[0],200)
            return resultado["token"]
        token, outro = conta(), conta()

        def chamar(rota, metodo="GET", dados=None, esperado=200):
            codigo, resultado = requisicao(rota, metodo, dados, token)
            self.assertEqual(codigo, esperado, (rota, resultado))
            return resultado

        self.assertEqual(requisicao("fazendas")[0],401)
        fazenda = dict(nome="Aurora", cidade="Castro", estado="PR", areaTotal=100)
        chamar("fazendas","POST",dict(fazenda,areaTotal=0),400)
        f = chamar("fazendas","POST",fazenda,201)["id"]
        self.assertEqual(requisicao(f"fazendas/{f}",token=outro)[0],404)
        talhao = dict(nome="Norte",tipoSolo="Argiloso",status="ATIVO",fazendaId=f,areaHectares=100)
        t = chamar("talhoes","POST",talhao,201)["id"]
        chamar("talhoes","POST",dict(talhao,areaHectares=1),422)
        chamar(f"fazendas/{f}","DELETE",esperado=409)
        safra = dict(cultura="Milho",temporada="2026",dataPlantio="2026-01-01",previsaoColheita="2026-08-01",status="ATIVA",talhaoId=t)
        s = chamar("safras","POST",safra,201)["id"]
        colheita = dict(safraId=s,quantidadeProduzida=1000,areaColhida=50,dataColheita="2026-08-01")
        chamar("colheitas","POST",dict(colheita,dataColheita="2025-12-31"),422)
        chamar("colheitas","POST",colheita,201)
        chamar("colheitas","POST",dict(colheita,areaColhida=51),422)
        despesa = dict(safraId=s,descricao="Sementes",categoria="Plantio",valor=250,data="2026-01-01")
        chamar("despesas","POST",dict(despesa,valor=-1),400)
        chamar("despesas","POST",despesa,201)
        i = chamar("insumos","POST",dict(nome="Adubo",categoria="Solo",unidadeMedida="kg",estoqueMinimo=5,custoUnitario=2,fazendaId=f),201)["id"]
        mov = dict(insumoId=i,quantidade=10)
        chamar("estoque/entrada","POST",mov,201)
        with concurrent.futures.ThreadPoolExecutor(2) as pool:
            saidas = list(pool.map(lambda _: requisicao("estoque/saida","POST",mov,token)[0],range(2)))
        self.assertEqual(sorted(saidas),[201,422])
        self.assertEqual(chamar(f"insumos/{i}")["quantidade_estoque"],0)
        indicadores = chamar("dashboard")["totais"]
        for chave, valor in dict(area_disponivel=0,produtividade=20,custo_hectare=2.5,custo_kg=0.25,estoque_baixo=1).items():
            self.assertEqual(indicadores[chave],valor)
        self.assertEqual(chamar("dashboard?inicio=2027-01-01")["totais"]["custo_total"],0)
        chamar(f"safras/{s}","PUT",dict(safra,status="ENCERRADA",dataColheita="2026-08-02"))
        chamar("despesas","POST",despesa,422)

if __name__ == "__main__":
    unittest.main()
