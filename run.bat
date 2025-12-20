@echo off
echo Компиляция проекта...
javac -d bin src/*.java

if %errorlevel% neq 0 (
    echo Ошибка компиляции!
    pause
    exit /b %errorlevel%
)

echo.
echo Запуск приложения...
java -cp bin MainApplication

pause