# SOHB Database Setup Guide

## Quick Start

To test the SOHB Digital Assistant with real data, you need to populate the database with SOHB content. This guide shows how to do that.

## Option 1: Using Room Database Inspector (Recommended for Testing)

### Prerequisites
- Android Studio with the app installed and running
- Device or emulator running the app

### Steps

1. **Open Database Inspector**
   - In Android Studio: View → Tool Windows → App Inspection
   - Click the "+" button and select your running app
   - Find "Databases" section
   - Expand and select "workflow_database"

2. **Create SOHB Edition**
   - Right-click on `sohb_edition` table
   - Click "Insert"
   - Fill in:
     ```
     editionNumber: 1
     versionName: SOHB Edition 1.0
     releaseDate: 2024-11-22
     isActive: 1 (true)
     ```
   - Click Insert

3. **Add Sample Content**
   - Right-click on `sohb_content` table
   - Click "Insert" multiple times with entries like:

   **Entry 1:**
   ```
   edition: 1
   chapter: Chapter 1: Introduction
   section: What is SOHB?
   pageNumber: 1
   title: Introduction to Standard Operating Handbook
   content: The Standard Operating Handbook (SOHB) is a comprehensive guide containing...
   keywords: sohb handbook introduction overview
   tags: basic introduction welcome
   ```

   **Entry 2:**
   ```
   edition: 1
   chapter: Chapter 2: Standard Procedures
   section: Procedure Overview
   pageNumber: 15
   title: How to Follow Procedures
   content: All procedures in the SOHB follow a standard format...
   keywords: procedure how-to steps instructions
   tags: procedures operations workflow
   ```

   **Entry 3:**
   ```
   edition: 1
   chapter: Chapter 3: Quality Standards
   section: Quality Checkpoints
   pageNumber: 45
   title: Quality Assurance Checkpoints
   content: Quality checkpoints ensure consistency and reliability...
   keywords: quality assurance checkpoint standards
   tags: quality qa standards
   ```

## Option 2: Using a Setup Activity (Recommended for Development)

Create a temporary setup activity:

```kotlin
// SetupActivity.kt
class SetupActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        lifecycleScope.launch {
            setupSampleSOHB()
            startActivity(Intent(this@SetupActivity, MainActivity::class.java))
            finish()
        }
    }

    private suspend fun setupSampleSOHB() = withContext(Dispatchers.IO) {
        val db = WorkflowDatabase.getDatabase(this@SetupActivity)

        // Create edition
        val edition = SOHBEditionEntity(
            editionNumber = 1,
            versionName = "SOHB Edition 1.0",
            releaseDate = "2024-11-22",
            isActive = true
        )
        db.sohbEditionDao().insertEdition(edition)

        // Add content samples
        db.sohbContentDao().insertContent(
            SOHBContentEntity(
                edition = 1,
                chapter = "Chapter 1: Introduction",
                section = "What is SOHB?",
                pageNumber = 1,
                title = "Introduction to Standard Operating Handbook",
                content = "The Standard Operating Handbook (SOHB) is a comprehensive guide containing standardized procedures, guidelines, and best practices. It ensures consistency and quality across all operations.",
                keywords = "sohb handbook introduction overview",
                tags = "basic,introduction,welcome"
            )
        )

        db.sohbContentDao().insertContent(
            SOHBContentEntity(
                edition = 1,
                chapter = "Chapter 2: Standard Procedures",
                section = "Procedure Overview",
                pageNumber = 15,
                title = "How to Follow Procedures",
                content = "All procedures in the SOHB follow a standard format including step-by-step instructions, required resources, quality checkpoints, and expected outcomes.",
                keywords = "procedure how-to steps instructions",
                tags = "procedures,operations,workflow"
            )
        )

        db.sohbContentDao().insertContent(
            SOHBContentEntity(
                edition = 1,
                chapter = "Chapter 3: Quality Standards",
                section = "Quality Checkpoints",
                pageNumber = 45,
                title = "Quality Assurance Checkpoints",
                content = "Quality checkpoints ensure consistency and reliability in all operations. Regular audits and compliance reviews are essential.",
                keywords = "quality assurance checkpoint standards",
                tags = "quality,qa,standards"
            )
        )
    }
}
```

Register in AndroidManifest.xml:
```xml
<activity
    android:name=".ui.SetupActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

After running, remove from manifest or make it conditional based on database status.

## Option 3: Programmatic Setup with SOHB Utilities

Create a helper class:

```kotlin
// SOHBDatabaseSetup.kt
object SOHBDatabaseSetup {

    suspend fun initializeDefaultContent(context: Context) = withContext(Dispatchers.IO) {
        val db = WorkflowDatabase.getDatabase(context)

        // Check if content already exists
        val existingContent = db.sohbEditionDao().getAllEditions()
        if (existingContent.isNotEmpty()) {
            Log.d("SOHBSetup", "Database already initialized")
            return@withContext
        }

        Log.d("SOHBSetup", "Initializing SOHB content...")

        // Create edition
        val edition = SOHBEditionEntity(
            editionNumber = 1,
            versionName = "SOHB Edition 1.0",
            releaseDate = "2024-11-22",
            isActive = true
        )
        db.sohbEditionDao().insertEdition(edition)

        // Insert sample content
        val contentList = listOf(
            SOHBContentEntity(
                edition = 1,
                chapter = "Chapter 1: Introduction",
                section = "What is SOHB?",
                pageNumber = 1,
                title = "Introduction to Standard Operating Handbook",
                content = "The Standard Operating Handbook (SOHB) is a comprehensive guide...",
                keywords = "sohb handbook introduction",
                tags = "basic,introduction"
            ),
            // Add more entries...
        )

        contentList.forEach { content ->
            db.sohbContentDao().insertContent(content)
        }

        Log.d("SOHBSetup", "SOHB content initialized successfully")
    }
}
```

Call in SOHBAssistantActivity:
```kotlin
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    lifecycleScope.launch {
        SOHBDatabaseSetup.initializeDefaultContent(this@SOHBAssistantActivity)
    }

    // ... rest of onCreate
}
```

## Option 4: JSON Import

Create a JSON file with SOHB content:

```json
{
  "edition": {
    "editionNumber": 1,
    "versionName": "SOHB Edition 1.0",
    "releaseDate": "2024-11-22"
  },
  "content": [
    {
      "chapter": "Chapter 1: Introduction",
      "section": "What is SOHB?",
      "pageNumber": 1,
      "title": "Introduction to Standard Operating Handbook",
      "content": "The Standard Operating Handbook (SOHB) is...",
      "keywords": "sohb handbook introduction",
      "tags": "basic,introduction"
    }
  ]
}
```

Create an importer:

```kotlin
// SOHBJsonImporter.kt
class SOHBJsonImporter(private val db: WorkflowDatabase) {

    suspend fun importFromJson(jsonString: String) = withContext(Dispatchers.IO) {
        try {
            val jsonObject = JSONObject(jsonString)

            // Import edition
            val editionObj = jsonObject.getJSONObject("edition")
            val edition = SOHBEditionEntity(
                editionNumber = editionObj.getInt("editionNumber"),
                versionName = editionObj.getString("versionName"),
                releaseDate = editionObj.getString("releaseDate"),
                isActive = true
            )
            db.sohbEditionDao().insertEdition(edition)

            // Import content
            val contentArray = jsonObject.getJSONArray("content")
            for (i in 0 until contentArray.length()) {
                val contentObj = contentArray.getJSONObject(i)
                val content = SOHBContentEntity(
                    edition = edition.editionNumber,
                    chapter = contentObj.getString("chapter"),
                    section = contentObj.getString("section"),
                    pageNumber = contentObj.getInt("pageNumber"),
                    title = contentObj.getString("title"),
                    content = contentObj.getString("content"),
                    keywords = contentObj.getString("keywords"),
                    tags = contentObj.getString("tags")
                )
                db.sohbContentDao().insertContent(content)
            }

            Log.d("SOHBImport", "Successfully imported SOHB content")
        } catch (e: Exception) {
            Log.e("SOHBImport", "Error importing SOHB content", e)
        }
    }
}
```

## Testing the Setup

After populating the database:

1. **Open SOHB Digital Assistant**
2. **Try these queries**:
   - "sohb" → Should return intro chapter
   - "procedure" → Should return procedures chapter
   - "quality" → Should return quality standards
   - "handbook" → Should return intro
   - "unknown topic" → Should fall back to external source

3. **Expected Results**:
   - Green "✓ From SOHB" badge for SOHB queries
   - Shows chapter name and page number
   - Displays confidence score (likely 0.95+)

## Clearing the Database

To reset and start fresh:

```kotlin
// Clear all tables
db.sohbContentDao().deleteAllContent()
db.sohbEditionDao().deleteAllEditions()
db.sohbQueryDao().deleteAllQueries()
```

Or through Database Inspector:
- Right-click table → Delete all rows

## Production Considerations

- Do NOT hardcode test data in production builds
- Use conditional checks to only initialize on first run
- Implement proper edition management for production SOHB uploads
- Add data validation before insertion
- Implement versioning and migration strategy
- Use database encryption for sensitive content
- Add audit logging for all content modifications

## Troubleshooting

**Q: Database not being populated**
- Ensure you're on the correct database (workflow_database)
- Check that the edition is marked as active (isActive = 1)
- Verify insert statements complete without errors

**Q: Queries still showing "external source"**
- Check that content was actually inserted
- Verify keywords match query terms
- Check that chapter/page fields aren't null

**Q: "Cannot access table" error**
- Ensure app is running and not closed
- Refresh the Database Inspector
- Try restarting the app

## Next Steps

- Integrate this with a real SOHB PDF/document parser
- Create an admin UI for content management
- Implement versioning system for multiple editions
- Add content update notifications
