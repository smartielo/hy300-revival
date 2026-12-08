param(
    [string]$Serial,
    [string]$OutputDirectory = (Join-Path $PSScriptRoot 'output')
)

$ErrorActionPreference = 'Stop'
if (-not (Get-Command adb -ErrorAction SilentlyContinue)) {
    throw 'adb não foi encontrado no PATH.'
}

New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null
$stamp = Get-Date -Format 'yyyyMMdd-HHmmss'
$outputFile = Join-Path $OutputDirectory "hy300-diagnostics-$stamp.txt"
$adbPrefix = @()
if ($Serial) { $adbPrefix = @('-s', $Serial) }

function Invoke-AdbRead {
    param([Parameter(ValueFromRemainingArguments = $true)][string[]]$Arguments)
    & adb @adbPrefix @Arguments 2>&1
}

$lines = [System.Collections.Generic.List[string]]::new()
function Add-Section {
    param([string]$Title, [scriptblock]$Command)
    $lines.Add("")
    $lines.Add("=== $Title ===")
    $result = & $Command
    foreach ($line in $result) {
        $safeLine = [string]$line
        if ($safeLine -match '(?i)^\s*(serial|android[_ ]?id|mac address)\s*:') { continue }
        $lines.Add($safeLine)
    }
}

$lines.Add('HY300 Revival - diagnóstico ADB somente leitura')
$lines.Add("Data local: $(Get-Date -Format o)")
$lines.Add('Excluído por projeto: serial, Android ID, MAC, contas, localização e conteúdo do usuário.')

Add-Section 'Build selecionado' { Invoke-AdbRead shell getprop ro.product.manufacturer; Invoke-AdbRead shell getprop ro.product.model; Invoke-AdbRead shell getprop ro.product.board; Invoke-AdbRead shell getprop ro.hardware; Invoke-AdbRead shell getprop ro.soc.model; Invoke-AdbRead shell getprop ro.build.version.release; Invoke-AdbRead shell getprop ro.build.version.sdk; Invoke-AdbRead shell getprop ro.product.cpu.abilist; Invoke-AdbRead shell getprop ro.config.low_ram }
Add-Section 'Kernel e CPU' { Invoke-AdbRead shell uname -a; Invoke-AdbRead shell cat /proc/cpuinfo }
Add-Section 'Memória' { Invoke-AdbRead shell cat /proc/meminfo }
Add-Section 'Armazenamento' { Invoke-AdbRead shell df -h /data }
Add-Section 'Tela' { Invoke-AdbRead shell wm size; Invoke-AdbRead shell wm density }
Add-Section 'WebView' { Invoke-AdbRead shell dumpsys webviewupdate }
Add-Section 'Google Play Services' { Invoke-AdbRead shell dumpsys package com.google.android.gms }
Add-Section 'Apps e versões' { Invoke-AdbRead shell pm list packages --show-versioncode }
Add-Section 'Recursos declarados' { Invoke-AdbRead shell pm list features }
Add-Section 'Integrações conhecidas' { Invoke-AdbRead shell cmd package resolve-activity --brief -a android.settings.SETTINGS; Invoke-AdbRead shell cmd package resolve-activity --brief -n com.softwinner.awlivetv/.MainActivity; Invoke-AdbRead shell cmd package resolve-activity --brief -n com.htc.htcsettings/com.htc.activity.ProjectionActivity }

$lines | Set-Content -LiteralPath $outputFile -Encoding utf8
Write-Output "Relatório salvo em: $outputFile"
