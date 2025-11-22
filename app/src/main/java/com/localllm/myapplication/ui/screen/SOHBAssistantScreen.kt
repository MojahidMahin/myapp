package com.localllm.myapplication.ui.screen

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import com.localllm.myapplication.service.sohb.SOHBQueryEngine
import com.localllm.myapplication.service.sohb.ExternalSourceService
import java.util.UUID

data class SOHBChatMessage(
    val id: String,
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val sourcePage: Int? = null,
    val sourceChapter: String? = null,
    val isFromExternalSource: Boolean = false,
    val confidence: Float = 1.0f
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SOHBAssistantScreen(
    queryEngine: SOHBQueryEngine? = null,
    externalSourceService: ExternalSourceService? = null
) {
    Log.d("SOHBAssistant", "SOHBAssistantScreen loaded")

    var messageText by remember { mutableStateOf(TextFieldValue("")) }
    var chatMessages by remember { mutableStateOf<List<SOHBChatMessage>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var selectedMessage by remember { mutableStateOf<SOHBChatMessage?>(null) }

    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    // Auto scroll to bottom when new messages arrive
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A1A)),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = "SOHB Digital Assistant",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White
                    )
                    Text(
                        text = "Ask questions about the Standard Operating Handbook",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color(0xFF2C3E50)
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Chat Messages Area
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(chatMessages, key = { it.id }) { message ->
                MessageBubble(
                    message = message,
                    isSelected = selectedMessage?.id == message.id,
                    onSelected = { selectedMessage = if (selectedMessage?.id == message.id) null else message }
                )
            }

            // Empty state
            if (chatMessages.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Welcome to SOHB Digital Assistant",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Ask a question to get started",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        // Loading indicator
        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = Color(0xFF2C3E50)
            )
        }

        // Input Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2C3E50))
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1A1A1A))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp, max = 120.dp),
                    placeholder = {
                        Text(
                            "Ask about SOHB...",
                            color = Color.Gray
                        )
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (messageText.text.isNotBlank() && !isLoading) {
                                coroutineScope.launch {
                                    sendMessage(
                                        messageText.text,
                                        queryEngine,
                                        externalSourceService,
                                        { newMessage ->
                                            chatMessages = chatMessages + newMessage
                                        },
                                        { isLoading = it }
                                    )
                                    messageText = TextFieldValue("")
                                    focusManager.clearFocus()
                                }
                            }
                        }
                    ),
                    enabled = !isLoading,
                    singleLine = false,
                    colors = TextFieldDefaults.colors(
                        unfocusedContainerColor = Color(0xFF1A1A1A),
                        focusedContainerColor = Color(0xFF1A1A1A),
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White,
                        cursorColor = Color(0xFF2C3E50),
                        focusedPlaceholderColor = Color.Gray,
                        unfocusedPlaceholderColor = Color.DarkGray
                    )
                )

                IconButton(
                    onClick = {
                        if (messageText.text.isNotBlank() && !isLoading) {
                            coroutineScope.launch {
                                sendMessage(
                                    messageText.text,
                                    queryEngine,
                                    externalSourceService,
                                    { newMessage ->
                                        chatMessages = chatMessages + newMessage
                                    },
                                    { isLoading = it }
                                )
                                messageText = TextFieldValue("")
                            }
                        }
                    },
                    enabled = messageText.text.isNotBlank() && !isLoading,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2C3E50))
                ) {
                    Icon(
                        Icons.Filled.Send,
                        contentDescription = "Send",
                        tint = if (messageText.text.isNotBlank() && !isLoading) {
                            Color.White
                        } else {
                            Color.Gray
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MessageBubble(
    message: SOHBChatMessage,
    isSelected: Boolean,
    onSelected: () -> Unit
) {
    val backgroundColor = if (message.isUser) {
        Color(0xFF2C3E50)
    } else {
        Color(0xFF34495E)
    }

    val alignment = if (message.isUser) {
        Alignment.CenterEnd
    } else {
        Alignment.CenterStart
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .align(alignment)
                .clip(RoundedCornerShape(12.dp))
                .background(backgroundColor)
                .padding(12.dp)
        ) {
            // Main message content
            Text(
                text = message.content,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.fillMaxWidth()
            )

            // Source attribution (for assistant messages)
            if (!message.isUser) {
                Spacer(modifier = Modifier.height(8.dp))

                // Source indicator
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        if (message.isFromExternalSource) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFFF39C12)),
                                color = Color(0xFFF39C12)
                            ) {
                                Text(
                                    text = "⚠ External Source",
                                    color = Color.Black,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        } else {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF27AE60)),
                                color = Color(0xFF27AE60)
                            ) {
                                Text(
                                    text = "✓ From SOHB",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    }

                    // Confidence score
                    Text(
                        text = "Confidence: ${(message.confidence * 100).toInt()}%",
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 10.sp
                    )
                }

                // Source details
                if (message.sourceChapter != null && !message.isFromExternalSource) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Source: ${message.sourceChapter}" +
                               (message.sourcePage?.let { " (Page $it)" } ?: ""),
                        color = Color(0xFFBDC3C7),
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp
                    )
                }
            }

            // Timestamp
            Text(
                text = formatTime(message.timestamp),
                color = Color.Gray,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 4.dp)
            )
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp

    return when {
        diff < 60000 -> "now"
        diff < 3600000 -> "${diff / 60000}m ago"
        diff < 86400000 -> "${diff / 3600000}h ago"
        else -> "${diff / 86400000}d ago"
    }
}

private suspend fun sendMessage(
    query: String,
    queryEngine: SOHBQueryEngine?,
    externalSourceService: ExternalSourceService?,
    onMessageAdded: (SOHBChatMessage) -> Unit,
    onLoadingChange: (Boolean) -> Unit
) {
    onLoadingChange(true)

    try {
        // Add user message
        onMessageAdded(
            SOHBChatMessage(
                id = UUID.randomUUID().toString(),
                content = query,
                isUser = true
            )
        )

        // Query SOHB database
        val result = if (queryEngine != null) {
            queryEngine.querySOHB(
                userId = "current_user",
                queryText = query
            )
        } else {
            // Fallback to mock if engine is not available
            generateMockResponse(query)
        }

        // If no SOHB result, try external source
        val finalResponse = if (result.responseText.isEmpty() && externalSourceService != null) {
            val externalResult = externalSourceService.fetchExternalAnswer(query)
            if (externalResult != null) {
                result.copy(
                    responseText = externalResult.content,
                    isFromExternalSource = true,
                    externalSourceNote = externalResult.disclaimer,
                    confidence = 0.65f
                )
            } else {
                result.copy(
                    responseText = "I couldn't find information about \"$query\" in the SOHB or external sources. Please try a different query or contact your administrator."
                )
            }
        } else {
            result
        }

        // Add assistant response
        onMessageAdded(
            SOHBChatMessage(
                id = UUID.randomUUID().toString(),
                content = finalResponse.responseText,
                isUser = false,
                sourceChapter = finalResponse.sourceChapter,
                sourcePage = finalResponse.sourcePage,
                isFromExternalSource = finalResponse.isFromExternalSource,
                confidence = finalResponse.confidence
            )
        )
    } catch (e: Exception) {
        Log.e("SOHBAssistant", "Error processing query", e)
        onMessageAdded(
            SOHBChatMessage(
                id = UUID.randomUUID().toString(),
                content = "Error processing query: ${e.message}",
                isUser = false,
                confidence = 0.0f
            )
        )
    } finally {
        onLoadingChange(false)
    }
}

// Fallback mock response when database is empty
private fun generateMockResponse(query: String): com.localllm.myapplication.service.sohb.SOHBQueryResult {
    return com.localllm.myapplication.service.sohb.SOHBQueryResult(
        queryId = UUID.randomUUID().toString(),
        responseText = buildString {
            append("I couldn't find specific information about \"$query\" in the current SOHB edition.\n\n")
            append("Possible actions:\n")
            append("1. Try rephrasing your question\n")
            append("2. Check if a newer SOHB edition is available\n")
            append("3. Consult with your department lead\n")
            append("4. Submit a request for SOHB content update")
        },
        sourceChapter = null,
        sourcePage = null,
        isFromExternalSource = true,
        externalSourceNote = "Note: This answer is based on an external source, not the official SOHB.",
        confidence = 0.5f,
        relatedContent = emptyList()
    )
}
