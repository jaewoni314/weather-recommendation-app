package com.example.project.ui

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.WeatherUiState
import com.example.project.ui.theme.AppColors
import com.example.project.util.SettingsManager
import java.util.Calendar

@Composable
fun SettingsScreen(state: WeatherUiState, onUpdateLocation: () -> Unit) {
    val context = LocalContext.current

    // ✅ SharedPreferences 에서 초기값 로드
    var alarmOn by remember { mutableStateOf(SettingsManager.isAlarmOn(context)) }
    var alarmHour by remember { mutableIntStateOf(SettingsManager.getAlarmHour(context)) }
    var alarmMinute by remember { mutableIntStateOf(SettingsManager.getAlarmMinute(context)) }
    var rainAlert by remember { mutableStateOf(SettingsManager.isRainAlertOn(context)) }
    var coldAlert by remember { mutableStateOf(SettingsManager.isColdAlertOn(context)) }
    var tempDiffAlert by remember { mutableStateOf(SettingsManager.isTempDiffAlertOn(context)) }
    var tempUnit by remember { mutableStateOf(SettingsManager.getTempUnit(context)) }

    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // 헤더
        Text(
            "설정",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.TextDark
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "맞춤 알림과 표시 옵션을 설정하세요",
            color = AppColors.TextGray,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(24.dp))

        SectionLabel("설정")
        Spacer(Modifier.height(10.dp))

        // 1. 코디 미리 알림 (메인 알림)
        SettingCard(
            icon = Icons.Default.Notifications,
            iconColor = AppColors.Accent,
            title = "코디 미리 알림",
            subtitle = "날씨에 맞는 옷차림을 매일 알려드려요"
        ) {
            SwitchRow(
                label = if (alarmOn) "알림 활성화됨" else "알림 비활성화됨",
                checked = alarmOn,
                onChange = {
                    alarmOn = it
                    SettingsManager.setAlarmOn(context, it)
                    showToast(context, if (it) "✅ 알림이 켜졌어요" else "🔕 알림이 꺼졌어요")
                }
            )
        }

        Spacer(Modifier.height(12.dp))

        // 2. 알림 시간 (TimePicker)
        SettingCard(
            icon = Icons.Default.AccessTime,
            iconColor = AppColors.Warning,
            title = "알림 시간",
            subtitle = "매일 알림을 받을 시간을 정하세요"
        ) {
            // 현재 시간 표시
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.Background)
                    .clickable {
                        showTimePicker(context, alarmHour, alarmMinute) { h, m ->
                            alarmHour = h
                            alarmMinute = m
                            SettingsManager.setAlarmTime(context, h, m)
                            showToast(context, "⏰ 알림 시간이 변경되었어요")
                        }
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.AccessTime, null,
                    tint = AppColors.Warning,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    formatTime(alarmHour, alarmMinute),
                    color = AppColors.TextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "변경",
                    color = AppColors.Primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(10.dp))

            // 빠른 시간 프리셋
            Text(
                "빠른 설정",
                color = AppColors.TextGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PresetChip("🌅 아침 7시", alarmHour == 7 && alarmMinute == 0) {
                    alarmHour = 7
                    alarmMinute = 0
                    SettingsManager.setAlarmTime(context, 7, 0)
                }
                PresetChip("🌆 저녁 9시", alarmHour == 21 && alarmMinute == 0) {
                    alarmHour = 21
                    alarmMinute = 0
                    SettingsManager.setAlarmTime(context, 21, 0)
                }
                PresetChip("🌙 밤 10시", alarmHour == 22 && alarmMinute == 0) {
                    alarmHour = 22
                    alarmMinute = 0
                    SettingsManager.setAlarmTime(context, 22, 0)
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 3. 추가 알림 (세분화)
        SettingCard(
            icon = Icons.Default.Notifications,
            iconColor = AppColors.Info,
            title = "특별 알림",
            subtitle = "특정 날씨일 때 추가 알림을 받아요"
        ) {
            ToggleRow(
                emoji = "☔",
                title = "비 예보 알림",
                desc = "강수 확률이 높을 때 미리 알려요",
                checked = rainAlert,
                onChange = {
                    rainAlert = it
                    SettingsManager.setRainAlertOn(context, it)
                }
            )
            Spacer(Modifier.height(8.dp))
            ToggleRow(
                emoji = "🥶",
                title = "한파 알림",
                desc = "기온이 5°C 미만일 때 알려요",
                checked = coldAlert,
                onChange = {
                    coldAlert = it
                    SettingsManager.setColdAlertOn(context, it)
                }
            )
            Spacer(Modifier.height(8.dp))
            ToggleRow(
                emoji = "🌡️",
                title = "일교차 알림",
                desc = "일교차가 10°C 이상일 때 알려요",
                checked = tempDiffAlert,
                onChange = {
                    tempDiffAlert = it
                    SettingsManager.setTempDiffAlertOn(context, it)
                }
            )
        }

        Spacer(Modifier.height(24.dp))

        // ===== 📍 위치 섹션 =====
        SectionLabel("위치")
        Spacer(Modifier.height(10.dp))

        SettingCard(
            icon = Icons.Default.LocationOn,
            iconColor = AppColors.Info,
            title = "위치 정보",
            subtitle = "GPS로 현재 위치를 자동 감지합니다"
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AppColors.Background)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn, null,
                    tint = AppColors.Info,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    state.locationName,
                    color = AppColors.TextDark,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
            }
            if (state.isLoading) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = AppColors.Primary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("위치를 가져오는 중...", color = AppColors.Primary, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    showToast(context, "📍 GPS로 위치를 가져옵니다...")
                    onUpdateLocation()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                enabled = !state.isLoading
            ) {
                Text("현재 위치로 업데이트", fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(24.dp))

        // ===== 🎨 표시 섹션 =====
        SectionLabel("표시 옵션")
        Spacer(Modifier.height(10.dp))

        SettingCard(
            icon = Icons.Default.Thermostat,
            iconColor = AppColors.Success,
            title = "온도 단위",
            subtitle = "원하는 온도 단위를 선택하세요"
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UnitOption(
                    label = "섭씨 (°C)",
                    selected = tempUnit == "C",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        tempUnit = "C"
                        SettingsManager.setTempUnit(context, "C")
                    }
                )
                UnitOption(
                    label = "화씨 (°F)",
                    selected = tempUnit == "F",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        tempUnit = "F"
                        SettingsManager.setTempUnit(context, "F")
                    }
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ===== ℹ️ 앱 정보 =====
        SectionLabel("앱 정보")
        Spacer(Modifier.height(10.dp))

        SettingCard(
            icon = Icons.Default.Info,
            iconColor = AppColors.TextGray,
            title = "버전 정보",
            subtitle = "WearCast"
        ) {
            InfoRow("앱 이름", "WearCast")
            Spacer(Modifier.height(6.dp))
            InfoRow("버전", "1.0.0")
            Spacer(Modifier.height(6.dp))
            InfoRow("데이터 출처", "OpenWeatherMap")
        }

        Spacer(Modifier.height(24.dp))

        // ✅ 설정이 자동 저장된다는 안내
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFEFF6FF))
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("💡", fontSize = 16.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "설정은 변경 즉시 자동으로 저장됩니다",
                    color = AppColors.Primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(Modifier.height(20.dp))
    }
}

// ===== 컴포넌트 =====

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        color = AppColors.TextGray,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
private fun SettingCard(
    icon: ImageVector,
    iconColor: Color,
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = iconColor, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        title,
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextDark,
                        fontSize = 15.sp
                    )
                    Text(subtitle, color = AppColors.TextGray, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))
            content()
        }
    }
}

@Composable
private fun SwitchRow(
    label: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = AppColors.TextDark,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppColors.Primary
            )
        )
    }
}

@Composable
private fun ToggleRow(
    emoji: String,
    title: String,
    desc: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.Background)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(emoji, fontSize = 18.sp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextDark,
                fontSize = 13.sp
            )
            Text(desc, color = AppColors.TextGray, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppColors.Primary
            )
        )
    }
}

@Composable
private fun PresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) AppColors.Primary
                else AppColors.Primary.copy(alpha = 0.1f)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            label,
            color = if (selected) Color.White else AppColors.Primary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun UnitOption(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) AppColors.Primary
                else AppColors.Background
            )
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (selected) Color.White else AppColors.TextDark,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = AppColors.TextGray,
            fontSize = 13.sp
        )
        Spacer(Modifier.weight(1f))
        Text(
            value,
            color = AppColors.TextDark,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ===== 헬퍼 =====

private fun formatTime(hour: Int, minute: Int): String {
    val isAm = hour < 12
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    val period = if (isAm) "오전" else "오후"
    return "$period ${String.format("%02d", displayHour)}:${String.format("%02d", minute)}"
}

private fun showTimePicker(
    context: android.content.Context,
    initialHour: Int,
    initialMinute: Int,
    onTimeSelected: (Int, Int) -> Unit
) {
    val calendar = Calendar.getInstance()
    TimePickerDialog(
        context,
        { _, hour, minute ->
            onTimeSelected(hour, minute)
        },
        initialHour,
        initialMinute,
        false // 12시간제
    ).show()
}

private fun showToast(context: android.content.Context, msg: String) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}