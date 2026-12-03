@rem Kompileerib ja kaivitab koik raamatukogu automaattestid.
@rem Peidab kaivituskaesud.
@echo off
rem Teeb eestikeelsed tahed konsoolis loetavaks.
chcp 65001 >nul
rem Liigub projekti kausta.
cd /d "%~dp0"
rem Loob testide klassifailide kausta.
if not exist out\testid mkdir out\testid
rem Kompileerib rakenduse ja testid Java 17 vormingus.
javac --release 17 -encoding UTF-8 -d out\testid src\*.java test\*.java
rem Katkestab kompileerimisvea korral.
if errorlevel 1 exit /b 1
rem Kaivitab testid ja annab edasi Java valjumiskoodi.
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out\testid RaamatukoguTest
