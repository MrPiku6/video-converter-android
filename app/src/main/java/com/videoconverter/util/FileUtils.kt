package com.videoconverter.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.DecimalFormat

object FileUtils {

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        val digitGroups = (Math.log10(bytes.toDouble()) / Math.log10(1024.0)).toInt()
        val index = digitGroups.coerceIn(0, units.size - 1)
        val value = bytes / Math.pow(1024.0, index.toDouble())
        return DecimalFormat("#,##0.#").format(value) + " " + units[index]
    }

    fun getOutputDirectory(context: Context, customFolderPath: String? = null, isAudio: Boolean = false): File {
        val defaultDirType = if (isAudio) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES
        val dir = if (!customFolderPath.isNullOrBlank() && customFolderPath.startsWith("/storage/")) {
            File(customFolderPath)
        } else {
            val publicDir = Environment.getExternalStoragePublicDirectory(defaultDirType)
            File(publicDir, "VideoConverter")
        }
        if (!dir.exists()) {
            try { dir.mkdirs() } catch (ignored: Throwable) {}
        }
        return dir
    }

    fun generateOutputFile(
        outputDir: File,
        baseName: String,
        extension: String,
        suffix: String = "converted"
    ): File {
        val cleanBase = baseName.substringBeforeLast(".")
            .replace("[^a-zA-Z0-9._-]".toRegex(), "_")
        var candidate = File(outputDir, "${cleanBase}_$suffix.$extension")
        var counter = 1
        while (candidate.exists()) {
            candidate = File(outputDir, "${cleanBase}_${suffix}_$counter.$extension")
            counter++
        }
        return candidate
    }

    fun exportStagingFileToPublicStorage(
        context: Context,
        stagingFile: File,
        baseName: String,
        extension: String,
        mimeType: String,
        isAudio: Boolean,
        suffix: String = "converted"
    ): File {
        val cleanBase = baseName.substringBeforeLast(".")
            .replace("[^a-zA-Z0-9._-]".toRegex(), "_")
        val targetName = "${cleanBase}_$suffix.$extension"
        val relativeSubDir = "VideoConverter"
        val defaultDirType = if (isAudio) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES
        val publicParent = Environment.getExternalStoragePublicDirectory(defaultDirType)
        val targetDir = File(publicParent, relativeSubDir)
        if (!targetDir.exists()) {
            try { targetDir.mkdirs() } catch (ignored: Throwable) {}
        }

        var candidateFile = File(targetDir, targetName)
        var counter = 1
        while (candidateFile.exists()) {
            candidateFile = File(targetDir, "${cleanBase}_${suffix}_$counter.$extension")
            counter++
        }
        val finalFileName = candidateFile.name

        // 1. On Android 10+ (API 29+), publish via MediaStore to ensure full system gallery/music indexing
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try {
                val relativePath = "$defaultDirType/$relativeSubDir"
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, finalFileName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }

                val collectionUri = if (isAudio) {
                    MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                } else {
                    MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                }

                val insertedUri = context.contentResolver.insert(collectionUri, values)
                if (insertedUri != null) {
                    context.contentResolver.openOutputStream(insertedUri)?.use { outStream ->
                        stagingFile.inputStream().use { inStream ->
                            inStream.copyTo(outStream)
                        }
                    }
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    context.contentResolver.update(insertedUri, values, null, null)

                    // Index file path with system scanner
                    android.media.MediaScannerConnection.scanFile(
                        context,
                        arrayOf(candidateFile.absolutePath),
                        arrayOf(mimeType),
                        null
                    )

                    if (candidateFile.exists() && candidateFile.length() > 0) {
                        return candidateFile
                    }
                }
            } catch (e: Throwable) {
                android.util.Log.e("FileUtils", "MediaStore export exception: ${e.message}", e)
            }
        }

        // 2. Direct copy fallback (Android 9 and below, or if MediaStore created the file)
        try {
            if (candidateFile.parentFile?.exists() == true || candidateFile.parentFile?.mkdirs() == true) {
                stagingFile.copyTo(candidateFile, overwrite = true)
                android.media.MediaScannerConnection.scanFile(
                    context,
                    arrayOf(candidateFile.absolutePath),
                    arrayOf(mimeType),
                    null
                )
                if (candidateFile.exists() && candidateFile.length() > 0) {
                    return candidateFile
                }
            }
        } catch (e: Throwable) {
            android.util.Log.e("FileUtils", "Direct file copy fallback failed: ${e.message}", e)
        }

        // 3. Fallback: app-specific external storage (always writable without permissions)
        val appSpecificDir = context.getExternalFilesDir(defaultDirType) ?: context.filesDir
        val fallbackFile = File(appSpecificDir, finalFileName)
        try {
            stagingFile.copyTo(fallbackFile, overwrite = true)
            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(fallbackFile.absolutePath),
                arrayOf(mimeType),
                null
            )
            return fallbackFile
        } catch (e: Throwable) {
            android.util.Log.e("FileUtils", "App-specific fallback copy failed: ${e.message}", e)
        }

        return candidateFile
    }

    fun copyUriToTempFile(context: Context, uri: Uri, fallbackName: String): File? {
        return try {
            val tempDir = File(context.cacheDir, "conversion_temp")
            if (!tempDir.exists()) tempDir.mkdirs()
            val safeName = fallbackName.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
            val extension = if (safeName.contains(".")) {
                safeName.substringAfterLast(".")
            } else {
                "mp4"
            }
            val baseName = if (safeName.contains(".")) {
                safeName.substringBeforeLast(".")
            } else {
                safeName
            }
            val tempFile = File(tempDir, "temp_in_${System.currentTimeMillis()}_${baseName}.$extension")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (tempFile.exists() && tempFile.length() > 0) tempFile else null
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    fun scanAndRegisterMediaStore(context: Context, file: File, mimeType: String): Uri? {
        if (!file.exists()) return null
        return try {
            val isAudio = mimeType.startsWith("audio/")
            val defaultDirType = if (isAudio) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // If output was written to app-private storage, copy to MediaStore so it appears in device Gallery / Music
                if (file.absolutePath.contains("/Android/data/") || file.absolutePath.contains("/cache/")) {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, file.name)
                        put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                        put(MediaStore.MediaColumns.RELATIVE_PATH, "$defaultDirType/VideoConverter")
                        put(MediaStore.MediaColumns.IS_PENDING, 1)
                    }
                    val collectionUri = if (isAudio) {
                        MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    } else {
                        MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                    }
                    val uri = context.contentResolver.insert(collectionUri, values)
                    if (uri != null) {
                        context.contentResolver.openOutputStream(uri)?.use { output ->
                            file.inputStream().use { input ->
                                input.copyTo(output)
                            }
                        }
                        values.clear()
                        values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                        context.contentResolver.update(uri, values, null, null)
                        return uri
                    }
                }
            }
            // Trigger Android MediaScanner to index the file in system gallery / music
            android.media.MediaScannerConnection.scanFile(
                context,
                arrayOf(file.absolutePath),
                arrayOf(mimeType),
                null
            )
            null
        } catch (e: Throwable) {
            e.printStackTrace()
            null
        }
    }

    fun shareFile(context: Context, filePath: String, mimeType: String = "video/*") {
        try {
            val file = File(filePath)
            if (!file.exists()) {
                Toast.makeText(context, "File does not exist: $filePath", Toast.LENGTH_SHORT).show()
                return
            }
            val contentUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Converted Video").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Failed to share: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun openFolder(context: Context, folderPath: String) {
        try {
            val folder = File(folderPath)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse(folder.parent ?: folder.absolutePath), "resource/folder")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, "Location: $folderPath", Toast.LENGTH_LONG).show()
        }
    }

    fun cleanTempFiles(context: Context) {
        try {
            val tempDir = File(context.cacheDir, "conversion_temp")
            if (tempDir.exists()) {
                tempDir.deleteRecursively()
            }
            val stagingDir = File(context.cacheDir, "conversion_staging")
            if (stagingDir.exists()) {
                stagingDir.deleteRecursively()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getMimeTypeFromPath(pathOrName: String): String {
        val ext = pathOrName.substringAfterLast(".", "").lowercase()
        return when (ext) {
            "mp4" -> "video/mp4"
            "mkv" -> "video/x-matroska"
            "avi" -> "video/x-msvideo"
            "mov" -> "video/quicktime"
            "webm" -> "video/webm"
            "flv" -> "video/x-flv"
            "3gp" -> "video/3gpp"
            "ts" -> "video/mp2t"
            "mp3" -> "audio/mpeg"
            "aac" -> "audio/aac"
            "m4a" -> "audio/mp4"
            "opus" -> "audio/opus"
            "ogg" -> "audio/ogg"
            "flac" -> "audio/flac"
            "wav" -> "audio/wav"
            else -> if (ext.isNotEmpty()) "video/*" else "*/*"
        }
    }

    fun playMediaWithExternalApp(context: Context, filePathOrUri: String, title: String = "") {
        try {
            if (filePathOrUri.isBlank()) {
                Toast.makeText(context, "Cannot play: Invalid file path", Toast.LENGTH_SHORT).show()
                return
            }

            val uri: Uri
            val mimeType: String

            if (filePathOrUri.startsWith("content://")) {
                uri = Uri.parse(filePathOrUri)
                mimeType = context.contentResolver.getType(uri) ?: getMimeTypeFromPath(filePathOrUri)
            } else {
                val file = File(filePathOrUri)
                if (!file.exists()) {
                    Toast.makeText(context, "File does not exist: $filePathOrUri", Toast.LENGTH_SHORT).show()
                    return
                }
                uri = try {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        file
                    )
                } catch (e: Exception) {
                    Uri.fromFile(file)
                }
                mimeType = getMimeTypeFromPath(file.name)
            }

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            context.startActivity(intent)
        } catch (e: android.content.ActivityNotFoundException) {
            try {
                val uri = if (filePathOrUri.startsWith("content://")) {
                    Uri.parse(filePathOrUri)
                } else {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        File(filePathOrUri)
                    )
                }
                val isAudio = filePathOrUri.endsWith(".mp3", true) ||
                        filePathOrUri.endsWith(".aac", true) ||
                        filePathOrUri.endsWith(".m4a", true) ||
                        filePathOrUri.endsWith(".opus", true)
                val fallbackIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, if (isAudio) "audio/*" else "video/*")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(fallbackIntent, "Play with").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            } catch (err: Exception) {
                Toast.makeText(context, "No app found on device to play this file", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Error opening player: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun getFileSize(context: Context, uri: Uri, path: String? = null): Long {
        if (!path.isNullOrBlank()) {
            val file = File(path)
            if (file.exists() && file.length() > 0) return file.length()
        }
        return try {
            if (uri.scheme == "content") {
                var size = 0L
                context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val sizeIndex = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
                        if (sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                            size = cursor.getLong(sizeIndex)
                        }
                    }
                }
                if (size > 0) return size
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    if (pfd.statSize > 0) return pfd.statSize
                }
                0L
            } else if (uri.scheme == "file" || (uri.scheme == null && uri.path != null)) {
                val file = File(uri.path ?: uri.toString())
                if (file.exists()) file.length() else 0L
            } else {
                0L
            }
        } catch (e: Exception) {
            0L
        }
    }

    fun getFileName(context: Context, uri: Uri, fallback: String = "Video"): String {
        try {
            if (uri.scheme == "content") {
                context.contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                        if (nameIndex != -1 && !cursor.isNull(nameIndex)) {
                            val name = cursor.getString(nameIndex)
                            if (!name.isNullOrBlank()) return name
                        }
                    }
                }
            }
        } catch (e: Exception) {}
        val last = uri.lastPathSegment
        return if (!last.isNullOrBlank()) last.substringAfterLast("/") else fallback
    }
}
