# Local Windows launcher. Runs the precompiled application with no initial Maven download.
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

function Find-CompatibleJava {
    $candidates = @()
    # Prefer JDK 21, which the original VS Code Java runner was using.
    foreach ($base in @("$env:ProgramFiles\Eclipse Adoptium", "$env:ProgramFiles\Java", "$env:ProgramFiles\Microsoft", "$env:ProgramFiles\Amazon Corretto", "$env:ProgramFiles\BellSoft")) {
        if (Test-Path -LiteralPath $base) {
            $candidates += Get-ChildItem -LiteralPath $base -Directory -ErrorAction SilentlyContinue |
                Where-Object { $_.Name -match '(^|[-_])21([._-]|$)' -or $_.Name -match 'jdk-21' } |
                ForEach-Object { Join-Path $_.FullName 'bin\java.exe' }
            $candidates += Get-ChildItem -LiteralPath $base -Directory -ErrorAction SilentlyContinue |
                Where-Object { $_.Name -match '(^|[-_])17([._-]|$)' -or $_.Name -match 'jdk-17' } |
                ForEach-Object { Join-Path $_.FullName 'bin\java.exe' }
        }
    }
    if ($env:JAVA_HOME) { $candidates += Join-Path $env:JAVA_HOME 'bin\java.exe' }
    $pathJava = Get-Command java.exe -ErrorAction SilentlyContinue
    if ($pathJava) { $candidates += $pathJava.Source }
    foreach ($candidate in ($candidates | Select-Object -Unique)) {
        if (-not (Test-Path -LiteralPath $candidate -PathType Leaf)) { continue }
        $oldError = $ErrorActionPreference
        $ErrorActionPreference = 'Continue'
        $versionOutput = & $candidate -version 2>&1 | Out-String
        $ErrorActionPreference = $oldError
        if ($versionOutput -match '(?:openjdk|java) version "(17|21)(?:[."]|$)') { return $candidate }
    }
    return $null
}

Write-Host '========================================' -ForegroundColor Green
Write-Host ' SkillBank - Spring MVC + Thymeleaf + MySQL' -ForegroundColor Green
Write-Host '========================================' -ForegroundColor Green
$java = Find-CompatibleJava
if (-not $java) {
    Write-Host 'Java 17 or 21 was not found. Install JDK 21 or set JAVA_HOME to that JDK.' -ForegroundColor Red
    exit 1
}
Write-Host "Using Java: $java"
if (-not (Test-Path -LiteralPath (Join-Path $PSScriptRoot 'runtime\skillbank.jar'))) {
    Write-Host 'The runtime files are missing. Extract the entire ZIP, not just one file.' -ForegroundColor Red
    exit 1
}
$userName = Read-Host 'MySQL username [root]'
if ([string]::IsNullOrWhiteSpace($userName)) { $userName = 'root' }
$portText = Read-Host 'MySQL port [3306]'
if ([string]::IsNullOrWhiteSpace($portText)) { $portText = '3306' }
$port = 0
if (-not [int]::TryParse($portText, [ref]$port) -or $port -lt 1 -or $port -gt 65535) {
    Write-Host 'Invalid MySQL port.' -ForegroundColor Red
    exit 1
}
$mysqlClient = New-Object System.Net.Sockets.TcpClient
try {
    $mysqlClient.Connect('127.0.0.1', $port)
} catch {
    Write-Host "MySQL is not reachable on port $port. Start the MySQL Windows service (services.msc) and retry." -ForegroundColor Red
    exit 1
} finally {
    $mysqlClient.Dispose()
}
$secret = Read-Host 'Enter your MySQL password (hidden)' -AsSecureString
$bstr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secret)
try {
    # Password remains in this process and its Java child only, never in a source/config file.
    $env:DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
} finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
    $secret.Dispose()
}
$env:DB_USER = $userName
$env:DB_URL = 'jdbc:mysql://127.0.0.1:{0}/skillbank_mvc?createDatabaseIfNotExist=true&connectionTimeZone=LOCAL&allowPublicKeyRetrieval=true&useSSL=false' -f $port
$env:PORT = '8080'
$env:SKILLBANK_DEMO = 'true'
$exitCode = 1
try {
    Write-Host ''
    Write-Host 'Starting SkillBank. Wait for "SkillBank MVC ready" in the output.' -ForegroundColor Green
    Write-Host 'Then open http://127.0.0.1:8080 in your browser.'
    Write-Host 'Keep this window open. Press Ctrl+C to stop.'
    Write-Host 'Database: skillbank_mvc (created automatically; the old database is not modified).'
    & $java -jar (Join-Path $PSScriptRoot 'runtime\skillbank.jar')
    $exitCode = $LASTEXITCODE
} finally {
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
}
if ($exitCode -ne 0) {
    Write-Host 'Startup did not complete. Check the first ERROR / Caused by line above.' -ForegroundColor Red
    Write-Host 'Common fixes: verify your MySQL password, check CREATE DATABASE permission and free port 8080.'
}
exit $exitCode
