package com.kiras.vacancy.presentation.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

fun Context.needsLegacyStoragePermission(): Boolean {
    return Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
        checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
}
