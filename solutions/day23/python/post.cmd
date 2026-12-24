@echo off
rem North Pole Post Office. Runs the tool with the first Python 3.11+ it finds.
setlocal
cd /d "%~dp0"
for %%P in (py python python3) do (
  %%P -c "import sys; sys.exit(sys.version_info < (3, 11))" >nul 2>&1 && (
    set "PY=%%P"
    goto :run
  )
)
echo Python 3.11 or later is needed (py, python or python3 on the PATH). 1>&2
exit /b 1

:run
%PY% -m post_office %*
exit /b %errorlevel%
