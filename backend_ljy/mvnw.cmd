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

@REM ----------------------------------------------------------------------------
@REM Apache Maven Wrapper startup batch script, version 3.3.2
@REM ----------------------------------------------------------------------------

@IF "%__MVNW_ARG0_NAME__%"=="" (SET __MVNW_ARG0_NAME__=%~nx0)
@SET __MVNW_CMD__=
@SET __MVNW_ERROR__=
@SET __MVNW_PSMODULEP_SAVE__=%PSModulePath%
@SET PSModulePath=
@FOR /F "usebackq tokens=1* delims==" %%A IN (`powershell -noprofile "& {$scriptDir='%~dp0telepon'; $defaultMvn='%~dp0'; $env:JAVA_HOME, $defaultMvn, $scriptDir | ForEach-Object { if ($_ -and (Test-Path (Join-Path $_ 'apache-maven\bin\mvn.cmd') -PathType Leaf)) { Write-Output ('MVNW_CMD=' + (Join-Path $_ 'apache-maven\bin\mvn.cmd')); break } elseif ($_ -and (Test-Path (Join-Path $_ 'bin\mvn.cmd') -PathType Leaf)) { Write-Output ('MVNW_CMD=' + (Join-Path $_ 'bin\mvn.cmd')); break } }}"`) DO @SET __MVNW_%%A
@SET PSModulePath=%__MVNW_PSMODULEP_SAVE__%

@IF NOT "%__MVNW_CMD__%"=="" GOTO execute

@SET "MVNW_DISTRO=%UserProfile%\.m2\wrapper\dists\apache-maven-3.9.9"

@IF EXIST "%MVNW_DISTRO%\bin\mvn.cmd" (
    @SET "__MVNW_CMD__=%MVNW_DISTRO%\bin\mvn.cmd"
    @GOTO execute
)

@FOR /F "tokens=1,2 delims==" %%A IN ('type "%~dp0.mvn\wrapper\maven-wrapper.properties" 2^>NUL') DO @(
    @IF "%%A"=="distributionUrl" SET "MVNW_DISTROURL=%%B"
)

@IF "%MVNW_DISTROURL%"=="" SET "MVNW_DISTROURL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.9/apache-maven-3.9.9-bin.zip"

@ECHO Downloading Maven from %MVNW_DISTROURL%
@IF NOT EXIST "%MVNW_DISTRO%" @MD "%MVNW_DISTRO%"

@powershell -noprofile -Command ^
    "$ErrorActionPreference='Stop'; " ^
    "$mvnzip='%MVNW_DISTRO%\maven.zip'; " ^
    "[Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12; " ^
    "Invoke-WebRequest -Uri '%MVNW_DISTROURL%' -OutFile $mvnzip; " ^
    "Expand-Archive $mvnzip -DestinationPath '%MVNW_DISTRO%' -Force; " ^
    "Remove-Item $mvnzip; " ^
    "$extracted = Get-ChildItem '%MVNW_DISTRO%' -Directory | Where-Object { $_.Name -like 'apache-maven-*' } | Select-Object -First 1; " ^
    "if ($extracted) { Get-ChildItem $extracted.FullName | Move-Item -Destination '%MVNW_DISTRO%' -Force; Remove-Item $extracted.FullName -Recurse -Force }"

@IF %ERRORLEVEL% NEQ 0 (
    @ECHO Failed to download Maven
    @EXIT /B 1
)

@SET "__MVNW_CMD__=%MVNW_DISTRO%\bin\mvn.cmd"

:execute
@ECHO.
"%__MVNW_CMD__%" %*
