import os
from pathlib import Path
import subprocess
import tempfile
import unittest

class TestImporter(unittest.TestCase):
    def test_separa_linhas_e_preserva_entrada(self):
        raiz = Path(__file__).resolve().parent
        with tempfile.TemporaryDirectory() as tmp:
            exe = Path(tmp) / ("importer.exe" if os.name == "nt" else "importer")
            subprocess.run(["gcc","-std=c17","-Wall","-Wextra","-Werror",raiz/"src/importer.c","-o",exe],check=True)
            validos, erros = Path(tmp)/"validos.csv", Path(tmp)/"erros.csv"
            args = [exe,raiz/"exemplo.csv",validos,erros]
            self.assertEqual(subprocess.run(args).returncode,2)
            self.assertIn("Fazenda Aurora",validos.read_text())
            self.assertIn("3;Area invalida",erros.read_text())
            self.assertEqual(subprocess.run(args).returncode,1)
