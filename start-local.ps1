#requires -Version 5.1
param([switch]$NoWait)

$ErrorActionPreference = 'SilentlyContinue'

$Root = Split-Path -Parent $MyInvocation.MyCommand.Path
$Java = 'D:\dev\jdk-21\bin\java.exe'
$Maven = 'D:\dev\maven\bin\mvn.cmd'
$Mysql = 'D:\dev\mysql\bin\mysqld.exe'
$MysqlIni = 'D:\dev\mysql\my.ini'
$Node = 'C:\Users\Lenovo\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\node\bin\node.exe'
$Pnpm = 'C:\Users\Lenovo\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\pnpm\bin\pnpm.mjs'
$Edge = 'C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe'
$Url = 'http://127.0.0.1:5173'

# Maven needs JAVA_HOME; set it explicitly so double-click works
$env:JAVA_HOME = 'D:\dev\jdk-21'
$env:Path = "D:\dev\jdk-21\bin;D:\dev\maven\bin;$env:Path"

$LogDir = Join-Path $Root 'logs'
New-Item -ItemType Directory -Force -Path $LogDir | Out-Null
Start-Transcript -Path (Join-Path $LogDir 'launcher.log') -Append | Out-Null

# Running from a ZIP preview lands in a temp folder; ask the user to extract first
if ($Root -like (Join-Path $env:TEMP '*')) {
    Write-Host '[ERROR] You are running this script from a temporary ZIP folder.'
    Write-Host 'Please extract the whole ZIP to a normal folder (for example D:\pet-boarding),'
    Write-Host 'then double-click start-local.cmd inside that folder.'
    Read-Host 'Press Enter to close'
    Stop-Transcript | Out-Null
    exit 1
}

function Test-Port([int]$Port) {
    $client = New-Object System.Net.Sockets.TcpClient
    try {
        $iar = $client.BeginConnect('127.0.0.1', $Port, $null, $null)
        if (-not $iar.AsyncWaitHandle.WaitOne(400)) { return $false }
        $client.EndConnect($iar)
        return $true
    } catch {
        return $false
    } finally {
        $client.Close()
    }
}

function Test-Http([string]$Url) {
    try {
        $response = Invoke-WebRequest -UseBasicParsing -Uri $Url -TimeoutSec 3
        return ($response.StatusCode -ge 200 -and $response.StatusCode -lt 500)
    } catch {
        return $false
    }
}

function Wait-Http([string]$Url, [int]$Seconds) {
    for ($i = 0; $i -lt $Seconds * 2; $i++) {
        if (Test-Http $Url) { return $true }
        Start-Sleep -Milliseconds 500
    }
    return $false
}

function Clear-StaleProcess([int]$Port) {
    $conn = Get-NetTCPConnection -LocalPort $Port -State Listen -ErrorAction SilentlyContinue
    if ($conn) {
        $conn.OwningProcess | Sort-Object -Unique | ForEach-Object {
            Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue
        }
    }
}

function Show-Log([string]$Name) {
    $path = Join-Path $LogDir $Name
    if (Test-Path $path) {
        Write-Host "----- $Name (last 20 lines) -----"
        Get-Content $path -Tail 20
        Write-Host '--------------------------------'
    }
}

Write-Host '============================================'
Write-Host '  PetBoarding local launcher'
Write-Host '============================================'
Write-Host ''

$ok = $true

# ---------- MySQL ----------
Write-Host '[1/3] MySQL (3306) ...'
if (Test-Port 3306) {
    Write-Host '      already running'
} else {
    Write-Host '      starting ...'
    Start-Process -FilePath $Mysql `
        -ArgumentList "--defaults-file=$MysqlIni", '--console' `
        -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $LogDir 'mysql.out.log') `
        -RedirectStandardError (Join-Path $LogDir 'mysql.err.log')
    $ready = $false
    for ($i = 0; $i -lt 60; $i++) {
        Start-Sleep -Milliseconds 500
        if (Test-Port 3306) { $ready = $true; break }
    }
    if ($ready) { Write-Host '      MySQL is ready' }
    else { Write-Host '      [ERROR] MySQL did not start'; $ok = $false }
}

# ---------- backend ----------
Write-Host '[2/3] Backend (8080) ...'
if (Test-Http 'http://127.0.0.1:8080/') {
    Write-Host '      already running'
} else {
    if (Test-Port 8080) {
        Write-Host '      port 8080 is open but not responding, cleaning up stale process ...'
        Clear-StaleProcess 8080
        Start-Sleep -Seconds 2
    }
    $Jar = Join-Path $Root 'backend\target\pet-boarding-1.0.0.jar'
    if (-not (Test-Path $Jar)) {
        Write-Host '      building jar (first run, about 30-60 seconds) ...'
        Push-Location (Join-Path $Root 'backend')
        & $Maven -B -DskipTests package
        Pop-Location
    }
    if (-not (Test-Path $Jar)) {
        Write-Host '      [ERROR] backend jar was not built. Check the Maven output above,'
        Write-Host '              and make sure JAVA_HOME / Maven paths at the top of this script are correct.'
        $ok = $false
    } else {
        Write-Host '      starting ...'
        Start-Process -FilePath $Java `
            -ArgumentList '-jar', $Jar `
            -WorkingDirectory (Join-Path $Root 'backend') `
            -WindowStyle Hidden `
            -RedirectStandardOutput (Join-Path $LogDir 'backend.out.log') `
            -RedirectStandardError (Join-Path $LogDir 'backend.err.log')
        if (Wait-Http 'http://127.0.0.1:8080/' 60) {
            Write-Host '      backend is ready'
        } else {
            Write-Host '      [ERROR] backend did not start'
            Show-Log 'backend.err.log'
            Show-Log 'backend.out.log'
            $ok = $false
        }
    }
}

# ---------- frontend ----------
Write-Host '[3/3] Frontend (5173) ...'
if (Test-Http $Url) {
    Write-Host '      already running'
} else {
    $Frontend = Join-Path $Root 'frontend'
    if (Test-Port 5173) {
        Write-Host '      port 5173 is open but not responding, cleaning up stale process ...'
        Clear-StaleProcess 5173
        Start-Sleep -Seconds 2
    }
    if (-not (Test-Path (Join-Path $Frontend 'node_modules'))) {
        Write-Host '      installing dependencies (first run) ...'
        Push-Location $Frontend
        & $Node $Pnpm install --registry=https://registry.npmmirror.com
        Pop-Location
    }
    Write-Host '      starting ...'
    Start-Process -FilePath $Node `
        -ArgumentList 'node_modules/vite/bin/vite.js', 'dev', '--host', '0.0.0.0' `
        -WorkingDirectory $Frontend `
        -WindowStyle Hidden `
        -RedirectStandardOutput (Join-Path $LogDir 'frontend.out.log') `
        -RedirectStandardError (Join-Path $LogDir 'frontend.err.log')
    if (Wait-Http $Url 60) {
        Write-Host '      frontend is ready'
    } else {
        Write-Host '      [ERROR] frontend did not start'
        Show-Log 'frontend.out.log'
        Show-Log 'frontend.err.log'
        $ok = $false
    }
}

Write-Host ''
if ($ok -and (Test-Http $Url)) {
    Write-Host "Ready: $Url"
    Write-Host 'API  : http://127.0.0.1:8080'
    Write-Host 'Accounts: owner / sitter / admin, password 123456'
    Write-Host ''
    Write-Host 'Opening Edge ...'
    if (Test-Path $Edge) {
        Start-Process -FilePath $Edge -ArgumentList $Url
    } else {
        Start-Process -FilePath 'explorer.exe' -ArgumentList $Url
    }

    if (-not $NoWait) {
        Write-Host ''
        Write-Host 'Keep this window open (you can minimize it).'
        Write-Host 'Closing it may stop the backend service.'
        Write-Host 'Press Ctrl+C or close this window to stop services.'
        while ($true) { Start-Sleep -Seconds 3600 }
    }
} else {
    Write-Host '[FAILED] One or more services did not start.'
    Write-Host "Check logs in: $LogDir"
    if (-not $NoWait) { Read-Host 'Press Enter to close' }
}

Stop-Transcript | Out-Null
