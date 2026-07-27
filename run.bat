@echo off
title Nexus Digital Banking ATM Terminal
chcp 65001 > NUL
java -Dfile.encoding=UTF-8 -cp bin com.bank.atm.Main
pause
