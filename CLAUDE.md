# CLAUDE.md - AI Assistant Guide for LocalLLM Workflow System

> **Last Updated**: 2025-11-13
> **Version**: 1.0.0
> **Repository**: LocalLLM Workflow System - Privacy-First Mobile Automation Platform

---

## Table of Contents

1. [Project Overview](#project-overview)
2. [Architecture & Design](#architecture--design)
3. [Directory Structure](#directory-structure)
4. [Key Files Reference](#key-files-reference)
5. [Development Workflows](#development-workflows)
6. [Coding Conventions](#coding-conventions)
7. [Common Tasks Guide](#common-tasks-guide)
8. [Testing Guidelines](#testing-guidelines)
9. [Integration Points](#integration-points)
10. [AI Assistant Guidelines](#ai-assistant-guidelines)

---

## Project Overview

### What is LocalLLM Workflow System?

**LocalLLM Workflow System** is a sophisticated Android application that combines **local AI processing** with **workflow automation** (Zapier-like for mobile). It enables users to create powerful automated workflows powered by on-device Large Language Models and computer vision, prioritizing privacy and performance.

**Core Value Propositions:**
- **Privacy-First**: All AI processing runs on-device (no cloud dependencies)
- **Enterprise Automation**: Zapier-like workflow builder for Android
- **Multi-Platform Integration**: Gmail, Telegram, Geofencing, Scheduling
- **Local AI Power**: Email summarization, image analysis, OCR, object detection
- **Multi-User Support**: Team workflows with permission management

**Package**: `com.localllm.myapplication`
**Min SDK**: 35 (Android 15+)
**Target SDK**: 36
**Language**: Kotlin 2.0.21
**Build System**: Gradle (Kotlin DSL)

### Project Statistics

- **Total Files**: 157 Kotlin files
- **Lines of Code**: ~32,000 lines
- **Documentation**: 19 markdown files
- **Architecture**: Clean Architecture with SOLID principles
- **UI**: 100% Jetpack Compose + Material 3

---

## Architecture & Design

### Architectural Layers

```
┌─────────────────────────────────────────────────────┐
│         PRESENTATION LAYER                          │
│  Jetpack Compose UI + Material 3 + MVVM            │
│  /ui/screen/, /ui/components/, /ui/viewmodel/      │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│         APPLICATION LAYER                           │
│  Workflow Engine, Trigger Manager, Validators       │
│  /service/, /scheduler/, /notification/            │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│         DOMAIN LAYER                                │
│  Workflow Actions (Command Pattern), Domain Models  │
│  /command/, /data/workflow/                        │
└─────────────────────────────────────────────────────┘
                        ↓
┌─────────────────────────────────────────────────────┐
│         INFRASTRUCTURE LAYER                        │
│  AI Services, Integration Services, Persistence     │
│  /service/ai/, /service/integration/, /data/db/    │
└─────────────────────────────────────────────────────┘
```

### Design Patterns Used

#### 1. **Command Pattern** (`/command/`)
All workflow actions implement the Command interface, enabling:
- Action queuing and execution
- Logging and monitoring
- Undo/redo capabilities
- Decoupled action execution

**Example**:
```kotlin
interface WorkflowAction {
    suspend fun execute(context: WorkflowExecutionContext): ActionResult
    fun validate(context: WorkflowExecutionContext): ValidationResult
}
```

#### 2. **Repository Pattern** (`/data/`)
Data access abstraction with multiple implementations:
- `WorkflowRepository`: Workflow CRUD operations
- `UserRepository`: User management
- `ExecutionRepository`: Execution history tracking

#### 3. **Strategy Pattern**
- Email summarization strategies (concise, detailed, structured)
- Keyword matching strategies
- Forwarding destination strategies

#### 4. **Observer Pattern**
- StateFlow for reactive UI updates
- Workflow execution monitoring
- Real-time trigger notifications

#### 5. **Builder Pattern**
- Complex workflow construction
- Dynamic workflow builder UI
- Fluent API for action configuration

#### 6. **Dependency Injection**
- Manual DI via `AppContainer` (singleton object)
- Provider pattern for service creation
- Centralized dependency management

### SOLID Principles

- **Single Responsibility**: Each service/class has one clear purpose
- **Open/Closed**: Extensible via plugins and new action types
- **Liskov Substitution**: Interchangeable action implementations
- **Interface Segregation**: Focused, minimal interfaces
- **Dependency Inversion**: Depend on abstractions, not concrete classes

---

## Directory Structure

```
/home/user/myapp/
│
├── app/                                    # Main application module
│   ├── build.gradle.kts                   # App-level build configuration
│   └── src/main/
│       ├── AndroidManifest.xml            # App components, 30+ permissions
│       ├── assets/
│       │   ├── ai_model_config.json       # AI model configurations
│       │   └── models/                    # TFLite model files (gitignored)
│       ├── res/                           # Android resources
│       │   ├── drawable/                  # Icons and images
│       │   ├── layout/                    # XML layouts (legacy)
│       │   ├── values/                    # Strings, colors, themes
│       │   └── xml/                       # Network security config
│       └── java/com/localllm/myapplication/
│           │
│           ├── command/                   # Command Pattern Implementations
│           │   ├── ai/                    # AI processing commands
│           │   │   ├── AutoEmailSummarizer.kt
│           │   │   ├── SmartSummarizeAndForward.kt
│           │   │   └── ImageAnalysisCommand.kt
│           │   ├── background/            # Background task commands
│           │   ├── chat/                  # Chat-related commands
│           │   ├── model/                 # Model management commands
│           │   └── service/               # Service control commands
│           │
│           ├── config/                    # Configuration Management
│           │   └── AIModelConfigLoader.kt
│           │
│           ├── data/                      # Data Layer
│           │   ├── database/              # Room Database
│           │   │   ├── AppDatabase.kt
│           │   │   ├── WorkflowDao.kt
│           │   │   ├── UserDao.kt
│           │   │   └── ExecutionHistoryDao.kt
│           │   ├── workflow/              # Workflow Models
│           │   │   ├── MultiUserWorkflow.kt
│           │   │   ├── WorkflowAction.kt
│           │   │   ├── WorkflowTrigger.kt
│           │   │   └── WorkflowPermissions.kt
│           │   └── Workflow.kt            # Core workflow data models
│           │
│           ├── di/                        # Dependency Injection
│           │   └── AppContainer.kt        # Manual DI container
│           │
│           ├── notification/              # Notification System
│           │   └── NotificationHelper.kt
│           │
│           ├── permission/                # Permission Management
│           │   └── PermissionManager.kt
│           │
│           ├── scheduler/                 # Task Scheduling
│           │   └── BackgroundTaskScheduler.kt
│           │
│           ├── service/                   # Services Layer
│           │   ├── ai/                    # AI Services
│           │   │   ├── MediaPipeLLMService.kt
│           │   │   ├── SummarizationService.kt
│           │   │   ├── KeywordExtractor.kt
│           │   │   └── ImageAnalysisService.kt
│           │   ├── fcm/                   # Firebase Cloud Messaging
│           │   │   └── MyFirebaseMessagingService.kt
│           │   ├── integration/           # External Integrations
│           │   │   ├── GmailIntegrationService.kt
│           │   │   └── TelegramBotService.kt
│           │   ├── BackgroundService.kt   # Core background service
│           │   ├── GeofencingService.kt   # Location triggers
│           │   ├── GeofenceBroadcastReceiver.kt
│           │   ├── MultiUserWorkflowEngine.kt  # Core engine
│           │   └── WorkflowTriggerManager.kt   # Trigger monitoring
│           │
│           ├── ui/                        # User Interface (Compose)
│           │   ├── components/            # Reusable UI components
│           │   ├── screen/                # Compose screens
│           │   │   ├── SignInScreen.kt
│           │   │   ├── HomeScreen.kt
│           │   │   └── WorkflowListScreen.kt
│           │   ├── theme/                 # Material 3 theme
│           │   │   ├── Color.kt
│           │   │   ├── Theme.kt
│           │   │   └── Type.kt
│           │   ├── utils/                 # UI utilities
│           │   ├── viewmodel/             # ViewModels
│           │   ├── MainActivity.kt        # Main activity (400+ lines)
│           │   ├── DynamicWorkflowBuilderActivity.kt
│           │   ├── WorkflowManagerActivity.kt
│           │   ├── WorkflowMonitorActivity.kt
│           │   ├── AIGalleryActivity.kt
│           │   └── ChatActivity.kt
│           │
│           ├── utils/                     # Utility Functions
│           │   ├── EmailUtils.kt
│           │   ├── NetworkUtils.kt
│           │   └── ValidationUtils.kt
│           │
│           ├── worker/                    # WorkManager Workers
│           │   └── ScheduledWorkflowWorker.kt
│           │
│           └── MyApplication.kt           # Application class
│
├── docs/                                  # Documentation (19 files)
│   ├── guides/                            # Implementation guides
│   ├── technical/                         # Technical architecture
│   └── templates/                         # Feature templates
│
├── gradle/                                # Gradle wrapper
│   ├── libs.versions.toml                # Version catalog
│   └── wrapper/
│
├── build.gradle.kts                       # Root build configuration
├── settings.gradle.kts                    # Project settings
├── gradle.properties                      # Gradle properties
├── gradlew                                # Gradle wrapper (Unix)
├── gradlew.bat                            # Gradle wrapper (Windows)
├── .gitignore                             # Git ignore rules
│
├── ImageAnalysisWorkflowExample.md       # Image workflow examples
├── TimeBasedImageAnalysisDemo.md         # Time-based demo
└── fix_workflow_user_id.kt               # Database migration script
```

### Key Package Organization

- **Feature-Based**: Organized by feature/domain (workflow, ai, integration)
- **Layer Separation**: Clear separation of UI, Domain, Data layers
- **Compose-First**: 100% Jetpack Compose UI (no XML layouts for new features)
- **Modular**: Each service is independently testable

---

## Key Files Reference

### Entry Points

#### 1. Application Entry Point
**File**: `/app/src/main/java/com/localllm/myapplication/MyApplication.kt`
**Purpose**: App initialization, starts background service
**Key Function**: `onCreate()`
```kotlin
class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Starts persistent background service
        startBackgroundService()
    }
}
```

#### 2. Main Activity
**File**: `/app/src/main/java/com/localllm/myapplication/ui/MainActivity.kt`
**Lines**: 400+
**Purpose**: User-facing entry point, permission handling
**Key Features**:
- Sequential permission request flow (30+ permissions)
- Geofencing diagnostics
- Universal device optimization
- Navigation to SignInScreen

### Core System Files

#### 3. Workflow Data Models
**File**: `/app/src/main/java/com/localllm/myapplication/data/Workflow.kt`
**Purpose**: Defines all workflow-related data structures
**Key Classes**:
- `MultiUserWorkflow`: Main workflow model
- `WorkflowTrigger`: Trigger definitions (Email, Telegram, Geofence, etc.)
- `WorkflowAction`: Action definitions
- `WorkflowPermissions`: Access control
- `WorkflowType`: Personal, Team, CrossUser, Public

#### 4. Workflow Engine
**File**: `/app/src/main/java/com/localllm/myapplication/service/MultiUserWorkflowEngine.kt`
**Purpose**: Core workflow execution orchestrator
**Key Functions**:
```kotlin
suspend fun executeWorkflow(
    workflowId: String,
    triggerUserId: String,
    triggerData: TriggerData
): ExecutionResult

fun validateWorkflow(workflow: MultiUserWorkflow): ValidationResult
```
**Responsibilities**:
- Action execution orchestration
- Context management
- Error handling and recovery
- Execution logging

#### 5. Trigger Manager
**File**: `/app/src/main/java/com/localllm/myapplication/service/WorkflowTriggerManager.kt`
**Purpose**: Monitors and fires workflow triggers
**Key Functions**:
- `start()`: Begins trigger monitoring
- `checkTriggers()`: Polls for trigger conditions
- `handleTriggerEvent()`: Processes trigger events
**Features**:
- Rate limiting
- Deduplication
- Multi-source monitoring (Email, Telegram, Geofence, Scheduled)

#### 6. Dependency Injection Container
**File**: `/app/src/main/java/com/localllm/myapplication/di/AppContainer.kt`
**Purpose**: Central DI container (manual dependency injection)
**Pattern**: Singleton object with lazy initialization
**Provides**:
- All repositories (Workflow, User, Execution)
- All services (AI, Integration, Background)
- All managers (Permission, Notification, Trigger)

### AI/ML Services

#### 7. Summarization Service
**File**: `/app/src/main/java/com/localllm/myapplication/service/ai/SummarizationService.kt`
**Purpose**: Email/text summarization using local LLM
**Summarization Styles**:
- Concise: Brief 2-3 sentence summary
- Detailed: Comprehensive summary with key points
- Structured: Bullet-point format with categories

#### 8. MediaPipe LLM Service
**File**: `/app/src/main/java/com/localllm/myapplication/service/ai/MediaPipeLLMService.kt`
**Purpose**: Local LLM integration via MediaPipe GenAI
**Features**:
- Gemma model support
- Streaming responses
- Context management
- GPU acceleration

#### 9. Image Analysis Service
**File**: `/app/src/main/java/com/localllm/myapplication/service/ImageAnalysisService.kt`
**Purpose**: Comprehensive image processing
**Capabilities**:
- OCR (Text Recognition) via ML Kit
- Object Detection via MediaPipe Vision
- Face Detection
- Image Classification
- Batch processing
- Image comparison

### Integration Services

#### 10. Gmail Integration
**File**: `/app/src/main/java/com/localllm/myapplication/service/integration/GmailIntegrationService.kt`
**Purpose**: Gmail API integration for email automation
**Key Functions**:
- `checkForNewEmails()`: Polls for new emails
- `sendEmail()`: Sends emails
- `forwardEmail()`: Forwards with modifications
- `listEmails()`: Retrieves email list with filters

#### 11. Telegram Bot Service
**File**: `/app/src/main/java/com/localllm/myapplication/service/integration/TelegramBotService.kt`
**Purpose**: Telegram Bot API integration
**Key Functions**:
- `checkMessages()`: Polls for new messages
- `sendMessage()`: Sends Telegram messages
- `sendPhoto()`: Sends images
- `handleCommand()`: Processes bot commands

### UI Components

#### 12. Workflow Builder
**File**: `/app/src/main/java/com/localllm/myapplication/ui/DynamicWorkflowBuilderActivity.kt`
**Purpose**: Visual workflow builder interface
**Features**:
- Drag-and-drop action configuration
- Real-time validation
- Visual workflow preview
- Import/Export workflows

#### 13. Workflow Monitor
**File**: `/app/src/main/java/com/localllm/myapplication/ui/WorkflowMonitorActivity.kt`
**Purpose**: Real-time workflow execution monitoring
**Features**:
- Live execution logs
- Performance metrics
- Error diagnostics
- Execution history

### Configuration Files

#### 14. App Build Configuration
**File**: `/app/build.gradle.kts`
**Purpose**: App-level dependencies and build settings
**Key Sections**:
- Android configuration (minSdk, targetSdk, compileSdk)
- Dependencies (Compose, Room, Firebase, AI/ML libraries)
- Build types (debug, release)
- Kapt configuration for Room

#### 15. AI Model Configuration
**File**: `/app/src/main/assets/ai_model_config.json`
**Purpose**: AI model settings and parameters
**Structure**:
```json
{
  "vision_models": {
    "object_detection": {
      "model_path": "models/object_detection.tflite",
      "max_results": 5,
      "score_threshold": 0.5
    }
  },
  "text_models": {
    "summarization": {
      "max_length": 512,
      "temperature": 0.7
    }
  }
}
```

#### 16. Android Manifest
**File**: `/app/src/main/AndroidManifest.xml`
**Purpose**: App component declarations and permissions
**Declares**:
- 30+ permissions (location, camera, storage, network, etc.)
- 9 activities
- 3 services (BackgroundService, GeofencingService, FCM)
- 1 broadcast receiver (GeofenceBroadcastReceiver)
- Google Maps API key configuration

---

## Development Workflows

### Build Commands

```bash
# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# Build release APK (requires signing config)
./gradlew assembleRelease

# Install debug APK on connected device
./gradlew installDebug

# Install and run
./gradlew installDebug && adb shell am start -n com.localllm.myapplication/.ui.MainActivity
```

### Test Commands

```bash
# Run unit tests
./gradlew test

# Run instrumented (device) tests
./gradlew connectedAndroidTest

# Run specific test class
./gradlew test --tests com.localllm.myapplication.ExampleUnitTest

# Generate test coverage report
./gradlew jacocoTestReport
```

### Development Commands

```bash
# Check for dependency updates
./gradlew dependencyUpdates

# Lint check
./gradlew lint

# Generate documentation
./gradlew dokkaHtml

# List all tasks
./gradlew tasks
```

### Debugging

```bash
# View logs for MainActivity
adb logcat -s MainActivity

# View logs for WorkflowEngine
adb logcat -s WorkflowEngine

# View all app logs with tag filtering
adb logcat | grep "com.localllm"

# Clear app data
adb shell pm clear com.localllm.myapplication

# Grant all permissions (useful for testing)
adb shell pm grant com.localllm.myapplication android.permission.ACCESS_FINE_LOCATION
# (repeat for each permission)
```

### Environment Setup

#### Prerequisites
1. **Android Studio**: Hedgehog (2023.1.1) or later
2. **JDK**: Java 21 (configured in gradle.properties)
3. **Android SDK**: API 35+ installed
4. **Kotlin Plugin**: 2.0.21+

#### Initial Setup Steps

1. **Clone Repository**
   ```bash
   git clone <repository-url>
   cd myapp
   ```

2. **Configure Firebase**
   - Download `google-services.json` from Firebase Console
   - Place in `/app/` directory
   - **CRITICAL**: This file is gitignored for security

3. **Configure Google Maps API**
   - Get API key from Google Cloud Console
   - Replace placeholder in `AndroidManifest.xml`:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="YOUR_ACTUAL_API_KEY"/>
   ```

4. **Add AI Models** (Optional, for offline AI)
   - Download TFLite models (Gemma, object detection, etc.)
   - Place in `/app/src/main/assets/models/`
   - Update `ai_model_config.json` with model paths

5. **Sync Gradle**
   - Open project in Android Studio
   - Let Gradle sync and download dependencies
   - May take 5-10 minutes on first sync

6. **Run on Device/Emulator**
   - Create Android 15+ emulator OR connect physical device
   - Enable Developer Options and USB Debugging
   - Run app from Android Studio
   - Grant all permissions during first run

#### Configuration Files to Prepare

| File | Purpose | Location | Gitignored |
|------|---------|----------|------------|
| `google-services.json` | Firebase config | `/app/` | Yes |
| `local.properties` | SDK location | `/` | Yes |
| `keystore.jks` | Release signing | `/app/` | Yes |
| API Keys | Maps, other APIs | `AndroidManifest.xml` | Partial |

---

## Coding Conventions

### Kotlin Style Guide

#### 1. Naming Conventions

```kotlin
// Classes: PascalCase
class WorkflowEngine
sealed class ExecutionResult
data class WorkflowConfig

// Functions: camelCase
fun executeWorkflow()
suspend fun analyzeImage()

// Properties: camelCase
val workflowId: String
private val executionContext: Context

// Constants: UPPER_SNAKE_CASE
const val MAX_RETRIES = 3
const val DEFAULT_TIMEOUT_MS = 5000L

// Companion object constants
companion object {
    private const val TAG = "WorkflowEngine"
    private const val DEFAULT_BATCH_SIZE = 10
}
```

#### 2. File Organization

```kotlin
// 1. Package declaration
package com.localllm.myapplication.service

// 2. Imports (organized alphabetically)
import android.content.Context
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

// 3. Class declaration with KDoc
/**
 * Manages workflow execution and orchestration.
 *
 * @property context Application context
 * @property workflowRepository Repository for workflow data
 */
class WorkflowEngine(
    private val context: Context,
    private val workflowRepository: WorkflowRepository
) {
    // 4. Companion object
    companion object {
        private const val TAG = "WorkflowEngine"
    }

    // 5. Properties
    private val _executionState = MutableStateFlow<ExecutionState>(ExecutionState.Idle)
    val executionState: StateFlow<ExecutionState> = _executionState

    // 6. Init blocks
    init {
        Log.d(TAG, "WorkflowEngine initialized")
    }

    // 7. Public methods
    suspend fun executeWorkflow(id: String): ExecutionResult {
        // Implementation
    }

    // 8. Private methods
    private fun validateWorkflow(workflow: Workflow): Boolean {
        // Implementation
    }
}
```

#### 3. Kotlin Idioms

**Prefer Data Classes for Models:**
```kotlin
data class Workflow(
    val id: String,
    val name: String,
    val actions: List<WorkflowAction>,
    val createdAt: Long = System.currentTimeMillis()
)
```

**Use Sealed Classes for State:**
```kotlin
sealed class ExecutionResult {
    data class Success(val data: Any) : ExecutionResult()
    data class Failure(val exception: Exception) : ExecutionResult()
    object Cancelled : ExecutionResult()
}
```

**Leverage Extension Functions:**
```kotlin
fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}
```

**Safe Null Handling:**
```kotlin
// Prefer safe calls
val name = user?.profile?.name ?: "Unknown"

// Use let for null-safe operations
workflow?.let {
    executeWorkflow(it)
}

// Use Elvis operator for defaults
val timeout = config.timeout ?: DEFAULT_TIMEOUT
```

**Coroutines for Async:**
```kotlin
suspend fun fetchData(): Result<Data> = withContext(Dispatchers.IO) {
    try {
        val data = apiService.getData()
        Result.Success(data)
    } catch (e: Exception) {
        Result.Failure(e)
    }
}
```

#### 4. Compose UI Conventions

**Stateless Composables:**
```kotlin
@Composable
fun WorkflowCard(
    workflow: Workflow,
    onWorkflowClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onWorkflowClick(workflow.id) }
    ) {
        Text(workflow.name)
    }
}
```

**Remember State:**
```kotlin
@Composable
fun WorkflowBuilder() {
    var workflowName by remember { mutableStateOf("") }

    TextField(
        value = workflowName,
        onValueChange = { workflowName = it },
        label = { Text("Workflow Name") }
    )
}
```

**ViewModel Integration:**
```kotlin
@Composable
fun WorkflowListScreen(
    viewModel: WorkflowViewModel = viewModel()
) {
    val workflows by viewModel.workflows.collectAsState()

    LazyColumn {
        items(workflows) { workflow ->
            WorkflowCard(workflow, onWorkflowClick = viewModel::onWorkflowClick)
        }
    }
}
```

#### 5. Error Handling Patterns

**Result Wrapper:**
```kotlin
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Failure(val exception: Exception) : Result<Nothing>()

    fun getOrNull(): T? = when (this) {
        is Success -> data
        is Failure -> null
    }
}
```

**Try-Catch with Logging:**
```kotlin
suspend fun executeAction(): Result<ActionOutput> {
    return try {
        Log.d(TAG, "Executing action: $actionName")
        val output = performAction()
        Log.d(TAG, "Action completed successfully")
        Result.Success(output)
    } catch (e: Exception) {
        Log.e(TAG, "Action failed: ${e.message}", e)
        Result.Failure(e)
    }
}
```

#### 6. Logging Standards

```kotlin
class WorkflowEngine {
    companion object {
        private const val TAG = "WorkflowEngine"
    }

    fun executeWorkflow(id: String) {
        // DEBUG: Detailed info for debugging
        Log.d(TAG, "📋 Starting workflow execution: $id")

        // INFO: General informational messages
        Log.i(TAG, "✅ Workflow validated successfully")

        // WARNING: Potentially harmful situations
        Log.w(TAG, "⚠️ Workflow retry attempt 2/3")

        // ERROR: Error events
        Log.e(TAG, "❌ Workflow execution failed", exception)
    }
}
```

**Emoji Usage in Logs** (for visibility):
- 📋 Starting/Initialization
- ✅ Success
- ❌ Error/Failure
- ⚠️ Warning
- 🔄 Processing/In-Progress
- 📧 Email-related
- 📱 Telegram-related
- 🗺️ Geofencing
- 🤖 AI processing

#### 7. Dependency Management

**Use AppContainer for DI:**
```kotlin
// In AppContainer.kt
object AppContainer {
    val workflowEngine: WorkflowEngine by lazy {
        WorkflowEngine(
            context = applicationContext,
            workflowRepository = workflowRepository,
            triggerManager = triggerManager
        )
    }
}

// Usage in Activity/ViewModel
class WorkflowActivity : ComponentActivity() {
    private val workflowEngine = AppContainer.workflowEngine
}
```

#### 8. Documentation Standards

**KDoc for Public APIs:**
```kotlin
/**
 * Executes a workflow with the specified ID.
 *
 * This function performs the following steps:
 * 1. Validates the workflow exists
 * 2. Checks user permissions
 * 3. Executes each action sequentially
 * 4. Logs execution results
 *
 * @param workflowId Unique identifier of the workflow
 * @param triggerData Data from the trigger event
 * @return ExecutionResult indicating success or failure
 * @throws WorkflowNotFoundException if workflow doesn't exist
 * @throws PermissionDeniedException if user lacks permissions
 */
suspend fun executeWorkflow(
    workflowId: String,
    triggerData: TriggerData
): ExecutionResult
```

**Inline Comments for Complex Logic:**
```kotlin
// Calculate the optimal batch size based on available memory
// Formula: (Free Memory MB / 10) capped at 100
val batchSize = min(
    (Runtime.getRuntime().freeMemory() / 1024 / 1024 / 10).toInt(),
    100
)
```

---

## Common Tasks Guide

### Task 1: Adding a New Workflow Action

**Steps:**

1. **Create Action Class** in `/command/` (appropriate subdirectory)

```kotlin
// /command/integration/SendSlackMessageAction.kt
package com.localllm.myapplication.command.integration

import com.localllm.myapplication.data.workflow.WorkflowAction
import com.localllm.myapplication.data.workflow.WorkflowExecutionContext
import com.localllm.myapplication.data.workflow.ActionResult

data class SendSlackMessageAction(
    val channel: String,
    val message: String,
    val webhookUrl: String
) : WorkflowAction {

    companion object {
        private const val TAG = "SendSlackMessageAction"
    }

    override suspend fun execute(context: WorkflowExecutionContext): ActionResult {
        return try {
            Log.d(TAG, "📤 Sending Slack message to channel: $channel")

            // Implement Slack API call
            val response = sendToSlack(webhookUrl, channel, message)

            ActionResult.Success(
                message = "Message sent to Slack channel: $channel",
                data = mapOf("response" to response)
            )
        } catch (e: Exception) {
            Log.e(TAG, "❌ Failed to send Slack message", e)
            ActionResult.Failure(e)
        }
    }

    override fun validate(context: WorkflowExecutionContext): ValidationResult {
        return when {
            channel.isBlank() -> ValidationResult.Invalid("Channel is required")
            message.isBlank() -> ValidationResult.Invalid("Message is required")
            !webhookUrl.startsWith("https://") ->
                ValidationResult.Invalid("Invalid webhook URL")
            else -> ValidationResult.Valid
        }
    }

    private suspend fun sendToSlack(url: String, channel: String, msg: String): String {
        // Implementation using OkHttp or Retrofit
        TODO("Implement Slack API integration")
    }
}
```

2. **Register Action** in Workflow System

Add to action registry or builder UI (if applicable).

3. **Add UI Configuration** (if needed)

Create composable for action configuration in workflow builder.

4. **Add Tests**

```kotlin
class SendSlackMessageActionTest {
    @Test
    fun `validate returns Valid for correct inputs`() {
        val action = SendSlackMessageAction(
            channel = "#general",
            message = "Test message",
            webhookUrl = "https://hooks.slack.com/services/..."
        )
        val result = action.validate(mockContext)
        assertTrue(result is ValidationResult.Valid)
    }
}
```

5. **Document the Action**

Add to documentation in `/docs/guides/` if it's a significant feature.

---

### Task 2: Adding a New Trigger Type

**Example**: Adding a WhatsApp trigger

**Steps:**

1. **Define Trigger Data Model** in `/data/workflow/WorkflowTrigger.kt`

```kotlin
data class WhatsAppTrigger(
    val phoneNumber: String,
    val messagePattern: String? = null,
    val groupName: String? = null
) : WorkflowTrigger() {
    override fun describe(): String =
        "WhatsApp message from $phoneNumber ${messagePattern?.let { "matching '$it'" } ?: ""}"
}
```

2. **Create Integration Service** in `/service/integration/`

```kotlin
// /service/integration/WhatsAppIntegrationService.kt
class WhatsAppIntegrationService(
    private val context: Context
) {
    suspend fun checkForMessages(): List<WhatsAppMessage> {
        // Implement WhatsApp Business API integration
        TODO()
    }

    suspend fun sendMessage(phoneNumber: String, message: String) {
        // Implementation
    }
}
```

3. **Update Trigger Manager** in `WorkflowTriggerManager.kt`

```kotlin
class WorkflowTriggerManager {
    private val whatsAppService = WhatsAppIntegrationService(context)

    suspend fun checkTriggers() {
        // Existing triggers...

        // Add WhatsApp trigger checking
        checkWhatsAppTriggers()
    }

    private suspend fun checkWhatsAppTriggers() {
        val workflows = workflowRepository.getWorkflowsWithWhatsAppTriggers()
        val messages = whatsAppService.checkForMessages()

        workflows.forEach { workflow ->
            val trigger = workflow.trigger as WhatsAppTrigger
            val matchingMessages = messages.filter {
                matchesTrigger(it, trigger)
            }

            matchingMessages.forEach { message ->
                triggerWorkflow(workflow, message)
            }
        }
    }
}
```

4. **Add UI Components** for trigger configuration

5. **Update Permissions** in `AndroidManifest.xml` if needed

6. **Add to AppContainer** for DI

---

### Task 3: Integrating a New AI Model

**Example**: Adding a sentiment analysis model

**Steps:**

1. **Add Model File** to `/app/src/main/assets/models/sentiment_analysis.tflite`

2. **Update AI Model Config** in `ai_model_config.json`

```json
{
  "text_models": {
    "sentiment_analysis": {
      "model_path": "models/sentiment_analysis.tflite",
      "input_length": 128,
      "labels": ["negative", "neutral", "positive"]
    }
  }
}
```

3. **Create Service Class** in `/service/ai/`

```kotlin
// /service/ai/SentimentAnalysisService.kt
class SentimentAnalysisService(
    private val context: Context
) {
    private var interpreter: Interpreter? = null

    init {
        loadModel()
    }

    private fun loadModel() {
        val modelPath = "models/sentiment_analysis.tflite"
        val model = FileUtil.loadMappedFile(context, modelPath)
        interpreter = Interpreter(model)
    }

    fun analyzeSentiment(text: String): SentimentResult {
        // Preprocess text
        val inputArray = preprocessText(text)

        // Run inference
        val outputArray = Array(1) { FloatArray(3) }
        interpreter?.run(inputArray, outputArray)

        // Parse results
        return parseSentiment(outputArray[0])
    }

    private fun preprocessText(text: String): Array<FloatArray> {
        // Tokenization and encoding
        TODO()
    }

    private fun parseSentiment(scores: FloatArray): SentimentResult {
        val maxIndex = scores.indices.maxByOrNull { scores[it] } ?: 0
        val labels = listOf("negative", "neutral", "positive")
        return SentimentResult(
            sentiment = labels[maxIndex],
            confidence = scores[maxIndex]
        )
    }

    fun close() {
        interpreter?.close()
    }
}

data class SentimentResult(
    val sentiment: String,
    val confidence: Float
)
```

4. **Add to AppContainer**

```kotlin
object AppContainer {
    val sentimentAnalysisService: SentimentAnalysisService by lazy {
        SentimentAnalysisService(applicationContext)
    }
}
```

5. **Create Workflow Action** (if applicable)

```kotlin
data class AnalyzeSentimentAction(
    val textSource: String
) : WorkflowAction {
    override suspend fun execute(context: WorkflowExecutionContext): ActionResult {
        val text = context.variables[textSource] as? String
            ?: return ActionResult.Failure(Exception("Text source not found"))

        val result = AppContainer.sentimentAnalysisService.analyzeSentiment(text)

        return ActionResult.Success(
            message = "Sentiment: ${result.sentiment} (${result.confidence})",
            data = mapOf("sentiment_result" to result)
        )
    }
}
```

6. **Add Dependency** in `build.gradle.kts` if needed

```kotlin
dependencies {
    implementation("org.tensorflow:tensorflow-lite:2.14.0")
    implementation("org.tensorflow:tensorflow-lite-gpu:2.14.0")
}
```

---

### Task 4: Adding a New Screen with Compose

**Example**: Adding a Workflow Analytics screen

**Steps:**

1. **Create ViewModel** in `/ui/viewmodel/`

```kotlin
// /ui/viewmodel/WorkflowAnalyticsViewModel.kt
class WorkflowAnalyticsViewModel(
    private val executionRepository: ExecutionRepository
) : ViewModel() {

    private val _analyticsState = MutableStateFlow<AnalyticsState>(AnalyticsState.Loading)
    val analyticsState: StateFlow<AnalyticsState> = _analyticsState

    init {
        loadAnalytics()
    }

    private fun loadAnalytics() {
        viewModelScope.launch {
            try {
                val executions = executionRepository.getAllExecutions()
                val analytics = calculateAnalytics(executions)
                _analyticsState.value = AnalyticsState.Success(analytics)
            } catch (e: Exception) {
                _analyticsState.value = AnalyticsState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun calculateAnalytics(executions: List<WorkflowExecution>): WorkflowAnalytics {
        // Calculate metrics
        TODO()
    }
}

sealed class AnalyticsState {
    object Loading : AnalyticsState()
    data class Success(val analytics: WorkflowAnalytics) : AnalyticsState()
    data class Error(val message: String) : AnalyticsState()
}
```

2. **Create Screen Composable** in `/ui/screen/`

```kotlin
// /ui/screen/WorkflowAnalyticsScreen.kt
@Composable
fun WorkflowAnalyticsScreen(
    viewModel: WorkflowAnalyticsViewModel = viewModel(),
    onNavigateBack: () -> Unit
) {
    val analyticsState by viewModel.analyticsState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workflow Analytics") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = analyticsState) {
            is AnalyticsState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is AnalyticsState.Success -> {
                AnalyticsContent(
                    analytics = state.analytics,
                    modifier = Modifier.padding(padding)
                )
            }
            is AnalyticsState.Error -> {
                ErrorContent(
                    message = state.message,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
private fun AnalyticsContent(
    analytics: WorkflowAnalytics,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.padding(16.dp)) {
        item {
            MetricCard("Total Executions", analytics.totalExecutions.toString())
        }
        item {
            MetricCard("Success Rate", "${analytics.successRate}%")
        }
        // More analytics items...
    }
}

@Composable
private fun MetricCard(label: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.headlineMedium)
        }
    }
}
```

3. **Create Activity** in `/ui/`

```kotlin
// /ui/WorkflowAnalyticsActivity.kt
class WorkflowAnalyticsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme {
                WorkflowAnalyticsScreen(
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}
```

4. **Register Activity** in `AndroidManifest.xml`

```xml
<activity
    android:name=".ui.WorkflowAnalyticsActivity"
    android:exported="false"
    android:theme="@style/Theme.MyApplication" />
```

5. **Add Navigation** from existing screens

```kotlin
// In another screen
Button(onClick = {
    context.startActivity(Intent(context, WorkflowAnalyticsActivity::class.java))
}) {
    Text("View Analytics")
}
```

---

### Task 5: Adding Database Entities

**Example**: Adding a UserPreferences entity

**Steps:**

1. **Define Entity** in `/data/database/`

```kotlin
// /data/database/UserPreferencesEntity.kt
@Entity(tableName = "user_preferences")
data class UserPreferencesEntity(
    @PrimaryKey
    val userId: String,
    val theme: String = "system",
    val notificationsEnabled: Boolean = true,
    val emailCheckIntervalMinutes: Int = 15,
    val defaultSummarizationStyle: String = "concise",
    val updatedAt: Long = System.currentTimeMillis()
)
```

2. **Create DAO** in `/data/database/`

```kotlin
// /data/database/UserPreferencesDao.kt
@Dao
interface UserPreferencesDao {
    @Query("SELECT * FROM user_preferences WHERE userId = :userId")
    suspend fun getPreferences(userId: String): UserPreferencesEntity?

    @Query("SELECT * FROM user_preferences WHERE userId = :userId")
    fun getPreferencesFlow(userId: String): Flow<UserPreferencesEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePreferences(preferences: UserPreferencesEntity)

    @Delete
    suspend fun deletePreferences(preferences: UserPreferencesEntity)

    @Query("DELETE FROM user_preferences WHERE userId = :userId")
    suspend fun deletePreferencesForUser(userId: String)
}
```

3. **Update Database** in `AppDatabase.kt`

```kotlin
@Database(
    entities = [
        // Existing entities...
        UserPreferencesEntity::class
    ],
    version = 2, // Increment version
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    // Existing DAOs...
    abstract fun userPreferencesDao(): UserPreferencesDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "localllm_database"
                )
                    .addMigrations(MIGRATION_1_2) // Add migration
                    .build()
                INSTANCE = instance
                instance
            }
        }

        // Define migration
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("""
                    CREATE TABLE user_preferences (
                        userId TEXT PRIMARY KEY NOT NULL,
                        theme TEXT NOT NULL DEFAULT 'system',
                        notificationsEnabled INTEGER NOT NULL DEFAULT 1,
                        emailCheckIntervalMinutes INTEGER NOT NULL DEFAULT 15,
                        defaultSummarizationStyle TEXT NOT NULL DEFAULT 'concise',
                        updatedAt INTEGER NOT NULL
                    )
                """.trimIndent())
            }
        }
    }
}
```

4. **Create Repository** (optional, recommended)

```kotlin
// /data/UserPreferencesRepository.kt
class UserPreferencesRepository(
    private val preferencesDao: UserPreferencesDao
) {
    suspend fun getPreferences(userId: String): UserPreferences? {
        return preferencesDao.getPreferences(userId)?.toModel()
    }

    fun getPreferencesFlow(userId: String): Flow<UserPreferences?> {
        return preferencesDao.getPreferencesFlow(userId)
            .map { it?.toModel() }
    }

    suspend fun savePreferences(preferences: UserPreferences) {
        preferencesDao.savePreferences(preferences.toEntity())
    }
}

// Extension functions for mapping
private fun UserPreferencesEntity.toModel() = UserPreferences(
    userId = userId,
    theme = theme,
    notificationsEnabled = notificationsEnabled,
    emailCheckIntervalMinutes = emailCheckIntervalMinutes,
    defaultSummarizationStyle = defaultSummarizationStyle
)

private fun UserPreferences.toEntity() = UserPreferencesEntity(
    userId = userId,
    theme = theme,
    notificationsEnabled = notificationsEnabled,
    emailCheckIntervalMinutes = emailCheckIntervalMinutes,
    defaultSummarizationStyle = defaultSummarizationStyle,
    updatedAt = System.currentTimeMillis()
)
```

5. **Add to AppContainer**

```kotlin
object AppContainer {
    private val database = AppDatabase.getDatabase(applicationContext)

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(database.userPreferencesDao())
    }
}
```

---

## Testing Guidelines

### Unit Testing

**Location**: `/app/src/test/java/com/localllm/myapplication/`

**Naming Convention**: `<ClassName>Test.kt`

**Example**:

```kotlin
// WorkflowEngineTest.kt
class WorkflowEngineTest {

    private lateinit var workflowEngine: WorkflowEngine
    private lateinit var mockRepository: WorkflowRepository
    private lateinit var mockContext: Context

    @Before
    fun setup() {
        mockContext = mockk()
        mockRepository = mockk()
        workflowEngine = WorkflowEngine(mockContext, mockRepository)
    }

    @Test
    fun `executeWorkflow returns Success when workflow is valid`() = runBlocking {
        // Arrange
        val workflow = createValidWorkflow()
        coEvery { mockRepository.getWorkflow(any()) } returns workflow

        // Act
        val result = workflowEngine.executeWorkflow(workflow.id, mockTriggerData)

        // Assert
        assertTrue(result is ExecutionResult.Success)
    }

    @Test
    fun `executeWorkflow returns Failure when workflow not found`() = runBlocking {
        // Arrange
        coEvery { mockRepository.getWorkflow(any()) } returns null

        // Act
        val result = workflowEngine.executeWorkflow("invalid-id", mockTriggerData)

        // Assert
        assertTrue(result is ExecutionResult.Failure)
    }

    private fun createValidWorkflow(): Workflow {
        return Workflow(
            id = "test-workflow-1",
            name = "Test Workflow",
            actions = listOf(/* test actions */)
        )
    }
}
```

### Instrumented Testing

**Location**: `/app/src/androidTest/java/com/localllm/myapplication/`

**Example**:

```kotlin
@RunWith(AndroidJUnit4::class)
class WorkflowDatabaseTest {

    private lateinit var database: AppDatabase
    private lateinit var workflowDao: WorkflowDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        workflowDao = database.workflowDao()
    }

    @After
    fun closeDb() {
        database.close()
    }

    @Test
    fun insertAndRetrieveWorkflow() = runBlocking {
        // Arrange
        val workflow = WorkflowEntity(
            id = "test-1",
            name = "Test Workflow",
            userId = "user-1"
        )

        // Act
        workflowDao.insertWorkflow(workflow)
        val retrieved = workflowDao.getWorkflow("test-1")

        // Assert
        assertEquals(workflow.name, retrieved?.name)
    }
}
```

### Compose UI Testing

```kotlin
@RunWith(AndroidJUnit4::class)
class WorkflowListScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun workflowList_displaysWorkflows() {
        // Arrange
        val testWorkflows = listOf(
            Workflow(id = "1", name = "Workflow 1"),
            Workflow(id = "2", name = "Workflow 2")
        )

        // Act
        composeTestRule.setContent {
            WorkflowListScreen(workflows = testWorkflows)
        }

        // Assert
        composeTestRule.onNodeWithText("Workflow 1").assertIsDisplayed()
        composeTestRule.onNodeWithText("Workflow 2").assertIsDisplayed()
    }

    @Test
    fun workflowCard_clickTriggersCallback() {
        // Arrange
        var clickedWorkflowId: String? = null
        val workflow = Workflow(id = "test-1", name = "Test")

        // Act
        composeTestRule.setContent {
            WorkflowCard(
                workflow = workflow,
                onWorkflowClick = { clickedWorkflowId = it }
            )
        }
        composeTestRule.onNodeWithText("Test").performClick()

        // Assert
        assertEquals("test-1", clickedWorkflowId)
    }
}
```

### Test Coverage Goals

- **Unit Tests**: Aim for 80%+ coverage of business logic
- **Integration Tests**: Cover critical workflows end-to-end
- **UI Tests**: Cover major user journeys

### Mocking

**Preferred Libraries**:
- **MockK**: For Kotlin-specific mocking
- **Mockito**: For general mocking (if needed)

**Example with MockK**:
```kotlin
val mockService = mockk<GmailIntegrationService>()
coEvery { mockService.checkForNewEmails() } returns listOf(testEmail)
```

---

## Integration Points

### External Services

#### 1. Gmail API
**Service**: `GmailIntegrationService`
**Authentication**: OAuth 2.0 via Google Sign-In
**Scopes Required**:
- `https://www.googleapis.com/auth/gmail.readonly`
- `https://www.googleapis.com/auth/gmail.send`
- `https://www.googleapis.com/auth/gmail.modify`

**Rate Limits**:
- 1 billion quota units per day
- 250 quota units per user per second

**Key Methods**:
- `checkForNewEmails()`: Poll for new emails
- `sendEmail()`: Send email
- `forwardEmail()`: Forward with modifications

#### 2. Telegram Bot API
**Service**: `TelegramBotService`
**Authentication**: Bot Token
**Base URL**: `https://api.telegram.org/bot<token>/`

**Key Methods**:
- `checkMessages()`: Get updates via long polling
- `sendMessage()`: Send text message
- `sendPhoto()`: Send image

**Webhook Alternative**: Can use webhooks instead of polling (requires HTTPS endpoint)

#### 3. Firebase
**Services Used**:
- **Authentication**: User sign-in (Google, Email/Password)
- **Cloud Messaging (FCM)**: Push notifications
- **Analytics**: Usage tracking

**Configuration**: `google-services.json` (gitignored)

#### 4. Google Maps & Places
**Services**:
- **Maps API**: Location display
- **Places API**: Location search and autocomplete
- **Geofencing API**: Location-based triggers

**API Key**: Configured in `AndroidManifest.xml`

### AI/ML Models

#### MediaPipe Tasks
**Used For**:
- **GenAI**: Local LLM (Gemma models)
- **Vision**: Object detection, image classification
- **Text**: Text classification

**Model Location**: `/app/src/main/assets/models/`

**Configuration**: `ai_model_config.json`

#### TensorFlow Lite
**Used For**: Custom TFLite models
**GPU Acceleration**: Enabled via TFLite GPU delegate

#### ML Kit
**Used For**:
- Text Recognition (OCR)
- Face Detection
- Barcode Scanning

### Background Processing

#### WorkManager
**Used For**: Scheduled workflow execution
**Worker**: `ScheduledWorkflowWorker`

**Example**:
```kotlin
val workRequest = PeriodicWorkRequestBuilder<ScheduledWorkflowWorker>(
    15, TimeUnit.MINUTES
).build()

WorkManager.getInstance(context).enqueue(workRequest)
```

#### Foreground Service
**Service**: `BackgroundService`
**Purpose**: Persistent background monitoring
**Notification**: Required for Android 8+

### Database

**Type**: Room (SQLite)
**Database Name**: `localllm_database`
**Main Tables**:
- `workflows`: Workflow definitions
- `users`: User accounts
- `execution_history`: Workflow execution logs
- `geofences`: Geofence configurations

---

## AI Assistant Guidelines

### General Principles

1. **ALWAYS Read Before Editing**
   - Use Read tool before any Edit or Write operations
   - Understand context and existing code patterns

2. **Follow Existing Patterns**
   - Match coding style of surrounding code
   - Use established design patterns (Command, Repository, etc.)
   - Maintain consistency with existing architecture

3. **Prioritize Safety**
   - Never commit sensitive data (API keys, tokens, google-services.json)
   - Validate all user inputs
   - Handle errors gracefully with proper logging
   - Consider security implications (SQL injection, XSS, etc.)

4. **Kotlin-First Approach**
   - Use Kotlin idioms and features
   - Prefer data classes, sealed classes, extension functions
   - Use coroutines for async operations
   - Leverage null safety

5. **Compose UI Best Practices**
   - Create stateless composables where possible
   - Use remember for state within composables
   - Hoist state to ViewModels for business logic
   - Follow Material 3 guidelines

### Code Modification Guidelines

#### When Adding New Features

1. **Analyze Impact**
   - Identify affected components
   - Check for breaking changes
   - Consider backward compatibility

2. **Follow Clean Architecture**
   - Keep layers separated (UI, Domain, Data)
   - Add to appropriate package/directory
   - Respect dependency directions

3. **Update Documentation**
   - Add KDoc comments for public APIs
   - Update relevant markdown files in `/docs/`
   - Add inline comments for complex logic

4. **Add Tests**
   - Write unit tests for business logic
   - Add integration tests for critical paths
   - Include UI tests for new screens

#### When Debugging

1. **Use Existing Logging**
   - Check existing Log.d/i/w/e statements
   - Add new logging following TAG conventions
   - Use emojis for log visibility (📋 ✅ ❌ ⚠️)

2. **Trace Execution Flow**
   - Start from entry points (MainActivity, MyApplication)
   - Follow through services and repositories
   - Check database operations

3. **Common Issues**
   - **Permission Errors**: Check AndroidManifest.xml and runtime permissions
   - **Database Errors**: Check Room migrations and entity definitions
   - **API Errors**: Verify API keys and network connectivity
   - **Compose Errors**: Check state management and recomposition

### Specific to This Codebase

#### Working with Workflows

```kotlin
// GOOD: Create workflow following the established pattern
val workflow = MultiUserWorkflow(
    id = UUID.randomUUID().toString(),
    name = "My Workflow",
    description = "Description",
    ownerId = currentUserId,
    trigger = EmailTrigger(/* ... */),
    actions = listOf(/* workflow actions */),
    type = WorkflowType.PERSONAL,
    permissions = WorkflowPermissions(/* ... */)
)

// BAD: Don't create incomplete workflows
val workflow = MultiUserWorkflow(
    id = "1", // Use UUID
    name = "Test",
    // Missing required fields
)
```

#### Working with Actions

```kotlin
// GOOD: Implement all required methods
data class MyAction(val param: String) : WorkflowAction {
    override suspend fun execute(context: WorkflowExecutionContext): ActionResult {
        // Implementation with error handling
        return try {
            // Logic
            ActionResult.Success(/* ... */)
        } catch (e: Exception) {
            Log.e(TAG, "Error", e)
            ActionResult.Failure(e)
        }
    }

    override fun validate(context: WorkflowExecutionContext): ValidationResult {
        return when {
            param.isBlank() -> ValidationResult.Invalid("param is required")
            else -> ValidationResult.Valid
        }
    }
}

// BAD: Don't skip validation or error handling
data class MyAction(val param: String) : WorkflowAction {
    override suspend fun execute(context: WorkflowExecutionContext): ActionResult {
        // No try-catch, no validation
        return ActionResult.Success(/* ... */)
    }
}
```

#### Working with Services

```kotlin
// GOOD: Add to AppContainer for DI
object AppContainer {
    val myService: MyService by lazy {
        MyService(
            context = applicationContext,
            dependency1 = dependency1,
            dependency2 = dependency2
        )
    }
}

// Usage
class MyActivity : ComponentActivity() {
    private val myService = AppContainer.myService
}

// BAD: Don't create multiple instances
class MyActivity : ComponentActivity() {
    private val myService = MyService(/* ... */) // Creates new instance each time
}
```

#### Working with Compose UI

```kotlin
// GOOD: Stateless composable with state hoisting
@Composable
fun WorkflowCard(
    workflow: Workflow,
    onWorkflowClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onWorkflowClick(workflow.id) }
    ) {
        Text(workflow.name)
    }
}

// Usage in screen
@Composable
fun WorkflowListScreen(viewModel: WorkflowViewModel = viewModel()) {
    val workflows by viewModel.workflows.collectAsState()
    LazyColumn {
        items(workflows) { workflow ->
            WorkflowCard(workflow, onWorkflowClick = viewModel::onWorkflowClick)
        }
    }
}

// BAD: Don't mix business logic in UI
@Composable
fun WorkflowCard(workflowId: String) {
    val workflow = remember { fetchWorkflowFromDatabase(workflowId) } // Don't do this
    Card { /* ... */ }
}
```

### Permission Handling

```kotlin
// GOOD: Check permissions before sensitive operations
suspend fun checkEmails() {
    if (!PermissionManager.hasGmailPermissions(context)) {
        Log.w(TAG, "⚠️ Gmail permissions not granted")
        return
    }
    // Proceed with email check
}

// BAD: Don't assume permissions are granted
suspend fun checkEmails() {
    // Directly access Gmail without checking
    gmailService.checkForNewEmails() // May crash
}
```

### Configuration Management

```kotlin
// GOOD: Use configuration files
val config = AIModelConfigLoader.loadConfig(context)
val modelPath = config.visionModels.objectDetection.modelPath

// BAD: Don't hardcode paths
val modelPath = "models/object_detection.tflite" // Hardcoded
```

### Commit Message Guidelines

When the user asks you to commit:

```
# GOOD commit messages
feat: Add sentiment analysis action for workflows
fix: Resolve geofencing trigger race condition
refactor: Extract email parsing logic to utility
docs: Update CLAUDE.md with sentiment analysis guide

# BAD commit messages
update code
fix bug
changes
```

**Format**: `<type>: <description>`

**Types**:
- `feat`: New feature
- `fix`: Bug fix
- `refactor`: Code refactoring
- `docs`: Documentation
- `test`: Adding tests
- `chore`: Maintenance tasks

### Questions to Ask Before Making Changes

1. **Does this change align with the existing architecture?**
2. **Are there existing patterns/implementations I should follow?**
3. **What are the security implications?**
4. **Will this require database migrations?**
5. **Do I need to update permissions in AndroidManifest.xml?**
6. **Should this be added to AppContainer for DI?**
7. **Are there dependencies that need to be added to build.gradle.kts?**
8. **Should I add tests for this change?**
9. **Does documentation need to be updated?**

### When in Doubt

1. **Search the codebase** for similar implementations
2. **Check documentation** in `/docs/`
3. **Read existing tests** to understand expected behavior
4. **Ask the user** for clarification on ambiguous requirements

---

## Quick Reference

### Important File Paths

| Component | Path |
|-----------|------|
| App Entry Point | `/app/src/main/java/com/localllm/myapplication/MyApplication.kt` |
| Main Activity | `/app/src/main/java/com/localllm/myapplication/ui/MainActivity.kt` |
| Workflow Models | `/app/src/main/java/com/localllm/myapplication/data/Workflow.kt` |
| Workflow Engine | `/app/src/main/java/com/localllm/myapplication/service/MultiUserWorkflowEngine.kt` |
| Trigger Manager | `/app/src/main/java/com/localllm/myapplication/service/WorkflowTriggerManager.kt` |
| DI Container | `/app/src/main/java/com/localllm/myapplication/di/AppContainer.kt` |
| Database | `/app/src/main/java/com/localllm/myapplication/data/database/AppDatabase.kt` |
| Build Config | `/app/build.gradle.kts` |
| Manifest | `/app/src/main/AndroidManifest.xml` |
| AI Config | `/app/src/main/assets/ai_model_config.json` |

### Key Commands

```bash
# Build
./gradlew assembleDebug
./gradlew assembleRelease

# Install
./gradlew installDebug

# Test
./gradlew test
./gradlew connectedAndroidTest

# Clean
./gradlew clean

# Lint
./gradlew lint
```

### Common Imports

```kotlin
// Android
import android.content.Context
import android.util.Log
import androidx.compose.runtime.*
import androidx.compose.material3.*

// Coroutines
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

// Room
import androidx.room.*

// App-specific
import com.localllm.myapplication.data.Workflow
import com.localllm.myapplication.service.MultiUserWorkflowEngine
import com.localllm.myapplication.di.AppContainer
```

---

## Changelog

### Version 1.0.0 (2025-11-13)
- Initial CLAUDE.md creation
- Comprehensive codebase documentation
- Architecture overview
- Development guidelines
- Common tasks guide
- Testing guidelines
- Integration points documentation

---

## Contributing

When contributing to this codebase:

1. ✅ Follow the coding conventions outlined in this document
2. ✅ Write tests for new features
3. ✅ Update documentation (KDoc and markdown files)
4. ✅ Use meaningful commit messages
5. ✅ Ensure all tests pass before committing
6. ✅ Check for security vulnerabilities
7. ✅ Respect the existing architecture
8. ✅ Add to AppContainer for dependency injection

---

## Support

For questions or issues:
- Check `/docs/` directory for detailed guides
- Review existing code for patterns
- Check git history for context on changes
- Ask the repository maintainer

---

**Last Updated**: 2025-11-13
**Maintained By**: LocalLLM Development Team
**License**: [Specify License]
