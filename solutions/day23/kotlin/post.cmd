@echo off
rem North Pole Post Office. Rebuilds the tool when a source changed, then runs it.
setlocal
cd /d "%~dp0"
set LIB=build\install\post-office\lib
set STAMP=build\install\post-office\.built
set LOG=build\post-build.log
powershell -NoProfile -Command "if (-not (Test-Path '%STAMP%')) { exit 1 }; $t = (Get-Item '%STAMP%').LastWriteTime; if ((Get-Item build.gradle.kts).LastWriteTime -gt $t) { exit 1 }; if (Get-ChildItem -Recurse -Filter *.kt src\main\kotlin | Where-Object { $_.LastWriteTime -gt $t }) { exit 1 }; exit 0"
if errorlevel 1 (
  if not exist build mkdir build
  call gradlew.bat -q --console=plain installDist > "%LOG%" 2>&1 || goto :failed
  type nul > "%STAMP%"
)
set JAVA=java
if defined JAVA_HOME set JAVA="%JAVA_HOME%\bin\java"
%JAVA% -cp "%LIB%\*" com.christmastown.postoffice.PostOfficeKt %*
exit /b %errorlevel%

:failed
type "%LOG%" 1>&2
if exist "%STAMP%" del "%STAMP%"
exit /b 1
