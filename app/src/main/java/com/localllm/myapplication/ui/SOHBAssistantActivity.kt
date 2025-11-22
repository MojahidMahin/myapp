package com.localllm.myapplication.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.localllm.myapplication.di.AppContainer
import com.localllm.myapplication.ui.theme.MyApplicationTheme
import com.localllm.myapplication.ui.screen.SOHBAssistantScreen

class SOHBAssistantActivity : ComponentActivity() {
    private val TAG = "SOHBAssistantActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "SOHBAssistantActivity onCreate() called")

        val queryEngine = AppContainer.provideSOHBQueryEngine(this)
        val externalSourceService = AppContainer.provideExternalSourceService()

        setContent {
            MyApplicationTheme {
                SOHBAssistantScreen(
                    queryEngine = queryEngine,
                    externalSourceService = externalSourceService
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "SOHBAssistantActivity onDestroy called")
    }
}
