import tempfile
import unittest
from pathlib import Path
import pandas as pd
from relatorio import exportar

class TestRelatorio(unittest.TestCase):
    def test_producao_e_custo(self):
        with tempfile.TemporaryDirectory() as tmp:
            pasta = Path(tmp)
            dados = [{"id": 1, "nome": "Aurora", "area_total": 10, "producao_kg": 20, "produtividade": 2, "custo": 80}]
            exportar({"fazendas": dados}, pasta)
            self.assertEqual(pd.read_csv(pasta/"producao.csv").loc[0,"custo_kg"], 4)
            self.assertGreater((pasta/"produtividade.png").stat().st_size, 1000)
