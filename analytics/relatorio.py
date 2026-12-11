"""Exporta os indicadores autorizados de cada fazenda."""
import argparse
from getpass import getpass
import os
from pathlib import Path
import sys

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import pandas as pd
import requests


def exportar(resumo, pasta):
    pasta.mkdir(parents=True, exist_ok=True)
    tabela = pd.DataFrame(resumo["fazendas"], columns=["id", "nome", "area_total", "producao_kg", "produtividade", "custo"])
    tabela["custo_kg"] = tabela["custo"] / tabela["producao_kg"].replace(0, float("nan"))
    tabela.to_csv(pasta / "producao.csv", index=False, encoding="utf-8-sig")
    fig, eixo = plt.subplots(figsize=(9, 5))
    if not tabela.empty:
        eixo.barh(tabela["nome"], tabela["produtividade"].fillna(0), color="#16734a")
    eixo.set_xlabel("Produtividade (kg/ha)")
    fig.tight_layout()
    fig.savefig(pasta / "produtividade.png")
    plt.close(fig)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--url", default="http://localhost:8088")
    p.add_argument("--email", required=True)
    p.add_argument("--pasta", type=Path, default=Path("relatorios"))
    p.add_argument("--inicio")
    p.add_argument("--fim")
    args = p.parse_args()
    base = args.url.rstrip("/") + "/api/v1"
    senha = os.environ.get("AGROFLOW_SENHA") or getpass("Senha: ")
    with requests.Session() as sessao:
        resposta = sessao.post(base + "/auth/login", json={"email": args.email, "senha": senha}, timeout=20)
        resposta.raise_for_status()
        sessao.headers["Authorization"] = "Bearer " + resposta.json()["token"]
        resultado = sessao.get(base + "/relatorios", params={"inicio": args.inicio, "fim": args.fim}, timeout=20)
        resultado.raise_for_status()
        exportar(resultado.json(), args.pasta)


if __name__ == "__main__":
    try:
        main()
    except (requests.RequestException, ValueError, OSError) as erro:
        sys.exit(f"Falha ao gerar relatório: {erro}")
