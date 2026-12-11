# Versões do AgroFlow

Abra uma versão para consultar os arquivos alterados e o diff completo. A descrição vem da mensagem do commit. As decisões do projeto estão no [histórico de desenvolvimento](historico.md).

## 10/12/2026

<details>
<summary>feat: completa MVP integrado do AgroFlow</summary>

<ul>
<li>Criado · <code>.env.example</code></li>
<li>Criado · <code>.github/ISSUE_TEMPLATE/defeito.md</code></li>
<li>Criado · <code>.github/ISSUE_TEMPLATE/melhoria.md</code></li>
<li>Criado · <code>.github/pull_request_template.md</code></li>
<li>Criado · <code>.github/workflows/verificacao.yml</code></li>
<li>Alterado · <code>.gitignore</code></li>
<li>Criado · <code>LICENSE</code></li>
<li>Alterado · <code>README.md</code></li>
<li>Criado · <code>analytics/relatorio.py</code></li>
<li>Criado · <code>analytics/requirements.txt</code></li>
<li>Criado · <code>analytics/test_relatorio.py</code></li>
<li>Criado · <code>backend/.dockerignore</code></li>
<li>Criado · <code>backend/Dockerfile</code></li>
<li>Criado · <code>backend/pom.xml</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/AgroFlowApplication.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/gestao/Dados.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/gestao/Erros.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/gestao/GestaoController.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/gestao/GestaoService.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/gestao/Relatorios.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/model/Fazenda.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/seguranca/Contas.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/seguranca/DocumentacaoApi.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/seguranca/Seguranca.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/seguranca/Titular.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/seguranca/Usuario.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/seguranca/Usuarios.java</code></li>
<li>Criado · <code>backend/src/main/resources/application.yaml</code></li>
<li>Criado · <code>backend/src/main/resources/db/migration/V1__gestao_agricola.sql</code></li>
<li>Criado · <code>backend/src/main/resources/db/migration/V2__equipe.sql</code></li>
<li>Criado · <code>backend/src/test/java/com/agroflow/AreaAgricolaTest.java</code></li>
<li>Criado · <code>backend/src/test/java/com/agroflow/PersistenciaTest.java</code></li>
<li>Criado · <code>compose.producao.yml</code></li>
<li>Criado · <code>deploy/Caddyfile</code></li>
<li>Criado · <code>docker-compose.yml</code></li>
<li>Criado · <code>docs/GUIA-DE-ESTUDOS.md</code></li>
<li>Alterado · <code>docs/arquitetura.md</code></li>
<li>Criado · <code>docs/decisoes-arquiteturais.md</code></li>
<li>Criado · <code>docs/diagramas.md</code></li>
<li>Alterado · <code>docs/historico.md</code></li>
<li>Criado · <code>docs/modelagem.md</code></li>
<li>Criado · <code>docs/portfolio.md</code></li>
<li>Criado · <code>docs/producao.md</code></li>
<li>Criado · <code>docs/regras-de-negocio.md</code></li>
<li>Criado · <code>docs/requisitos.md</code></li>
<li>Criado · <code>frontend/.dockerignore</code></li>
<li>Criado · <code>frontend/Dockerfile</code></li>
<li>Criado · <code>frontend/index.html</code></li>
<li>Criado · <code>frontend/nginx.conf</code></li>
<li>Criado · <code>frontend/package-lock.json</code></li>
<li>Criado · <code>frontend/package.json</code></li>
<li>Criado · <code>frontend/public/campo.jpg</code></li>
<li>Criado · <code>frontend/src/Equipe.tsx</code></li>
<li>Criado · <code>frontend/src/Gestao.tsx</code></li>
<li>Criado · <code>frontend/src/Painel.tsx</code></li>
<li>Criado · <code>frontend/src/data.ts</code></li>
<li>Criado · <code>frontend/src/main.tsx</code></li>
<li>Criado · <code>frontend/src/style.css</code></li>
<li>Criado · <code>frontend/tests/dados.mjs</code></li>
<li>Criado · <code>frontend/tsconfig.json</code></li>
<li>Criado · <code>frontend/vite.config.ts</code></li>
<li>Criado · <code>importer/Makefile</code></li>
<li>Criado · <code>importer/exemplo.csv</code></li>
<li>Criado · <code>importer/src/importer.c</code></li>
<li>Criado · <code>importer/test_importer.py</code></li>
<li>Criado · <code>scripts/configurar.py</code></li>
<li>Criado · <code>scripts/testar_api.py</code></li>
</ul>

[Ver alterações no GitHub](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/a307f30dc30cc1841d32203f406df086d2e7d72e)

</details>

<details>
<summary>Organiza o backend Java em pacotes por responsabilidade</summary>

<ul>
<li>Alterado · <code>README.md</code></li>
<li>Removido · <code>backend/src/AreaAgricola.java</code></li>
<li>Renomeado · <code>backend/src/Main.java → backend/src/main/java/com/agroflow/Main.java</code></li>
<li>Criado · <code>backend/src/main/java/com/agroflow/model/AreaAgricola.java</code></li>
<li>Alterado · <code>docs/arquitetura.md</code></li>
<li>Alterado · <code>docs/historico.md</code></li>
</ul>

[Ver alterações no GitHub](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/870d5e2f9e49d3b9c9cb289fc086f8f03fec8635)

</details>

<details>
<summary>Encapsula a regra de ocupa&#231;&#227;o em AreaAgricola e mant&#233;m o if/else no Main</summary>

<ul>
<li>Alterado · <code>backend/src/AreaAgricola.java</code></li>
<li>Alterado · <code>backend/src/Main.java</code></li>
<li>Alterado · <code>docs/arquitetura.md</code></li>
<li>Alterado · <code>docs/historico.md</code></li>
</ul>

[Ver alterações no GitHub](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/fe6832388cc5df869e9630903aff452caa6904df)

</details>

<details>
<summary>Registra as primeiras vers&#245;es e automatiza o hist&#243;rico das pr&#243;ximas mudan&#231;as</summary>

<ul>
<li>Criado · <code>.github/workflows/historico.yml</code></li>
<li>Criado · <code>AGENTS.md</code></li>
<li>Alterado · <code>README.md</code></li>
<li>Alterado · <code>docs/historico.md</code></li>
<li>Criado · <code>scripts/gerar-historico.ps1</code></li>
</ul>

[Ver alterações no GitHub](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/305628e04ccf957f7cd6ba5c24b2ab7bd0dc9b54)

</details>

<details>
<summary>Documenta o reposit&#243;rio p&#250;blico do portf&#243;lio</summary>

<ul>
<li>Alterado · <code>docs/arquitetura.md</code></li>
<li>Alterado · <code>docs/historico.md</code></li>
</ul>

[Ver alterações no GitHub](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/9443b1cc251e03cd1d5297e3dc195a4f799c0ab9)

</details>

<details>
<summary>Organiza a apresenta&#231;&#227;o do AgroFlow com capa e exemplos de uso</summary>

<ul>
<li>Alterado · <code>README.md</code></li>
<li>Criado · <code>docs/assets/agroflow.svg</code></li>
</ul>

[Ver alterações no GitHub](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/8906da38ebea599204d1250cd159d6376d48daa6)

</details>

<details>
<summary>Registra a primeira vers&#227;o do AgroFlow e documenta a regra de &#225;reas</summary>

<ul>
<li>Criado · <code>.gitignore</code></li>
<li>Criado · <code>README.md</code></li>
<li>Criado · <code>analytics/.gitkeep</code></li>
<li>Criado · <code>backend/src/AreaAgricola.java</code></li>
<li>Criado · <code>backend/src/Main.java</code></li>
<li>Criado · <code>docs/arquitetura.md</code></li>
<li>Criado · <code>docs/historico.md</code></li>
<li>Criado · <code>frontend/.gitkeep</code></li>
<li>Criado · <code>importer/.gitkeep</code></li>
</ul>

[Ver alterações no GitHub](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/ce7f36ba2ab34e98e4d59261762973c200b3040e)

</details>
