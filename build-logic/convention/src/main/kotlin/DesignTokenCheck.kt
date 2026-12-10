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
 * `checkDesignTokens`: finds UI values written by hand instead of taken from `:core:designsystem`'s
 * tokens - a raw `16.dp`, `14.sp`, `Color(0xFF...)` or `FontWeight.Bold` in a screen. Registered on
 * every Compose module except `:core:designsystem` itself, the one place those values may live.
 *
 * Reports only, for now: the screens still use the old tokens. Run with
 * `-PdesignTokens.strict=true` to fail the build on a finding instead; once every screen is moved
 * over, that becomes the default. A line that genuinely needs a one-off value (an image's fixed
 * height, say) opts out with a trailing `// design-token-ok` comment.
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
            Rule(Regex("""\b\d+(\.\d+)?\.dp\b"""), "use AppSpacingNew, AppRadius, AppIconSize, AppBorderWidth or AppSize instead of a raw dp."),
            Rule(Regex("""\b\d+(\.\d+)?\.sp\b"""), "use an AppTextStyleNew instead of a raw sp."),
            Rule(Regex("""\bFontWeight\."""), "use an AppTextStyleNew that has the weight (e.g. BodyBold) instead of a FontWeight."),
            Rule(Regex("""\bColor\(\s*0x"""), "use an AppColorsNew color instead of a raw color value."),
        )
    }
}

/** Registers [DesignTokenCheckTask] as `checkDesignTokens` on a Compose module. */
internal fun Project.registerDesignTokenCheck() {
    if (path == ":core:designsystem") return
    tasks.register("checkDesignTokens", DesignTokenCheckTask::class.java) {
        group = "verification"
        description = "Reports hand-written dp, sp, colors and font weights that should be design tokens."
        sources.from(fileTree("src/main") { include("**/*.kt") })
        strict.set(providers.gradleProperty("designTokens.strict").map { it.toBoolean() }.orElse(false))
        modulePath.set(path)
    }
}
