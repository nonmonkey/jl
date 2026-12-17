@echo off
rem Stop Spring Boot demo on port 9030. ASCII ONLY (see start.bat).
powershell -NoProfile -Command "$c = Get-NetTCPConnection -LocalPort 9030 -State Listen -ErrorAction SilentlyContinue; if ($c) { $c | Select-Object -ExpandProperty OwningProcess -Unique | ForEach-Object { Stop-Process -Id $_ -Force -Confirm:$false; Write-Host ('Stopped PID ' + $_) } } else { Write-Host 'Port 9030: no listener' }"
