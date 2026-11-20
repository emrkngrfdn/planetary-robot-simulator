@echo off
chcp 65001 > nul
if "%~1"=="" (
    java -cp "%~dp0out" com.gezegen.Main
) else (
    java -cp "%~dp0out" com.gezegen.Main %*
)
if errorlevel 1 pause
