package me.preonic.clearline.share

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import me.preonic.clearline.domain.model.QuitProfile
import me.preonic.clearline.domain.model.QuitStats
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object MilestoneCardRenderer {

    fun shareMilestoneCard(
        context: Context,
        headline: String,
        subtitle: String,
        profile: QuitProfile,
        stats: QuitStats
    ) {
        val bitmap = renderCardBitmap(headline, subtitle, profile, stats)
        val cacheDir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(cacheDir, "clearline_milestone_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$headline — Tracked offline with Clearline.")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share Milestone Card"))
    }

    fun renderCardBitmap(
        headline: String,
        subtitle: String,
        profile: QuitProfile,
        stats: QuitStats
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFF0F172A.toInt(), 0xFF0F766E.toInt(), 0xFF115E59.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x18FFFFFF
        }
        canvas.drawRoundRect(RectF(64f, 64f, width - 64f, height - 64f), 48f, 48f, cardPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF2DD4BF.toInt()
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.14f
        }
        canvas.drawText("CLEARLINE", 120f, 165f, brandPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 68f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        drawWrappedText(canvas, headline, 120f, 300f, width - 240f, titlePaint, 84f)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFCCFBF1.toInt()
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        drawWrappedText(canvas, subtitle, 120f, 510f, width - 240f, subPaint, 48f)

        val totalDays = if (stats.duration.isFuture) 0L else stats.duration.totalSeconds / 86_400L
        val metrics = listOf(
            "SMOKE-FREE TIME" to "${totalDays}d ${stats.duration.hours}h ${stats.duration.minutes}m",
            "MONEY SAVED" to "${profile.currencySymbol}${"%.2f".format(Locale.US, stats.moneySaved)}",
            "${profile.productType.unitPlural.uppercase()} AVOIDED" to "${stats.unitsAvoided.toInt()}",
            "LIFE REGAINED (EST.)" to "${(stats.lifeRegainedMinutes / 60.0).toInt()} hrs"
        )

        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x260F172A }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF99F6E4.toInt()
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 46f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        val startY = 720f
        metrics.forEachIndexed { idx, (label, value) ->
            val col = idx % 2
            val row = idx / 2
            val left = 120f + col * 430f
            val top = startY + row * 210f
            canvas.drawRoundRect(RectF(left, top, left + 400f, top + 180f), 28f, 28f, boxPaint)
            canvas.drawText(label, left + 28f, top + 64f, labelPaint)
            canvas.drawText(value, left + 28f, top + 132f, valuePaint)
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xBBFFFFFF.toInt()
            textSize = 26f
        }
        canvas.drawText("100% Offline & Open Source  •  github.com/Primeeex/Clearline", 120f, height - 115f, footerPaint)
        return bitmap
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineHeight: Float
    ) {
        val words = text.split(" ")
        var line = ""
        var y = startY
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line, x, y, paint)
                line = word
                y += lineHeight
            } else {
                line = candidate
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, x, y, paint)
        }
    }
}
