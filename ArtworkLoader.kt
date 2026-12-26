package com.musicplayerpro.v2

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri

object ArtworkLoader {

    fun loadArtwork(context: Context, uri: Uri): Bitmap? {
        val retriever = MediaMetadataRetriever()

        return try {
            retriever.setDataSource(context, uri)

            val artworkBytes = retriever.embeddedPicture

            if (artworkBytes != null) {
                BitmapFactory.decodeByteArray(
                    artworkBytes,
                    0,
                    artworkBytes.size
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
                // Ignore cleanup errors
            }
        }
    }
}
