import com.github.jk1.license.filter.SpdxLicenseBundleNormalizer
import com.github.jk1.license.render.XmlReportRenderer
import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import org.gradle.api.tasks.testing.logging.TestLogEvent
import java.util.*

plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
    jacoco
    id("org.sonarqube") version "7.6.0.18749"
    id("org.openapi.generator") version "7.28.0"
    id("com.gorylenko.gradle-git-properties") version "4.0.2"
    id("com.github.jk1.dependency-license-report") version "3.1.6"
    id("org.ajoberstar.grgit") version "5.3.3"
}

group = "it.gov.pagopa.payhub"
version = "0.0.1"
description = "p4pa-pdnd-services"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:unchecked", "-Xmaxwarns", "-1", "-Xlint:deprecation"))
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
    compileClasspath {
        resolutionStrategy.activateDependencyLocking()
    }
    runtimeClasspath {
        resolutionStrategy.activateDependencyLocking()
    }
}

licenseReport {
    renderers = arrayOf(XmlReportRenderer("third-party-libs.xml", "Back-End Libraries"))
    outputDir = "$projectDir/dependency-licenses"
    filters = arrayOf(SpdxLicenseBundleNormalizer())
}
tasks.dependencies {
    finalizedBy(tasks.generateLicenseReport)
}

repositories {
    mavenCentral()
}

val springDocOpenApiVersion = "3.3.0"
val openApiToolsVersion = "0.2.13"
val javaJwtVersion = "4.6.2"
val jwksRsaVersion = "0.24.2"
val wiremockVersion = "3.13.3"
val wiremockSpringBootVersion = "4.4.3"
val micrometerOtelBridgeVersion = "1.8.0"
val micrometerPrometheusVersion = "1.18.0"
val bouncycastleVersion = "1.87"
val caffeineVersion = "3.3.1"
val httpClientVersion = "5.6.6"
val httpCoreVersion = "5.5.1"
val kafkaAppender = "0.2.0-RC2"
val kafkaClientVersion = "4.4.0"
val podamVersion = "8.0.2.RELEASE"
val jackson2CoreVersion = "2.23.1"

// CVE Security dependencies
val jackson2DatabindVersion = "2.22.3"
val snappyJavaVersion = "1.1.10.9"
val lz4JavaVersion = "1.11.4"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.boot:spring-boot-starter-opentelemetry")
    implementation("org.springframework.boot:spring-boot-starter-restclient")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.data:spring-data-commons")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-cache")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:$springDocOpenApiVersion")
    implementation("org.openapitools:jackson-databind-nullable:$openApiToolsVersion")
    implementation("io.micrometer:micrometer-tracing-bridge-otel:$micrometerOtelBridgeVersion")
    implementation("io.micrometer:micrometer-registry-prometheus:$micrometerPrometheusVersion")
    implementation("com.auth0:java-jwt:$javaJwtVersion")
    implementation("com.auth0:jwks-rsa:$jwksRsaVersion")
    implementation("org.bouncycastle:bcprov-jdk18on:$bouncycastleVersion")
    implementation("com.github.ben-manes.caffeine:caffeine:$caffeineVersion")
    implementation("org.apache.httpcomponents.client5:httpclient5:$httpClientVersion")
    implementation("org.apache.httpcomponents.core5:httpcore5-h2:$httpCoreVersion")
    implementation("org.apache.httpcomponents.core5:httpcore5:$httpCoreVersion")
    implementation("com.github.danielwegener:logback-kafka-appender:$kafkaAppender") {
        exclude(group = "org.apache.kafka", module = "kafka-clients")
    }
    implementation("org.apache.kafka:kafka-clients:$kafkaClientVersion") {
        exclude(group = "org.xerial.snappy", module = "snappy-java")
        exclude(group = "at.yawk.lz4", module = "lz4-java")
    }
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:${jackson2CoreVersion}") // remove me once com.auth0:java-jwt will remove support for jackson 2 (expected on versions >= 5.0.0)

    // CVE Security dependencies
    implementation("com.fasterxml.jackson.core:jackson-databind:$jackson2DatabindVersion")
    implementation("org.xerial.snappy:snappy-java:$snappyJavaVersion")
    implementation("at.yawk.lz4:lz4-java:$lz4JavaVersion")

    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testAnnotationProcessor("org.projectlombok:lombok")

    //	Testing
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-test")
    testImplementation("org.springframework.security:spring-security-test")
    testImplementation("org.mockito:mockito-core")
    testImplementation("org.projectlombok:lombok")
    testImplementation("org.wiremock:wiremock-standalone:$wiremockVersion")
    testImplementation("org.wiremock.integrations:wiremock-spring-boot:$wiremockSpringBootVersion")
    testImplementation("uk.co.jemos.podam:podam:$podamVersion")
}

tasks.withType<Test> {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport)
}

val mockitoAgent = configurations.create("mockitoAgent")
dependencies {
    mockitoAgent("org.mockito:mockito-core") { isTransitive = false }
}
tasks {
    jar {
        from("${rootProject.projectDir}") {
            include("LICENSE.md")
            into("META-INF")
        }
    }
    test {
        jvmArgs("-javaagent:${mockitoAgent.asPath}")
        testLogging.events = setOf(TestLogEvent.FAILED)
        testLogging.exceptionFormat = TestExceptionFormat.FULL
    }
}

tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required = true
    }
}

val projectInfo = mapOf(
    "artifactId" to project.name,
    "version" to project.version
)

configure<SourceSetContainer> {
    named("main") {
        java.srcDir("$projectDir/build/generated/src/main/java")
    }
}

springBoot {
    buildInfo()
    mainClass.value("it.gov.pagopa.payhub.pdnd.PayhubPdndApplication")
}

tasks.named<com.github.benmanes.gradle.versions.updates.DependencyUpdatesTask>("dependencyUpdates") {
    revision = "release"
    outputFormatter = "json"
    checkForGradleUpdate = false
    checkEmbeddedKotlin = false
    rejectPreReleases = true
}

tasks {
    val processResources by getting(ProcessResources::class) {
        filesMatching("**/application.yml") {
            expand(projectInfo)
        }
    }
    processResources.dependsOn("dependenciesBuild")
}

tasks.compileJava {
    dependsOn("dependenciesBuild")
}

tasks.register("dependenciesBuild") {
    group = "AutomaticallyGeneratedCode"
    description = "grouping all together automatically generate code tasks"

    dependsOn(
        "openApiGeneratePDNDSERVICES",
        "openApiGeneratePdndClient",
        "openApiGenerateAnprApiC030",
        "openApiGenerateAnprApiC003",
        "openApiGenerateORGANIZATION"
    )
}

tasks.register<org.openapitools.generator.gradle.plugin.tasks.GenerateTask>("openApiGeneratePDNDSERVICES") {
    group = "openapi"
    description = "description"

    generatorName.set("spring")
    inputSpec.set("$rootDir/openapi/p4pa-pdnd-services.openapi.yaml")
    outputDir.set("$projectDir/build/generated")
    apiPackage.set("it.gov.pagopa.payhub.pdnd.controller.generated")
    modelPackage.set("it.gov.pagopa.payhub.pdnd.dto.generated")
    typeMappings.set(
        mapOf(
            "PdndAuthData" to "it.gov.pagopa.payhub.pdnd.dto.PdndAuthData",
            "PdndServicesEnum" to "it.gov.pagopa.pu.organization.dto.generated.PdndServiceType"
        )
    )
    configOptions.set(
        mapOf(
            "generateJsonIncludeAnnotations" to "true",
            "generateJsonSetterNullsAnnotations" to "false",
            "dateLibrary" to "java8",
            "requestMappingMode" to "api_interface",
            "useSpringBoot4" to "true",
            "useJspecify" to "true",
            "useJackson3" to "true",
            "interfaceOnly" to "true",
            "useTags" to "true",
            "useBeanValidation" to "true",
            "generateConstructorWithAllArgs" to "true",
            "generatedConstructorWithRequiredArgs" to "true",
            "enumPropertyNaming" to "original",
            "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
        )
    )
}

var targetEnv = when (Objects.requireNonNullElse(
    System.getProperty("targetBranch"),
    grgit.branch.current().name
)) {
    "uat" -> "uat"
    "main" -> "main"
    else -> "develop"
}

tasks.register<org.openapitools.generator.gradle.plugin.tasks.GenerateTask>("openApiGeneratePdndClient") {
    group = "openapi"
    description = "description"

    generatorName.set("java")
    inputSpec.set("$rootDir/openapi/external/pdnd-v1.openapi.yaml")
    outputDir.set("$projectDir/build/generated")
    invokerPackage.set("it.gov.pagopa.pdnd.generated")
    apiPackage.set("it.gov.pagopa.pdnd.client.generated")
    modelPackage.set("it.gov.pagopa.pdnd.dto.generated")
    modelNameSuffix.set("DTO")
    configOptions.set(
        mapOf(
            "swaggerAnnotations" to "false",
            "openApiNullable" to "false",
            "dateLibrary" to "java8",
            "serializableModel" to "true",
            "useSpringBoot4" to "true",
            "useJspecify" to "true",
            "useJackson3" to "true",
            "useJakartaEe" to "true",
            "useOneOfInterfaces" to "true",
            "useBeanValidation" to "true",
            "serializationLibrary" to "jackson",
            "generateSupportingFiles" to "true",
            "generateConstructorWithAllArgs" to "true",
            "generatedConstructorWithRequiredArgs" to "true",
            "enumPropertyNaming" to "original",
            "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
        )
    )
    library.set("resttemplate")
}

tasks.register<org.openapitools.generator.gradle.plugin.tasks.GenerateTask>("openApiGenerateAnprApiC030") {
    group = "openapi"
    description = "description"

    generatorName.set("java")
    inputSpec.set("$rootDir/openapi/external/anprApiC030.openapi.yaml")
    outputDir.set("$projectDir/build/generated")
    invokerPackage.set("it.gov.pagopa.anpr.c030.generated")
    apiPackage.set("it.gov.pagopa.anpr.c030.client.generated")
    modelPackage.set("it.gov.pagopa.anpr.c030.dto.generated")
    configOptions.set(
        mapOf(
            "swaggerAnnotations" to "false",
            "openApiNullable" to "false",
            "dateLibrary" to "java8",
            "serializableModel" to "true",
            "useSpringBoot4" to "true",
            "useJspecify" to "true",
            "useJackson3" to "true",
            "useJakartaEe" to "true",
            "useOneOfInterfaces" to "true",
            "useBeanValidation" to "true",
            "serializationLibrary" to "jackson",
            "generateSupportingFiles" to "true",
            "generateConstructorWithAllArgs" to "true",
            "generatedConstructorWithRequiredArgs" to "true",
            "enumPropertyNaming" to "original",
            "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
        )
    )
    library.set("resttemplate")
}

tasks.register<org.openapitools.generator.gradle.plugin.tasks.GenerateTask>("openApiGenerateAnprApiC003") {
    group = "openapi"
    description = "description"

    generatorName.set("java")
    inputSpec.set("$rootDir/openapi/external/anprApiC003.openapi.yaml")
    outputDir.set("$projectDir/build/generated")
    invokerPackage.set("it.gov.pagopa.anpr.c003.generated")
    apiPackage.set("it.gov.pagopa.anpr.c003.client.generated")
    modelPackage.set("it.gov.pagopa.anpr.c003.dto.generated")
    configOptions.set(
        mapOf(
            "swaggerAnnotations" to "false",
            "openApiNullable" to "false",
            "dateLibrary" to "java8",
            "useSpringBoot4" to "true",
            "useJspecify" to "true",
            "useJackson3" to "true",
            "serializableModel" to "true",
            "useJakartaEe" to "true",
            "useOneOfInterfaces" to "true",
            "useBeanValidation" to "true",
            "serializationLibrary" to "jackson",
            "generateSupportingFiles" to "true",
            "generateConstructorWithAllArgs" to "true",
            "generatedConstructorWithRequiredArgs" to "true",
            "enumPropertyNaming" to "original",
            "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
        )
    )
    library.set("resttemplate")
}


tasks.register<org.openapitools.generator.gradle.plugin.tasks.GenerateTask>("openApiGenerateORGANIZATION") {
    group = "openapi"
    description = "description"

    generatorName.set("java")
    remoteInputSpec.set("https://raw.githubusercontent.com/pagopa/p4pa-doc/refs/heads/main/openapi/$targetEnv/internal/p4pa-organization.generated.openapi.json")
    outputDir.set("$projectDir/build/generated")
    invokerPackage.set("it.gov.pagopa.pu.organization.generated")
    apiPackage.set("it.gov.pagopa.pu.organization.client.generated")
    modelPackage.set("it.gov.pagopa.pu.organization.dto.generated")
    configOptions.set(
        mapOf(
            "swaggerAnnotations" to "false",
            "openApiNullable" to "false",
            "dateLibrary" to "java8",
            "serializableModel" to "true",
            "useSpringBoot4" to "true",
            "useJspecify" to "true",
            "useJackson3" to "true",
            "useJakartaEe" to "true",
            "useOneOfInterfaces" to "true",
            "useBeanValidation" to "true",
            "serializationLibrary" to "jackson",
            "generateSupportingFiles" to "true",
            "generateConstructorWithAllArgs" to "true",
            "generatedConstructorWithRequiredArgs" to "true",
            "enumPropertyNaming" to "original",
            "additionalModelTypeAnnotations" to "@lombok.SuperBuilder(toBuilder = true)"
        )
    )
    library.set("resttemplate")
}