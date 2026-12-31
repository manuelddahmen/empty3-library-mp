REM Configure credentials via ~/.jreleaser/config.properties or environment variables.
call ./gradlew jreleaserConfig
call ./gradlew clean
call ./gradlew check publish
call ./gradlew jreleaserFullRelease
