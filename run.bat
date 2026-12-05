@echo off
cd /d "%~dp0"
if not exist dist\ParkingSlotManagement.jar call build.bat
start "" javaw -jar dist\ParkingSlotManagement.jar
