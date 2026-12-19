package com.ductruong.timestampcam.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.ductruong.timestampcam.model.LocationInfo
import com.ductruong.timestampcam.model.WatermarkConfig
import com.ductruong.timestampcam.model.WatermarkTemplate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WatermarkRenderer {

    fun cropToAspectRatio(source: Bitmap, targetRatio: Float): Bitmap {
        val srcWidth = source.width.toFloat()
        val srcHeight = source.height.toFloat()
        val srcRatio = srcWidth / srcHeight

        return if (srcRatio > targetRatio) {
            val newWidth = (srcHeight * targetRatio).toInt()
            val xOffset = ((srcWidth - newWidth) / 2f).toInt()
            Bitmap.createBitmap(source, xOffset.coerceAtLeast(0), 0, newWidth.coerceAtMost(source.width), source.height)
        } else {
            val newHeight = (srcWidth / targetRatio).toInt()
            val yOffset = ((srcHeight - newHeight) / 2f).toInt()
            Bitmap.createBitmap(source, 0, yOffset.coerceAtLeast(0), source.width, newHeight.coerceAtMost(source.height))
        }
    }

    fun applyWatermark(
        original: Bitmap,
        config: WatermarkConfig,
        location: LocationInfo,
        date: Date = Date()
    ): Bitmap {
        val cropped = cropToAspectRatio(original, config.aspectRatio.ratio)
        val result = cropped.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = Canvas(result)

        val w = result.width.toFloat()
        val h = result.height.toFloat()
        val scale = w / 1080f
        val pad = 42f * scale

        val timeText = TimeUtils.getTimeString(date, config.showSeconds)
        val dateText = TimeUtils.getDateString(date)
        val dayText = TimeUtils.getVietnameseDayOfWeek(date)
        val accentColor = config.accentColor.androidColor

        when (config.template) {
            WatermarkTemplate.CLASSIC -> {
                drawClassicTemplate(canvas, w, h, scale, pad, timeText, dateText, dayText, accentColor, config, location)
            }
            WatermarkTemplate.ATTENDANCE -> {
                drawAttendanceTemplate(canvas, w, h, scale, pad, timeText, dateText, dayText, accentColor, config, location)
            }
            WatermarkTemplate.PROJECT -> {
                drawProjectTemplate(canvas, w, h, scale, pad, timeText, dateText, dayText, accentColor, config, location)
            }
            WatermarkTemplate.MINIMAL -> {
                drawMinimalTemplate(canvas, w, h, scale, pad, timeText, dateText, dayText, accentColor, config, location)
            }
        }
        return result
    }

    private fun makeShadowPaint(color: Int, size: Float, bold: Boolean = false): TextPaint {
        return TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
            setShadowLayer(6f, 1.5f, 1.5f, Color.argb(190, 0, 0, 0))
        }
    }

    private fun drawClassicTemplate(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        pad: Float,
        timeText: String,
        dateText: String,
        dayText: String,
        accentColor: Int,
        config: WatermarkConfig,
        location: LocationInfo
    ) {
        val bottomLines = mutableListOf<String>()
        if (config.showAddress && location.address.isNotBlank()) bottomLines.add(location.address)
        if (config.showCoords && location.coordsText.isNotBlank()) bottomLines.add("GPS: ${location.coordsText}")
        if (config.note.isNotBlank()) bottomLines.add("Ghi chú: ${config.note}")

        val infoPaint = makeShadowPaint(Color.WHITE, 34f * scale, bold = false)
        val maxTextWidth = (w - pad * 2).toInt().coerceAtLeast(100)
        val infoText = bottomLines.joinToString("\n")

        val infoLayout = if (infoText.isNotEmpty()) {
            StaticLayout.Builder.obtain(infoText, 0, infoText.length, infoPaint, maxTextWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(6f * scale, 1f)
                .build()
        } else null

        val infoHeight = infoLayout?.height?.toFloat() ?: 0f
        val timePaint = makeShadowPaint(Color.WHITE, if (config.showSeconds) 88f * scale else 112f * scale, bold = true)
        val datePaint = makeShadowPaint(Color.WHITE, 36f * scale, bold = true)
        val dayPaint = makeShadowPaint(Color.WHITE, 34f * scale, bold = false)

        val timeWidth = timePaint.measureText(timeText)
        val rowHeight = 104f * scale
        val gap = if (infoHeight > 0) 20f * scale else 0f
        val topY = h - pad - infoHeight - gap - rowHeight

        // Draw subtle bottom gradient for readability
        val gradPaint = Paint().apply {
            shader = android.graphics.LinearGradient(
                0f, topY - 80f * scale, 0f, h,
                Color.TRANSPARENT, Color.argb(150, 0, 0, 0),
                android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, topY - 80f * scale, w, h, gradPaint)

        // Big Time
        canvas.drawText(timeText, pad, topY + rowHeight - 16f * scale, timePaint)

        // Accent Vertical Bar
        val barX = pad + timeWidth + 24f * scale
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawRoundRect(
            RectF(barX, topY + 12f * scale, barX + 8f * scale, topY + rowHeight - 8f * scale),
            4f * scale, 4f * scale, barPaint
        )

        // Date & Vietnamese Day
        val textX = barX + 24f * scale
        canvas.drawText(dateText, textX, topY + 46f * scale, datePaint)
        canvas.drawText(dayText, textX, topY + 90f * scale, dayPaint)

        // Address / Coords / Note
        if (infoLayout != null) {
            canvas.save()
            canvas.translate(pad, h - pad - infoHeight)
            infoLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun drawAttendanceTemplate(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        pad: Float,
        timeText: String,
        dateText: String,
        dayText: String,
        accentColor: Int,
        config: WatermarkConfig,
        location: LocationInfo
    ) {
        val cardWidth = (w * 0.84f).coerceAtMost(920f * scale)
        val innerPad = 28f * scale

        val lines = mutableListOf<String>()
        if (config.showAddress && location.address.isNotBlank()) lines.add(location.address)
        if (config.showCoords && location.coordsText.isNotBlank()) lines.add("GPS: ${location.coordsText}")
        if (config.note.isNotBlank()) lines.add("Ghi chú: ${config.note}")

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 31f * scale
        }
        val bodyText = lines.joinToString("\n")
        val bodyLayout = if (bodyText.isNotEmpty()) {
            StaticLayout.Builder.obtain(bodyText, 0, bodyText.length, bodyPaint, (cardWidth - innerPad * 2).toInt())
                .setLineSpacing(5f * scale, 1f)
                .build()
        } else null

        val headerH = 68f * scale
        val timeRowH = 92f * scale
        val bodyH = bodyLayout?.height?.toFloat() ?: 0f
        val cardH = headerH + timeRowH + bodyH + innerPad * 2

        val left = pad
        val top = h - pad - cardH
        val rect = RectF(left, top, left + cardWidth, top + cardH)

        // Semi-transparent dark card
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(185, 20, 24, 32) }
        canvas.drawRoundRect(rect, 20f * scale, 20f * scale, bgPaint)

        // Top accent header pill
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawRoundRect(
            RectF(left, top, left + cardWidth, top + headerH),
            20f * scale, 20f * scale, headerPaint
        )
        canvas.drawRect(left, top + headerH - 20f * scale, left + cardWidth, top + headerH, headerPaint)

        val headerTextColor = if (accentColor == Color.WHITE || accentColor == 0xFFFFD600.toInt()) Color.BLACK else Color.WHITE
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = headerTextColor
            textSize = 34f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(config.attendanceLabel, left + innerPad, top + 46f * scale, labelPaint)

        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 66f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.LTGRAY
            textSize = 30f * scale
        }
        canvas.drawText(timeText, left + innerPad, top + headerH + 68f * scale, timePaint)
        val tw = timePaint.measureText(timeText)
        canvas.drawText("$dateText • $dayText", left + innerPad + tw + 20f * scale, top + headerH + 58f * scale, datePaint)

        if (bodyLayout != null) {
            canvas.save()
            canvas.translate(left + innerPad, top + headerH + timeRowH + innerPad * 0.4f)
            bodyLayout.draw(canvas)
            canvas.restore()
        }
    }

    private fun drawProjectTemplate(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        pad: Float,
        timeText: String,
        dateText: String,
        dayText: String,
        accentColor: Int,
        config: WatermarkConfig,
        location: LocationInfo
    ) {
        val cardWidth = w - pad * 2
        val innerPad = 28f * scale

        val rows = mutableListOf<String>()
        rows.add("Thời gian: $timeText  |  $dateText ($dayText)")
        if (config.showAddress && location.address.isNotBlank()) rows.add("Địa điểm: ${location.address}")
        if (config.showCoords && location.coordsText.isNotBlank()) rows.add("Tọa độ: ${location.coordsText}")
        if (config.note.isNotBlank()) rows.add("Ghi chú: ${config.note}")

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 30f * scale
        }
        val bodyText = rows.joinToString("\n")
        val bodyLayout = StaticLayout.Builder.obtain(
            bodyText, 0, bodyText.length, bodyPaint, (cardWidth - innerPad * 2 - 14f * scale).toInt()
        ).setLineSpacing(8f * scale, 1f).build()

        val titleH = 54f * scale
        val cardH = titleH + bodyLayout.height + innerPad * 2
        val left = pad
        val top = h - pad - cardH

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(175, 16, 20, 26) }
        canvas.drawRoundRect(RectF(left, top, left + cardWidth, top + cardH), 16f * scale, 16f * scale, bgPaint)

        // Left vertical accent stripe
        val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawRoundRect(RectF(left, top, left + 12f * scale, top + cardH), 16f * scale, 16f * scale, stripePaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 34f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(config.projectTitle.ifBlank { "Báo cáo công việc" }, left + innerPad + 10f * scale, top + innerPad + 30f * scale, titlePaint)

        canvas.save()
        canvas.translate(left + innerPad + 10f * scale, top + titleH + innerPad * 0.8f)
        bodyLayout.draw(canvas)
        canvas.restore()
    }

    private fun drawMinimalTemplate(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        pad: Float,
        timeText: String,
        dateText: String,
        dayText: String,
        accentColor: Int,
        config: WatermarkConfig,
        location: LocationInfo
    ) {
        val lines = mutableListOf<String>()
        lines.add("$dateText ($dayText) $timeText")
        if (config.showAddress && location.address.isNotBlank()) lines.add(location.address)
        if (config.showCoords && location.coordsText.isNotBlank()) lines.add(location.coordsText)
        if (config.note.isNotBlank()) lines.add(config.note)

        val paint = makeShadowPaint(Color.WHITE, 34f * scale, bold = false).apply {
            textAlign = Paint.Align.RIGHT
        }
        var y = h - pad
        for (line in lines.reversed()) {
            canvas.drawText(line, w - pad, y, paint)
            y -= 44f * scale
        }
    }

    fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Uri? {
        val filename = "TS_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.jpg"
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, "${Environment.DIRECTORY_DCIM}/TimeStampCam")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues) ?: return null

        return try {
            resolver.openOutputStream(uri)?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
            uri
        } catch (_: Exception) {
            resolver.delete(uri, null, null)
            null
        }
    }
}
