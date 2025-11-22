# SOHB Digital Assistant - Integration Guide

## Overview

The SOHB Digital Assistant is now fully integrated with the query engine and database. The UI communicates with the actual SOHBQueryEngine to retrieve content from the SOHB database, with automatic fallback to external sources when needed.

## Architecture

### Component Flow

```
SOHBAssistantActivity
    ├─ obtains SOHBQueryEngine from AppContainer
    ├─ obtains ExternalSourceService from AppContainer
    └─ passes both to SOHBAssistantScreen

SOHBAssistantScreen
    ├─ sendMessage() function
    │   ├─ Adds user message to chat
    │   ├─ Calls queryEngine.querySOHB(userId, query)
    │   ├─ If result is empty, calls externalSourceService.fetchExternalAnswer()
    │   └─ Displays response with proper source attribution
    └─ MessageBubble component
        ├─ Shows source badge (SOHB or External)
        ├─ Displays confidence score
        └─ Shows chapter and page references
```

### Data Flow

1. **User Input**: User types query in TextField and presses Send
2. **Service Layer**: Query is sent to SOHBQueryEngine
3. **Database Query**:
   - `searchSOHBContent()` searches the SOHB database using full-text search
   - Results are filtered by active edition
   - Relevance scoring ranks results
4. **Response Assembly**:
   - Top result is selected
   - Confidence score is calculated
   - Query is saved to history in database
5. **Fallback Logic**:
   - If no SOHB content found, `externalSourceService.fetchExternalAnswer()` is called
   - External sources are clearly marked with disclaimer
   - Confidence is automatically lowered for external sources
6. **UI Display**: Response is shown with source attribution and confidence score

## Service Providers

### AppContainer Methods

**`provideSOHBQueryEngine(context: Context): SOHBQueryEngine`**
- Creates singleton instance of SOHBQueryEngine
- Initializes with DAOs from WorkflowDatabase
- Returns cached instance on subsequent calls

```kotlin
val queryEngine = AppContainer.provideSOHBQueryEngine(context)
```

**`provideExternalSourceService(): ExternalSourceService`**
- Creates singleton instance of ExternalSourceService
- Currently uses placeholder implementation
- Ready for integration with actual API services

```kotlin
val externalService = AppContainer.provideExternalSourceService()
```

### SOHBQueryEngine

**`querySOHB(userId: String, queryText: String): SOHBQueryResult`**

Returns:
```kotlin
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
```

**`getQueryHistory(userId: String, limit: Int = 100): List<SOHBQueryEntity>`**
- Retrieves user's query history from database
- Useful for showing past queries

**`getContentStats(): Map<String, Any>`**
- Returns statistics about SOHB content
- Includes total editions, active edition, query counts

### ExternalSourceService

**`fetchExternalAnswer(query: String): ExternalSourceResponse?`**

Returns:
```kotlin
data class ExternalSourceResponse(
    val content: String,
    val source: String,
    val disclaimer: String = "Note: This answer is based on an external source, not the official SOHB."
)
```

## Current Implementation Status

### ✅ Completed

- [x] Database schema (3 new tables: SOHBContent, SOHBQuery, SOHBEdition)
- [x] DAO layer (3 DAOs with query methods)
- [x] Query engine with relevance scoring
- [x] UI screen with chat interface
- [x] Message bubble with source attribution
- [x] AppContainer integration
- [x] Service injection in Activity
- [x] Real query integration
- [x] Build success with zero errors

### 🔄 In Progress / Ready for Next Steps

1. **Populate SOHB Database**
   - Create mechanism to upload actual SOHB content files (JSON format)
   - Parse and index SOHB handbook chapters
   - Support multiple editions
   - See: SOHBUpdateService.kt

2. **External Source API Integration**
   - Integrate with Wikipedia API
   - Integrate with Google Custom Search API
   - Add rate limiting and caching
   - See: ExternalSourceService.kt

3. **User Authentication**
   - Integrate with existing Firebase Auth
   - Track queries per authenticated user
   - Store user preferences

4. **Search Enhancement**
   - Implement fuzzy matching for typo tolerance
   - Add synonym support (e.g., "handbook" = "SOHB")
   - Semantic search using embeddings

5. **UI Enhancements**
   - Show related content links
   - Add query suggestions
   - Implement search filters by chapter
   - Add ability to view confidence scores in detail

## Testing the Integration

### 1. Build the Project
```bash
./gradlew build
```

### 2. Install the App
```bash
./gradlew installDebug
```

### 3. Run the App
- Navigate to SOHB Digital Assistant (launcher screen)
- Type a query like "SOHB", "procedure", "update"
- Currently will show mock response since database is empty

### 4. Expected Behavior

**With Empty Database:**
- Queries return "empty" result from query engine
- Falls back to external source service
- Shows "⚠ External Source" badge
- Displays fallback response message

**Once Database is Populated:**
- Queries matching SOHB content show relevant results
- Shows "✓ From SOHB" badge
- Displays chapter and page references
- Shows calculated confidence score (0-100%)

## Next Priority Tasks

### High Priority

1. **Populate Initial SOHB Content**
   ```kotlin
   // Example: Create a sample SOHB edition in database
   val sohbEdition = SOHBEditionEntity(
       editionNumber = 1,
       versionName = "SOHB Edition 1.0",
       releaseDate = "2024-01-01"
   )
   db.sohbEditionDao().insertEdition(sohbEdition)

   // Add some sample content
   val content = SOHBContentEntity(
       id = 1,
       edition = 1,
       chapter = "Chapter 1: Introduction",
       section = "What is SOHB?",
       pageNumber = 1,
       title = "Standard Operating Handbook",
       content = "The SOHB is a comprehensive...",
       keywords = "sohb handbook procedure"
   )
   db.sohbContentDao().insertContent(content)
   ```

2. **Create SOHB Upload UI**
   - Admin screen to upload new SOHB editions
   - File picker for JSON/PDF
   - Progress indicator during upload
   - Success/error notifications

3. **Test with Real Queries**
   - Verify relevance scoring works
   - Test with multiple matches
   - Verify confidence calculation

### Medium Priority

4. **Analytics Dashboard**
   - Show popular queries
   - Track response times
   - Monitor external source usage

5. **Improve Search**
   - Add fuzzy matching
   - Add synonym mapping
   - Add stop word filtering

### Low Priority

6. **Performance Optimization**
   - Cache frequently asked questions
   - Implement query request debouncing
   - Add search result pagination

## File References

Key files modified/created:

- **app/src/main/java/com/localllm/myapplication/di/AppContainer.kt:192-209**
  - SOHB service providers

- **app/src/main/java/com/localllm/myapplication/ui/SOHBAssistantActivity.kt:14-27**
  - Service injection

- **app/src/main/java/com/localllm/myapplication/ui/screen/SOHBAssistantScreen.kt:44-46, 388-462**
  - Screen parameters and sendMessage implementation

- **app/src/main/java/com/localllm/myapplication/service/sohb/SOHBQueryEngine.kt:27-86**
  - Main querySOHB method

- **app/src/main/java/com/localllm/myapplication/data/database/WorkflowDatabase.kt:30-32, 38-50**
  - DAO access methods and database initialization

## Error Handling

The integration includes robust error handling:

1. **Null Service Checks**: If services are null, falls back to mock responses
2. **Exception Catching**: All database operations wrapped in try-catch
3. **Graceful Degradation**: Missing SOHB content falls back to external sources
4. **User-Friendly Messages**: Error messages displayed in chat instead of crashes

## Configuration

No additional configuration needed. The services are automatically initialized through AppContainer using application context.

## Future Enhancements

- **Voice Input**: Allow users to speak queries
- **Document Upload**: Allow users to upload documents for context-aware answers
- **Collaborative Features**: Allow marking helpful answers, flagging inaccurate ones
- **Multi-language Support**: Translate SOHB content and responses
- **Offline Mode**: Cache popular queries for offline access

## Contact & Support

For questions about the SOHB integration:
- Check SOHB_FEATURES.md for feature documentation
- Check SOHB_QUICKSTART.md for quick setup guide
- Review code comments in SOHBQueryEngine.kt
