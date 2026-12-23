package com.kiras.vacancy.presentation.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

fun Context.openLink(url: String): Boolean {
    return try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}

fun Context.openCvFile(uri: String, mimeType: String): Boolean {
    val intent = Intent(Intent.ACTION_VIEW)
        .setDataAndType(uri.toUri(), mimeType)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    return try {
        startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}

fun Context.shareFile(uri: String, fileName: String, mimeType: String, chooserTitle: String): Boolean {
    val fileUri = uri.toUri()
    val intent = Intent(Intent.ACTION_SEND)
        .setType(mimeType)
        .putExtra(Intent.EXTRA_STREAM, fileUri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    intent.clipData = ClipData.newRawUri(fileName, fileUri)
    return try {
        startActivity(Intent.createChooser(intent, chooserTitle))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
