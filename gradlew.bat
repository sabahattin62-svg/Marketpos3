@echo off
set VER=8.9
set BASE=%USERPROFILE%\.gradle\wrapper\dists\marketpos-%VER%
if not exist "%BASE%\gradle-%VER%\bin\gradle.bat" powershell -NoProfile -Command "New-Item -ItemType Directory -Force -Path '%BASE%' | Out-Null; Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-%VER%-bin.zip' -OutFile '%BASE%\g.zip'; Expand-Archive -Force '%BASE%\g.zip' '%BASE%'"
call "%BASE%\gradle-%VER%\bin\gradle.bat" %*
