package com.devwolf.downloader

import java.io.File

/**
 * Pastas temporárias de download (`cacheDir/jobs/<jobId>`).
 *
 * O serviço apaga a pasta no `finally` de cada job, mas se o Android encerrar o processo no meio
 * de um download a pasta fica para trás (com até centenas de MB de arquivos parciais). Este helper
 * remove as pastas de jobs que não estão mais na fila nem em execução.
 */
object JobWorkspaces {

    data class CleanupResult(val filesRemoved: Int, val bytesFreed: Long)

    fun jobsRoot(cacheDir: File): File = File(cacheDir, "jobs")

    /**
     * Apaga as pastas em [jobsRoot] cujo nome (jobId) não está ativo segundo [isJobActive].
     * Arquivos soltos na raiz também são removidos. Nunca segue links para fora da pasta.
     */
    fun cleanupOrphans(jobsRoot: File, isJobActive: (String) -> Boolean): CleanupResult {
        val entries = jobsRoot.listFiles() ?: return CleanupResult(0, 0L)
        var files = 0
        var bytes = 0L
        for (entry in entries) {
            if (entry.isDirectory && isJobActive(entry.name)) continue
            entry.walkBottomUp().forEach { f ->
                if (f.isFile) {
                    val size = f.length()
                    if (f.delete()) {
                        files++
                        bytes += size
                    }
                } else {
                    f.delete()
                }
            }
        }
        return CleanupResult(files, bytes)
    }
}
