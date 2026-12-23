package com.nova.browser.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object AiClient {
    suspend fun listModels(provider: String, apiKey: String): List<String> = withContext(Dispatchers.IO) {
        val cleanApiKey = apiKey.trim()
        require(cleanApiKey.isNotEmpty()) { "Введи API-ключ перед проверкой." }
        val response = when (provider.lowercase()) {
            "deepseek" -> requestGet("https://api.deepseek.com/models", cleanApiKey)
            "groq" -> requestGet("https://api.groq.com/openai/v1/models", cleanApiKey)
            "openai" -> requestGet("https://api.openai.com/v1/models", cleanApiKey)
            "claude", "anthropic" -> requestGet(
                "https://api.anthropic.com/v1/models?limit=100",
                anthropicApiKey = cleanApiKey
            )
            "google gemini", "gemini" -> requestGet(
                "https://generativelanguage.googleapis.com/v1beta/models",
                googleApiKey = cleanApiKey
            )
            else -> throw IllegalArgumentException("Неизвестный ИИ-провайдер: $provider")
        }
        val names = if (provider.equals("Google Gemini", true) || provider.equals("Gemini", true)) {
            val models = response.optJSONArray("models") ?: JSONArray()
            (0 until models.length()).mapNotNull { index ->
                val item = models.optJSONObject(index) ?: return@mapNotNull null
                val methods = item.optJSONArray("supportedGenerationMethods") ?: JSONArray()
                val supportsChat = (0 until methods.length()).any { methods.optString(it) == "generateContent" }
                item.optString("name").removePrefix("models/").takeIf { supportsChat && it.isNotBlank() }
            }
        } else {
            val data = response.optJSONArray("data") ?: JSONArray()
            (0 until data.length()).mapNotNull { index ->
                data.optJSONObject(index)?.optString("id")?.takeIf { it.isNotBlank() }
            }
        }
        names.distinct().sorted().also {
            if (it.isEmpty()) throw IllegalStateException("Ключ принят, но провайдер не вернул доступных моделей.")
        }
    }

    private fun requestGet(
        url: String,
        bearerKey: String? = null,
        googleApiKey: String? = null,
        anthropicApiKey: String? = null
    ): JSONObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 25_000
            setRequestProperty("Accept", "application/json")
            bearerKey?.let { setRequestProperty("Authorization", "Bearer $it") }
            googleApiKey?.let { setRequestProperty("x-goog-api-key", it) }
            anthropicApiKey?.let {
                setRequestProperty("x-api-key", it)
                setRequestProperty("anthropic-version", "2023-06-01")
            }
        }
        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val json = runCatching { JSONObject(body) }.getOrNull()
            if (status !in 200..299) {
                throw providerFailure(status)
            }
            json ?: throw IllegalStateException("Провайдер вернул некорректный ответ.")
        } finally {
            connection.disconnect()
        }
    }

    suspend fun reply(
        provider: String,
        model: String,
        apiKey: String,
        systemPrompt: String,
        previousMessages: List<Pair<String, String>>,
        userMessage: String
    ): String = withContext(Dispatchers.IO) {
        val cleanApiKey = apiKey.trim()
        require(cleanApiKey.isNotEmpty()) { "Добавь API-ключ провайдера в настройках NOVA." }
        require(model.isNotBlank()) { "Укажи название модели в настройках." }
        when (provider.lowercase()) {
            "deepseek" -> openAiCompatible(
                endpoint = "https://api.deepseek.com/chat/completions",
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage
            )
            "groq" -> openAiCompatible(
                endpoint = "https://api.groq.com/openai/v1/chat/completions",
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage
            )
            "openai" -> openAiCompatible(
                endpoint = "https://api.openai.com/v1/chat/completions",
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage
            )
            "claude", "anthropic" -> anthropic(
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage
            )
            "google gemini", "gemini" -> gemini(
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage
            )
            else -> throw IllegalArgumentException("Неизвестный ИИ-провайдер: $provider")
        }
    }


    /**
     * Receive incremental answer chunks using the provider's SSE endpoint.
     * The caller falls back to [reply] if SSE is rejected by a proxy/provider.
     */
    suspend fun replyStreaming(
        provider: String,
        model: String,
        apiKey: String,
        systemPrompt: String,
        previousMessages: List<Pair<String, String>>,
        userMessage: String,
        onChunk: (String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val cleanApiKey = apiKey.trim()
        require(cleanApiKey.isNotEmpty()) { "Добавь API-ключ провайдера в настройки NOVA." }
        require(model.isNotBlank()) { "Укажи название модели в настройках." }
        when (provider.lowercase()) {
            "deepseek" -> openAiCompatibleStreaming(
                endpoint = "https://api.deepseek.com/chat/completions",
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage,
                onChunk = onChunk
            )
            "groq" -> openAiCompatibleStreaming(
                endpoint = "https://api.groq.com/openai/v1/chat/completions",
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage,
                onChunk = onChunk
            )
            "openai" -> openAiCompatibleStreaming(
                endpoint = "https://api.openai.com/v1/chat/completions",
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage,
                onChunk = onChunk
            )
            "claude", "anthropic" -> anthropicStreaming(
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage,
                onChunk = onChunk
            )
            "google gemini", "gemini" -> geminiStreaming(
                apiKey = cleanApiKey,
                model = model,
                systemPrompt = systemPrompt,
                previousMessages = previousMessages,
                userMessage = userMessage,
                onChunk = onChunk
            )
            else -> throw IllegalArgumentException("Неизвестный ИИ-провайдер: $provider")
        }
    }

    private fun openAiCompatibleStreaming(
        endpoint: String,
        apiKey: String,
        model: String,
        systemPrompt: String,
        previousMessages: List<Pair<String, String>>,
        userMessage: String,
        onChunk: (String) -> Unit
    ): String {
        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", systemPrompt))
        previousMessages.takeLast(16).forEach { (role, text) ->
            messages.put(JSONObject().put("role", if (role == "assistant") "assistant" else "user").put("content", text))
        }
        messages.put(JSONObject().put("role", "user").put("content", userMessage))
        val body = JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("temperature", 0.75)
            .put("stream", true)
        val output = StringBuilder()
        streamRequest(endpoint, apiKey, body) { event ->
            val delta = event.optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("delta")
                ?.optString("content")?.takeUnless { it == "null" }
                .orEmpty()
            if (delta.isNotEmpty()) {
                output.append(delta)
                onChunk(delta)
            }
        }
        return output.toString().ifBlank { throw IllegalStateException("Провайдер не прислал потоковый ответ.") }
    }

    private fun geminiStreaming(
        apiKey: String,
        model: String,
        systemPrompt: String,
        previousMessages: List<Pair<String, String>>,
        userMessage: String,
        onChunk: (String) -> Unit
    ): String {
        val contents = JSONArray()
        previousMessages.takeLast(16).forEach { (role, text) ->
            contents.put(
                JSONObject()
                    .put("role", if (role == "assistant") "model" else "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", text)))
            )
        }
        contents.put(
            JSONObject().put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
        )
        val body = JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            .put("contents", contents)
            .put("generationConfig", JSONObject().put("temperature", 0.75).put("maxOutputTokens", 2048))
        val encodedModel = URLEncoder.encode(model, Charsets.UTF_8.name())
        val output = StringBuilder()
        streamRequest(
            url = "https://generativelanguage.googleapis.com/v1beta/models/$encodedModel:streamGenerateContent?alt=sse",
            apiKey = null,
            body = body,
            googleApiKey = apiKey
        ) { event ->
            val parts = event.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?: JSONArray()
            for (index in 0 until parts.length()) {
                val delta = parts.optJSONObject(index)?.optString("text").orEmpty()
                if (delta.isNotEmpty()) {
                    output.append(delta)
                    onChunk(delta)
                }
            }
        }
        return output.toString().ifBlank { throw IllegalStateException("Gemini не прислал потоковый ответ.") }
    }

    private fun streamRequest(
        url: String,
        apiKey: String?,
        body: JSONObject,
        googleApiKey: String? = null,
        anthropicApiKey: String? = null,
        onEvent: (JSONObject) -> Unit
    ) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "text/event-stream")
            setRequestProperty("Cache-Control", "no-cache")
            apiKey?.let { setRequestProperty("Authorization", "Bearer $it") }
            googleApiKey?.let { setRequestProperty("x-goog-api-key", it) }
            anthropicApiKey?.let {
                setRequestProperty("x-api-key", it)
                setRequestProperty("anthropic-version", "2023-06-01")
            }
        }
        try {
            connection.outputStream.use { stream ->
                stream.write(body.toString().toByteArray(Charsets.UTF_8))
            }
            val status = connection.responseCode
            if (status !in 200..299) {
                throw providerFailure(status, streaming = true)
            }
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                var finished = false
                while (true) {
                    val line = reader.readLine() ?: break
                    if (!line.startsWith("data:")) continue
                    val payload = line.removePrefix("data:").trim()
                    if (payload.isBlank()) continue
                    if (payload == "[DONE]") {
                        finished = true
                        break
                    }
                    val event = runCatching { JSONObject(payload) }.getOrNull() ?: continue
                    if (event.has("error")) throw IllegalStateException("Ошибка в потоке ответа.")
                    if (event.optString("type") == "message_stop" ||
                        event.optJSONArray("choices")?.optJSONObject(0)?.isNull("finish_reason") == false ||
                        event.optJSONArray("candidates")?.optJSONObject(0)?.isNull("finishReason") == false
                    ) finished = true
                    onEvent(event)
                }
                if (!finished) throw java.io.IOException("Поток прерван. Проверь подключение.")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun openAiCompatible(
        endpoint: String,
        apiKey: String,
        model: String,
        systemPrompt: String,
        previousMessages: List<Pair<String, String>>,
        userMessage: String
    ): String {
        val messages = JSONArray()
            .put(JSONObject().put("role", "system").put("content", systemPrompt))
        previousMessages.takeLast(16).forEach { (role, text) ->
            val apiRole = if (role == "assistant") "assistant" else "user"
            messages.put(JSONObject().put("role", apiRole).put("content", text))
        }
        messages.put(JSONObject().put("role", "user").put("content", userMessage))
        val body = JSONObject()
            .put("model", model)
            .put("messages", messages)
            .put("temperature", 0.75)
        val response = request(
            url = endpoint,
            apiKeyHeader = apiKey,
            body = body
        )
        return response.optJSONArray("choices")
            ?.optJSONObject(0)
            ?.optJSONObject("message")
            ?.optString("content")?.takeUnless { it == "null" }
            ?.takeIf { it.isNotBlank() }
            ?: response.optJSONObject("error")?.optString("message")?.let { throw IllegalStateException("Провайдер отклонил запрос.") }
            ?: throw IllegalStateException("Провайдер вернул пустой ответ.")
    }

    private fun anthropic(
        apiKey: String,
        model: String,
        systemPrompt: String,
        previousMessages: List<Pair<String, String>>,
        userMessage: String
    ): String {
        val messages = JSONArray()
        previousMessages.takeLast(16).forEach { (role, text) ->
            messages.put(
                JSONObject()
                    .put("role", if (role == "assistant") "assistant" else "user")
                    .put("content", text)
            )
        }
        messages.put(JSONObject().put("role", "user").put("content", userMessage))
        val response = request(
            url = "https://api.anthropic.com/v1/messages",
            apiKeyHeader = null,
            body = JSONObject()
                .put("model", model)
                .put("max_tokens", 2048)
                .put("system", systemPrompt)
                .put("messages", messages),
            anthropicApiKey = apiKey
        )
        val content = response.optJSONArray("content") ?: JSONArray()
        return (0 until content.length()).mapNotNull { index ->
            content.optJSONObject(index)?.takeIf { it.optString("type") == "text" }?.optString("text")
        }.joinToString("").ifBlank {
            response.optJSONObject("error")?.optString("message")
                ?.takeIf { it.isNotBlank() }?.let { throw IllegalStateException("Провайдер отклонил запрос.") }
                ?: throw IllegalStateException("Claude вернул пустой ответ.")
        }
    }

    private fun anthropicStreaming(
        apiKey: String,
        model: String,
        systemPrompt: String,
        previousMessages: List<Pair<String, String>>,
        userMessage: String,
        onChunk: (String) -> Unit
    ): String {
        val messages = JSONArray()
        previousMessages.takeLast(16).forEach { (role, text) ->
            messages.put(
                JSONObject()
                    .put("role", if (role == "assistant") "assistant" else "user")
                    .put("content", text)
            )
        }
        messages.put(JSONObject().put("role", "user").put("content", userMessage))
        val output = StringBuilder()
        streamRequest(
            url = "https://api.anthropic.com/v1/messages",
            apiKey = null,
            body = JSONObject()
                .put("model", model)
                .put("max_tokens", 2048)
                .put("system", systemPrompt)
                .put("messages", messages)
                .put("stream", true),
            anthropicApiKey = apiKey
        ) { event ->
            val delta = event.optJSONObject("delta")?.optString("text").orEmpty()
            if (event.optString("type") == "content_block_delta" && delta.isNotEmpty()) {
                output.append(delta)
                onChunk(delta)
            }
        }
        return output.toString().ifBlank { throw IllegalStateException("Claude не прислал потоковый ответ.") }
    }

    private fun gemini(
        apiKey: String,
        model: String,
        systemPrompt: String,
        previousMessages: List<Pair<String, String>>,
        userMessage: String
    ): String {
        val contents = JSONArray()
        previousMessages.takeLast(16).forEach { (role, text) ->
            contents.put(
                JSONObject()
                    .put("role", if (role == "assistant") "model" else "user")
                    .put("parts", JSONArray().put(JSONObject().put("text", text)))
            )
        }
        contents.put(
            JSONObject().put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
        )
        val body = JSONObject()
            .put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
            .put("contents", contents)
            .put("generationConfig", JSONObject().put("temperature", 0.75).put("maxOutputTokens", 2048))
        val encodedModel = URLEncoder.encode(model, Charsets.UTF_8.name())
        val response = request(
            url = "https://generativelanguage.googleapis.com/v1beta/models/$encodedModel:generateContent",
            apiKeyHeader = null,
            body = body,
            googleApiKey = apiKey
        )
        return response.optJSONArray("candidates")
            ?.optJSONObject(0)
            ?.optJSONObject("content")
            ?.optJSONArray("parts")
            ?.optJSONObject(0)
            ?.optString("text")
            ?.takeIf { it.isNotBlank() }
            ?: response.optJSONObject("error")?.optString("message")?.let { throw IllegalStateException("Провайдер отклонил запрос.") }
            ?: throw IllegalStateException("Gemini вернул пустой ответ. Проверь модель и API-ключ.")
    }

    private fun request(
        url: String,
        apiKeyHeader: String?,
        body: JSONObject,
        googleApiKey: String? = null,
        anthropicApiKey: String? = null
    ): JSONObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = false
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            apiKeyHeader?.let { setRequestProperty("Authorization", "Bearer $it") }
            googleApiKey?.let { setRequestProperty("x-goog-api-key", it) }
            anthropicApiKey?.let {
                setRequestProperty("x-api-key", it)
                setRequestProperty("anthropic-version", "2023-06-01")
            }
        }
        return try {
            connection.outputStream.use { stream ->
                stream.write(body.toString().toByteArray(Charsets.UTF_8))
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseText = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            val responseJson = runCatching { JSONObject(responseText) }.getOrNull()
            if (status !in 200..299) {
                throw providerFailure(status)
            }
            responseJson ?: throw IllegalStateException("Сервер вернул некорректный JSON-ответ.")
        } finally {
            connection.disconnect()
        }
    }
}
