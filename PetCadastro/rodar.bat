@echo off
cd /d "%~dp0"
if not exist relatorios mkdir relatorios
java -cp "PetCadastro.jar;lib/*" gui.MainFrame
if errorlevel 1 pause
