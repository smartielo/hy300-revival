param(
    [string]$Serial,
    [string]$Package = 'dev.hy300.revival',
    [string]$Activity = 'dev.hy300.revival.launcher.LauncherActivity',
    [int]$Runs = 3,
    [string]$OutputDirectory = (Join-Path $PSScriptRoot 'output')
)

$ErrorActionPreference = 'Stop'
if (-not (Get-Command adb -ErrorAction SilentlyContinue)) { throw 'adb não foi encontrado no PATH.' }
New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$outputFile = Join-Path $OutputDirectory "performance-$($Package.Replace('.', '-'))-$stamp.txt"
$adbPrefix = @()
if ($Serial) { $adbPrefix = @('-s', $Serial) }

function Invoke-Adb {
    & adb @adbPrefix @args 2>&1
}

function Add-CommandOutput {
    param([scriptblock]$Command)
    foreach ($line in @(& $Command)) {
        if ($null -ne $line) { $lines.Add([string]$line) }
    }
}

$lines = [System.Collections.Generic.List[string]]::new()
$lines.Add("Pacote: $Package; activity: $Activity; execuções: $Runs")
$lines.Add('Este script força a parada e inicia explicitamente o app para medir cold start; não altera pacotes ou dados.')
for ($run = 1; $run -le $Runs; $run++) {
    $lines.Add("")
    $lines.Add("=== Execução $run ===")
    Add-CommandOutput { Invoke-Adb shell am force-stop $Package }
    Add-CommandOutput { Invoke-Adb shell am start -W -n "$Package/$Activity" }
    Start-Sleep -Seconds 2
    Add-CommandOutput { Invoke-Adb shell dumpsys meminfo $Package }
}
$lines | Set-Content -LiteralPath $outputFile -Encoding utf8
Write-Output "Medição salva em: $outputFile"
