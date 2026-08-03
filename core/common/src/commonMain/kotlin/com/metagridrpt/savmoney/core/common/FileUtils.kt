package com.metagridrpt.savmoney.core.common

import co.touchlab.kermit.Logger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface FileUtils {
    suspend fun writeInputStreamDataToFile(inputStream: ByteArray, filePath: String): Boolean

    companion object {
        val logger = Logger.withTag("FileUtils")
    }
}

expect fun createPlatformFileUtils(): FileUtils

class CommonFileUtils : FileUtils {
    override suspend fun writeInputStreamDataToFile(
        inputStream: ByteArray,
        filePath: String,
    ): Boolean =
        withContext(Dispatchers.Default) {
            try {
                true
            } catch (e: Exception) {
                FileUtils.logger.e { "Error writing file: ${e.message}" }
                false
            }
        }
}
