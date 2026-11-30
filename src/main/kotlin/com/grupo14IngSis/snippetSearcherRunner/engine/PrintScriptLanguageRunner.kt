package com.grupo14IngSis.snippetSearcherRunner.engine

import com.grupo14IngSis.snippetSearcherRunner.plugins.AnalyzerPlugin
import com.grupo14IngSis.snippetSearcherRunner.plugins.FormattingPlugin
import com.grupo14IngSis.snippetSearcherRunner.plugins.LintReport
import com.grupo14IngSis.snippetSearcherRunner.plugins.ValidationPlugin
import com.grupo14IngSis.snippetSearcherRunner.service.inputprovider.ExecutionInputProvider
import org.springframework.stereotype.Component
import runner.src.main.kotlin.Runner
import java.io.File

@Component
class PrintScriptLanguageRunner(
    private val validationPlugin: ValidationPlugin,
    private val formattingPlugin: FormattingPlugin,
    private val analyzerPlugin: AnalyzerPlugin,
) : LanguageRunner {
    override val language: String = "printscript"
    override val fileExtension: String = "ps"

    override fun validate(
        code: String,
        version: String,
        env: Map<String, String>,
    ): String? {
        val result = validationPlugin.run(code, mapOf("version" to version)) as String
        val hasError = VALIDATION_ERRORS.any { result.contains(it, ignoreCase = true) }
        return if (hasError) result else null
    }

    override fun format(
        code: String,
        rules: Map<String, Any>,
        version: String,
    ): String = formattingPlugin.run(code, rules + ("version" to version)) as String

    override fun lint(
        code: String,
        rules: Map<String, Any>,
        version: String,
    ): LintReport = analyzerPlugin.lint(code, rules + ("version" to version))

    // El intérprete de PrintScript lee el código de un archivo: se escribe en uno temporal y se borra al terminar
    override fun execute(
        code: String,
        version: String,
        input: ExecutionInputProvider,
        print: (String) -> Unit,
    ) {
        val tempFile = File.createTempFile("snippet", ".$fileExtension")
        try {
            tempFile.writeText(code)
            Runner().executionCommand(
                listOf(tempFile.absolutePath, version),
                input,
                printer = { output -> print(output.toString()) },
            )
        } finally {
            tempFile.delete()
        }
    }

    companion object {
        private val VALIDATION_ERRORS = listOf("ERROR", "Exception", "Syntax error", "Parsing error")
    }
}
