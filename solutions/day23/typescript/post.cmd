@echo off
rem North Pole Post Office. Node.js 24+ runs the TypeScript sources directly.
setlocal
cd /d "%~dp0"
node src\post.ts %*
exit /b %errorlevel%
