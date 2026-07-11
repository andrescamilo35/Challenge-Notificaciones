@REM Maven Wrapper startup script for Windows

@echo off
setlocal

@REM Determine the Java command to use to start the JVM.
if defined JAVA_HOME (
    set "JAVACMD=%JAVA_HOME%\bin\java"
) else (
    set "JAVACMD=java"
)

@REM Check if Java is available
"%JAVACMD%" -version >nul 2>&1
if errorlevel 1 (
    echo Error: JAVA_HOME is not set and no 'java' command could be found in your PATH. >&2
    exit /b 1
)

@REM Find the project base directory
set "MAVEN_PROJECTBASEDIR=%~dp0"

@REM Download Maven wrapper if not present
set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.jar"
if not exist "%WRAPPER_JAR%" (
    echo Downloading Maven Wrapper...
    powershell -Command "Invoke-WebRequest -Uri 'https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.2.0/maven-wrapper-3.2.0.jar' -OutFile '%WRAPPER_JAR%'"
)

@REM Run Maven
"%JAVACMD%" ^
    %MAVEN_OPTS% ^
    -classpath "%WRAPPER_JAR%" ^
    org.apache.maven.wrapper.MavenWrapperMain ^
    %*
