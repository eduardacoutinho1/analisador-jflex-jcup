@echo off
REM Gera o Scanner (JFlex) e o Parser (JCup), compila e executa.
REM Uso:  run.bat valido1.txt
java -jar jflex-full-1.9.1.jar Lexico.flex
java -jar java-cup-11b.jar -parser Parser -symbols sym -compact_red Sintatico.cup
javac -cp ".;java-cup-11b-runtime.jar" *.java
java -cp ".;java-cup-11b-runtime.jar" Main %1
