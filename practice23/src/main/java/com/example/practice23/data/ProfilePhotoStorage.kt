package com.example.practice23.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.AtomicFile
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProfilePhotoStorage(private val directory: File) {
    suspend fun read(userId: String): Bitmap? = withContext(photoDispatcher) {
        try {
            photoFile(userId).openRead().use { BitmapFactory.decodeStream(it) }
        } catch (_: IOException) {
            null
        }
    }

    suspend fun save(userId: String, photo: Bitmap) = withContext(photoDispatcher) {
        val file = photoFile(userId)
        val output = file.startWrite()
        try {
            if (!photo.compress(Bitmap.CompressFormat.PNG, 100, output)) {
                throw IOException("Could not encode the profile photo")
            }
            file.finishWrite(output)
        } catch (error: IOException) {
            file.failWrite(output)
            throw error
        }
    }

    private fun photoFile(userId: String): AtomicFile =
        AtomicFile(File(directory, "avatar-${Uri.encode(userId)}.png"))
    private companion object {
        val photoDispatcher = Dispatchers.IO.limitedParallelism(1)
    }
}
