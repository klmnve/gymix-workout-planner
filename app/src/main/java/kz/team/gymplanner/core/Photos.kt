package kz.team.gymplanner.core

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.*
import kotlinx.coroutines.*

/** Галереядан таңдалған суреттің көшірмесі: түпнұсқасы өшсе де тарихта қалады */
suspend fun copyPhoto(context: Context, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val file =
                File(
                    File(context.filesDir, "photos").apply { mkdirs() },
                    "${UUID.randomUUID()}.jpg",
                )
            context.contentResolver.openInputStream(uri)!!.use { from ->
                file.outputStream().use { from.copyTo(it) }
            }
            file.path
        }
            .getOrNull()
    }
