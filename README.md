# Donut Trade Counter (Fabric, Minecraft 1.21.11)

## Mappenstructuur
    build.gradle
    settings.gradle
    gradle.properties
    gradle/wrapper/gradle-wrapper.properties
    src/main/resources/fabric.mod.json
    src/main/java/dev/donuttrade/TradeCounter.java
    src/main/java/dev/donuttrade/TradeScreen.java
    .github/workflows/build.yml   (optioneel, bouwen via GitHub)
    .gitignore

## Bouwen
Nodig: JDK 21 en internet.
- IntelliJ IDEA: open de map, kies JDK 21 als Gradle JVM, wacht op de sync,
  daarna Gradle-venster > Tasks > build > build.
- VS Code / terminal: installeer Gradle 9.2.1, voer eenmalig `gradle wrapper` uit,
  daarna `./gradlew build` (Windows: `gradlew.bat build`).

De jar staat in `build/libs/`.
