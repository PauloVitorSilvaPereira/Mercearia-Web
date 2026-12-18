@echo off
setlocal
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
    echo Java nao encontrado no PATH. Instale/configure JDK 21 ou 23.
    pause
    exit /b 1
)
echo Abra http://localhost:8080/ depois que o servidor iniciar.
echo A base mercearia_web deve ter sido criada pelo arquivo database\mercearia.sql.
powershell -NoProfile -Command "if (-not (Test-Path Env:MYSQL_SENHA)) { $s=Read-Host 'Senha do MySQL (Enter se vazia)' -AsSecureString; $env:MYSQL_SENHA=[System.Net.NetworkCredential]::new('', $s).Password }; & java -cp 'executar/mercearia.jar;executar/lib/*' com.mercearia.MerceariaApplication; exit $LASTEXITCODE"
pause
