@echo off

rem if you need a specific encoding for displaying messages use 'chcp' command
chcp 1251

rem the location where the Notes Client or Domino Server is installed
set NOTES_HOME=C:\Program Files (x86)\IBM\Notes

rem save JAVA_HOME
set OJAVA_HOME=%JAVA_HOME%

rem save PATH
set OPATH=%PATH%

rem set new PATH with Notes Client location
set PATH=%NOTES_HOME%;%PATH%

rem set new JAVA_HOME with Notes Client JVM
set JAVA_HOME=%NOTES_HOME%\jvm

rem run program
"%JAVA_HOME%\bin\java.exe" -Xms128m -Xmx512m -jar export2excel-0.0.1-SNAPSHOT.jar -config %1 %2
pause

rem restore JAVA_HOME
set JAVA_HOME=%OJAVA_HOME%

rem restore PATH
set PATH=%OPATH%