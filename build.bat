@echo off
REM Compiles the project and packages dist\ParkingSlotManagement.jar
setlocal
cd /d "%~dp0"
if exist out rmdir /s /q out
if exist dist\ParkingSlotManagement.jar del /q dist\ParkingSlotManagement.jar
mkdir out
if not exist dist mkdir dist
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  echo Compilation failed.
  del sources.txt
  exit /b 1
)
del sources.txt
jar --create --file dist\ParkingSlotManagement.jar --main-class com.parking.Main -C out .
echo.
echo Built dist\ParkingSlotManagement.jar
echo Run it with run.bat
