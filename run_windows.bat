@echo off
cd /d "%~dp0"
echo Compiling BMSCE OOPS Lab Java + SQLite JDBC Project...
javac -cp ".;lib/*" db/DBConnection.java transaction/Account.java reports/TransactionReport.java LabPrograms.java LabServer.java
if errorlevel 1 (
    echo.
    echo [ERROR] Compilation failed! Make sure JDK is installed and sqlite-jdbc JAR is in lib/
    pause
    exit /b 1
)
echo Compilation successful! Starting server on http://localhost:8080 ...
java -cp ".;lib/*" LabServer
pause
