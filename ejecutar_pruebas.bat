@echo off
rem Compila el proyecto y ejecuta TODAS las pruebas JUnit (Windows CMD).
if exist bin rmdir /s /q bin
mkdir bin
javac -encoding UTF-8 -cp "lib\gson-2.11.0.jar" -d bin src\personas\*.java src\servicios\*.java src\ciclo\*.java src\persistencia\*.java src\App.java || exit /b 1
javac -encoding UTF-8 -cp "bin;lib\gson-2.11.0.jar;lib\junit-platform-console-standalone-6.1.3.jar" -d bin test\*.java || exit /b 1
java -jar lib\junit-platform-console-standalone-6.1.3.jar execute --class-path "bin;lib\gson-2.11.0.jar" --scan-class-path
