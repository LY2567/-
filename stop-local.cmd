@echo off
setlocal
title PetBoarding Stopper

set "MYSQL_BIN=D:\dev\mysql\bin"

echo Stopping frontend (5173) ...
powershell -NoProfile -Command "$c=Get-NetTCPConnection -LocalPort 5173 -State Listen -ErrorAction SilentlyContinue; if($c){$c.OwningProcess | Sort-Object -Unique | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue }}"

echo Stopping backend (8080) ...
powershell -NoProfile -Command "$c=Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue; if($c){$c.OwningProcess | Sort-Object -Unique | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue }}"

echo Stopping MySQL (3306) ...
"%MYSQL_BIN%\mysqladmin.exe" -uroot -p123456 shutdown 2>nul
powershell -NoProfile -Command "$c=Get-NetTCPConnection -LocalPort 3306 -State Listen -ErrorAction SilentlyContinue; if($c){$c.OwningProcess | Sort-Object -Unique | ForEach-Object { Stop-Process -Id $_ -Force -ErrorAction SilentlyContinue }}"

echo.
echo Stopped. Double-click start-local.cmd to start again.
powershell -NoProfile -Command "Start-Sleep -Seconds 3"
