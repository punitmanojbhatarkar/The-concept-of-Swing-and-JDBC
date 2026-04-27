@echo off
echo Compiling Java source files...
javac -cp "sqlite-jdbc.jar" *.java

if %errorlevel% neq 0 (
    echo Compilation failed.
    pause
    exit /b %errorlevel%
)

echo Compilation successful. Starting application...
java -cp ".;sqlite-jdbc.jar" MainFrame
