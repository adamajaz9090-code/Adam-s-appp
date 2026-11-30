package com.example.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream

object AppExportHelper {

    suspend fun writeApkToUri(context: Context, destinationUri: Uri): Result<Long> =
        withContext(Dispatchers.IO) {
            try {
                val apkFile = File(context.applicationInfo.sourceDir)
                var bytesCopied = 0L
                context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                    FileInputStream(apkFile).use { input ->
                        bytesCopied = input.copyTo(out)
                    }
                } ?: return@withContext Result.failure(IllegalStateException("Unable to open destination file."))
                Result.success(bytesCopied)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun shareApk(context: Context): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val destApk = File(exportDir, "FITPRO-v1.0.apk")
            File(context.applicationInfo.sourceDir).copyTo(destApk, overwrite = true)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                destApk
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "FITPRO Android APK")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Download / Share FITPRO APK").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun writeTransparentIconToUri(context: Context, destinationUri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                    context.resources.openRawResource(R.drawable.ic_fitpro_logo).use { input ->
                        input.copyTo(out)
                    }
                } ?: return@withContext Result.failure(IllegalStateException("Unable to open destination file."))
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun getApkSizeMb(context: Context): String {
        val bytes = File(context.applicationInfo.sourceDir).length()
        val mb = bytes / (1024.0 * 1024.0)
        return String.format("%.1f MB", mb)
    }
}
