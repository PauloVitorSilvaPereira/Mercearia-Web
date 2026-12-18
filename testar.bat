@echo off
setlocal
cd /d "%~dp0"
java -cp "executar/mercearia.jar;executar/testes.jar;executar/lib/*;executar/test-lib/*" org.junit.runner.JUnitCore Service.CalculoVendaTest com.mercearia.ApiIntegracaoTest
pause
