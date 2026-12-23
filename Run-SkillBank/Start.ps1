$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

$port = 8080
$url = "http://127.0.0.1:$port"

function Test-ServerReady {
    try {
        $r = Invoke-WebRequest -Uri "$url/health" -UseBasicParsing -TimeoutSec 1
        return ($r.StatusCode -eq 200)
    } catch {
        return $false
    }
}

function Find-Java {
    $candidates = @()
    foreach ($base in @("$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Java", "$env:ProgramFiles\Microsoft", "$env:ProgramFiles\Amazon Corretto", "$env:ProgramFiles\BellSoft")) {
        if (Test-Path -LiteralPath $base) {
            # Prefer JDK 21, then 17, then any installed JDK (e.g. 25)
            $dirs = Get-ChildItem -LiteralPath $base -Directory -ErrorAction SilentlyContinue
            $candidates += $dirs | Where-Object { $_.Name -match 'jdk-?21' } | ForEach-Object { Join-Path $_.FullName 'bin\java.exe' }
            $candidates += $dirs | Where-Object { $_.Name -match 'jdk-?17' } | ForEach-Object { Join-Path $_.FullName 'bin\java.exe' }
            $candidates += $dirs | ForEach-Object { Join-Path $_.FullName 'bin\java.exe' }
        }
    }
    if ($env:JAVA_HOME) {
        $candidates += Join-Path $env:JAVA_HOME 'bin\java.exe'
        $candidates += Join-Path $env:JAVA_HOME 'java.exe'
    }
    $pathJava = Get-Command java.exe -ErrorAction SilentlyContinue
    if ($pathJava) { $candidates += $pathJava.Source }
    foreach ($c in ($candidates | Select-Object -Unique)) {
        if (Test-Path -LiteralPath $c -PathType Leaf) { return $c }
    }
    return $null
}

Write-Host '========================================' -ForegroundColor Green
Write-Host ' SkillBank (One-Click Auto Launcher)' -ForegroundColor Green
Write-Host '========================================' -ForegroundColor Green

if (Test-ServerReady) {
    Write-Host "SkillBank is already running at $url" -ForegroundColor Cyan
    Start-Process $url
    exit 0
}

$java = Find-Java
if (-not $java) {
    Write-Host 'Java was not found. Install JDK 21 or JDK 25 and retry.' -ForegroundColor Red
    Read-Host 'Press Enter to exit'
    exit 1
}

$runtimeDir = Join-Path (Split-Path $PSScriptRoot -Parent) 'SkillBank_MVC\runtime'
$appJar = Join-Path $runtimeDir 'skillbank.jar'
$libWildcard = Join-Path $runtimeDir 'lib\*'
$h2Jar = Join-Path $PSScriptRoot 'h2-2.2.224.jar'

if (-not (Test-Path -LiteralPath $appJar -PathType Leaf)) {
    Write-Host "Missing runtime jar: $appJar" -ForegroundColor Red
    Read-Host 'Press Enter to exit'
    exit 1
}
if (-not (Test-Path -LiteralPath $h2Jar -PathType Leaf)) {
    Write-Host "Missing H2 jar: $h2Jar" -ForegroundColor Red
    Read-Host 'Press Enter to exit'
    exit 1
}

New-Item -ItemType Directory -Force -Path (Join-Path $PSScriptRoot 'data') | Out-Null

Write-Host "Using Java: $java"
Write-Host "Database  : Embedded H2 (MySQL compatibility mode) in .\data\skillbank"
Write-Host "Starting server... browser will open automatically at $url" -ForegroundColor Yellow

# Start background watcher to open the browser as soon as /health responds
$watcher = Start-Job -ScriptBlock {
    param($u)
    for ($i = 0; $i -lt 60; $i++) {
        Start-Sleep -Milliseconds 500
        try {
            $r = Invoke-WebRequest -Uri "$u/health" -UseBasicParsing -TimeoutSec 1
            if ($r.StatusCode -eq 200) {
                Start-Process $u
                return
            }
        } catch {}
    }
} -ArgumentList $url

$env:DB_URL = 'jdbc:h2:file:./data/skillbank;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH'
$env:DB_USER = 'sa'
$env:DB_PASSWORD = ''
$env:PORT = "$port"
$env:SKILLBANK_DEMO = 'true'

try {
    & $java -cp "$appJar;$libWildcard;$h2Jar" com.skillbank.SkillBankApplication `
        --spring.datasource.driver-class-name=org.h2.Driver `
        --spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect
} finally {
    Stop-Job $watcher -ErrorAction SilentlyContinue | Out-Null
    Remove-Job $watcher -Force -ErrorAction SilentlyContinue | Out-Null
}
