plugins {
    id("io.hevo.gradle-plugins.connector")
}

// The io.hevo.gradle-plugins.connector plugin provides:
// - All base plugin features (Java 17, AWS S3 repos, BOM, Spotless, JaCoCo, SonarQube, Maven publishing)
// - Shadow JAR with io.hevo.connector.application.Main
// - Application plugin configuration
// - Test configuration with frameworkIT integration
// - integrationTest task
// - testShadowJar task for Mode A & B testing
// - Mode B Docker test support

val connectorFrameworkVersion = project.findProperty("connectorFrameworkVersion") as String

dependencies {
    // Hevo Framework
    implementation("io.hevo:framework:$connectorFrameworkVersion")
    implementation("io.hevo:cdk:$connectorFrameworkVersion")
    implementation("io.hevo:saas-cdk:$connectorFrameworkVersion")

    // Test Dependencies
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.mockito:mockito-core")
    testImplementation("org.mockito:mockito-junit-jupiter")
    testImplementation("io.hevo:frameworkIT:$connectorFrameworkVersion")
}

// TCK tests are disabled by default for connector generator
// Configure test behavior in: src/test/resources/tck/connector-acceptance-tests.yaml
tasks.test {
    useJUnitPlatform()
    dependsOn("extractTckSources")

    // Exclude all TCK tests for connector generator
    filter {
        excludeTestsMatching("io.hevo.connector.testing.tck.*")
        setFailOnNoMatchingTests(false)
    }
}

// Configuration for TCK sources extraction
val tckSourcesConfig: Configuration by configurations.creating {
    isTransitive = false
}

// Configuration for framework sources extraction
val cdkSourcesConfig: Configuration by configurations.creating {
    isTransitive = false
}

val saasCdkSourcesConfig: Configuration by configurations.creating {
    isTransitive = false
}

dependencies {
    tckSourcesConfig("io.hevo:frameworkIT:$connectorFrameworkVersion:sources")

    // Framework Sources for Claude Code Reference
    cdkSourcesConfig("io.hevo:cdk:$connectorFrameworkVersion:sources")
    saasCdkSourcesConfig("io.hevo:saas-cdk:$connectorFrameworkVersion:sources")
}

// Extract TCK sources for reference - auto-runs when version changes
tasks.register<Sync>("extractTckSources") {
    notCompatibleWithConfigurationCache("Uses zipTree which captures script references")
    from(tckSourcesConfig.elements.map { files -> files.map { zipTree(it) } })
    into(layout.buildDirectory.dir("sources/tck"))
}

// Extract framework sources for reference
tasks.register<Sync>("extractFrameworkSources") {
    notCompatibleWithConfigurationCache("Uses zipTree which captures script references")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    from(cdkSourcesConfig.elements.map { files -> files.map { zipTree(it) } })
    from(saasCdkSourcesConfig.elements.map { files -> files.map { zipTree(it) } })
    into(layout.buildDirectory.dir("sources/framework"))
}

tasks.build {
    dependsOn("extractFrameworkSources")
}
