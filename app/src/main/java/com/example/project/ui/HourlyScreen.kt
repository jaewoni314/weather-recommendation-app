package com.example.project.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.WeatherUiState
import com.example.project.data.ForecastItem
import com.example.project.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val AccentBlueStart = Color(0xFF3B82F6)
private val AccentBlueEnd = Color(0xFF60A5FA)

@Composable
fun HourlyScreen(state: WeatherUiState) {
    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // 헤더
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
                Text("⏰", fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "시간별 예보",
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = AppColors.TextDark
                )
                Text(
                    "앞으로 24시간의 날씨",
                    color = AppColors.TextGray,
                    fontSize = 13.sp
                )
            }
        }
        Spacer(Modifier.height(20.dp))

        if (state.isLoading) {
            Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AppColors.Primary)
            }
        } else if (state.hourlyList.isEmpty()) {
            Text("데이터가 없습니다.", color = AppColors.TextGray)
        } else {
            // 온도 그래프 카드
            TemperatureGraphCard(state.hourlyList.take(8))

            Spacer(Modifier.height(16.dp))

            // 시간별 카드
            SectionTitle("시간대별 상세")
            Spacer(Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(state.hourlyList) { item ->
                    HourCard(item, isNow = isCurrentHour(item.dt))
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // 추천 기준 카드
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(20.dp))
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AccentBlueStart.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📋", fontSize = 16.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "추천 기준",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = AppColors.TextDark
                        )
                        Text(
                            "날씨에 따른 옷차림 가이드",
                            color = AppColors.TextGray,
                            fontSize = 11.sp
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                LogicLine("🌡️", "기온 < 10°C", "코트/패딩 추천")
                Spacer(Modifier.height(10.dp))
                LogicLine("☔", "강수확률 > 50%", "우산 챙기기 알림")
                Spacer(Modifier.height(10.dp))
                LogicLine("💨", "풍속 > 5m/s", "방풍 자켓 추천")
            }
        }

        Spacer(Modifier.height(20.dp))

        OutfitRecommendationCard(state)

        Spacer(Modifier.height(20.dp))
    }
}

// 오늘의 추천 의상 카드
@Composable
private fun OutfitRecommendationCard(state: WeatherUiState) {
    val temp = state.currentTemp.toInt()

    Box(
        Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
    ) {
        Column {
            // 상단 헤더 (밝은 블루 톤)
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFEFF6FF))
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "OUTFIT GUIDE",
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
                                "현재 ${temp}°C",
                                color = AppColors.TextDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "오늘의 추천 코디",
                        color = AppColors.TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                    Text(
                        getOutfitSubtitle(temp),
                        color = AppColors.TextGray,
                        fontSize = 13.sp
                    )
                }
            }

            // 본문 영역
            Column(Modifier.padding(20.dp)) {
                // 1. 의상 아이템 그리드
                SectionTitle("추천 아이템")
                Spacer(Modifier.height(12.dp))

                val items = getOutfitItems(temp, state.rainProb)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items.forEach { (emoji, name) ->
                        OutfitItem(emoji, name, Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(20.dp))

                // 2. 스타일링 팁
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFEFF6FF))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text("💡", fontSize = 18.sp)
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "스타일링 팁",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = AccentBlueStart
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                state.codiRecommendation,
                                color = AppColors.TextDark.copy(alpha = 0.85f),
                                fontSize = 13.sp,
                                lineHeight = 20.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // 3. 컬러 팔레트
                SectionTitle("추천 컬러")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val colors = getColorPalette(temp)
                    colors.forEach { (color, name) ->
                        ColorChip(color, name)
                    }
                }

                Spacer(Modifier.height(20.dp))

                // 4. 스타일 태그
                SectionTitle("어울리는 스타일")
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val tags = getStyleTags(temp, state.rainProb)
                    tags.forEach { tag ->
                        StyleTag(tag)
                    }
                }

                Spacer(Modifier.height(20.dp))

                // 5. TPO 체크리스트
                SectionTitle("상황별 추천")
                Spacer(Modifier.height(10.dp))
                TPOItem("💼", "출근/회사", "단정한 셔츠 + 자켓")
                Spacer(Modifier.height(8.dp))
                TPOItem("☕", "데이트/카페", "트렌디한 가벼운 옷차림")
                Spacer(Modifier.height(8.dp))
                TPOItem("🏃", "운동/활동", "통기성 좋은 스포츠웨어")

                Spacer(Modifier.height(20.dp))

                // 6. 챙길 거 체크리스트
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFEF9E7))
                        .padding(16.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✅", fontSize = 16.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "오늘 꼭 챙기세요",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF92400E)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        getCheckList(temp, state.rainProb).forEach { item ->
                            Row(
                                Modifier.padding(vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("•", color = Color(0xFF92400E), fontSize = 14.sp)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    item,
                                    color = Color(0xFF78350F),
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// 섹션 타이틀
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

// 의상 아이템
@Composable
private fun OutfitItem(emoji: String, name: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFEFF6FF)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 36.sp)
        }
        Spacer(Modifier.height(6.dp))
        Text(
            name,
            color = AppColors.TextDark,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// 컬러 칩
@Composable
private fun ColorChip(color: Color, name: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .size(48.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            name,
            color = AppColors.TextGray,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// 스타일 태그
@Composable
private fun StyleTag(tag: String) {
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(AccentBlueStart.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            "#$tag",
            color = AccentBlueStart,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// TPO 아이템
@Composable
private fun TPOItem(emoji: String, title: String, desc: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = AppColors.TextDark)
            Text(desc, color = AppColors.TextGray, fontSize = 11.sp)
        }
        Text("→", color = AppColors.TextLight, fontSize = 14.sp)
    }
}

// 온도 그래프 카드
@Composable
private fun TemperatureGraphCard(items: List<ForecastItem>) {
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
                Text("📈", fontSize = 18.sp)
                Spacer(Modifier.width(8.dp))
                Text(
                    "기온 변화",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "다음 24시간",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(16.dp))

            val temps = items.map { it.main.temp.toFloat() }
            if (temps.isNotEmpty()) {
                val maxTemp = temps.max()
                val minTemp = temps.min()
                val range = (maxTemp - minTemp).coerceAtLeast(1f)

                Canvas(Modifier.fillMaxWidth().height(100.dp)) {
                    val width = size.width
                    val height = size.height
                    val stepX = width / (temps.size - 1).coerceAtLeast(1)

                    val points = temps.mapIndexed { i, t ->
                        val x = i * stepX
                        val y = height - ((t - minTemp) / range) * height * 0.8f - 10
                        Offset(x, y)
                    }

                    val path = Path().apply {
                        if (points.isNotEmpty()) {
                            moveTo(points[0].x, points[0].y)
                            for (i in 1 until points.size) {
                                val prev = points[i - 1]
                                val curr = points[i]
                                val midX = (prev.x + curr.x) / 2
                                cubicTo(midX, prev.y, midX, curr.y, curr.x, curr.y)
                            }
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(path)
                        lineTo(width, height)
                        lineTo(0f, height)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.35f),
                                Color.White.copy(alpha = 0.0f)
                            )
                        )
                    )

                    drawPath(
                        path = path,
                        color = Color.White,
                        style = Stroke(width = 3.dp.toPx())
                    )

                    points.forEach { p ->
                        drawCircle(
                            color = Color.White,
                            radius = 4.dp.toPx(),
                            center = p
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    items.forEach { item ->
                        val sdf = SimpleDateFormat("HH시", Locale.KOREAN)
                        Text(
                            sdf.format(Date(item.dt * 1000)),
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⬆ 최고", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                        Text(
                            "${maxTemp.toInt()}°",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(36.dp)
                            .background(Color.White.copy(alpha = 0.3f))
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⬇ 최저", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                        Text(
                            "${minTemp.toInt()}°",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        Modifier
                            .width(1.dp)
                            .height(36.dp)
                            .background(Color.White.copy(alpha = 0.3f))
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📊 일교차", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                        Text(
                            "${(maxTemp - minTemp).toInt()}°",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// 시간 카드
@Composable
private fun HourCard(item: ForecastItem, isNow: Boolean) {
    val sdf = SimpleDateFormat("HH시", Locale.KOREAN)
    val time = sdf.format(Date(item.dt * 1000))
    val emoji = weatherEmoji(item.weather.firstOrNull()?.icon ?: "01d")
    val rainPercent = (item.pop * 100).toInt()
    val temp = item.main.temp.toInt()

    val cardModifier = Modifier
        .width(90.dp)
        .shadow(if (isNow) 10.dp else 4.dp, RoundedCornerShape(22.dp))
        .clip(RoundedCornerShape(22.dp))

    Box(
        if (isNow) {
            cardModifier.background(
                Brush.verticalGradient(
                    listOf(AccentBlueStart, AccentBlueEnd)
                )
            )
        } else {
            cardModifier.background(Color.White)
        }
    ) {
        Column(
            Modifier.padding(vertical = 16.dp, horizontal = 10.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isNow) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.28f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        "NOW",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
            } else {
                Text(time, color = AppColors.TextGray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
            }
            Text(emoji, fontSize = 32.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                "${temp}°",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = if (isNow) Color.White else AppColors.TextDark
            )
            Spacer(Modifier.height(4.dp))
            if (rainPercent > 0) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💧", fontSize = 9.sp)
                    Text(
                        "$rainPercent%",
                        color = if (isNow) Color.White.copy(alpha = 0.95f) else AccentBlueStart,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                Text(
                    "-",
                    color = if (isNow) Color.White.copy(alpha = 0.5f) else AppColors.TextLight,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun LogicLine(emoji: String, cond: String, action: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(AccentBlueStart.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 14.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(cond, fontWeight = FontWeight.SemiBold, color = AppColors.TextDark, fontSize = 13.sp)
            Text(action, color = AppColors.TextGray, fontSize = 12.sp)
        }
    }
}

private fun isCurrentHour(timestamp: Long): Boolean {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = timestamp * 1000 }
    val diff = Math.abs(now.timeInMillis - target.timeInMillis) / 1000 / 60
    return diff < 90
}

// 온도별 서브타이틀
private fun getOutfitSubtitle(temp: Int): String = when {
    temp < 5 -> "추운 날씨, 보온에 신경 쓰세요"
    temp < 12 -> "쌀쌀한 날씨, 따뜻하게 입으세요"
    temp < 17 -> "선선한 날씨에 어울리는 옷차림"
    temp < 23 -> "활동하기 좋은 날씨예요"
    temp < 28 -> "따뜻한 날씨, 가볍게 입으세요"
    else -> "더운 날씨, 시원하게 입으세요"
}

// 온도별 의상 아이템
private fun getOutfitItems(temp: Int, rainProb: Int): List<Pair<String, String>> = when {
    temp < 5 -> listOf(
        "🥼" to "패딩",
        "🧣" to "목도리",
        "👖" to "기모바지",
        "🧤" to "장갑"
    )
    temp < 12 -> listOf(
        "🧥" to "코트",
        "👕" to "니트",
        "👖" to "긴바지",
        if (rainProb > 50) "☂️" to "우산" else "🧦" to "양말"
    )
    temp < 17 -> listOf(
        "🧥" to "자켓",
        "🧶" to "가디건",
        "👖" to "청바지",
        if (rainProb > 50) "☂️" to "우산" else "👟" to "운동화"
    )
    temp < 23 -> listOf(
        "👕" to "긴팔",
        "🧶" to "가디건",
        "👖" to "면바지",
        if (rainProb > 50) "☂️" to "우산" else "👟" to "운동화"
    )
    temp < 28 -> listOf(
        "👕" to "반팔",
        "🎽" to "셔츠",
        "🩳" to "반바지",
        "🧢" to "모자"
    )
    else -> listOf(
        "👕" to "민소매",
        "🩳" to "반바지",
        "🩴" to "샌들",
        "🧢" to "모자"
    )
}

// 온도별 컬러 팔레트
private fun getColorPalette(temp: Int): List<Pair<Color, String>> = when {
    temp < 12 -> listOf(
        Color(0xFF1F2937) to "차콜",
        Color(0xFF7C2D12) to "버건디",
        Color(0xFF78350F) to "브라운",
        Color(0xFFF5F5DC) to "베이지"
    )
    temp < 23 -> listOf(
        Color(0xFFF5F5DC) to "베이지",
        Color(0xFFD4A574) to "카멜",
        Color(0xFF6B7280) to "그레이",
        Color(0xFFFFFFFF) to "화이트"
    )
    else -> listOf(
        Color(0xFFFFFFFF) to "화이트",
        Color(0xFFA7F3D0) to "민트",
        Color(0xFFFEF3C7) to "옐로우",
        Color(0xFFBFDBFE) to "스카이블루"
    )
}

// 스타일 태그
private fun getStyleTags(temp: Int, rainProb: Int): List<String> = buildList {
    when {
        temp < 12 -> { add("모던"); add("클래식"); add("따뜻한") }
        temp < 23 -> { add("캐주얼"); add("데일리"); add("미니멀") }
        else -> { add("쿨톤"); add("스포티"); add("프레쉬") }
    }
    if (rainProb > 50) add("레인룩")
}

// 챙길 거 체크리스트
private fun getCheckList(temp: Int, rainProb: Int): List<String> = buildList {
    if (temp < 10) {
        add("따뜻한 외투와 목도리")
        add("두꺼운 양말")
    }
    if (temp < 5) add("장갑과 핫팩")
    if (rainProb > 50) {
        add("우산 또는 우비")
        add("방수 신발")
    }
    if (temp >= 25) {
        add("선글라스와 모자")
        add("자외선 차단제")
    }
    add("립밤과 기본 화장품")
    if (isEmpty()) add("가벼운 외투")
}