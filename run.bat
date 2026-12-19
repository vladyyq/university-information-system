@echo off
chcp 65001 >nul
if not exist out mkdir out
if not exist lib mkdir lib
if not exist lib\plantuml.jar curl -L -o lib\plantuml.jar https://github.com/plantuml/plantuml/releases/download/v1.2024.7/plantuml-1.2024.7.jar
javac -encoding UTF-8 -d out src\university\*.java || exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out university.Main %*
