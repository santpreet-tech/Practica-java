@echo off
setlocal

if not exist "lib\*.jar" (
    echo [ERROR] No JDBC driver JAR found in lib\ folder.
    echo Download mysql-connector-j-*.jar and place it inside lib\ before running.
    exit /b 1
)

if not exist "out" mkdir out

echo Compiling Research Poster Evaluation Portal...
javac -d out -sourcepath src src\app\Main.java
if errorlevel 1 (
    echo [ERROR] Compilation failed.
    exit /b 1
)

echo Launching application...
java -cp "out;lib/*" app.Main
endlocal
