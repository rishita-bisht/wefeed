@echo off
REM WeFeed Project Setup Script for Windows

echo.
echo ========================================
echo   WeFeed Food Donation System Setup
echo ========================================
echo.

REM Check Java
echo [1/4] Checking Java...
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java not found. Please install Java 17+
    exit /b 1
)
echo OK - Java found

REM Check Maven
echo [2/4] Checking Maven...
mvn -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Maven not found. Please install Maven
    exit /b 1
)
echo OK - Maven found

REM Check MySQL
echo [3/4] Checking MySQL...
mysql -u root -p root123 -e "SELECT 1" >nul 2>&1
if %errorlevel% neq 0 (
    echo WARNING: MySQL might not be running or credentials incorrect
    echo Make sure: username=root, password=root123
)
echo OK - MySQL checked

REM Create database
echo [4/4] Setting up database...
mysql -u root -p root123 -e "CREATE DATABASE IF NOT EXISTS wefeed;"
echo OK - Database created

echo.
echo ========================================
echo   Setup Complete! 
echo ========================================
echo.
echo Next steps:
echo   1. Start backend: cd backend && mvn spring-boot:run
echo   2. In another terminal: cd frontend && mvn javafx:run
echo.
echo See README.md for detailed instructions
echo.
pause
