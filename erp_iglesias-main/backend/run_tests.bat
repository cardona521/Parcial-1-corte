@echo off
set JAVA_HOME=C:\Users\caard\Downloads\OpenJDK17U-jdk_x64_windows_hotspot_17.0.18_8\jdk-17.0.18+8
set PATH=%JAVA_HOME%\bin;%PATH%
java -version
C:\Users\caard\Downloads\apache-maven-3.9.13-bin\apache-maven-3.9.13\bin\mvn.cmd clean test -f c:\Users\caard\Downloads\erp_iglesias-main\erp_iglesias-main\backend\pom.xml
