import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask

/**
 * `checkDesignTokens`: finds text and color values written by hand instead of taken from
 * `:core:designsystem`'s tokens - a raw `14.sp`, `Color(0xFF...)` or `FontWeight.Bold` in a screen.
 * Registered on every Compose module except `:core:designsystem` itself, the one place those values
 * may live. Raw `dp` values are allowed: screens use `AppSpacing` and the other size tokens where
 * one fits, and a plain `dp` where the design needs its own size.
 *
 * Fails the build on a finding, and runs as part of `check` (so `./gradlew build` too).
 * `-PdesignTokens.strict=false` turns it into a warning, for a work-in-progress branch. A line that
 * genuinely needs a one-off value (an illustration's size, a chart's colors) opts out with a
 * trailing `// design-token-ok` comment saying why.
 */
@UntrackedTask(because = "A verification with no outputs; it should report every time it runs.")
abstract class DesignTokenCheckTask : DefaultTask() {

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sources: ConfigurableFileCollection

    @get:Input
    abstract val strict: Property<Boolean>

    @get:Input
    abstract val modulePath: Property<String>

    @TaskAction
    fun check() {
        val findings = sources.files.filter { it.extension == "kt" }.sortedBy { it.path }.flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                if (OPT_OUT in line) return@mapIndexedNotNull null
                val code = line.substringBefore("//")
                val rule = RULES.firstOrNull { it.pattern.containsMatchIn(code) } ?: return@mapIndexedNotNull null
                "${file.path}:${index + 1}: ${rule.message}\n    ${line.trim()}"
            }
        }
        if (findings.isEmpty()) return

        val report = "${findings.size} hand-written design value(s) in ${modulePath.get()}:\n" +
            findings.joinToString("\n")
        if (strict.get()) throw GradleException(report) else logger.warn(report)
    }

    private class Rule(val pattern: Regex, val message: String)

    private companion object {
        const val OPT_OUT = "design-token-ok"
        val RULES = listOf(
            Rule(Regex("""\b\d+(\.\d+)?\.sp\b"""), "use an AppTextStyle instead of a raw sp."),
            Rule(Regex("""\bFontWeight\."""), "use an AppTextStyle that has the weight (e.g. BodyBold) instead of a FontWeight."),
            Rule(Regex("""\bColor\(\s*0x"""), "use an AppColors color instead of a raw color value."),
        )
    }
}

/** Registers [DesignTokenCheckTask] as `checkDesignTokens` on a Compose module. */
internal fun Project.registerDesignTokenCheck() {
    if (path == ":core:designsystem") return
    val checkDesignTokens = tasks.register("checkDesignTokens", DesignTokenCheckTask::class.java) {
        group = "verification"
        description = "Reports hand-written sp, colors and font weights that should be design tokens."
        sources.from(fileTree("src/main") { include("**/*.kt") })
        strict.set(providers.gradleProperty("designTokens.strict").map { it.toBoolean() }.orElse(true))
        modulePath.set(path)
    }
    // "check" comes from the Android plugin, which every caller applies before this.
    tasks.named("check") { dependsOn(checkDesignTokens) }
}
