@echo off
title 4TreesTV - 1-Click TV Installer
powershell.exe -NoProfile -ExecutionPolicy Bypass -WindowStyle Hidden -File "%~dp0TvOsTvInstaller.ps1"
if errorlevel 1 (
    echo.
    echo Failed to launch installer. Press any key to close...
    pause >nul
)
