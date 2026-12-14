package com.clonebot.studio.ai

import com.clonebot.studio.BuildConfig
import com.clonebot.studio.data.TaskStep
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

class AITaskPlanner {
    private val client = OkHttpClient()
    private val gson = Gson()

    suspend fun parsePromptToSteps(prompt: String): List<TaskStep> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isNotBlank() && apiKey != "PLACEHOLDER") {
            try {
                val json = JsonObject().apply {
                    val contents = com.google.gson.JsonArray().apply {
                        val partObj = JsonObject().apply {
                            addProperty("text", "Convert this automation instruction into JSON array of steps with 'type' (OPEN_INSTANCE, READ_SCREEN, FIND_AND_TAP, INPUT_TEXT, SCROLL, WAIT, LOOP_INTERVAL) and 'parameter': '$prompt'. Output ONLY raw JSON array.")
                        }
                        add(partObj)
                    }
                    add("contents", contents)
                }
                val body = json.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$apiKey")
                    .post(body)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val respStr = response.body?.string() ?: ""
                        // Extract text from Gemini response structure
                        val respObj = gson.fromJson(respStr, JsonObject::class.java)
                        val candidates = respObj.getAsJsonArray("candidates")
                        if (candidates != null && candidates.size() > 0) {
                            val content = candidates.get(0).asJsonObject.getAsJsonObject("content")
                            val parts = content.getAsJsonArray("parts")
                            if (parts != null && parts.size() > 0) {
                                val text = parts.get(0).asJsonObject.get("text").asString
                                val cleaned = text.substringAfter("```json").substringBefore("```").trim()
                                val typeToken = object : com.google.gson.reflect.TypeToken<List<TaskStep>>() {}.type
                                val parsed: List<TaskStep> = gson.fromJson(cleaned, typeToken)
                                if (!parsed.isNullOrEmpty()) return@withContext parsed
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                // Fallback to deterministic offline parser
            }
        }
        return@withContext parseOfflineDeterministic(prompt)
    }

    private fun parseOfflineDeterministic(prompt: String): List<TaskStep> {
        val lower = prompt.lowercase()
        val steps = mutableListOf<TaskStep>()

        if (lower.contains("telegram") || lower.contains("tg")) {
            steps.add(TaskStep("OPEN_INSTANCE", "org.telegram.messenger"))
        } else if (lower.contains("whatsapp") || lower.contains("wa")) {
            steps.add(TaskStep("OPEN_INSTANCE", "com.whatsapp"))
        } else if (lower.contains("browser") || lower.contains("web")) {
            steps.add(TaskStep("OPEN_INSTANCE", "com.android.browser"))
        } else {
            steps.add(TaskStep("OPEN_INSTANCE", "com.clonebot.studio.sandbox"))
        }

        steps.add(TaskStep("READ_SCREEN", "App Launcher State"))

        if (lower.contains("swap") || lower.contains("tap") || lower.contains("mine")) {
            steps.add(TaskStep("FIND_AND_TAP", "Tap Swap Bot"))
            steps.add(TaskStep("WAIT", "2500"))
            steps.add(TaskStep("FIND_AND_TAP", "Start Mining"))
        } else if (lower.contains("click") || lower.contains("tap")) {
            steps.add(TaskStep("FIND_AND_TAP", "Action Button"))
        } else {
            steps.add(TaskStep("FIND_AND_TAP", "Continue"))
        }

        if (lower.contains("hour")) {
            steps.add(TaskStep("LOOP_INTERVAL", "60"))
        } else if (lower.contains("minute")) {
            steps.add(TaskStep("LOOP_INTERVAL", "15"))
        } else {
            steps.add(TaskStep("LOOP_INTERVAL", "60"))
        }

        return steps
    }
}
