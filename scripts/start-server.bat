chcp 65001
@echo off
title Сервер — Образовательная система БГУИР
set JAR=server\target\EduServer.jar
if not exist "%JAR%" (
  echo [ОШИБКА] JAR не найден: %JAR%
  echo Сначала запустите: scripts\build-all.bat
  pause & exit /b 1
)
echo ============================================================
echo   СЕРВЕР ОБРАЗОВАТЕЛЬНОЙ СИСТЕМЫ
echo   Порт: 7777  (настройка в server/src/main/resources/server.properties)
echo ============================================================
echo.
java -jar "%JAR%"
pause
