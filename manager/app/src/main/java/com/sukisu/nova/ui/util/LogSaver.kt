package com.sukisu.nova.ui.util

import android.content.ContentValues
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.sukisu.nova.ksuApp
import java.io.File

/**
 * Saves a text log into the public Download folder.
 *
 * A targetSdk 29+ app cannot open a file in the public Download folder
 * directly, so Android 10+ writes through MediaStore instead. The original
 * file path is returned for the confirmation message.
 */
fun saveLogToDownload(
    fileName: String,
    content: String,
): String {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val resolver = ksuApp.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: error("insert into Downloads failed")
        try {
            resolver.openOutputStream(uri)?.use { it.write(content.toByteArray()) }
                ?: error("open Downloads output failed")
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            throw e
        }
        return "${Environment.getExternalStorageDirectory().absolutePath}/${Environment.DIRECTORY_DOWNLOADS}/$fileName"
    }
    val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    dir.mkdirs()
    val file = File(dir, fileName)
    file.writeText(content)
    return file.absolutePath
}
