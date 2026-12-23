package com.nova.browser.ai

internal class StreamUnavailable : IllegalStateException("Провайдер не поддерживает потоковый ответ.")

// Never put raw server responses (which can echo credentials) in the UI.
internal fun providerFailure(status: Int, streaming: Boolean = false): IllegalStateException {
    if (streaming && status in listOf(405, 406, 415, 501)) return StreamUnavailable()
    val hint = when (status) {
        401, 403 -> "Проверь ключ и права доступа."
        404 -> "Проверь название модели и провайдера."
        429 -> "Лимит запросов исчерпан. Повтори позже."
        in 500..599 -> "Сервис временно недоступен."
        else -> "Проверь модель и параметры подключения."
    }
    return IllegalStateException("HTTP $status. $hint")
}
