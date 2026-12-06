package io.github.hagaybar.ruthonthemove.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import io.github.hagaybar.ruthonthemove.R
import io.github.hagaybar.ruthonthemove.ui.StepsUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Makes the share image for what is on screen and opens Android's share sheet (WhatsApp, Telegram,
 * Messages, email...). The image is handed over through FileProvider: the receiving app gets
 * read access to that one file and nothing else.
 */
object Sharer {
    suspend fun share(context: Context, state: StepsUiState) {
        val card = ShareCard.from(context, state)
        val file = withContext(Dispatchers.Default) {
            val bitmap = ShareCardRenderer.render(card)
            withContext(Dispatchers.IO) {
                val dir = File(context.cacheDir, "shared").apply { mkdirs() }
                // One image at a time; a fresh name each time so no app shows a stale cached copy.
                dir.listFiles()?.forEach { it.delete() }
                val out = File(dir, "steps-${state.period.kind.name.lowercase()}-${state.period.start}-${System.currentTimeMillis()}.png")
                out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                bitmap.recycle()
                out
            }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, context.getString(R.string.share_text, card.total, card.periodLabel))
            clipData = ClipData.newRawUri(null, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(send, context.getString(R.string.share_chooser))
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
        )
    }
}
