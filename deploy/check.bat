@echo off
chcp 936 >nul
rem =============================================================
rem  game-team-platform 部署后验证脚本
rem  用法：deploy\check.bat [基础地址]
rem  默认：http://localhost:8080/game-team-platform
rem =============================================================
setlocal
set BASE=%~1
if "%BASE%"=="" set BASE=http://localhost:8080/game-team-platform

echo [1/2] 健康检查 %BASE%/health
curl.exe -s -o NUL -w "  HTTP %%{http_code}\n" "%BASE%/health"
curl.exe -s "%BASE%/health"
echo.
echo [2/2] 首页 %BASE%/
curl.exe -s -o NUL -w "  HTTP %%{http_code}\n" "%BASE%/"
echo.
endlocal
