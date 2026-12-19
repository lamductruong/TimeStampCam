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
        val pad = 32f * scale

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
        if (config.template == WatermarkTemplate.CLASSIC) {
            drawCornerTagAndVerticalCode(canvas, w, h, scale, pad, accentColor, date)
        }
        return result
    }

    private fun drawCornerTagAndVerticalCode(
        canvas: Canvas,
        w: Float,
        h: Float,
        scale: Float,
        pad: Float,
        accentColor: Int,
        date: Date
    ) {
        val condensedBold = Typeface.create("sans-serif-condensed", Typeface.BOLD)
        val condensedNorm = Typeface.create("sans-serif-condensed", Typeface.NORMAL)

        // Bottom-right two-tone logo tag: "Time" (accent) + "Stamp" (white) + subtitle
        val part1 = "Time"
        val part2 = "Stamp"
        val subText = "Chụp ngày giờ"

        val p1 = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 46f * scale
            typeface = condensedBold
            setShadowLayer(6f, 1.5f, 1.5f, Color.argb(185, 0, 0, 0))
        }
        val p2 = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f * scale
            typeface = condensedBold
            setShadowLayer(6f, 1.5f, 1.5f, Color.argb(185, 0, 0, 0))
        }
        val pSub = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(235, 255, 255, 255)
            textSize = 26f * scale
            typeface = condensedNorm
            setShadowLayer(5f, 1f, 1f, Color.argb(185, 0, 0, 0))
        }

        val w1 = p1.measureText(part1)
        val w2 = p2.measureText(part2)
        val totalW = w1 + w2
        val tagX = w - pad - totalW
        val subY = h - pad
        val titleY = subY - 32f * scale

        canvas.drawText(part1, tagX, titleY, p1)
        canvas.drawText(part2, tagX + w1, titleY, p2)

        val subW = pSub.measureText(subText)
        canvas.drawText(subText, w - pad - subW, subY, pSub)

        // Right-edge rotated vertical local photo code
        val photoCode = TimeUtils.generateLocalPhotoCode(date)
        val codeLabel = "$photoCode  Local Stamp"
        val vPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(230, 255, 255, 255)
            textSize = 24f * scale
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setShadowLayer(5f, 1f, 1f, Color.argb(180, 0, 0, 0))
        }

        canvas.save()
        val vx = w - 14f * scale
        val vy = h * 0.50f
        canvas.translate(vx, vy)
        canvas.rotate(-90f)
        val textW = vPaint.measureText(codeLabel)
        canvas.drawText(codeLabel, -textW / 2f, 0f, vPaint)

        // Small minimalist circle badge icon before vertical text
        val cx = -textW / 2f - 18f * scale
        val cy = -8f * scale
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 2.5f * scale
        }
        canvas.drawCircle(cx, cy, 9f * scale, circlePaint)
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawCircle(cx, cy, 3.5f * scale, dotPaint)
        canvas.restore()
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
        val maxTextWidth = (w - pad * 2 - 230f * scale).toInt().coerceAtLeast(100)
        val infoText = bottomLines.joinToString("\n")

        val infoLayout = if (infoText.isNotEmpty()) {
            StaticLayout.Builder.obtain(infoText, 0, infoText.length, infoPaint, maxTextWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(6f * scale, 1f)
                .build()
        } else null

        val infoHeight = infoLayout?.height?.toFloat() ?: 0f
        val timeSize = if (config.showSeconds) 96f * scale else 128f * scale
        val condensedBold = Typeface.create("sans-serif-condensed", Typeface.BOLD)
        val timePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = timeSize
            typeface = condensedBold
            textScaleX = 0.88f
            setShadowLayer(6f, 1.5f, 1.5f, Color.argb(180, 0, 0, 0))
        }
        val timeStrokePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(155, 0, 0, 0)
            textSize = timeSize
            typeface = condensedBold
            textScaleX = 0.88f
            style = Paint.Style.STROKE
            strokeWidth = 3.2f * scale
        }
        val datePaint = makeShadowPaint(Color.WHITE, 36f * scale, bold = false).apply {
            typeface = Typeface.create("sans-serif-condensed", Typeface.NORMAL)
        }
        val dayPaint = makeShadowPaint(Color.WHITE, 36f * scale, bold = true).apply {
            typeface = Typeface.create("sans-serif-condensed", Typeface.BOLD)
        }

        val timeWidth = timePaint.measureText(timeText)
        val rowHeight = 112f * scale
        val gap = if (infoHeight > 0) 18f * scale else 0f
        val topY = h - pad - infoHeight - gap - rowHeight

        // Draw subtle bottom gradient for readability
        val gradPaint = Paint().apply {
            shader = android.graphics.LinearGradient(
                0f, topY - 70f * scale, 0f, h,
                Color.TRANSPARENT, Color.argb(120, 0, 0, 0),
                android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, topY - 70f * scale, w, h, gradPaint)

        // Tall Condensed Clock with subtle dark outline
        canvas.drawText(timeText, pad, topY + rowHeight - 10f * scale, timeStrokePaint)
        canvas.drawText(timeText, pad, topY + rowHeight - 10f * scale, timePaint)

        // Thin Accent Vertical Bar
        val barX = pad + timeWidth + 24f * scale
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor }
        canvas.drawRoundRect(
            RectF(barX, topY + 12f * scale, barX + 5.5f * scale, topY + rowHeight - 6f * scale),
            3f * scale, 3f * scale, barPaint
        )

        // Date ("19 Tháng 12,2026") & Vietnamese Day ("Thứ Bảy")
        val textX = barX + 20f * scale
        canvas.drawText(dateText, textX, topY + 46f * scale, datePaint)
        canvas.drawText(dayText, textX, topY + 96f * scale, dayPaint)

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
