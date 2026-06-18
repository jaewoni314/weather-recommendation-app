package com.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import com.example.project.WeatherUiState
import com.example.project.data.ForecastItem
import com.example.project.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val AccentBlueStart = Color(0xFF3B82F6)
private val AccentBlueEnd = Color(0xFF60A5FA)

private val TempColorCold = Color(0xFF60A5FA)
private val TempColorCool = Color(0xFF34D399)
private val TempColorMild = Color(0xFFFBBF24)
private val TempColorWarm = Color(0xFFFB923C)
private val TempColorHot = Color(0xFFEF4444)

@Composable
fun WeeklyScreen(state: WeatherUiState) {
    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(AccentBlueStart, AccentBlueEnd)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("📅", fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "주간 예보",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = AppColors.TextDark
                )
                Text(
                    "다가올 5일간의 날씨",
                    color = AppColors.TextGray,
                    fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        if (state.isLoading) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AppColors.Primary)
            }
        } else if (state.weeklyList.isEmpty()) {
            Text("데이터가 없습니다.", color = AppColors.TextGray)
        } else {
            WeekSummaryCard(state.weeklyList)

            Spacer(Modifier.height(20.dp))

            SectionTitle("일별 상세")
            Spacer(Modifier.height(12.dp))

            val weekMax = (state.weeklyList.maxOfOrNull { it.main.temp_max } ?: 30.0).toFloat()
            val weekMin = (state.weeklyList.minOfOrNull { it.main.temp_min } ?: 0.0).toFloat()

            state.weeklyList.forEachIndexed { idx, item ->
                DayCard(
                    item = item,
                    isToday = idx == 0,
                    weekMax = weekMax,
                    weekMin = weekMin
                )
                Spacer(Modifier.height(10.dp))
            }
        }

        Spacer(Modifier.height(20.dp))

        WeeklyOutfitByDayCard(state)

        Spacer(Modifier.height(16.dp))

        // ✅ 데이터 기반 인사이트 카드 (기존 정적 팁 카드 대체)
        if (state.weeklyList.isNotEmpty()) {
            WeeklyInsightCard(state.weeklyList)
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun WeeklyInsightCard(weeklyList: List<ForecastItem>) {
    val insights = analyzeWeek(weeklyList)

    Box(
        Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
    ) {
        Column {
            // 헤더
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEFF6FF))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "WEEKLY INSIGHTS",
                            color = AccentBlueStart,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.weight(1f))

                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "이번 주 인사이트",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = AppColors.TextDark
                    )
                    Text(
                        "예보 데이터를 분석한 맞춤 정보",
                        color = AppColors.TextGray,
                        fontSize = 12.sp
                    )
                }
            }

            // 본문
            Column(Modifier.padding(20.dp)) {

                // 1. 주간 트렌드 (한 줄 요약)
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(insights.trendBgColor)
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(insights.trendEmoji, fontSize = 22.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "주간 트렌드",
                                fontSize = 11.sp,
                                color = insights.trendTextColor.copy(alpha = 0.75f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                insights.trendMessage,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = insights.trendTextColor,
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // 2. 베스트 데이 / 워스트 데이
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    insights.bestDay?.let { best ->
                        BestWorstDayCard(
                            label = "BEST",
                            emoji = "🌟",
                            day = best.dayLabel,
                            temp = "${best.tempMax}°",
                            reason = best.reason,
                            bgColor = Color(0xFFDCFCE7),
                            accentColor = Color(0xFF15803D),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    insights.worstDay?.let { worst ->
                        BestWorstDayCard(
                            label = "주의",
                            emoji = "⚠️",
                            day = worst.dayLabel,
                            temp = "${worst.tempMax}°",
                            reason = worst.reason,
                            bgColor = Color(0xFFFEF3C7),
                            accentColor = Color(0xFF92400E),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // 3. 핵심 통계 (실제 데이터)
                Text(
                    "이번 주 핵심 정보",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextDark
                )
                Spacer(Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    insights.facts.forEach { fact ->
                        FactRow(fact)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // 4. 이번 주 옷장 가이드 (실제 데이터 기반)
                Text(
                    "이번 주 자주 입을 옷",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextDark
                )
                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    insights.topOutfits.forEach { (emoji, name) ->
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF8FAFC))
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(emoji, fontSize = 28.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                name,
                                fontSize = 11.sp,
                                color = AppColors.TextDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BestWorstDayCard(
    label: String,
    emoji: String,
    day: String,
    temp: String,
    reason: String,
    bgColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .padding(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(emoji, fontSize = 14.sp)
                Spacer(Modifier.width(4.dp))
                Text(
                    label,
                    color = accentColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    day,
                    color = accentColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    temp,
                    color = accentColor.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                reason,
                color = accentColor.copy(alpha = 0.85f),
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
private fun FactRow(fact: WeekFact) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(fact.emoji, fontSize = 16.sp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                fact.label,
                fontSize = 11.sp,
                color = AppColors.TextGray
            )
            Text(
                fact.value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextDark
            )
        }
    }
}

// ===== 분석 로직 =====

private data class WeekInsights(
    val trendEmoji: String,
    val trendMessage: String,
    val trendBgColor: Color,
    val trendTextColor: Color,
    val bestDay: DayInfo?,
    val worstDay: DayInfo?,
    val facts: List<WeekFact>,
    val topOutfits: List<Pair<String, String>>
)

private data class DayInfo(
    val dayLabel: String,
    val tempMax: Int,
    val reason: String
)

private data class WeekFact(
    val emoji: String,
    val label: String,
    val value: String
)

private fun analyzeWeek(items: List<ForecastItem>): WeekInsights {
    val daySdf = SimpleDateFormat("E요일", Locale.KOREAN)

    // 평균 온도
    val temps = items.map { it.main.temp }
    val avgTemp = if (temps.isNotEmpty()) temps.average() else 0.0

    // 트렌드 분석 (앞쪽 절반 vs 뒤쪽 절반 평균 비교)
    val (trendEmoji, trendMessage, trendBg, trendText) = analyzeTrend(items, avgTemp)

    // 베스트 데이 (비 안 오고 적당히 따뜻한 날)
    val bestItem = items
        .filter { it.pop < 0.3 }
        .maxByOrNull {
            val tempScore = if (it.main.temp_max in 18.0..26.0) 100
            else 100 - kotlin.math.abs(it.main.temp_max - 22.0).toInt() * 3
            val rainScore = ((1 - it.pop) * 50).toInt()
            tempScore + rainScore
        }
    val bestDay = bestItem?.let {
        DayInfo(
            dayLabel = daySdf.format(Date(it.dt * 1000)),
            tempMax = it.main.temp_max.toInt(),
            reason = getBestDayReason(it.main.temp_max.toInt(), (it.pop * 100).toInt())
        )
    }

    // 워스트 데이 (비 많이 오거나, 너무 춥거나/덥거나)
    val worstItem = items.maxByOrNull {
        val rainPenalty = it.pop * 100
        val tempPenalty = when {
            it.main.temp_max < 5 -> 80.0
            it.main.temp_max > 30 -> 70.0
            it.main.temp_max < 10 -> 40.0
            it.main.temp_max > 28 -> 30.0
            else -> 0.0
        }
        rainPenalty + tempPenalty
    }
    val worstDay = worstItem?.let {
        val rain = (it.pop * 100).toInt()
        val temp = it.main.temp_max.toInt()
        // 워스트가 베스트와 같으면 표시 안함
        if (it.dt == bestItem?.dt) null
        // 너무 평범하면 표시 안함
        else if (rain < 30 && temp in 12..28) null
        else DayInfo(
            dayLabel = daySdf.format(Date(it.dt * 1000)),
            tempMax = temp,
            reason = getWorstDayReason(temp, rain)
        )
    }

    // 핵심 통계
    val facts = buildList {
        // 비 오는 날 (실제 데이터)
        val rainyDays = items.filter { it.pop >= 0.5 }
        if (rainyDays.isNotEmpty()) {
            val rainyDayNames = rainyDays.joinToString(", ") {
                daySdf.format(Date(it.dt * 1000)).replace("요일", "")
            }
            add(WeekFact("☔", "비 예보", "${rainyDays.size}일 (${rainyDayNames})"))
        } else {
            add(WeekFact("☀️", "비 예보", "비 소식 없음"))
        }

        // 가장 큰 일교차
        val maxDiffItem = items.maxByOrNull { it.main.temp_max - it.main.temp_min }
        maxDiffItem?.let {
            val diff = (it.main.temp_max - it.main.temp_min).toInt()
            val dayName = daySdf.format(Date(it.dt * 1000))
            if (diff >= 8) {
                add(WeekFact("🌡️", "큰 일교차", "${dayName} ${diff}° 차이"))
            }
        }

        // 주간 평균 온도
        add(WeekFact("📊", "주간 평균 기온", "${avgTemp.toInt()}°"))

        // 옷차림 변화 필요한가
        val tempRange = (items.maxOfOrNull { it.main.temp_max } ?: 0.0) -
                (items.minOfOrNull { it.main.temp_min } ?: 0.0)
        if (tempRange >= 15) {
            add(WeekFact("🔄", "주간 온도차", "${tempRange.toInt()}° (옷차림 다양하게)"))
        }
    }

    // 이번 주 자주 입을 옷 (실제 평균 기온 기반)
    val topOutfits = getWeekTopOutfits(avgTemp.toInt(), items.any { it.pop >= 0.5 })

    return WeekInsights(
        trendEmoji = trendEmoji,
        trendMessage = trendMessage,
        trendBgColor = trendBg,
        trendTextColor = trendText,
        bestDay = bestDay,
        worstDay = worstDay,
        facts = facts,
        topOutfits = topOutfits
    )
}

private fun analyzeTrend(
    items: List<ForecastItem>,
    avgTemp: Double
): WeeklyTrendStyle {
    if (items.size < 2) {
        return WeeklyTrendStyle(
            "📊", "이번 주 평균 ${avgTemp.toInt()}°",
            Color(0xFFEFF6FF), Color(0xFF1E40AF)
        )
    }

    val firstHalf = items.take(items.size / 2 + 1).map { it.main.temp }.average()
    val secondHalf = items.drop(items.size / 2).map { it.main.temp }.average()
    val diff = secondHalf - firstHalf

    return when {
        diff >= 3 -> WeeklyTrendStyle(
            "📈",
            "주 후반으로 갈수록 따뜻해져요 (+${diff.toInt()}°)",
            Color(0xFFFEE2E2),
            Color(0xFF991B1B)
        )
        diff <= -3 -> WeeklyTrendStyle(
            "📉",
            "주 후반으로 갈수록 쌀쌀해져요 (${diff.toInt()}°)",
            Color(0xFFDBEAFE),
            Color(0xFF1E40AF)
        )
        else -> WeeklyTrendStyle(
            "🌤️",
            "이번 주 비슷한 날씨가 이어져요 (평균 ${avgTemp.toInt()}°)",
            Color(0xFFEFF6FF),
            Color(0xFF1E40AF)
        )
    }
}

private data class WeeklyTrendStyle(
    val emoji: String,
    val message: String,
    val bgColor: Color,
    val textColor: Color
)

private fun getBestDayReason(temp: Int, rain: Int): String = when {
    temp in 20..25 -> "쾌청하고 활동하기 딱 좋은 날"
    temp in 18..28 -> "야외 활동 추천"
    temp >= 25 -> "따뜻하고 맑음"
    temp >= 15 -> "선선하고 쾌적함"
    else -> "맑은 하늘"
}

private fun getWorstDayReason(temp: Int, rain: Int): String = when {
    rain >= 60 -> "비 ${rain}%, 우산 필수"
    rain >= 30 -> "비 올 수 있음 (${rain}%)"
    temp < 5 -> "한파 수준, 보온 필수"
    temp < 10 -> "쌀쌀해요, 외투 챙기세요"
    temp > 30 -> "폭염 주의"
    temp > 28 -> "더워요, 시원하게"
    else -> "주의 필요"
}

private fun getWeekTopOutfits(avgTemp: Int, hasRain: Boolean): List<Pair<String, String>> {
    val base = when {
        avgTemp < 5 -> listOf("🧥" to "패딩", "🧣" to "목도리", "👖" to "기모바지")
        avgTemp < 12 -> listOf("🧥" to "코트", "👕" to "니트", "👖" to "긴바지")
        avgTemp < 17 -> listOf("🧥" to "자켓", "🧶" to "가디건", "👖" to "청바지")
        avgTemp < 23 -> listOf("👕" to "긴팔", "🧶" to "가디건", "👖" to "면바지")
        avgTemp < 28 -> listOf("👕" to "반팔", "🎽" to "셔츠", "🩳" to "반바지")
        else -> listOf("👕" to "민소매", "🩳" to "반바지", "🩴" to "샌들")
    }
    val accessory = if (hasRain) "☂️" to "우산" else "👟" to "운동화"
    return base + accessory
}


@Composable
private fun SectionTitle(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(3.dp, 14.dp)
                .background(AccentBlueStart, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = AppColors.TextDark
        )
    }
}

@Composable
private fun WeekSummaryCard(items: List<ForecastItem>) {
    if (items.isEmpty()) return
    val maxTemp = (items.maxOfOrNull { it.main.temp_max } ?: 0.0).toInt()
    val minTemp = (items.minOfOrNull { it.main.temp_min } ?: 0.0).toInt()
    val avgTemp = if (items.isNotEmpty()) items.map { it.main.temp }.average().toInt() else 0
    val rainyDays = items.count { it.pop > 0.5 }

    Box(
        Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(AccentBlueStart, AccentBlueEnd)
                )
            )
            .padding(20.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("📊", fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "이번 주 요약",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${items.size}일",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                SummaryStat("⬆", "최고", "${maxTemp}°")
                Box(
                    Modifier
                        .width(1.dp)
                        .height(50.dp)
                        .background(Color.White.copy(alpha = 0.28f))
                )
                SummaryStat("⬇", "최저", "${minTemp}°")
                Box(
                    Modifier
                        .width(1.dp)
                        .height(50.dp)
                        .background(Color.White.copy(alpha = 0.28f))
                )
                SummaryStat("🌡️", "평균", "${avgTemp}°")
                Box(
                    Modifier
                        .width(1.dp)
                        .height(50.dp)
                        .background(Color.White.copy(alpha = 0.28f))
                )
                SummaryStat("☔", "비 오는 날", "${rainyDays}일")
            }
        }
    }
}

@Composable
private fun SummaryStat(emoji: String, label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 18.sp)
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 10.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            value,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TemperatureRangeBar(
    dayMin: Float,
    dayMax: Float,
    weekMin: Float,
    weekMax: Float,
    modifier: Modifier = Modifier
) {
    val range = (weekMax - weekMin).coerceAtLeast(1f)
    val startRatio = ((dayMin - weekMin) / range).coerceIn(0f, 1f)
    val endRatio = ((dayMax - weekMin) / range).coerceIn(0f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
    ) {
        val width = size.width
        val height = size.height
        val cornerRadius = height / 2

        drawRoundRect(
            color = Color(0xFFE5E7EB),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
        )

        val barStart = width * startRatio
        val barEnd = width * endRatio
        val barWidth = (barEnd - barStart).coerceAtLeast(height)

        val startColor = getTempColor(dayMin)
        val endColor = getTempColor(dayMax)
        val midTemp = (dayMin + dayMax) / 2
        val midColor = getTempColor(midTemp)

        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(startColor, midColor, endColor),
                startX = barStart,
                endX = barStart + barWidth
            ),
            topLeft = Offset(barStart, 0f),
            size = androidx.compose.ui.geometry.Size(barWidth, height),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
        )
    }
}

private fun getTempColor(temp: Float): Color {
    return when {
        temp < 0 -> TempColorCold
        temp < 10 -> lerpColor(TempColorCold, TempColorCool, (temp / 10f).coerceIn(0f, 1f))
        temp < 18 -> lerpColor(TempColorCool, TempColorMild, ((temp - 10) / 8f).coerceIn(0f, 1f))
        temp < 25 -> lerpColor(TempColorMild, TempColorWarm, ((temp - 18) / 7f).coerceIn(0f, 1f))
        temp < 32 -> lerpColor(TempColorWarm, TempColorHot, ((temp - 25) / 7f).coerceIn(0f, 1f))
        else -> TempColorHot
    }
}

private fun lerpColor(start: Color, end: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = start.red + (end.red - start.red) * f,
        green = start.green + (end.green - start.green) * f,
        blue = start.blue + (end.blue - start.blue) * f,
        alpha = start.alpha + (end.alpha - start.alpha) * f
    )
}

@Composable
private fun DayCard(
    item: ForecastItem,
    isToday: Boolean,
    weekMax: Float,
    weekMin: Float
) {
    val sdf = SimpleDateFormat("M/d", Locale.KOREAN)
    val daySdf = SimpleDateFormat("E요일", Locale.KOREAN)
    val date = sdf.format(Date(item.dt * 1000))
    val day = daySdf.format(Date(item.dt * 1000))
    val emoji = weatherEmoji(item.weather.firstOrNull()?.icon ?: "01d")
    val desc = item.weather.firstOrNull()?.description ?: "-"
    val rainPercent = (item.pop * 100).toInt()
    val temp = item.main.temp.toInt()
    val tempMax = item.main.temp_max.toInt()
    val tempMin = item.main.temp_min.toInt()

    val cardShape = RoundedCornerShape(20.dp)
    val elevation = if (isToday) 6.dp else 2.dp

    Box(
        Modifier
            .fillMaxWidth()
            .shadow(elevation, cardShape, clip = false)
            .clip(cardShape)
            .background(Color.White)
            .then(
                if (isToday) {
                    Modifier.border(
                        width = 1.dp,
                        color = AccentBlueStart.copy(alpha = 0.4f),
                        shape = cardShape
                    )
                } else {
                    Modifier
                }
            )
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.width(70.dp)) {
                    if (isToday) {
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AccentBlueStart)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "오늘",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            date,
                            color = AppColors.TextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Text(
                            day,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.TextDark,
                            fontSize = 14.sp
                        )
                        Text(date, color = AppColors.TextGray, fontSize = 11.sp)
                    }
                }

                Spacer(Modifier.width(8.dp))

                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 24.sp)
                }

                Spacer(Modifier.weight(1f))

                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${tempMin}°",
                        color = AppColors.TextGray,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(" / ", color = AppColors.TextGray, fontSize = 14.sp)
                    Text(
                        "${tempMax}°",
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextDark,
                        fontSize = 18.sp
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${tempMin}°",
                    color = AppColors.TextGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.width(28.dp)
                )
                TemperatureRangeBar(
                    dayMin = item.main.temp_min.toFloat(),
                    dayMax = item.main.temp_max.toFloat(),
                    weekMin = weekMin,
                    weekMax = weekMax,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${tempMax}°",
                    color = AppColors.TextDark,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.width(28.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
            }

            Spacer(Modifier.height(10.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(desc, color = AppColors.TextGray, fontSize = 11.sp)
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(getDailyOutfitEmoji(temp), fontSize = 14.sp)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        getDailyOutfitName(temp),
                        color = AppColors.TextDark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (rainPercent > 0) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(AccentBlueStart.copy(alpha = 0.12f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            "💧$rainPercent%",
                            color = AccentBlueStart,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyOutfitByDayCard(state: WeatherUiState) {
    if (state.weeklyList.isEmpty()) return

    Box(
        Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
    ) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEFF6FF))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "WEEKLY OUTFIT",
                            color = AccentBlueStart,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.weight(1f))
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "${state.weeklyList.size}일",
                                color = AppColors.TextDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "요일별 추천 코디",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = AppColors.TextDark
                    )
                    Text(
                        "날씨에 맞춰 매일 다른 옷차림 추천",
                        color = AppColors.TextGray,
                        fontSize = 12.sp
                    )
                }
            }

            Column(Modifier.padding(20.dp)) {
                state.weeklyList.forEachIndexed { idx, item ->
                    DailyOutfitRow(
                        item = item,
                        isToday = idx == 0
                    )
                    if (idx < state.weeklyList.size - 1) {
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFFF1F5F9))
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyOutfitRow(item: ForecastItem, isToday: Boolean) {
    val daySdf = SimpleDateFormat("E", Locale.KOREAN)
    val dateSdf = SimpleDateFormat("M/d", Locale.KOREAN)
    val day = daySdf.format(Date(item.dt * 1000))
    val date = dateSdf.format(Date(item.dt * 1000))
    val tempMin = item.main.temp_min.toInt()
    val tempMax = item.main.temp_max.toInt()
    val rainPercent = (item.pop * 100).toInt()
    val avgTemp = ((item.main.temp_min + item.main.temp_max) / 2).toInt()

    val outfit = getOutfitForDay(avgTemp, rainPercent)
    val recommendText = getDailyRecommendText(tempMin, tempMax, rainPercent)

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isToday) AccentBlueStart
                        else Color(0xFFF1F5F9)
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        if (isToday) "오늘" else "${day}요일",
                        color = if (isToday) Color.White else AppColors.TextDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        date,
                        color = if (isToday) Color.White.copy(alpha = 0.85f) else AppColors.TextGray,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${tempMin}°",
                        color = AppColors.TextGray,
                        fontSize = 13.sp
                    )
                    Text(" ~ ", color = AppColors.TextGray, fontSize = 13.sp)
                    Text(
                        "${tempMax}°",
                        fontWeight = FontWeight.Bold,
                        color = AppColors.TextDark,
                        fontSize = 16.sp
                    )
                    if (rainPercent >= 30) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "💧$rainPercent%",
                            color = AccentBlueStart,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    recommendText,
                    color = AppColors.TextGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            outfit.forEach { (emoji, label) ->
                DailyOutfitItem(emoji, label, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DailyOutfitItem(emoji: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFF8FAFC)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 26.sp)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            label,
            color = AppColors.TextDark,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ===== 헬퍼 함수들 =====

private fun getDailyOutfitEmoji(temp: Int): String = when {
    temp < 5 -> "🧥"
    temp < 12 -> "🧥"
    temp < 17 -> "🧶"
    temp < 23 -> "👕"
    temp < 28 -> "👕"
    else -> "🩴"
}

private fun getDailyOutfitName(temp: Int): String = when {
    temp < 5 -> "두꺼운 패딩"
    temp < 12 -> "코트"
    temp < 17 -> "가디건"
    temp < 23 -> "긴팔"
    temp < 28 -> "반팔"
    else -> "민소매"
}

private fun getOutfitForDay(temp: Int, rainProb: Int): List<Pair<String, String>> {
    val baseOutfit = when {
        temp < 5 -> listOf(
            "🥼" to "패딩",
            "🧣" to "목도리",
            "👖" to "기모바지"
        )
        temp < 12 -> listOf(
            "👕" to "니트",
            "🧥" to "코트",
            "👖" to "긴바지"
        )
        temp < 17 -> listOf(
            "👕" to "긴팔",
            "🧶" to "가디건",
            "👖" to "청바지"
        )
        temp < 23 -> listOf(
            "👕" to "긴팔",
            "🧥" to "자켓",
            "👖" to "면바지"
        )
        temp < 28 -> listOf(
            "👕" to "반팔",
            "🎽" to "셔츠",
            "🩳" to "반바지"
        )
        else -> listOf(
            "👕" to "민소매",
            "🩳" to "반바지",
            "🩴" to "샌들"
        )
    }
    val accessory = when {
        rainProb >= 60 -> "☂️" to "우산"
        rainProb >= 30 -> "🌂" to "우산"
        temp >= 25 -> "🧢" to "모자"
        temp < 10 -> "🧤" to "장갑"
        else -> "👟" to "운동화"
    }
    return baseOutfit + accessory
}

private fun getDailyRecommendText(tempMin: Int, tempMax: Int, rainProb: Int): String {
    val tempDiff = tempMax - tempMin

    return when {
        rainProb >= 60 -> "비 예보, 우산 꼭 챙기세요"
        rainProb >= 30 -> "비 올 수 있어요, 우산 준비"
        tempDiff >= 10 -> "일교차 ${tempDiff}°, 겉옷 챙기세요"
        tempMax >= 28 -> "더운 날, 시원하게 입으세요"
        tempMax >= 23 -> "활동하기 좋은 날씨"
        tempMax >= 17 -> "선선한 날씨, 가볍게"
        tempMax >= 10 -> "쌀쌀해요, 외투 필수"
        else -> "추워요, 따뜻하게 입으세요"
    }
}