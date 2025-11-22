package com.localllm.myapplication.service.sohb

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.localllm.myapplication.data.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.*

data class SOHBUpdateProgress(
    val currentStep: Int,
    val totalSteps: Int,
    val stepDescription: String,
    val percentComplete: Int
)

typealias UpdateProgressListener = (SOHBUpdateProgress) -> Unit

class SOHBUpdateService(
    private val context: Context,
    private val sohbContentDao: SOHBContentDao,
    private val sohbEditionDao: SOHBEditionDao
) {
    private val TAG = "SOHBUpdateService"
    private val SOHB_DIR = File(context.filesDir, "sohb_data")
    private var progressListener: UpdateProgressListener? = null

    init {
        if (!SOHB_DIR.exists()) {
            SOHB_DIR.mkdirs()
        }
    }

    fun setProgressListener(listener: UpdateProgressListener) {
        progressListener = listener
    }

    suspend fun uploadNewEdition(
        editionNumber: Int,
        versionName: String,
        sohbJsonFile: File
    ): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            reportProgress(0, 5, "Validating SOHB file...")

            if (!sohbJsonFile.exists()) {
                Log.e(TAG, "SOHB file does not exist")
                return@withContext false
            }

            reportProgress(1, 5, "Parsing SOHB content...")
            val sohbData = parseSohbFile(sohbJsonFile)
            if (sohbData.isEmpty()) {
                Log.e(TAG, "Failed to parse SOHB data")
                return@withContext false
            }

            reportProgress(2, 5, "Creating edition record...")
            val editionId = UUID.randomUUID().toString()
            val edition = SOHBEditionEntity(
                id = editionId,
                editionNumber = editionNumber,
                versionName = versionName,
                releaseDate = System.currentTimeMillis(),
                totalPages = calculateTotalPages(sohbData),
                totalSections = sohbData.size,
                fileSize = sohbJsonFile.length(),
                isActive = true
            )

            sohbEditionDao.insertEdition(edition)

            reportProgress(3, 5, "Deactivating previous editions...")
            val previousEditions = sohbEditionDao.getAllEditions()
                .filter { it.editionNumber < editionNumber && it.isActive }
            previousEditions.forEach {
                sohbEditionDao.updateEdition(it.copy(isActive = false))
            }

            reportProgress(4, 5, "Indexing SOHB content...")
            val contentEntities = convertToSOHBContentEntities(sohbData, editionNumber)
            sohbContentDao.insertAllContent(contentEntities)

            reportProgress(5, 5, "SOHB update completed successfully")

            Log.d(TAG, "Successfully uploaded SOHB edition $editionNumber with ${contentEntities.size} content items")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading SOHB edition", e)
            false
        }
    }

    private fun parseSohbFile(file: File): List<SOHBItem> {
        return try {
            val content = file.readText()
            val gson = Gson()
            val sohbList = gson.fromJson(content, Array<SOHBItem>::class.java)
            sohbList.toList()
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing SOHB JSON file", e)
            emptyList()
        }
    }

    private fun convertToSOHBContentEntities(
        sohbData: List<SOHBItem>,
        editionNumber: Int
    ): List<SOHBContentEntity> {
        return sohbData.map { item ->
            SOHBContentEntity(
                id = UUID.randomUUID().toString(),
                edition = editionNumber,
                chapter = item.chapter,
                section = item.section,
                pageNumber = item.pageNumber,
                title = item.title,
                content = item.content,
                tags = Gson().toJson(item.tags),
                keywords = Gson().toJson(item.keywords),
                isIndexed = true
            )
        }
    }

    private fun calculateTotalPages(sohbData: List<SOHBItem>): Int {
        return sohbData.maxOfOrNull { it.pageNumber } ?: 0
    }

    suspend fun getEditionStats(editionNumber: Int): Map<String, Any>? = withContext(Dispatchers.IO) {
        return@withContext try {
            val edition = sohbEditionDao.getEditionByNumber(editionNumber) ?: return@withContext null
            val contentCount = sohbContentDao.getContentCountByEdition(editionNumber)

            mapOf(
                "editionNumber" to edition.editionNumber,
                "versionName" to edition.versionName,
                "releaseDate" to edition.releaseDate,
                "totalPages" to edition.totalPages,
                "totalSections" to edition.totalSections,
                "contentItems" to contentCount,
                "fileSize" to edition.fileSize,
                "isActive" to edition.isActive
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error getting edition stats", e)
            null
        }
    }

    suspend fun deleteEdition(editionNumber: Int): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            reportProgress(0, 2, "Removing content...")
            sohbContentDao.deleteContentByEdition(editionNumber)

            reportProgress(1, 2, "Removing edition record...")
            sohbEditionDao.deleteEditionByNumber(editionNumber)

            Log.d(TAG, "Successfully deleted SOHB edition $editionNumber")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error deleting SOHB edition", e)
            false
        }
    }

    suspend fun getAllEditions(): List<SOHBEditionEntity> = withContext(Dispatchers.IO) {
        return@withContext try {
            sohbEditionDao.getAllEditions()
        } catch (e: Exception) {
            Log.e(TAG, "Error getting all editions", e)
            emptyList()
        }
    }

    private fun reportProgress(current: Int, total: Int, description: String) {
        val progress = SOHBUpdateProgress(
            currentStep = current,
            totalSteps = total,
            stepDescription = description,
            percentComplete = if (total > 0) (current * 100) / total else 0
        )
        progressListener?.invoke(progress)
    }
}

// Data class for SOHB file structure
data class SOHBItem(
    val chapter: String,
    val section: String,
    val pageNumber: Int,
    val title: String,
    val content: String,
    val tags: List<String> = emptyList(),
    val keywords: List<String> = emptyList()
)
