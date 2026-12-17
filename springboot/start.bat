@echo off
rem ============================================================
rem Spring Boot demo - start (ASCII ONLY, see build.bat note).
rem Pattern copied from yjcg-dashboard ops\start-*.bat:
rem   - stops any old instance first (stop.bat)
rem   - spawns a detached minimized window running java -jar
rem     (survives this window; app logs to logs\app.log,
rem      JVM/crash output to logs\app.stdout.log)
rem   - waits until http://127.0.0.1:9030/hello answers,
rem     prints READY or last 15 log lines
rem Usage:
rem   start.bat          run existing jar (NO rebuild; auto-build only if jar missing)
rem   start.bat build    rebuild first, then run (use after changing code)
rem Stop: stop.bat
rem ============================================================
setlocal
cd /d %~dp0

if "%~1"=="__child" goto child

rem ---- parent: kill old FIRST (jar locked if running), optional build, spawn detached child ----
set "DO_BUILD=0"
if /i "%~1"=="build" set "DO_BUILD=1"
if not exist target\springboot-demo-1.0.jar set "DO_BUILD=1"

call stop.bat
if not exist logs mkdir logs

if "%DO_BUILD%"=="1" (
    call build.bat
    if errorlevel 1 exit /b 1
) else (
    echo [START] skip build, running existing jar ^(use "start.bat build" after code changes^)
)

start "app-demo-9030" /min cmd /c "%~f0" __child

echo [START] spawned detached window, waiting for readiness ...
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ok=$false; foreach($i in 1..60){ try{ Invoke-WebRequest -Uri 'http://127.0.0.1:9030/hello' -UseBasicParsing -TimeoutSec 2 | Out-Null; $ok=$true; break } catch { Start-Sleep -Milliseconds 900 } }; if($ok){ Write-Host '[START] READY  http://localhost:9030/hello' } else { Write-Host '[START] NOT READY after 60s. Log tail:'; Get-Content 'logs\app.stdout.log' -Tail 15 -ErrorAction SilentlyContinue }"
exit /b 0

rem ---- child: the real java process, runs in its own minimized window ----
:child
title app-demo 9030
chcp 65001 >nul
set "JAVA_CMD=java"
if defined JAVA_HOME if exist "%JAVA_HOME%\bin\java.exe" set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
"%JAVA_CMD%" -Dfile.encoding=UTF-8 -Dsun.stdout.encoding=UTF-8 -Dsun.stderr.encoding=UTF-8 -jar target\springboot-demo-1.0.jar --logging.file.name=logs\app.log > logs\app.stdout.log 2>&1
echo [CHILD] java exited with code %errorlevel%
pause
