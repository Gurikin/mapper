@echo off
echo Сборка DTO Mapper Generator...
echo.

REM Сборка проекта
call mvn clean package

echo.
echo Создание директории для дистрибуции...
if not exist "dist" mkdir dist
if not exist "dist\saved" mkdir "dist\saved"

echo Копирование лицензии...
copy target\classes\LICENSE dist\

echo Копирование исполняемого JAR...
copy target\mapper-1.0-SNAPSHOT.jar dist\
mkdir "dist\lib" 2>nul >nul
copy "target\lib\*.*" "dist\lib\"

echo Создание BAT файла для запуска...
echo @echo off > dist\run.bat
echo echo Запуск DTO Mapper Generator... >> dist\run.bat
echo java -jar mapper-1.0-SNAPSHOT.jar >> dist\run.bat

echo.
echo Дистрибутив создан в папке dist!
echo Для запуска дважды кликните на run.bat
pause
