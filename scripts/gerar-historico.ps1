$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [Text.UTF8Encoding]::new($false)
Push-Location (Join-Path $PSScriptRoot '..')
try {
    $lines = [Collections.Generic.List[string]]::new()
    $lines.Add('# Versões do AgroFlow')
    $lines.Add('')
    $lines.Add('Abra uma versão para consultar os arquivos alterados e o diff completo. A descrição vem da mensagem do commit. As decisões do projeto estão no [histórico de desenvolvimento](historico.md).')

    $commits = git log --topo-order '--format=%H%x09%as%x09%s' HEAD
    if ($LASTEXITCODE -ne 0) { throw 'Falha ao ler o histórico do Git.' }
    $lastDate = ''
    foreach ($commit in $commits) {
        $sha, $date, $subject = $commit -split "`t", 3
        $changes = @(git -c core.quotepath=false show --format= --diff-merges=first-parent --name-status --find-renames $sha -- . ':(exclude)docs/versoes.md' | Where-Object { $_ })
        if ($LASTEXITCODE -ne 0) { throw "Falha ao ler o commit $sha." }
        if ($changes.Count -eq 0) { continue }

        if ($date -ne $lastDate) {
            $lines.Add('')
            $lines.Add('## ' + [datetime]::ParseExact($date, 'yyyy-MM-dd', $null).ToString('dd/MM/yyyy'))
            $lastDate = $date
        }
        $title = [Net.WebUtility]::HtmlEncode($subject)
        $lines.Add('')
        $lines.Add('<details>')
        $lines.Add("<summary>$title</summary>")
        $lines.Add('')
        $lines.Add('<ul>')
        foreach ($change in $changes) {
            $status, $paths = $change -split "`t", 2
            $action = switch ($status[0]) {
                'A' { 'Criado' }
                'M' { 'Alterado' }
                'D' { 'Removido' }
                'R' { 'Renomeado' }
                'T' { 'Tipo alterado' }
                default { $status }
            }
            $pathText = [Net.WebUtility]::HtmlEncode(($paths -replace "`t", ' → '))
            $lines.Add("<li>$action · <code>$pathText</code></li>")
        }
        $lines.Add('</ul>')
        $lines.Add('')
        $lines.Add("[Ver alterações no GitHub](https://github.com/gabrielrrsouza-pixel27/AgroFlow/commit/$sha)")
        $lines.Add('')
        $lines.Add('</details>')
    }
    $destination = Join-Path (Get-Location).Path 'docs/versoes.md'
    [IO.File]::WriteAllText($destination, ($lines -join "`n") + "`n", [Text.UTF8Encoding]::new($false))
} finally {
    Pop-Location
}
