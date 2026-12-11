"""Gera a configuração local sem sobrescrever segredos existentes."""
import base64
from pathlib import Path
import secrets

arquivo = Path(__file__).resolve().parents[1] / ".env"
try:
    with arquivo.open("x", encoding="ascii") as saida:
        chave = base64.b64encode(secrets.token_bytes(48)).decode("ascii")
        saida.write(f"POSTGRES_PASSWORD={secrets.token_urlsafe(36)}\nJWT_SECRET={chave}\nWEB_PORT=8088\n")
except FileExistsError:
    print("A configuração local já existe.")
