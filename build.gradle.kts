import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTarget
import org.gradle.plugins.signing.SigningExtension

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibraryForKmp) apply false
    alias(libs.plugins.jetbrainsCompose) apply false
    alias(libs.plugins.jetbrainsKotlinComposePluginCompose) apply false
    alias(libs.plugins.jetbrainsKotlinMultiplatform) apply false
}

val sourceRepository = "https://github.com/haydardsx/iquji-community-mobile"
val releaseVersion = providers.gradleProperty("releaseVersion").orElse(libs.versions.mobile)
val minimumIosVersion = libs.versions.ios.minSdk.get()
val signingKey = providers.environmentVariable("SIGNING_KEY")
val signingPassword = providers.environmentVariable("SIGNING_PASSWORD")
val requireSigning = providers.gradleProperty("requireSigning").map(String::toBooleanStrict).orElse(false)

subprojects {
    val isPublicModule = rootProject.layout.projectDirectory.file("gradle/public-modules.txt")
        .asFile.readLines().map(String::trim).filter(String::isNotEmpty).contains(name)
    if (!isPublicModule) return@subprojects

    group = "com.iquji.mobile.community.component"
    version = releaseVersion.get()
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        apply(plugin = "maven-publish")
        extensions.configure<KotlinMultiplatformExtension> {
            targets.withType<KotlinNativeTarget>().configureEach {
                compilerOptions.freeCompilerArgs.addAll(
                    "-Xklib-relative-path-base=${rootProject.projectDir.absolutePath}",
                    "-Xoverride-konan-properties=minVersion.ios=$minimumIosVersion"
                )
            }
        }
        val licenseDirectory = "META-INF/licenses/${rootProject.name}/${project.name}"
        tasks.withType<AbstractArchiveTask>().configureEach {
            isPreserveFileTimestamps = false
            isReproducibleFileOrder = true
            into(licenseDirectory) {
                from(rootProject.file("COPYING"), rootProject.file("LICENSE"))
            }
        }
        extensions.configure<PublishingExtension> {
            publications.withType<MavenPublication>().configureEach {
                val publicationName = name
                val documentationJar = tasks.register<Jar>("${publicationName}DocumentationJar") {
                    archiveClassifier.set("javadoc")
                    destinationDirectory.set(layout.buildDirectory.dir("docs/$publicationName"))
                    val document = if (project.name == "iquji-community-mobile-component") {
                        "ui/index.mdx"
                    } else {
                        "ui/${project.name}.mdx"
                    }
                    val enDoc = rootProject.layout.projectDirectory.file("site/docs/en/$document")
                    val zhDoc = rootProject.layout.projectDirectory.file("site/docs/zh/$document")
                    from(enDoc)
                    into("zh") {
                        from(zhDoc)
                    }
                }
                artifact(documentationJar)
                pom {
                    name.set(project.name)
                    description.set("IQuji ${project.name} Kotlin Multiplatform library for Android and iOS")
                    url.set(sourceRepository)
                    developers {
                        developer {
                            id.set("iquji")
                            name.set("IQuji Community")
                            organization.set("IQuji Community")
                            organizationUrl.set(sourceRepository)
                            email.set("community@iqu.lol")
                        }
                    }
                    scm {
                        connection.set("scm:git:$sourceRepository.git")
                        developerConnection.set("scm:git:$sourceRepository.git")
                        url.set(sourceRepository)
                    }
                    licenses {
                        license {
                            name.set("LGPL-3.0-or-later")
                            url.set("https://www.gnu.org/licenses/lgpl-3.0.html")
                        }
                    }
                }
            }
            repositories.maven {
                name = "LocalVerification"
                val directory = providers.gradleProperty("verificationRepository").orElse("maven-repository")
                url = rootProject.layout.buildDirectory.dir(directory).get().asFile.toURI()
            }
        }
        if (requireSigning.get() || signingKey.isPresent) {
            check(signingKey.isPresent) { "SIGNING_KEY is required for a signed release" }
            apply(plugin = "signing")
            extensions.configure<SigningExtension> {
                useInMemoryPgpKeys(signingKey.get(), signingPassword.orElse("").get())
                sign(extensions.getByType<PublishingExtension>().publications)
            }
        }
    }
}
