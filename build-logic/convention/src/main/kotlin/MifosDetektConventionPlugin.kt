
import org.gradle.api.Plugin
import org.gradle.api.Project
import com.metagridrpt.savmoney.configureDetekt
import com.metagridrpt.savmoney.detektGradle

class MifosDetektConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            applyPlugins()

            detektGradle {
                configureDetekt(this)
            }
        }
    }

    private fun Project.applyPlugins() {
        pluginManager.apply {
            apply("io.gitlab.arturbosch.detekt")
        }
    }
}