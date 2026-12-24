@echo off
rem North Pole Post Office. Recompiles the tool when a source changed, then runs it.
setlocal
cd /d "%~dp0"
set CLASSES=target\post
set STAMP=%CLASSES%\.compiled
powershell -NoProfile -Command "if (-not (Test-Path '%STAMP%')) { exit 1 }; $t = (Get-Item '%STAMP%').LastWriteTime; if (Get-ChildItem -Recurse -Filter *.java src\main\java | Where-Object { $_.LastWriteTime -gt $t }) { exit 1 }; exit 0"
if errorlevel 1 (
  if exist "%CLASSES%" rmdir /s /q "%CLASSES%"
  mkdir "%CLASSES%"
  dir /s /b src\main\java\*.java > "%CLASSES%\sources.txt"
  javac -encoding UTF-8 -d "%CLASSES%" @"%CLASSES%\sources.txt" || goto :failed
  type nul > "%STAMP%"
)
java -cp "%CLASSES%" com.christmastown.postoffice.PostOffice %*
exit /b %errorlevel%

:failed
if exist "%STAMP%" del "%STAMP%"
exit /b 1
