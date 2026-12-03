@rem Kaivitab raamatukogu Windowsis ja lubab valida andmefaili asukoha.
@rem Peidab kaivituskaesud.
@echo off
rem Teeb eestikeelsed tahed konsoolis loetavaks.
chcp 65001 >nul
rem Liigub projekti kausta.
cd /d "%~dp0"
rem Loob kompileeritud klasside kausta.
if not exist out mkdir out
rem Kompileerib lahtekoodi Java 17 vormingus.
javac --release 17 -encoding UTF-8 -d out src\*.java
rem Katkestab kompileerimisvea korral.
if errorlevel 1 exit /b 1
rem Kaivitab rakenduse ja edastab valikulise failitee.
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -cp out Peaklass %*
