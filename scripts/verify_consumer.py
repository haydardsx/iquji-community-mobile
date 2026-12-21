"""在独立工程中解析全部公开坐标，并编译 Android 与链接 iOS。"""
import argparse
import json
from pathlib import Path
import subprocess
import tempfile
import tomllib


def verify(root, repository, version):
    versions = tomllib.loads((root / "gradle/libs.versions.toml").read_text())["versions"]
    modules = (root / "gradle/public-modules.txt").read_text().splitlines()
    group = "com.iquji.mobile.community.component"
    source = Path(repository).resolve().as_uri() if repository else "https://repo.maven.apache.org/maven2"
    with tempfile.TemporaryDirectory(prefix="mobile-consumer-") as directory:
        consumer = Path(directory)
        consumer.joinpath("gradle.properties").write_text(
            "org.gradle.jvmargs=-Xmx8g -Dfile.encoding=UTF-8\norg.gradle.workers.max=2\n"
        )
        consumer.joinpath("settings.gradle.kts").write_text('''
pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
dependencyResolutionManagement {
    repositories {
        exclusiveContent {
            forRepository { maven { url = uri(SOURCE) } }
            filter { includeGroup("com.iquji.mobile.community.component") }
        }
        google(); mavenCentral()
    }
}
rootProject.name = "public-consumer"
'''.replace("SOURCE", json.dumps(source)))
        dependencies = "\n".join(f'implementation("{group}:{module}:{version}")' for module in modules)
        consumer.joinpath("build.gradle.kts").write_text(f'''
plugins {{
    kotlin("multiplatform") version "{versions['kotlin']}"
    id("com.android.kotlin.multiplatform.library") version "{versions['agp']}"
    id("org.jetbrains.kotlin.plugin.compose") version "{versions['kotlin']}"
}}
kotlin {{
    android {{
        namespace = "org.example.mobile.consumer"
        compileSdk = {versions['android-compileSdk']}
        minSdk = {versions['android-minSdk']}
    }}
    listOf(iosArm64(), iosSimulatorArm64()).forEach {{ target ->
        target.binaries.framework {{ baseName = "Consumer"; isStatic = true }}
    }}
    sourceSets.commonMain.dependencies {{ {dependencies} }}
}}
''')
        source_path = consumer / "src/commonMain/kotlin/Consumer.kt"
        source_path.parent.mkdir(parents=True)
        source_path.write_text('''
package org.example.mobile.consumer
import androidx.compose.runtime.Composable
import com.iquji.mobile.community.component.shape.ShapeDefaults
import com.iquji.mobile.community.component.blur.ModalBlurCoordinator
import com.iquji.mobile.community.component.glass.GlassDefaults
import com.iquji.mobile.community.component.theme.IqujiThemePreset
import com.iquji.mobile.community.component.theme.SpacingDefaults
import com.iquji.mobile.community.component.theme.ThemeColorDefaults
import com.iquji.mobile.community.component.theme.ThemeConfig
import com.iquji.mobile.community.component.core.fractionToPercent
import com.iquji.mobile.community.component.ui.IqujiFieldDefaults
import com.iquji.mobile.community.component.ui.IqujiTheme
import com.iquji.mobile.community.component.ui.IqujiThemeTokens
fun inspectPublicApi(): List<Any> = listOf(
    ShapeDefaults, ModalBlurCoordinator(), GlassDefaults, SpacingDefaults,
    fractionToPercent(0.5f), IqujiFieldDefaults,
    IqujiThemePreset.entries.map { ThemeColorDefaults.forPreset(it, false).actionPrimary },
)

@Composable
fun previewTheme(id: String?, dark: Boolean) {
    val config = ThemeConfig(preset = IqujiThemePreset.fromId(id))
    IqujiTheme(darkTheme = dark, config = config) {
        check(IqujiThemeTokens.style.preset == config.preset)
        check(IqujiThemeTokens.colors.isDark == dark)
    }
}
''')
        subprocess.run([str(root / "gradlew"), "-p", directory, "--no-daemon", "--console=plain",
                        "assembleAndroidMain", "linkReleaseFrameworkIosArm64", "linkReleaseFrameworkIosSimulatorArm64"], check=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--root", type=Path, default=Path.cwd())
    parser.add_argument("--repository", help="Omit to resolve exclusively from Maven Central")
    parser.add_argument("--version")
    args = parser.parse_args()
    root = args.root.resolve()
    version = args.version or tomllib.loads((root / "gradle/libs.versions.toml").read_text())["versions"]["mobile"]
    verify(root, args.repository, version)
