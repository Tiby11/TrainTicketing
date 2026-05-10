@REM ----------------------------------------------------------------------------
@REM Licensed to the Apache Software Foundation (ASF) under one
@REM or more contributor license agreements.  See the NOTICE file
@REM distributed with this work for additional information
@REM regarding copyright ownership.  The ASF licenses this file
@REM to you under the Apache License, Version 2.0 (the
@REM "License"); you may not use this file except in compliance
@REM with the License.  You may obtain a copy of the License at
@REM
@REM    http://www.apache.org/licenses/LICENSE-2.0
@REM
@REM Unless required by applicable law or agreed to in writing,
@REM software distributed under the License is distributed on an
@REM "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
@REM KIND, either express or implied.  See the License for the
@REM specific language governing permissions and limitations
@REM under the License.
@REM ----------------------------------------------------------------------------

@REM Apache Maven Wrapper startup script, version 3.3.2
@REM Windows variant

@IF "%__MVNW_ARG0_NAME__%"=="" (SET "__MVNW_ARG0_NAME__=%~nx0")
@SET "MAVEN_PROJECTBASEDIR=%~dp0"
@SET "MAVEN_WRAPPER_PROPERTIES=%MAVEN_PROJECTBASEDIR%.mvn\wrapper\maven-wrapper.properties"

@IF NOT EXIST "%MAVEN_WRAPPER_PROPERTIES%" (
  ECHO Error: Maven Wrapper properties not found at %MAVEN_WRAPPER_PROPERTIES% >&2
  EXIT /B 1
)

@FOR /F "tokens=2 delims==" %%G IN ('FINDSTR /r "distributionUrl" "%MAVEN_WRAPPER_PROPERTIES%"') DO (
  SET "DISTRIBUTION_URL=%%G"
)

@IF "%MAVEN_USER_HOME%"=="" SET "MAVEN_USER_HOME=%USERPROFILE%\.m2"

@FOR %%F IN ("%DISTRIBUTION_URL%") DO SET "DIST_NAME=%%~nF"
@SET "MAVEN_HOME=%MAVEN_USER_HOME%\wrapper\dists\%DIST_NAME%"

@IF NOT EXIST "%MAVEN_HOME%\bin\mvn.cmd" (
  ECHO Downloading Maven...
  MKDIR "%MAVEN_HOME%" 2>NUL
  powershell -Command "Invoke-WebRequest -Uri '%DISTRIBUTION_URL%' -OutFile '%MAVEN_HOME%\download.zip'"
  powershell -Command "Expand-Archive -LiteralPath '%MAVEN_HOME%\download.zip' -DestinationPath '%MAVEN_HOME%' -Force"
  DEL "%MAVEN_HOME%\download.zip"
  @FOR /D %%D IN ("%MAVEN_HOME%\apache-maven-*") DO (
    XCOPY /E /I /Q "%%D\*" "%MAVEN_HOME%\" >NUL
    RMDIR /S /Q "%%D"
  )
)

@"%MAVEN_HOME%\bin\mvn.cmd" %*
