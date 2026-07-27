@echo off
echo ========================================================
echo Building Nexus Digital Banking ATM Application...
echo ========================================================
if not exist bin mkdir bin
javac -encoding UTF-8 -d bin -sourcepath src src/com/bank/atm/Main.java src/com/bank/atm/model/*.java src/com/bank/atm/service/*.java src/com/bank/atm/ui/*.java
if %errorlevel% equ 0 (
    echo [SUCCESS] Compilation completed successfully!
    echo Run 'run.bat' to start the ATM system.
) else (
    echo [ERROR] Compilation failed!
)
pause
