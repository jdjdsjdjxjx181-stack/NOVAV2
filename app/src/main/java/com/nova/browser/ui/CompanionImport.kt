package com.nova.browser.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.nova.browser.data.ChatMessage
import kotlinx.coroutines.*
import org.json.JSONObject

internal data class YukiBackup(val history:List<ChatMessage>, val name:String,val sound:Boolean,
    val vibrate:Boolean,val level:Int,val pets:Int,val score:CupScore,val theme:String) {
    fun merge(old:List<ChatMessage>):List<ChatMessage> {
        val known=old.map { Triple(it.role,it.text,it.createdAt) }.toMutableSet()
        return (old+history.filter { known.add(Triple(it.role,it.text,it.createdAt)) }).sortedBy { it.createdAt }
    }
}
internal fun parseYukiBackup(text:String):YukiBackup {
    val obj=JSONObject(text)
    require(obj.getString("format")=="nova-yuki-1")
    val rows=obj.getJSONArray("history")
    require(rows.length()<=100)
    val messages=List(rows.length()) { i ->
        val item=rows.getJSONObject(i)
        val role=item.getString("role")
        val body=item.getString("text")
        val time=item.getLong("time")
        require(role in setOf("user","assistant") && body.isNotBlank() && body.length<=500000 && time>0)
        ChatMessage(role,body,time,localArchive=true)
    }
    fun JSONObject.count(key:String)=getInt(key).also { require(it in 0..1000000000) }
    val stats=obj.getJSONObject("stats")
    return YukiBackup(messages,obj.getString("name").take(40),obj.getBoolean("sound"),obj.getBoolean("vibrate"),
        obj.count("level").also { require(it<=2) },obj.count("pets"),
        CupScore(stats.count("points"),stats.count("streak"),stats.count("best")),
        obj.getString("theme").also { require(it in listOf("light","dark","auto")) })
}

@Composable
internal fun ImportYuki(onImport:(YukiBackup,Boolean)->Boolean) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var pending by remember { mutableStateOf<YukiBackup?>(null) }
    var replace by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    val picker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if(uri!=null) scope.launch {
            val result=withContext(Dispatchers.IO) {
                runCatching {
                    require(uri.scheme=="content")
                    context.contentResolver.openInputStream(uri)!!.bufferedReader().use { reader ->
                        val buffer=CharArray(8192)
                        val text=StringBuilder()
                        while(true) {
                            val n=reader.read(buffer)
                            if(n<0) break
                            require(text.length+n<=4000000)
                            text.append(buffer,0,n)
                        }
                        parseYukiBackup(text.toString())
                    }
                }
            }
            pending=result.getOrNull()
            replace=false
            status=if(pending==null) "Не удалось прочитать файл экспорта NOVA" else ""
        }
    }
    Line(tr("Импорт из Юки","Import from Yuki"),status.ifEmpty { "NOVA-Yuki.json" },NovaIcons.Download,
        onClick={picker.launch(arrayOf("application/json","text/plain","application/octet-stream"))})
    pending?.let { backup ->
        AlertDialog(onDismissRequest={pending=null},title={Text(tr("Импорт Юки","Import Yuki"))},
            text={ androidx.compose.foundation.layout.Column {
                Text("Сообщений — ${backup.history.size}. Поглаживаний — ${backup.pets}. Очков — ${backup.score.points}. Переписка объединится без повторов и останется локальной. Для счётчиков сохранится большее значение.")
                Toggle("Применить тему, имя, звук, вибрацию и сложность из файла",replace) {replace=it}
            } },
            confirmButton={TextButton(onClick={
                status=if(onImport(backup,replace)) "Импорт завершён" else "Дождись ответа Юки и повтори импорт"
                pending=null
            }) {Text("Импортировать")}},
            dismissButton={TextButton(onClick={pending=null}) {Text("Отмена")}})
    }
}
