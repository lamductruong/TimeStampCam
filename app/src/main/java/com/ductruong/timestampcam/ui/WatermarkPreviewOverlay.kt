package com.ductruong.timestampcam.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ductruong.timestampcam.model.LocationInfo
import com.ductruong.timestampcam.model.WatermarkConfig
import com.ductruong.timestampcam.model.WatermarkTemplate
import com.ductruong.timestampcam.util.TimeUtils
import java.util.Date

@Composable
fun WatermarkPreviewOverlay(
    config: WatermarkConfig,
    location: LocationInfo,
    currentTime: Date,
    modifier: Modifier = Modifier
) {
    val timeText = TimeUtils.getTimeString(currentTime, config.showSeconds)
    val dateText = TimeUtils.getDateString(currentTime)
    val dayText = TimeUtils.getVietnameseDayOfWeek(currentTime)
    val accent = config.accentColor.color

    val shadowStyle = Shadow(
        color = Color.Black.copy(alpha = 0.75f),
        offset = Offset(1.5f, 1.5f),
        blurRadius = 4f
    )

    Box(modifier = modifier.fillMaxWidth()) {
        when (config.template) {
            WatermarkTemplate.CLASSIC -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))
                            )
                        )
                        .padding(start = 14.dp, end = 112.dp, top = 14.dp, bottom = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.height(IntrinsicSize.Min)
                    ) {
                        Text(
                            text = timeText,
                            style = TextStyle(
                                color = Color.White,
                                fontSize = if (config.showSeconds) 34.sp else 44.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-1.5).sp,
                                shadow = shadowStyle
                            )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .fillMaxHeight()
                                .padding(vertical = 5.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(accent)
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Column {
                            Text(
                                text = dateText,
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Normal,
                                    shadow = shadowStyle
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dayText,
                                style = TextStyle(
                                    color = Color.White,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    shadow = shadowStyle
                                )
                            )
                        }
                    }

                    if (config.showAddress && location.address.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = location.address,
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 12.5.sp,
                                lineHeight = 16.sp,
                                shadow = shadowStyle
                            )
                        )
                    }
                    if (config.showCoords && location.coordsText.isNotBlank()) {
                        Text(
                            text = "GPS: ${location.coordsText}",
                            style = TextStyle(
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = 12.sp,
                                shadow = shadowStyle
                            )
                        )
                    }
                    if (config.note.isNotBlank()) {
                        Text(
                            text = "Ghi chú: ${config.note}",
                            style = TextStyle(
                                color = accent,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                shadow = shadowStyle
                            )
                        )
                    }
                }

                // Bottom-right two-tone TimeStampTag
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "Time",
                            style = TextStyle(
                                color = accent,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                shadow = shadowStyle
                            )
                        )
                        Text(
                            text = "Stamp",
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                shadow = shadowStyle
                            )
                        )
                    }
                    Text(
                        text = "Chụp ngày giờ",
                        style = TextStyle(
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 10.sp,
                            shadow = shadowStyle
                        )
                    )
                }

            }

            WatermarkTemplate.ATTENDANCE -> {
                val labelColor = if (accent == Color.White || config.accentColor.colorHex == 0xFFFFD600L) Color.Black else Color.White
                Column(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth(0.86f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xB8141820))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(accent)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = config.attendanceLabel,
                            color = labelColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = timeText,
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "$dateText • $dayText",
                                color = Color.LightGray,
                                fontSize = 11.5.sp,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                        if (config.showAddress && location.address.isNotBlank()) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(text = location.address, color = Color.White, fontSize = 11.5.sp, lineHeight = 15.sp)
                        }
                        if (config.showCoords && location.coordsText.isNotBlank()) {
                            Text(text = "GPS: ${location.coordsText}", color = Color.LightGray, fontSize = 11.sp)
                        }
                        if (config.note.isNotBlank()) {
                            Text(text = "Ghi chú: ${config.note}", color = accent, fontSize = 11.5.sp)
                        }
                    }
                }
            }

            WatermarkTemplate.PROJECT -> {
                Row(
                    modifier = Modifier
                        .padding(14.dp)
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xB010141A))
                ) {
                    Box(
                        modifier = Modifier
                            .width(5.dp)
                            .fillMaxHeight()
                            .background(accent)
                    )
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            text = config.projectTitle.ifBlank { "Báo cáo công việc" },
                            color = accent,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Thời gian: $timeText  |  $dateText ($dayText)",
                            color = Color.White,
                            fontSize = 11.5.sp
                        )
                        if (config.showAddress && location.address.isNotBlank()) {
                            Text(text = "Địa điểm: ${location.address}", color = Color.White, fontSize = 11.5.sp, lineHeight = 15.sp)
                        }
                        if (config.showCoords && location.coordsText.isNotBlank()) {
                            Text(text = "Tọa độ: ${location.coordsText}", color = Color.LightGray, fontSize = 11.sp)
                        }
                        if (config.note.isNotBlank()) {
                            Text(text = "Ghi chú: ${config.note}", color = Color.White, fontSize = 11.5.sp)
                        }
                    }
                }
            }

            WatermarkTemplate.MINIMAL -> {
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    if (config.note.isNotBlank()) {
                        Text(
                            text = config.note,
                            textAlign = TextAlign.End,
                            style = TextStyle(color = accent, fontSize = 12.sp, shadow = shadowStyle)
                        )
                    }
                    if (config.showCoords && location.coordsText.isNotBlank()) {
                        Text(
                            text = location.coordsText,
                            textAlign = TextAlign.End,
                            style = TextStyle(color = Color.White, fontSize = 12.sp, shadow = shadowStyle)
                        )
                    }
                    if (config.showAddress && location.address.isNotBlank()) {
                        Text(
                            text = location.address,
                            textAlign = TextAlign.End,
                            style = TextStyle(color = Color.White, fontSize = 12.sp, shadow = shadowStyle)
                        )
                    }
                    Text(
                        text = "$dateText ($dayText) $timeText",
                        textAlign = TextAlign.End,
                        style = TextStyle(color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium, shadow = shadowStyle)
                    )
                }
            }
        }
    }
}

@Composable
fun VerticalLocalCodeOverlay(
    config: WatermarkConfig,
    currentTime: Date,
    modifier: Modifier = Modifier
) {
    if (config.template != WatermarkTemplate.CLASSIC) return
    val accent = config.accentColor.color
    val codePreview = TimeUtils.generateLocalPhotoCode(currentTime)
    val shadowStyle = Shadow(
        color = Color.Black.copy(alpha = 0.75f),
        offset = Offset(1f, 1f),
        blurRadius = 3f
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .padding(end = 2.dp)
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0, maxWidth = Int.MAX_VALUE))
                layout(placeable.height, placeable.width) {
                    placeable.place(
                        x = (placeable.height - placeable.width) / 2,
                        y = (placeable.width - placeable.height) / 2
                    )
                }
            }
            .rotate(-90f)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .border(1.dp, Color.White.copy(alpha = 0.9f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(3.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "$codePreview  Local Stamp",
            style = TextStyle(
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                shadow = shadowStyle
            )
        )
    }
}
