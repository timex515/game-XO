@echo off
echo =========================================
echo     لعبة إكس أو الاحترافية - XO Pro
echo =========================================
echo جاري التحميل...

cd /d "%~dp0"

:: Create output directory
if not exist out mkdir out

:: Compile
javac -encoding UTF-8 -d out src\*.java
if ERRORLEVEL 1 (
    echo.
    echo خطأ في الترجمة! تأكد من تثبيت Java JDK.
    pause
    exit /b 1
)

:: Run
echo تشغيل اللعبة...
java -cp out src.XOGame

pause
