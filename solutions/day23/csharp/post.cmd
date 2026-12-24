@echo off
rem North Pole Post Office. Rebuilds the tool when a source changed, then runs it.
setlocal
cd /d "%~dp0"
set OUT=bin\post
set STAMP=%OUT%\.built
set LOG=bin\post-build.log
powershell -NoProfile -Command "if (-not (Test-Path '%STAMP%')) { exit 1 }; $t = (Get-Item '%STAMP%').LastWriteTime; if (Get-ChildItem -Recurse -Include *.cs,*.csproj src | Where-Object { $_.FullName -notmatch '\\(bin|obj)\\' -and $_.LastWriteTime -gt $t }) { exit 1 }; exit 0"
if errorlevel 1 (
  if exist "%OUT%" rmdir /s /q "%OUT%"
  if not exist bin mkdir bin
  dotnet build src\PostOffice -c Release -o "%OUT%" --nologo -v q > "%LOG%" 2>&1 || goto :failed
  type nul > "%STAMP%"
)
dotnet "%OUT%\PostOffice.dll" %*
exit /b %errorlevel%

:failed
type "%LOG%" 1>&2
if exist "%STAMP%" del "%STAMP%"
exit /b 1
