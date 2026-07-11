@echo off
setlocal
set "ROOT=%~dp0"
set "OUT=%TEMP%\human-resources-management-system-out"
if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"
pushd "%ROOT%"
powershell -NoProfile -Command "Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { '\"' + ($_.FullName -replace '\\','/') + '\"' }" > "%OUT%\sources.txt"
javac -d "%OUT%" @"%OUT%\sources.txt"
if errorlevel 1 (
  echo Build failed.
  popd
  pause
  exit /b 1
)
java -cp "%OUT%" com.hr.manager.Main
popd
endlocal
