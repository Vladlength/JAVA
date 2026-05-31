chcp 65001
@echo off
title Клиент — Образовательная система БГУИР
set JAR=client\target\EduClient.jar
if not exist "%JAR%" (
  echo [ОШИБКА] JAR не найден: %JAR%
  echo Сначала запустите: scripts\build-all.bat
  pause & exit /b 1
)
echo [INFO] Запуск клиентского приложения...
java -jar "%JAR%"
pause
