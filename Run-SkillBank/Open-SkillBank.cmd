@echo off
cd /d "%~dp0"
title SkillBank Server
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0Start.ps1"
if errorlevel 1 (
    echo.
    echo SkillBank exited with an error.
    pause
)
