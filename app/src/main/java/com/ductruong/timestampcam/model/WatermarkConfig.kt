package com.ductruong.timestampcam.model

import androidx.compose.ui.graphics.Color

enum class WatermarkTemplate(val displayName: String) {
    CLASSIC("Cơ bản"),
    ATTENDANCE("Chấm công"),
    PROJECT("Công trường"),
    MINIMAL("Tối giản")
}

enum class AspectRatioOption(val label: String, val ratio: Float) {
    RATIO_3_4("3:4", 3f / 4f),
    RATIO_9_16("9:16", 9f / 16f),
    RATIO_1_1("1:1", 1f)
}

enum class AccentColorOption(val label: String, val colorHex: Long) {
    YELLOW("Vàng", 0xFFFFD600),
    GREEN("Xanh lá", 0xFF00C853),
    BLUE("Xanh dương", 0xFF2979FF),
    RED("Đỏ", 0xFFFF3D00),
    WHITE("Trắng", 0xFFFFFFFF);

    val color: Color get() = Color(colorHex)
    val androidColor: Int get() = colorHex.toInt()
}

data class LocationInfo(
    val address: String = "Đang xác định vị trí...",
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val coordsText: String
        get() = if (latitude != null && longitude != null) {
            String.format("%.6f, %.6f", latitude, longitude)
        } else {
            ""
        }
}

data class WatermarkConfig(
    val template: WatermarkTemplate = WatermarkTemplate.CLASSIC,
    val accentColor: AccentColorOption = AccentColorOption.YELLOW,
    val showSeconds: Boolean = false,
    val showAddress: Boolean = true,
    val showCoords: Boolean = false,
    val note: String = "",
    val attendanceLabel: String = "VÀO CA",
    val projectTitle: String = "Báo cáo công việc",
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_3_4
)
