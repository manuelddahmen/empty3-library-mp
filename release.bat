@echo off
setlocal
REM Configure credentials via ~/.jreleaser/config.properties, ../private.properties/gradle.properties, or environment variables.
REM Stages all 3 modules (empty3-core, empty3-feature, empty3-apps) and deploys them to Maven Central.
REM Replace jreleaserDeploy with jreleaserFullRelease if you also want to publish a GitHub Release.

call gradlew.bat clean || exit /b 1
call gradlew.bat check publish || exit /b 1
call gradlew.bat jreleaserConfig || exit /b 1
call gradlew.bat jreleaserDeploy || exit /b 1
