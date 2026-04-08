plugins {
    java
    id("io.qameta.allure") version "3.1.0"
}

group = "br.com.exemplo"
version = "1.0-SNAPSHOT"
description = "Exemplo SDET: Rest Assured + Cucumber + APIs públicas"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

repositories {
    mavenCentral()
}

val restAssuredVersion = "5.5.0"
val cucumberVersion = "7.20.1"
val junitJupiterVersion = "5.11.3"
val junitPlatformVersion = "1.11.3"
/** Adaptadores Java (incl. allure-cucumber7-jvm); última no Central: 2.29.1 */
val allureAdapterVersion = "2.29.1"
/** Binário do Allure para gerar o HTML do relatório */
val allureCliVersion = "2.38.1"

dependencies {
    testImplementation("io.rest-assured:rest-assured:$restAssuredVersion")
    testImplementation("io.rest-assured:json-schema-validator:$restAssuredVersion")
    testImplementation("io.cucumber:cucumber-java:$cucumberVersion")
    testImplementation("io.cucumber:cucumber-junit-platform-engine:$cucumberVersion")
    testImplementation("org.junit.platform:junit-platform-suite:$junitPlatformVersion")
    testImplementation("org.junit.jupiter:junit-jupiter:$junitJupiterVersion")

    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

allure {
    version.set(allureCliVersion)
    adapter {
        autoconfigure.set(true)
        allureJavaVersion.set(allureAdapterVersion)
        frameworks {
            junit5 {
                enabled.set(false)
            }
            cucumberJvm(7)
        }
    }
    report {
        dependsOnTests.set(true)
        singleFile.set(true)
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<Test>().configureEach {
    systemProperty("file.encoding", "UTF-8")
    // Caminho absoluto evita relatório vazio quando o working directory não é a raiz do projeto
    systemProperty(
        "allure.results.directory",
        layout.buildDirectory.dir("allure-results").get().asFile.absolutePath
    )
    // JUnit Platform + Gradle: força o plugin Allure do Cucumber (evita relatório só com executor/anexos)
    systemProperty(
        "cucumber.plugin",
        "pretty, io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
    )
}

tasks.withType<JavaCompile>().configureEach {
    options.compilerArgs.add("-parameters")
}

/*
 * Workaround: Allure 3.1.0 — CopyCategories usa @OutputFile com DirectoryProperty (bug).
 * Gradle 9 falha: markerFile em build/copy-categories/copyCategories vira diretório e quebra a validação.
 * Desabilitamos a tarefa e copiamos categories.json após os testes.
 */
tasks.named("copyCategories") {
    enabled = false
}

tasks.register<Copy>("copyAllureCategories") {
    description = "Copia categories.json para build/allure-results"
    from("src/test/resources/categories.json")
    into(layout.buildDirectory.dir("allure-results"))
    mustRunAfter(tasks.test)
}

tasks.named("allureReport") {
    dependsOn("copyAllureCategories")
}

/** Remove só artefatos Allure (resultados + HTML) para gerar relatório limpo. */
tasks.register("cleanAllure") {
    group = "build"
    description = "Apaga allure-results, relatório HTML e pasta copy-categories do Allure"
    doLast {
        delete(
            layout.buildDirectory.dir("allure-results"),
            layout.buildDirectory.dir("reports/allure-report"),
            layout.buildDirectory.dir("copy-categories"),
            file("${rootProject.projectDir}/allure-results")
        )
    }
}