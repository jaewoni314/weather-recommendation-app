package com.example.project.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.R
import com.example.project.WeatherUiState
import com.example.project.data.ForecastItem
import com.example.project.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WeeklyScreen(state: WeatherUiState) {
    ScreenColumn("주간 예보") {
        when {
            state.isLoading -> LoadingBox()
            state.weeklyList.isEmpty() -> MessageBox("아직 예보가 없어요", "오늘 탭에서 지역을 먼저 선택하세요")
            else -> WeeklyContent(state.weeklyList)
        }
    }
}

@Composable
private fun WeeklyContent(days: List<ForecastItem>) {
    val insights = analyzeWeek(days)
    val weekMin = days.minOf { it.main.temp_min }.toFloat()
    val weekMax = days.maxOf { it.main.temp_max }.toFloat()
    var openDay by rememberSaveable { mutableIntStateOf(0) }

    Text(insights.trendMessage, color = AppColors.Gray, fontSize = 16.sp, lineHeight = 24.sp)
    Spacer(Modifier.height(4.dp))
    Text("날짜를 누르면 그날 입을 옷이 나와요", color = AppColors.Gray, fontSize = 14.sp, lineHeight = 20.sp)
    Spacer(Modifier.height(12.dp))

    days.forEachIndexed { i, item ->
        if (i > 0) Hairline()
        DayRow(item, isToday = i == 0, open = openDay == i, weekMin, weekMax) {
            openDay = if (openDay == i) -1 else i
        }
    }

    Spacer(Modifier.height(32.dp))
    SectionTitle("이번 주 요약")
    Spacer(Modifier.height(6.dp))
    ValueRow("최고 / 최저", "${weekMax.toInt()}° / ${weekMin.toInt()}°")
    insights.bestDay?.let {
        Hairline()
        ValueRow("외출하기 좋은 날", "${it.dayLabel} ${it.tempMax}°\n${it.reason}")
    }
    insights.worstDay?.let {
        Hairline()
        ValueRow("주의할 날", "${it.dayLabel} ${it.tempMax}°\n${it.reason}")
    }
    insights.facts.forEach {
        Hairline()
        ValueRow(it.label, it.value)
    }

    Spacer(Modifier.height(32.dp))
    Panel {
        SectionTitle("이번 주 자주 입을 옷", Modifier.padding(horizontal = 8.dp))
        Spacer(Modifier.height(18.dp))
        OutfitRow(insights.topOutfits)
    }
}

@Composable
private fun DayRow(
    item: ForecastItem,
    isToday: Boolean,
    open: Boolean,
    weekMin: Float,
    weekMax: Float,
    onClick: () -> Unit
) {
    val date = Date(item.dt * 1000)
    val min = item.main.temp_min.toInt()
    val max = item.main.temp_max.toInt()
    val rain = (item.pop * 100).toInt()

    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "그날 입을 옷 보기", onClick = onClick)
            .semantics { stateDescription = if (open) "펼쳐짐" else "접힘" }
    ) {
        Row(
            Modifier.padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.width(54.dp)) {
                Text(
                    if (isToday) "오늘" else SimpleDateFormat("E요일", Locale.KOREAN).format(date),
                    color = if (isToday) AppColors.Blue else AppColors.Ink,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium
                )
                Text(
                    SimpleDateFormat("M/d", Locale.KOREAN).format(date),
                    color = AppColors.Gray,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
            Column(Modifier.width(52.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Art(item.art(), 36.dp)
                if (rain >= 30) {
                    Text("$rain%", color = AppColors.Blue, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
            Text(
                "$min°",
                color = AppColors.Gray,
                fontSize = 16.sp,
                textAlign = TextAlign.End,
                modifier = Modifier.width(40.dp)
            )
            RangeBar(
                item.main.temp_min.toFloat(), item.main.temp_max.toFloat(), weekMin, weekMax,
                Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            )
            Text(
                "$max°",
                color = AppColors.Ink,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.width(36.dp)
            )
            LineIcon(
                R.drawable.ic_ui_chevron, null, size = 18.dp, tint = AppColors.Gray,
                modifier = Modifier.rotate(if (open) 180f else 0f)
            )
        }
        AnimatedVisibility(open) {
            Panel(Modifier.padding(bottom = 16.dp)) {
                SectionTitle(
                    getDailyRecommendText(min, max, rain),
                    Modifier.padding(horizontal = 8.dp)
                )
                Spacer(Modifier.height(18.dp))
                OutfitRow(getOutfitForDay(((item.main.temp_min + item.main.temp_max) / 2).toInt(), rain))
            }
        }
    }
}

/** 한 주의 최저~최고 안에서 그날의 기온 범위. 파랑(추움) → 초록 → 노랑(더움). */
@Composable
private fun RangeBar(min: Float, max: Float, weekMin: Float, weekMax: Float, modifier: Modifier) {
    Canvas(modifier.height(6.dp)) {
        val range = (weekMax - weekMin).coerceAtLeast(1f)
        val radius = CornerRadius(size.height / 2)
        val start = size.width * ((min - weekMin) / range)
        val width = (size.width * ((max - min) / range)).coerceAtLeast(size.height)
        drawRoundRect(AppColors.Line, cornerRadius = radius)
        drawRoundRect(
            Brush.horizontalGradient(
                listOf(tempColor(min), tempColor((min + max) / 2), tempColor(max)), start, start + width
            ),
            topLeft = Offset(start, 0f),
            size = Size(width, size.height),
            cornerRadius = radius
        )
    }
}

private fun tempColor(temp: Float): Color {
    val cold = Color(0xFF7FB2E5)
    val mild = Color(0xFFA5D3B4)
    return if (temp < 12) lerp(cold, mild, (temp / 12f).coerceIn(0f, 1f))
    else lerp(mild, AppColors.Sun, ((temp - 12) / 13f).coerceIn(0f, 1f))
}

// ===== 분석 로직 =====

private data class WeekInsights(
    val trendMessage: String,
    val bestDay: DayInfo?,
    val worstDay: DayInfo?,
    val facts: List<WeekFact>,
    val topOutfits: List<Pair<Int, String>>
)

private data class DayInfo(
    val dayLabel: String,
    val tempMax: Int,
    val reason: String
)

private data class WeekFact(
    val label: String,
    val value: String
)

private fun analyzeWeek(items: List<ForecastItem>): WeekInsights {
    val daySdf = SimpleDateFormat("E요일", Locale.KOREAN)

    // 평균 온도
    val temps = items.map { it.main.temp }
    val avgTemp = if (temps.isNotEmpty()) temps.average() else 0.0

    // 트렌드 분석 (앞쪽 절반 vs 뒤쪽 절반 평균 비교)
    val trendMessage = analyzeTrend(items, avgTemp)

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
            add(WeekFact("비 예보", "${rainyDays.size}일 (${rainyDayNames})"))
        } else {
            add(WeekFact("비 예보", "비 소식 없음"))
        }

        // 가장 큰 일교차
        val maxDiffItem = items.maxByOrNull { it.main.temp_max - it.main.temp_min }
        maxDiffItem?.let {
            val diff = (it.main.temp_max - it.main.temp_min).toInt()
            val dayName = daySdf.format(Date(it.dt * 1000))
            if (diff >= 8) {
                add(WeekFact("큰 일교차", "${dayName} ${diff}° 차이"))
            }
        }

        // 주간 평균 온도
        add(WeekFact("주간 평균 기온", "${avgTemp.toInt()}°"))

        // 옷차림 변화 필요한가
        val tempRange = (items.maxOfOrNull { it.main.temp_max } ?: 0.0) -
                (items.minOfOrNull { it.main.temp_min } ?: 0.0)
        if (tempRange >= 15) {
            add(WeekFact("주간 온도차", "${tempRange.toInt()}° (옷차림 다양하게)"))
        }
    }

    // 이번 주 자주 입을 옷 (실제 평균 기온 기반)
    val topOutfits = getWeekTopOutfits(avgTemp.toInt(), items.any { it.pop >= 0.5 })

    return WeekInsights(
        trendMessage = trendMessage,
        bestDay = bestDay,
        worstDay = worstDay,
        facts = facts,
        topOutfits = topOutfits
    )
}

private fun analyzeTrend(
    items: List<ForecastItem>,
    avgTemp: Double
): String {
    if (items.size < 2) {
        return "이번 주 평균 ${avgTemp.toInt()}°"
    }

    val firstHalf = items.take(items.size / 2 + 1).map { it.main.temp }.average()
    val secondHalf = items.drop(items.size / 2).map { it.main.temp }.average()
    val diff = secondHalf - firstHalf

    return when {
        diff >= 3 -> "주 후반으로 갈수록 따뜻해져요 (+${diff.toInt()}°)"
        diff <= -3 -> "주 후반으로 갈수록 쌀쌀해져요 (${diff.toInt()}°)"
        else -> "이번 주 비슷한 날씨가 이어져요 (평균 ${avgTemp.toInt()}°)"
    }
}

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

private fun getWeekTopOutfits(avgTemp: Int, hasRain: Boolean): List<Pair<Int, String>> {
    val base = when {
        avgTemp < 5 -> listOf(R.drawable.ic_wear_padding to "패딩", R.drawable.ic_wear_scarf to "목도리", R.drawable.ic_wear_pants to "기모바지")
        avgTemp < 12 -> listOf(R.drawable.ic_wear_coat to "코트", R.drawable.ic_wear_knit to "니트", R.drawable.ic_wear_pants to "긴바지")
        avgTemp < 17 -> listOf(R.drawable.ic_wear_jacket to "자켓", R.drawable.ic_wear_cardigan to "가디건", R.drawable.ic_wear_pants to "청바지")
        avgTemp < 23 -> listOf(R.drawable.ic_wear_longsleeve to "긴팔", R.drawable.ic_wear_cardigan to "가디건", R.drawable.ic_wear_pants to "면바지")
        avgTemp < 28 -> listOf(R.drawable.ic_wear_tee to "반팔", R.drawable.ic_wear_shirt to "셔츠", R.drawable.ic_wear_shorts to "반바지")
        else -> listOf(R.drawable.ic_wear_tank to "민소매", R.drawable.ic_wear_shorts to "반바지", R.drawable.ic_wear_sandal to "샌들")
    }
    val accessory = if (hasRain) R.drawable.ic_wear_umbrella to "우산" else R.drawable.ic_wear_sneaker to "운동화"
    return base + accessory
}

private fun getOutfitForDay(temp: Int, rainProb: Int): List<Pair<Int, String>> {
    val baseOutfit = when {
        temp < 5 -> listOf(
            R.drawable.ic_wear_padding to "패딩",
            R.drawable.ic_wear_scarf to "목도리",
            R.drawable.ic_wear_pants to "기모바지"
        )
        temp < 12 -> listOf(
            R.drawable.ic_wear_knit to "니트",
            R.drawable.ic_wear_coat to "코트",
            R.drawable.ic_wear_pants to "긴바지"
        )
        temp < 17 -> listOf(
            R.drawable.ic_wear_longsleeve to "긴팔",
            R.drawable.ic_wear_cardigan to "가디건",
            R.drawable.ic_wear_pants to "청바지"
        )
        temp < 23 -> listOf(
            R.drawable.ic_wear_longsleeve to "긴팔",
            R.drawable.ic_wear_jacket to "자켓",
            R.drawable.ic_wear_pants to "면바지"
        )
        temp < 28 -> listOf(
            R.drawable.ic_wear_tee to "반팔",
            R.drawable.ic_wear_shirt to "셔츠",
            R.drawable.ic_wear_shorts to "반바지"
        )
        else -> listOf(
            R.drawable.ic_wear_tank to "민소매",
            R.drawable.ic_wear_shorts to "반바지",
            R.drawable.ic_wear_sandal to "샌들"
        )
    }
    val accessory = when {
        rainProb >= 60 -> R.drawable.ic_wear_umbrella to "우산"
        rainProb >= 30 -> R.drawable.ic_wear_umbrella to "우산"
        temp >= 25 -> R.drawable.ic_wear_cap to "모자"
        temp < 10 -> R.drawable.ic_wear_gloves to "장갑"
        else -> R.drawable.ic_wear_sneaker to "운동화"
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
