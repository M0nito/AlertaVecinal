package com.itvo.alertavecinal.architecture

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Verifica automáticamente la regla de dependencia de Clean Architecture:
 * la capa domain solo puede usar Kotlin puro (sin Android ni SDKs externos).
 */
class DomainPurityTest {

    /** Únicos paquetes que domain tiene permitido importar. */
    private val allowedImportPrefixes = listOf(
        "kotlin.",
        "kotlinx.coroutines.",
        "com.itvo.alertavecinal.domain."
    )

    /** Paquetes prohibidos aunque se escriban con nombre completo (sin import). */
    private val forbiddenReferences = listOf(
        "android.",
        "androidx.",
        "com.google.",
        "javax.",
        "dagger.",
        "com.itvo.alertavecinal.data.",
        "com.itvo.alertavecinal.presentation.",
        "com.itvo.alertavecinal.di."
    )

    @Test
    fun `la carpeta domain existe y contiene archivos Kotlin`() {
        val files = domainKotlinFiles()
        assertTrue("No se encontraron archivos .kt en domain", files.isNotEmpty())
    }

    @Test
    fun `domain solo importa Kotlin puro`() {
        val violations = domainKotlinFiles().flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                val trimmed = line.trim()
                if (!trimmed.startsWith("import ")) return@mapIndexedNotNull null

                val imported = trimmed.removePrefix("import ").substringBefore(" as ").trim()
                val isAllowed = allowedImportPrefixes.any { imported.startsWith(it) }

                if (isAllowed) null else "${file.name}:${index + 1} -> $imported"
            }
        }

        assertTrue(
            "Importaciones prohibidas en domain:\n" + violations.joinToString("\n"),
            violations.isEmpty()
        )
    }

    @Test
    fun `domain no usa referencias completas a paquetes prohibidos`() {
        val violations = domainKotlinFiles().flatMap { file ->
            file.readLines().mapIndexedNotNull { index, line ->
                val code = line.trim()
                val isCommentOrHeader = code.startsWith("//") || code.startsWith("*") ||
                        code.startsWith("/*") || code.startsWith("import ") || code.startsWith("package ")
                if (isCommentOrHeader) return@mapIndexedNotNull null

                val found = forbiddenReferences.firstOrNull { code.contains(it) }
                if (found == null) null else "${file.name}:${index + 1} -> usa '$found'"
            }
        }

        assertTrue(
            "Referencias prohibidas en domain:\n" + violations.joinToString("\n"),
            violations.isEmpty()
        )
    }

    /** Busca la carpeta domain sin importar desde dónde se ejecute la prueba. */
    private fun domainKotlinFiles(): List<File> {
        val candidates = listOf(
            "src/main/java/com/itvo/alertavecinal/domain",
            "app/src/main/java/com/itvo/alertavecinal/domain",
            "src/main/kotlin/com/itvo/alertavecinal/domain",
            "app/src/main/kotlin/com/itvo/alertavecinal/domain"
        )
        val domainDir = candidates.map(::File).firstOrNull { it.isDirectory }
            ?: error("No se encontró la carpeta domain. Directorio actual: ${File("").absolutePath}")

        return domainDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .toList()
    }
}