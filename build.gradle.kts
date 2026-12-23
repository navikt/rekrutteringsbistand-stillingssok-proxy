plugins {
    kotlin("jvm") version "2.5.0"
    application
}

group = "org.example"
version = "1.0-SNAPSHOT"

application {
    mainClass.set("no.nav.rekrutteringsbistand.stillingssokproxy.MainKt")
}

kotlin {
    jvmToolchain(25)
}

tasks.withType<Test> {
    useJUnitPlatform()
}

// Kjører med kun appens runtime-classpath, slik at testavhengigheter ikke skjuler klasser som mangler i prod.
testing {
    suites {
        register<JvmTestSuite>("runtimeClasspathTest") {
            useJUnitJupiter()
            dependencies {
                implementation(project())
            }
            targets.all {
                testTask.configure {
                    val arbeidsmappe = layout.buildDirectory.dir("runtimeClasspathTest-workdir")
                    doFirst { arbeidsmappe.get().asFile.mkdirs() }
                    workingDir(arbeidsmappe)
                    environment("OPEN_SEARCH_URI", "http://localhost:9200")
                    environment("OPEN_SEARCH_USERNAME", "test")
                    environment("OPEN_SEARCH_PASSWORD", "test")
                }
            }
        }
    }
}

configurations.named("runtimeClasspathTestImplementation") {
    extendsFrom(configurations.implementation.get())
}

tasks.named("check") {
    dependsOn(testing.suites.named("runtimeClasspathTest"))
}

repositories {
    mavenCentral()
    maven("https://github-package-registry-mirror.gc.nav.no/cached/maven-release")
}

val javalinVersion = "7.3.0"

dependencies {
    implementation(platform("io.micrometer:micrometer-bom:1.18.1"))
    testImplementation(platform("org.junit:junit-bom:6.1.3"))

    implementation(kotlin("stdlib"))
    implementation("ch.qos.logback:logback-classic:1.6.10")
    implementation("io.github.cdimascio:dotenv-kotlin:6.6.0")
    implementation("io.javalin:javalin:$javalinVersion")
    implementation("io.javalin:javalin-micrometer:$javalinVersion")
    implementation("net.logstash.logback:logstash-logback-encoder:9.0")
    implementation("no.nav.security:token-validation-core:7.1.10")
    implementation("org.opensearch.client:opensearch-java:3.11.0")
    implementation("org.reactivestreams:reactive-streams:1.0.4")
    implementation("io.micrometer:micrometer-core")
    implementation("io.micrometer:micrometer-registry-prometheus")
    implementation("io.prometheus:simpleclient_common:0.16.0")

    testImplementation("no.nav.security:mock-oauth2-server:8.1.0")
    testImplementation("org.assertj:assertj-core:3.27.7")
    testImplementation("org.mock-server:mockserver-netty:9.4.1")
    testImplementation("org.junit.jupiter:junit-jupiter-engine")
    testImplementation("org.junit.jupiter:junit-jupiter-api")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}
