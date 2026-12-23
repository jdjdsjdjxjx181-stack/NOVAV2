package com.nova.browser.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import com.nova.browser.ai.AiClient
import com.nova.browser.browser.BrowserUtils
import com.nova.browser.data.AssistantProfile
import kotlinx.coroutines.*

/** A search can only be created by an explicit submit in NOVA. Never derive it from a visited URL. */
internal data class SearchGrant(
    val provider: String, val model: String, val allowedProvider: String?,
    val apiEnabled: Boolean, val hasKey: Boolean, val saveHistory: Boolean
) {
    val allowed get() = provider.isNotBlank() && allowedProvider==provider && apiEnabled &&
        hasKey && model.isNotBlank() && saveHistory
    fun eligible(raw: String): String? {
        val query = raw.trim()
        if (!allowed || query.length !in 2..350 || query.none { it.isLetter() }) return null
        // Skip URLs (including IDNs and IPs), e-mail, paths and common secret formats.
        if (BrowserUtils.directAddress(query) != null || excluded.containsMatchIn(query.lowercase())) return null
        return query
    }
    companion object {
        private val excluded = Regex(
            """(?i)[@/\\:=\r\n]|[\p{L}\p{N}][.。．][\p{L}\p{N}]|\blocalhost\b|(?:\d[ -]?){8}|(?<![\p{L}\p{N}])(?:sk-|gsk_|aiza|парол|токен|секрет|token|secret|api[ _-]?key|password|bearer)"""
        )
    }
}

internal data class SearchNote(val tab: String, val message: String? = null, val failed: Boolean = false)

/** Short-lived, cancellable response. No persistence, DOM, chat, clipboard or history access. */
internal class YukiSearch(private val scope: CoroutineScope) {
    var note by mutableStateOf<SearchNote?>(null)
        private set
    private var request: Job? = null
    fun clear() {
        request?.cancel()
        request = null
        note = null
    }
    fun submit(tab: String, raw: String, grant: SearchGrant, ask: suspend (String) -> String) {
        clear()
        val input = grant.eligible(raw) ?: return
        val pending = SearchNote(tab)
        note = pending
        request = scope.launch {
            val result = try {
                val answer = withTimeoutOrNull(20000) { ask(input).trim() }
                if (answer.isNullOrBlank()) pending.copy(failed=true)
                else pending.copy(message=answer.take(1500))
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { pending.copy(failed=true) }
            ensureActive()
            if (note === pending) note=result
        }
    }
}

internal suspend fun searchHint(profile: AssistantProfile, grant: SearchGrant, key: String, query: String): String {
    require(profile.id=="yuki" && grant.eligible(query)!=null && key.isNotBlank())
    return AiClient.reply(grant.provider,grant.model,key,
        "Ты Юки, помощница в браузере NOVA. Характер: ${profile.personality}. " +
        "Стиль: ${profile.style}. Ты видишь только поисковый запрос, без сайтов и выдачи. " +
        "Дай полезный краткий ответ или уточнение для поиска на языке запроса, максимум два предложения. " +
        "Не выдавай предположения за факты, не утверждай, что просмотрела результаты. Без разметки.",
        emptyList(),query)
}

@Composable
internal fun SearchConsent(grant: SearchGrant, allow: (Boolean) -> Unit, connect: () -> Unit, dismiss: () -> Unit) {
    val opted = grant.provider == grant.allowedProvider
    val needsKey = !grant.hasKey || !grant.apiEnabled || grant.model.isBlank()
    val explanation = tr(
        "После нажатия «Найти» NOVA отправит текст запроса провайдеру ${grant.provider} для короткой подсказки. Возможна плата по тарифу API. Страницы, история и чат не отправляются. Отключить можно здесь.",
        "On submit, NOVA will send your search to ${grant.provider} for a short hint. API fees may apply. Pages, history and chats are excluded. You can turn it off here.")
    AlertDialog(onDismissRequest=dismiss, containerColor=NovaSurface.raised(),
        title={ Text(tr("Юки в поиске","Yuki in search"),color=NovaSurface.label()) },
        text={ Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text(explanation,color=NovaSurface.label())
            if (!grant.saveHistory) Text(tr("Подсказки приостановлены, пока отключена история.",
                "Paused while browsing history is disabled."),color=NovaSurface.muted())
            if(needsKey) Text(tr("Подключи API в профиле Юки.","Connect the API in Yuki’s profile."),color=NovaSurface.muted())
        } },
        confirmButton={
            if (opted && needsKey) TextButton(onClick=connect) { Text(tr("Настроить API","Set up API"),color=NovaSurface.tint()) }
            if (opted) TextButton(onClick={ allow(false) }) { Text(tr("Отключить","Turn off"),color=NovaSurface.tint()) }
            else if (needsKey) TextButton(onClick=connect) { Text(tr("Настроить API","Set up API"),color=NovaSurface.tint()) }
            else if (grant.saveHistory) TextButton(onClick={ allow(true) }) { Text(tr("Включить","Enable"),color=NovaSurface.tint()) }
        },
        dismissButton={TextButton(onClick=dismiss) { Text(tr("Закрыть","Close"),color=NovaSurface.muted()) }})
}

@Composable
internal fun SearchReaction(note: SearchNote, dismiss: () -> Unit) {
    var open by remember(note) { mutableStateOf(false) }
    val message = note.message ?: if(note.failed) tr("Подсказка недоступна. Поиск работает.","No hint available. Search still works.")
        else tr("Думаю…","Thinking…")
    Row(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=4.dp).softPanel(20.dp)
        .padding(start=12.dp,end=2.dp,top=4.dp,bottom=4.dp),verticalAlignment=Alignment.CenterVertically) {
        Icon(NovaIcons.Sparkle,null,Modifier.size(20.dp),tint=NovaSurface.tint())
        Column(Modifier.weight(1f).heightIn(min=48.dp,max=164.dp)
            .pressable { open=!open }.verticalScroll(rememberScrollState()).padding(horizontal=10.dp,vertical=4.dp)) {
            Text(tr("Юки","Yuki"),fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=NovaSurface.tint())
            Text(message,fontSize=15.sp,lineHeight=20.sp,maxLines=if(open) Int.MAX_VALUE else 2,
                overflow=TextOverflow.Ellipsis,color=NovaSurface.label())
        }
        GlassIcon(NovaIcons.Close,tr("Скрыть ответ","Dismiss hint"),click=dismiss)
    }
}
