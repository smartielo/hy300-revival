param(
    [string]$Serial,
    [string]$OutputDirectory = (Join-Path $PSScriptRoot 'output')
)

$ErrorActionPreference = 'Stop'
if (-not (Get-Command adb -ErrorAction SilentlyContinue)) { throw 'adb não foi encontrado no PATH.' }
New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$outputFile = Join-Path $OutputDirectory "hy300-optimization-inventory-$stamp.txt"
$adbPrefix = @()
if ($Serial) { $adbPrefix = @('-s', $Serial) }

function Invoke-AdbRead {
    param([Parameter(ValueFromRemainingArguments = $true)][string[]]$Arguments)
    & adb @adbPrefix @Arguments 2>&1
}

$content = @(
    'HY300 Revival - inventário para análise manual'
    "Data local: $(Get-Date -Format o)"
    'AVISO: esta lista não recomenda remover nenhum pacote e não executa alterações.'
    ''
    '=== Pacotes instalados pelo usuário ==='
    (Invoke-AdbRead shell pm list packages -3 --show-versioncode)
    ''
    '=== Processos ==='
    (Invoke-AdbRead shell ps -A -o USER,PID,PPID,RSS,NAME)
    ''
    '=== Resumo de memória ==='
    (Invoke-AdbRead shell dumpsys meminfo)
    ''
    '=== Serviços/activities ativos ==='
    (Invoke-AdbRead shell dumpsys activity processes)
)
$content | Set-Content -LiteralPath $outputFile -Encoding utf8
Write-Output "Inventário salvo em: $outputFile"
Write-Output 'Nenhum pacote foi desativado, removido ou interrompido.'
