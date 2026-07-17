@echo off
setlocal

set "PROJECT_ROOT=%~dp0.."
set "PORTABLE_NODE=%PROJECT_ROOT%\..\.tools\node-v22"

if exist "%PORTABLE_NODE%\node.exe" (
    set "PATH=%PORTABLE_NODE%;%PATH%"
    echo Using portable Node from %PORTABLE_NODE%
) else (
    echo Portable Node 22 was not found. Using system Node from PATH.
)

cd /d "%PROJECT_ROOT%\frontend\mjav-website"

node -v
call npm.cmd -v
call npm.cmd start

endlocal
