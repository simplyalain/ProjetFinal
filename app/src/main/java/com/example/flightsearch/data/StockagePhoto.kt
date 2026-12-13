package com.example.flightsearch.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/** Enregistre les photos de profil dans le stockage interne de l'application. */
interface StockagePhoto {
    /** Copie (et réduit) l'image choisie. Retourne le chemin du fichier, ou null en cas d'échec. */
    suspend fun enregistrer(uriTexte: String, utilisateurId: Long): String?

    fun supprimer(chemin: String)
}

class StockagePhotoLocal(private val context: Context) : StockagePhoto {

    private val dossier: File
        get() = File(context.filesDir, "photos").also { it.mkdirs() }

    override suspend fun enregistrer(uriTexte: String, utilisateurId: Long): String? =
        withContext(Dispatchers.IO) {
            try {
                val uri = Uri.parse(uriTexte)
                val resolver = context.contentResolver

                // 1) Lire les dimensions pour réduire l'image (évite de charger une photo de 12 Mpx)
                val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
                var echantillon = 1
                while (limites.outWidth / echantillon > TAILLE_MAX * 2 ||
                    limites.outHeight / echantillon > TAILLE_MAX * 2
                ) {
                    echantillon *= 2
                }

                // 2) Décoder l'image réduite
                val options = BitmapFactory.Options().apply { inSampleSize = echantillon }
                var image = resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                } ?: return@withContext null

                // 3) Corriger l'orientation indiquée par la photo (EXIF)
                val rotation = resolver.openInputStream(uri)?.use { flux ->
                    when (ExifInterface(flux).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                        else -> 0f
                    }
                } ?: 0f
                if (rotation != 0f) {
                    val matrice = Matrix().apply { postRotate(rotation) }
                    image = Bitmap.createBitmap(image, 0, 0, image.width, image.height, matrice, true)
                }

                // 4) Enregistrer en JPEG dans le stockage interne
                val fichier = File(dossier, "profil_${utilisateurId}_${System.currentTimeMillis()}.jpg")
                FileOutputStream(fichier).use { image.compress(Bitmap.CompressFormat.JPEG, 85, it) }
                fichier.absolutePath
            } catch (e: Exception) {
                null
            }
        }

    override fun supprimer(chemin: String) {
        val fichier = File(chemin)
        // On ne supprime que les fichiers du dossier des photos de l'application
        if (fichier.parentFile?.canonicalPath == dossier.canonicalPath) {
            fichier.delete()
        }
    }

    private companion object {
        const val TAILLE_MAX = 512
    }
}
