# Imagem oficial: Gradle 8.11.1 + JDK 17 (Linux).
# Usamos o binário `gradle` da imagem (não o ./gradlew 9.x) para evitar erro Kotlin DSL:
# NoClassDefFoundError: ClasspathEntrySnapshotter — comum com Gradle 9 + JDK 17 em container.
# No host (ex.: macOS com JDK 24/25) continue usando ./gradlew 9.1.0.
FROM gradle:8.11.1-jdk17-jammy

WORKDIR /workspace

COPY --chown=gradle:gradle gradlew gradlew.bat settings.gradle.kts build.gradle.kts ./
COPY --chown=gradle:gradle gradle ./gradle
COPY --chown=gradle:gradle src ./src

USER gradle

ENV GRADLE_OPTS="-Dorg.gradle.daemon=false"

RUN gradle dependencies --no-daemon -q

CMD ["gradle", "cleanAllure", "test", "allureReport", "--no-daemon"]
