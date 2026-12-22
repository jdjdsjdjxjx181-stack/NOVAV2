package com.nova.browser.ui

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.webkit.URLUtil
import android.webkit.WebView
import android.widget.Toast

internal fun Context.openDownloads() {
    runCatching { startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)) }
        .onFailure { Toast.makeText(this,"Открой папку «Загрузки» в файловом менеджере",Toast.LENGTH_LONG).show() }
}

internal fun WebView.installDownloads() {
    setDownloadListener { url, agent, disposition, mime, _ ->
        val uri = Uri.parse(url)
        if (uri.scheme !in listOf("https","http")) {
            Toast.makeText(context,"Ссылка не поддерживает прямое скачивание",Toast.LENGTH_LONG).show()
            return@setDownloadListener
        }
        val name = URLUtil.guessFileName(url,disposition,mime).substringAfterLast('/').substringAfterLast('\\')
        android.app.AlertDialog.Builder(context).setTitle("Скачать файл?").setMessage("$name\n${uri.host}")
            .setNegativeButton(android.R.string.cancel,null)
            .setPositiveButton("Скачать") { _,_ ->
                runCatching {
                    val request = DownloadManager.Request(uri).setTitle(name)
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    if (Build.VERSION.SDK_INT >= 29) request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,name)
                    if (!agent.isNullOrBlank()) request.addRequestHeader("User-Agent",agent)
                    context.getSystemService(DownloadManager::class.java).enqueue(request)
                }.onFailure { Toast.makeText(context,"Не удалось начать загрузку",Toast.LENGTH_LONG).show() }
            }.show()
    }
}
