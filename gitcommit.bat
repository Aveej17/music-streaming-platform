@echo off
title Git Commit Helper

git add .

git restore --staged backend\src\main\resources\application.yml
git restore --staged backend\src\main\resources\application-dev.yml
git restore --staged logs >nul 2>&1

echo.
git status
echo.

set /p msg=Enter Commit Message:

git commit -m "%msg%"

git push

pause