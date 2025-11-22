package com.localllm.myapplication.service.sohb

import android.util.Log
import com.localllm.myapplication.data.database.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*

data class SOHBQueryResult(
    val queryId: String,
    val responseText: String,
    val sourcePage: Int? = null,
    val sourceChapter: String? = null,
    val isFromExternalSource: Boolean = false,
    val externalSourceNote: String? = null,
    val confidence: Float = 1.0f,
    val relatedContent: List<SOHBContentEntity> = emptyList()
)

class SOHBQueryEngine(
    private val sohbContentDao: SOHBContentDao,
    private val sohbQueryDao: SOHBQueryDao,
    private val sohbEditionDao: SOHBEditionDao
) {
    private val TAG = "SOHBQueryEngine"

    suspend fun querySOHB(
        userId: String,
        queryText: String
    ): SOHBQueryResult = withContext(Dispatchers.IO) {
        try {
            val queryId = UUID.randomUUID().toString()

            // Try to find content in SOHB
            val searchResults = searchSOHBContent(queryText)

            return@withContext if (searchResults.isNotEmpty()) {
                // Found SOHB content
                val bestMatch = searchResults.first()
                val response = SOHBQueryResult(
                    queryId = queryId,
                    responseText = bestMatch.content,
                    sourcePage = bestMatch.pageNumber,
                    sourceChapter = bestMatch.chapter,
                    isFromExternalSource = false,
                    externalSourceNote = null,
                    confidence = calculateConfidence(queryText, bestMatch),
                    relatedContent = searchResults.take(3)
                )

                // Save to database
                sohbQueryDao.insertQuery(
                    SOHBQueryEntity(
                        queryId = queryId,
                        userId = userId,
                        queryText = queryText,
                        sourceType = "SOHB",
                        responseText = response.responseText,
                        sourcePage = response.sourcePage,
                        sourceChapter = response.sourceChapter,
                        isFromExternalSource = false,
                        confidence = response.confidence
                    )
                )

                response
            } else {
                // No SOHB content found - prepare for external source fallback
                SOHBQueryResult(
                    queryId = queryId,
                    responseText = "",
                    isFromExternalSource = true,
                    externalSourceNote = "Note: This answer is based on an external source, not the official SOHB.",
                    confidence = 0.0f,
                    relatedContent = emptyList()
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error querying SOHB", e)
            SOHBQueryResult(
                queryId = UUID.randomUUID().toString(),
                responseText = "Error processing query: ${e.message}",
                isFromExternalSource = false
            )
        }
    }

    private suspend fun searchSOHBContent(query: String): List<SOHBContentEntity> {
        return withContext(Dispatchers.IO) {
            try {
                // Get the latest active edition
                val latestEdition = sohbEditionDao.getLatestActiveEdition() ?: return@withContext emptyList()

                // Search in content
                val searchResults = sohbContentDao.searchContent(query)

                // Filter by active edition and sort by relevance
                return@withContext searchResults
                    .filter { it.edition == latestEdition.editionNumber }
                    .sortedByDescending { calculateRelevance(query, it) }
            } catch (e: Exception) {
                Log.e(TAG, "Error searching SOHB content", e)
                emptyList()
            }
        }
    }

    private fun calculateRelevance(query: String, content: SOHBContentEntity): Float {
        var score = 0f
        val lowerQuery = query.lowercase()
        val lowerContent = content.content.lowercase()
        val lowerTitle = content.title.lowercase()

        // Exact matches get higher score
        if (lowerTitle.contains(lowerQuery)) score += 10f
        if (lowerContent.startsWith(lowerQuery)) score += 5f

        // Word matches
        val queryWords = lowerQuery.split(" ")
        queryWords.forEach { word ->
            if (word.length > 2) {
                if (lowerTitle.contains(word)) score += 3f
                if (lowerContent.contains(word)) score += 1f
            }
        }

        return score
    }

    private fun calculateConfidence(query: String, content: SOHBContentEntity): Float {
        val relevance = calculateRelevance(query, content)
        // Normalize relevance to 0.0-1.0 range
        return minOf(1.0f, relevance / 10f)
    }

    suspend fun getQueryHistory(userId: String, limit: Int = 100): List<SOHBQueryEntity> {
        return withContext(Dispatchers.IO) {
            try {
                sohbQueryDao.getUserQueries(userId, limit)
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching query history", e)
                emptyList()
            }
        }
    }

    suspend fun getRecentQueries(limit: Int = 50): List<SOHBQueryEntity> {
        return withContext(Dispatchers.IO) {
            try {
                sohbQueryDao.getRecentQueries(limit)
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching recent queries", e)
                emptyList()
            }
        }
    }

    suspend fun getContentStats(): Map<String, Any> {
        return withContext(Dispatchers.IO) {
            try {
                val editions = sohbEditionDao.getAllEditions()
                val activeEdition = sohbEditionDao.getLatestActiveEdition()
                val totalQueries = sohbQueryDao.getRecentQueries(Int.MAX_VALUE).size
                val externalQueries = sohbQueryDao.getExternalSourceQueryCount()

                mapOf(
                    "totalEditions" to editions.size,
                    "activeEdition" to (activeEdition?.editionNumber ?: 0),
                    "totalQueries" to totalQueries,
                    "externalSourceQueries" to externalQueries,
                    "sohbSourceQueries" to (totalQueries - externalQueries)
                )
            } catch (e: Exception) {
                Log.e(TAG, "Error getting content stats", e)
                emptyMap()
            }
        }
    }
}
