#!/usr/bin/env kotlin

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

// --- CONFIGURAÇÃO ---
val currentPackage = "com.exemplo.template"
val currentName = "TemplateProject"

// --- ENTRADA DE DADOS ---
val args = args
val newPackage = if (args.isNotEmpty()) args[0] else prompt("Novo pacote (ex: br.com.app): ")
val newName = if (args.size > 1) args[1] else prompt("Novo nome do projeto (ex: MeuApp): ")

if (newPackage.isNullOrBlank() || newName.isNullOrBlank()) {
    println("❌ Cancelado: Dados inválidos.")
    System.exit(1)
}

println("\n🚀 Iniciando: $currentPackage -> $newPackage | $currentName -> $newName")

val rootDir = File(".")
// Adicionado "build" e "generated" para evitar mover arquivos compilados
val ignoreDirs = setOf(".git", ".idea", ".gradle", "build", "app/build", "generated")
// Adicionado "java", "gradle", "pro"
val extensionsToProcess = setOf("kt", "kts", "java", "xml", "properties", "swift", "json", "yaml", "gradle", "pro")

val oldPathParams = currentPackage.replace('.', File.separatorChar)
val newPathParams = newPackage!!.replace('.', File.separatorChar)

// 1. Substituição de TEXTO
println("\n📝 [1/3] Substituindo referências de texto...")
var textFilesChanged = 0

rootDir.walk().forEach { file ->
    if (shouldSkip(file, ignoreDirs)) return@forEach

    if (file.isFile && (file.extension in extensionsToProcess || file.name == "Podfile" || file.name == "AndroidManifest.xml")) {
        val originalContent = file.readText()
        var newContent = originalContent

        // Substitui o pacote (ex: com.old -> com.new)
        if (originalContent.contains(currentPackage)) {
            newContent = newContent.replace(currentPackage, newPackage)
        }
        // Substitui caminhos de pacote em strings (ex: com/old -> com/new) - útil para JNI ou configs
        if (originalContent.contains(oldPathParams)) {
            newContent = newContent.replace(oldPathParams, newPathParams)
        }
        // Substitui o nome do projeto
        if (originalContent.contains(currentName)) {
            newContent = newContent.replace(currentName, newName)
        }

        if (originalContent != newContent) {
            file.writeText(newContent)
            textFilesChanged++
            // println("    Alterado: ${file.path}") // Descomente para log detalhado
        }
    }
}
println("    ✅ Texto alterado em $textFilesChanged arquivos.")

// 2. Movimentação de ARQUIVOS (Refatoração Física)
println("\n📂 [2/3] Realocando arquivos de código...")
var filesMoved = 0

rootDir.walk().forEach { file ->
    if (shouldSkip(file, ignoreDirs)) return@forEach

    // Só processamos arquivos que estão dentro de uma estrutura de diretórios que bate com o pacote antigo
    // Ex: .../src/main/kotlin/com/exemplo/template/MainActivity.kt
    if (file.isFile && file.absolutePath.contains(oldPathParams)) {

        // Estratégia: Pegar o caminho absoluto, substituir a parte do pacote antigo pelo novo
        // Isso preserva subpastas (ex: .../utils/Helper.kt) automaticamente
        val newAbsolutePath = file.absolutePath.replace(oldPathParams, newPathParams)
        val targetFile = File(newAbsolutePath)

        if (file.absolutePath != targetFile.absolutePath) {
            targetFile.parentFile.mkdirs() // Cria os diretórios novos (br/com/app...)

            try {
                Files.move(file.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING)
                filesMoved++
            } catch (e: Exception) {
                println("    ❌ Erro ao mover ${file.name}: ${e.message}")
            }
        }
    }
}
println("    ✅ $filesMoved arquivos movidos para a nova estrutura de pacotes.")

// 3. Limpeza
println("\n🧹 [3/3] Limpando diretórios vazios antigos...")
cleanEmptyDirs(rootDir, ignoreDirs)

println("\n✨ Concluído com sucesso! Próximos passos:")
println("1. Abra o Android Studio/IntelliJ.")
println("2. File -> Invalidate Caches / Restart.")
println("3. Re-sincronize o Gradle.")
println("4. Verifique o AndroidManifest.xml manualmente se houver erros.")

// --- FUNÇÕES AUXILIARES ---

fun shouldSkip(file: File, ignoreList: Set<String>): Boolean {
    // Verifica se qualquer parte do caminho está na lista de ignorados
    return file.absolutePath.split(File.separator).any { it in ignoreList }
}

fun cleanEmptyDirs(dir: File, ignoreList: Set<String>) {
    if (shouldSkip(dir, ignoreList)) return

    if (dir.isDirectory) {
        // Processa filhos primeiro (bottom-up logic via recursão)
        dir.listFiles()?.forEach { child -> cleanEmptyDirs(child, ignoreList) }

        // Se após processar filhos a pasta estiver vazia (e não for a raiz do projeto), deleta
        if (dir.listFiles()?.isEmpty() == true && dir != File(".")) {
            dir.delete()
            // println("    Deletado: ${dir.path}")
        }
    }
}

fun prompt(message: String): String? {
    print(message)
    return readLine()
}