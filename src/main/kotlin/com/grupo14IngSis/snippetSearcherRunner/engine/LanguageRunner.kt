package com.grupo14IngSis.snippetSearcherRunner.engine

import com.grupo14IngSis.snippetSearcherRunner.plugins.LintReport
import com.grupo14IngSis.snippetSearcherRunner.service.inputprovider.ExecutionInputProvider

interface LanguageRunner {
    val language: String
    val fileExtension: String

    fun validate(
        code: String,
        version: String,
        env: Map<String, String> = emptyMap(),
    ): String?

    fun format(
        code: String,
        rules: Map<String, Any>,
        version: String,
    ): String

    fun lint(
        code: String,
        rules: Map<String, Any>,
        version: String,
    ): LintReport

    /**
     * Ejecuta el código en el hilo actual. Los `readInput`/`readEnv` del snippet se resuelven con [input] y
     * cada línea impresa se manda a [print]. Lo usan la ejecución interactiva y los tests.
     */
    fun execute(
        code: String,
        version: String,
        input: ExecutionInputProvider,
        print: (String) -> Unit,
    )
}
