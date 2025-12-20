@echo off
chcp 65001 > nul
echo ========================================
echo   ЭЦП для файлов (RSA + SHA256)
echo ========================================
echo.

if not exist bin mkdir bin

echo 1. Очистка старых файлов...
del /q bin\*.class 2>nul

echo.
echo 2. Компиляция проекта...
javac -d bin -encoding UTF-8 src\*.java

if %errorlevel% neq 0 (
    echo.
    echo ОШИБКА КОМПИЛЯЦИИ!
    pause
    exit /b 1
)

echo.
echo 3. Запуск приложения...
java -cp bin Main

pause