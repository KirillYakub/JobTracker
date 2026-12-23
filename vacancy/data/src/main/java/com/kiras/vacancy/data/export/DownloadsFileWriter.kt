package com.kiras.vacancy.data.export

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import com.kiras.vacancy.data.VacancyFileProvider
import java.io.File
import java.io.IOException
import java.io.OutputStream

class DownloadsFileWriter(
    private val context: Context
) {

    fun write(fileName: String, mimeType: String, writeContent: (OutputStream) -> Unit): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            writeWithMediaStore(fileName, mimeType, writeContent)
        } else {
            writeToPublicDownloads(fileName, mimeType, writeContent)
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun writeWithMediaStore(fileName: String, mimeType: String, writeContent: (OutputStream) -> Unit): String {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Could not create $fileName in Downloads")
        try {
            val output = resolver.openOutputStream(uri) ?: throw IOException("Could not open $fileName")
            output.use(writeContent)
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: IOException) {
            resolver.delete(uri, null, null)
            throw e
        }
        return uri.toString()
    }

    @Suppress("DEPRECATION")
    private fun writeToPublicDownloads(fileName: String, mimeType: String, writeContent: (OutputStream) -> Unit): String {
        val directory = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        directory.mkdirs()
        val file = File(directory, fileName)
        try {
            file.outputStream().use(writeContent)
        } catch (e: IOException) {
            file.delete()
            throw e
        }
        MediaScannerConnection.scanFile(context, arrayOf(file.path), arrayOf(mimeType), null)
        val authority = context.packageName + VacancyFileProvider.AUTHORITY_SUFFIX
        return FileProvider.getUriForFile(context, authority, file).toString()
    }
}
