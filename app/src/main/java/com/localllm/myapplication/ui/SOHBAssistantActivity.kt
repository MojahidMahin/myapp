package com.localllm.myapplication.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.localllm.myapplication.data.database.SOHBQueryEntity
import com.localllm.myapplication.service.sohb.SOHBQueryEngine
import com.localllm.myapplication.service.sohb.SOHBQueryResult
import com.localllm.myapplication.ui.theme.MyApplicationTheme
import com.localllm.myapplication.ui.theme.GradientBackground
import kotlinx.coroutines.launch

class SOHBAssistantActivity : ComponentActivity() {
    private val TAG = "SOHBAssistantActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "SOHBAssistantActivity onCreate() called")

        setContent {
            MyApplicationTheme {
                GradientBackground {
                    SOHBAssistantScreen()
                }
            }
        }
    }
}

@Composable
fun SOHBAssistantScreen() {
    var queryText by remember { mutableStateOf("") }
    var chatHistory by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header
        Text(
            text = "SOHB Digital Assistant",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp),
            color = Color.White
        )

        // Chat History
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            reverseLayout = true
        ) {
            items(chatHistory.reversed()) { message ->
                ChatMessageBubble(message)
            }
        }

        // Input Section
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = queryText,
                onValueChange = { queryText = it },
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp, max = 120.dp),
                placeholder = { Text("Ask about SOHB...") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (queryText.isNotBlank() && !isLoading) {
                            scope.launch {
                                handleQuery(queryText, { newMessage ->
                                    chatHistory = chatHistory + newMessage
                                }, { isLoading = it })
                                queryText = ""
                                focusManager.clearFocus()
                            }
                        }
                    }
                ),
                enabled = !isLoading,
                colors = TextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White
                )
            )

            IconButton(
                onClick = {
                    if (queryText.isNotBlank() && !isLoading) {
                        scope.launch {
                            handleQuery(queryText, { newMessage ->
                                chatHistory = chatHistory + newMessage
                            }, { isLoading = it })
                            queryText = ""
                        }
                    }
                },
                enabled = queryText.isNotBlank() && !isLoading
            ) {
                Icon(Icons.Filled.Send, contentDescription = "Send")
            }
        }

        // Loading indicator
        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun ChatMessageBubble(message: ChatMessage) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 300.dp)
                .background(
                    color = if (message.isUser) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(12.dp)
                ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = message.content,
                    color = if (message.isUser) Color.White else Color.White,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (!message.isUser && message.metadata != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = message.metadata,
                        color = Color.Gray,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

data class ChatMessage(
    val content: String,
    val isUser: Boolean,
    val metadata: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

private suspend fun handleQuery(
    query: String,
    onMessageAdded: (ChatMessage) -> Unit,
    onLoadingChange: (Boolean) -> Unit
) {
    onLoadingChange(true)

    try {
        // Add user message
        onMessageAdded(
            ChatMessage(
                content = query,
                isUser = true
            )
        )

        // Simulate query processing (in real implementation, use SOHBQueryEngine)
        // For now, show a placeholder response
        val response = generateMockResponse(query)
        onMessageAdded(
            ChatMessage(
                content = response,
                isUser = false,
                metadata = "From: SOHB Database"
            )
        )
    } catch (e: Exception) {
        Log.e("SOHBAssistant", "Error processing query", e)
        onMessageAdded(
            ChatMessage(
                content = "Error processing query: ${e.message}",
                isUser = false
            )
        )
    } finally {
        onLoadingChange(false)
    }
}

private fun generateMockResponse(query: String): String {
    return when {
        query.contains("sohb", ignoreCase = true) ->
            "The SOHB (Standard Operating Handbook) is your primary knowledge source. It contains standardized procedures and guidelines for all operations."
        query.contains("procedure", ignoreCase = true) ->
            "For detailed procedures, please refer to the relevant section of the SOHB. Standard procedures ensure consistency across all operations."
        query.contains("help", ignoreCase = true) ->
            "I can help you find information from the SOHB. Try asking about specific procedures, policies, or guidelines."
        else ->
            "Thank you for your question. I searched the SOHB database. To provide more accurate information, please try:\n1. Being more specific\n2. Using key terms from the handbook\n3. Asking about specific procedures or sections"
    }
}
