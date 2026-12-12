package com.example.project.ui

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.WeatherUiState
import com.example.project.ui.theme.AppColors
import com.example.project.util.SettingsManager

@Composable
fun SettingsScreen(state: WeatherUiState, onUpdateLocation: () -> Unit) {
    val context = LocalContext.current

    // SharedPreferences 에서 초기값 로드. 바꾸면 즉시 저장합니다.
    var alarmOn by remember { mutableStateOf(SettingsManager.isAlarmOn(context)) }
    var alarmHour by remember { mutableIntStateOf(SettingsManager.getAlarmHour(context)) }
    var alarmMinute by remember { mutableIntStateOf(SettingsManager.getAlarmMinute(context)) }
    var rainAlert by remember { mutableStateOf(SettingsManager.isRainAlertOn(context)) }
    var coldAlert by remember { mutableStateOf(SettingsManager.isColdAlertOn(context)) }
    var tempDiffAlert by remember { mutableStateOf(SettingsManager.isTempDiffAlertOn(context)) }
    var tempUnit by remember { mutableStateOf(SettingsManager.getTempUnit(context)) }

    fun setAlarm(hour: Int, minute: Int) {
        alarmHour = hour
        alarmMinute = minute
        SettingsManager.setAlarmTime(context, hour, minute)
    }

    ScreenColumn("설정") {
        SectionTitle("알림")
        Spacer(Modifier.height(6.dp))
        ToggleRow("코디 미리 알림", "날씨에 맞는 옷차림을 매일 알려드려요", alarmOn) {
            alarmOn = it
            SettingsManager.setAlarmOn(context, it)
            showToast(context, if (it) "알림이 켜졌어요" else "알림이 꺼졌어요")
        }
        Hairline()
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(onClickLabel = "알림 시간 변경") {
                    showTimePicker(context, alarmHour, alarmMinute) { h, m ->
                        setAlarm(h, m)
                        showToast(context, "알림 시간이 변경되었어요")
                    }
                }
                .padding(vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("알림 시간", color = AppColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Text(
                formatTime(alarmHour, alarmMinute),
                color = AppColors.Blue,
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Segments(
            options = listOf("아침 7시" to 7, "저녁 9시" to 21, "밤 10시" to 22),
            selected = if (alarmMinute == 0) alarmHour else -1
        ) { setAlarm(it, 0) }
        Spacer(Modifier.height(18.dp))
        Hairline()
        ToggleRow("비 예보 알림", "강수 확률이 높을 때 미리 알려요", rainAlert) {
            rainAlert = it
            SettingsManager.setRainAlertOn(context, it)
        }
        Hairline()
        ToggleRow("한파 알림", "기온이 5°C 미만일 때 알려요", coldAlert) {
            coldAlert = it
            SettingsManager.setColdAlertOn(context, it)
        }
        Hairline()
        ToggleRow("일교차 알림", "일교차가 10°C 이상일 때 알려요", tempDiffAlert) {
            tempDiffAlert = it
            SettingsManager.setTempDiffAlertOn(context, it)
        }

        Spacer(Modifier.height(32.dp))
        SectionTitle("위치")
        Spacer(Modifier.height(6.dp))
        ValueRow("지금 보는 지역", state.locationName)
        Spacer(Modifier.height(6.dp))
        Button(
            onClick = {
                showToast(context, "GPS로 위치를 가져옵니다")
                onUpdateLocation()
            },
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AppColors.Panel,
                contentColor = AppColors.Ink,
                disabledContainerColor = AppColors.Panel,
                disabledContentColor = AppColors.Gray
            )
        ) {
            Text(
                if (state.isLoading) "위치를 가져오는 중" else "현재 위치로 업데이트",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(32.dp))
        SectionTitle("온도 단위")
        Spacer(Modifier.height(14.dp))
        Segments(listOf("섭씨 °C" to "C", "화씨 °F" to "F"), tempUnit) {
            tempUnit = it
            SettingsManager.setTempUnit(context, it)
        }

        Spacer(Modifier.height(32.dp))
        SectionTitle("앱 정보")
        Spacer(Modifier.height(6.dp))
        ValueRow("앱 이름", "WearCast")
        Hairline()
        ValueRow("버전", "1.0.0")
        Hairline()
        ValueRow("날씨 데이터", "OpenWeatherMap")
    }
}

@Composable
private fun ToggleRow(title: String, desc: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = AppColors.Ink, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium)
            Text(desc, color = AppColors.Gray, fontSize = 14.sp, lineHeight = 20.sp)
        }
        Spacer(Modifier.width(16.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppColors.Blue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFB4BCC5),
                uncheckedBorderColor = Color(0xFFB4BCC5)
            )
        )
    }
}

/** 여러 개 중 하나를 고르는 버튼 줄 */
@Composable
private fun <T> Segments(options: List<Pair<String, T>>, selected: T, onSelect: (T) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.Panel)
            .padding(4.dp)
            .selectableGroup()
    ) {
        options.forEach { (label, value) ->
            val on = value == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (on) Color.White else Color.Transparent)
                    .selectable(on, role = Role.RadioButton) { onSelect(value) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (on) AppColors.Ink else AppColors.Gray,
                    fontSize = 15.sp,
                    fontWeight = if (on) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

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
