@echo off
chcp 1251
set JAVA_HOME=%CD%\jre
set NOTES_HOME=C:\Program Files (x86)\IBM\Notes
set OJAVA_HOME=%JAVA_HOME%
set OPATH=%PATH%;%JAVA_HOME%\bin
set PATH=%NOTES_HOME%;%PATH%
set JAVA_HOME=%NOTES_HOME%\jvm
"%JAVA_HOME%\bin\java.exe" -version
"%JAVA_HOME%\bin\java.exe" -jar export2excel-0.0.1-SNAPSHOT.jar -config %1
set JAVA_HOME=%OJAVA_HOME%
set PATH=%OPATH%