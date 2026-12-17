@echo off
rem ============================================================
rem Package springboot-demo into target\springboot-demo-1.0.jar
rem ASCII ONLY (cmd parses .bat with OEM codepage GBK).
rem ============================================================
setlocal
cd /d %~dp0

echo [BUILD] start packaging springboot-demo ...
call "C:\Users\lenovo\Desktop\code\tools\apache-maven-3.9.16\bin\mvn.cmd" clean package -DskipTests
if errorlevel 1 (
    echo [BUILD] build failed
    exit /b 1
)
echo [BUILD] build ok: target\springboot-demo-1.0.jar
