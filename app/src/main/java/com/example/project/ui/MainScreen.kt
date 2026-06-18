package com.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.WeatherUiState
import com.example.project.data.ForecastItem
import com.example.project.data.LocationData
import com.example.project.ui.theme.AppColors
import com.example.project.ui.theme.skyGradient
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val MainAccent = Color(0xFF3B82F6)
private val MainAccentLight = Color(0xFFEFF6FF)

@Composable
fun MainScreen(
    state: WeatherUiState,
    onRefresh: () -> Unit,
    onSearchLocation: (LocationData) -> Unit = {}
) {
    var showSearchDialog by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(skyGradient(state.iconCode))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // 상단: 위치 + 검색 + 새로고침/GPS
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                Modifier
                    .weight(1f, fill = false)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(alpha = 0.25f))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.LocationOn, null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    state.locationName,
                    fontSize = 13.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            Spacer(Modifier.width(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IconButton(
                    onClick = { showSearchDialog = true },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                ) {
                    Icon(
                        Icons.Default.Search, "검색",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                ) {
                    Icon(
                        if (state.isCustomLocation) Icons.Default.MyLocation
                        else Icons.Default.Refresh,
                        if (state.isCustomLocation) "현재 위치" else "새로고침",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            getGreeting(),
            color = Color.White.copy(alpha = 0.85f),
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            "오늘의 날씨입니다",
            color = Color.White,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(24.dp))

        if (state.isLoading) {
            Box(
                Modifier.fillMaxWidth().padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color.White)
                    Spacer(Modifier.height(16.dp))
                    Text("날씨 정보 로딩 중...", color = Color.White)
                }
            }
        } else if (state.error != null) {
            Box(
                Modifier.fillMaxWidth().padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚠️", fontSize = 50.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(state.error, color = Color.White, fontSize = 14.sp)
                }
            }
        } else {
            // 메인 날씨 디스플레이
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(weatherEmoji(state.iconCode), fontSize = 110.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "${state.currentTemp.toInt()}°",
                    fontSize = 88.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.White,
                    letterSpacing = (-2).sp
                )
                Text(
                    state.description,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⬆", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    Text(
                        "${state.tempMax.toInt()}°",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("⬇", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    Text(
                        "${state.tempMin.toInt()}°",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (state.feelsLike > 0) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "체감 ${state.feelsLike.toInt()}°",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(28.dp))

            // 시간별 미리보기
            if (state.hourlyList.isNotEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(vertical = 16.dp, horizontal = 8.dp)
                ) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        items(state.hourlyList.take(6)) { item ->
                            MiniHourCard(item)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            // 상세 정보 그리드
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailCard(
                    icon = Icons.Default.WaterDrop,
                    label = "습도",
                    value = "${state.humidity}%",
                    iconColor = AppColors.Info,
                    modifier = Modifier.weight(1f)
                )
                DetailCard(
                    icon = Icons.Default.Umbrella,
                    label = "강수 확률",
                    value = "${state.rainProb}%",
                    iconColor = AppColors.Primary,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetailCard(
                    icon = Icons.Default.Air,
                    label = "바람",
                    value = if (state.windSpeed > 0) "${state.windSpeed.toInt()}m/s" else "-",
                    iconColor = AppColors.Success,
                    modifier = Modifier.weight(1f)
                )
                DetailCard(
                    icon = Icons.Default.Thermostat,
                    label = "체감 온도",
                    value = if (state.feelsLike > 0) "${state.feelsLike.toInt()}°" else "${state.currentTemp.toInt()}°",
                    iconColor = AppColors.Warning,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            // ✅ 새 메인 전용 코디 카드
            MainCodiCard(state)

            Spacer(Modifier.height(20.dp))
        }
    }

    if (showSearchDialog) {
        LocationSearchDialog(
            onDismiss = { showSearchDialog = false },
            onLocationSelected = { location ->
                onSearchLocation(location)
            }
        )
    }
}

@Composable
private fun MainCodiCard(state: WeatherUiState) {
    val temp = state.currentTemp.toInt()
    val rainProb = state.rainProb
    val tempDiff = (state.tempMax - state.tempMin).toInt()

    Box(
        Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
    ) {
        Column {
            // 헤더
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE))
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "TODAY'S LOOK",
                            color = MainAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp
                        )
                        Spacer(Modifier.weight(1f))
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                getWeatherIconForTemp(state.iconCode),
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "${temp}° • ${state.description}",
                                color = AppColors.TextDark,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        getMainHeadline(temp, rainProb, tempDiff),
                        color = AppColors.TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 28.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        getMainSubMessage(temp, rainProb, tempDiff),
                        color = AppColors.TextGray,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }

            // 본문
            Column(Modifier.padding(20.dp)) {

                // 1. 오늘의 코디 세트 (상의/아우터/하의/슈즈)
                Text(
                    "지금 추천하는 한 세트",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextDark
                )
                Spacer(Modifier.height(12.dp))

                val outfitSet = getOutfitSet(temp, rainProb)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    outfitSet.forEach { piece ->
                        OutfitPieceCard(piece, Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(18.dp))

                Divider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                Spacer(Modifier.height(18.dp))

                // 2. 시간대별 옷차림 변화 (시간별과 다른 관점)
                Text(
                    "시간대별 체감 가이드",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AppColors.TextDark
                )
                Spacer(Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val timeGuides = getTimeGuide(state.hourlyList, temp)
                    timeGuides.forEach { guide ->
                        TimeGuideRow(guide)
                    }
                }

                Spacer(Modifier.height(18.dp))

                Divider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                Spacer(Modifier.height(18.dp))

                // 3. 오늘의 필수 아이템 (스마트 알림)
                val mustHaves = getMustHaveItems(temp, rainProb, tempDiff, state.windSpeed.toInt())
                if (mustHaves.isNotEmpty()) {
                    Text(
                        "오늘 챙기면 좋아요",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = AppColors.TextDark
                    )
                    Spacer(Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        mustHaves.forEach { item ->
                            MustHaveRow(item)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun OutfitPieceCard(piece: OutfitPiece, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(76.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MainAccentLight),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(piece.emoji, fontSize = 30.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    piece.category,
                    color = MainAccent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            piece.name,
            color = AppColors.TextDark,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TimeGuideRow(guide: TimeGuide) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF8FAFC))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 시간대
        Box(
            Modifier
                .width(60.dp)
        ) {
            Text(
                guide.timeLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.TextDark
            )
        }

        // 온도
        Row(
            Modifier.width(56.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(guide.weatherEmoji, fontSize = 14.sp)
            Spacer(Modifier.width(4.dp))
            Text(
                "${guide.temp}°",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = AppColors.TextDark
            )
        }

        // 가이드
        Text(
            guide.guide,
            fontSize = 12.sp,
            color = AppColors.TextGray,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MustHaveRow(item: MustHave) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(item.bgColor)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(item.emoji, fontSize = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                item.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = item.textColor
            )
            Text(
                item.reason,
                fontSize = 11.sp,
                color = item.textColor.copy(alpha = 0.75f)
            )
        }
    }
}

@Composable
private fun MiniHourCard(item: ForecastItem) {
    val sdf = SimpleDateFormat("HH시", Locale.KOREAN)
    val time = sdf.format(Date(item.dt * 1000))
    val emoji = weatherEmoji(item.weather.firstOrNull()?.icon ?: "01d")

    Column(
        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(time, color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp)
        Spacer(Modifier.height(8.dp))
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.height(8.dp))
        Text(
            "${item.main.temp.toInt()}°",
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun DetailCard(
    icon: ImageVector,
    label: String,
    value: String,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .shadow(6.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.95f))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(iconColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = iconColor, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(label, color = AppColors.TextGray, fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                value,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = AppColors.TextDark
            )
        }
    }
}

// ===== 데이터 클래스 =====

private data class OutfitPiece(
    val category: String,
    val emoji: String,
    val name: String
)

private data class TimeGuide(
    val timeLabel: String,
    val temp: Int,
    val weatherEmoji: String,
    val guide: String
)

private data class MustHave(
    val emoji: String,
    val title: String,
    val reason: String,
    val bgColor: Color,
    val textColor: Color
)

// ===== 로직 =====

private fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 5..11 -> "좋은 아침이에요 ☀️"
        in 12..17 -> "좋은 오후예요 🌤️"
        in 18..21 -> "좋은 저녁이에요 🌆"
        else -> "편안한 밤이에요 🌙"
    }
}

private fun getWeatherIconForTemp(icon: String): String = weatherEmoji(icon)

// 메인 헤드라인
private fun getMainHeadline(temp: Int, rainProb: Int, tempDiff: Int): String {
    return when {
        rainProb >= 60 -> "비 오는 날,\n방수 챙겨요"
        temp < 5 -> "많이 추워요,\n패딩 입으세요"
        temp < 12 -> "쌀쌀한 날,\n코트가 좋아요"
        tempDiff >= 10 -> "일교차 큰 날,\n레이어드 추천"
        temp < 17 -> "선선한 날씨,\n가벼운 자켓"
        temp < 23 -> "포근한 봄가을,\n긴팔 한 장"
        temp < 28 -> "따뜻해요,\n반팔이 적당해요"
        else -> "더운 날,\n시원하게 입어요"
    }
}

// 서브 메시지
private fun getMainSubMessage(temp: Int, rainProb: Int, tempDiff: Int): String {
    val parts = mutableListOf<String>()
    parts.add("체감 ${temp}° 기준")
    if (rainProb >= 30) parts.add("강수 ${rainProb}%")
    if (tempDiff >= 8) parts.add("일교차 ${tempDiff}°")
    return parts.joinToString(" · ")
}

// 코디 세트 (상의/아우터/하의/슈즈)
private fun getOutfitSet(temp: Int, rainProb: Int): List<OutfitPiece> = when {
    temp < 5 -> listOf(
        OutfitPiece("TOP", "🥼", "기모티"),
        OutfitPiece("OUTER", "🧥", "롱패딩"),
        OutfitPiece("BOTTOM", "👖", "기모바지"),
        OutfitPiece("SHOES", "🥾", "방한부츠")
    )
    temp < 12 -> listOf(
        OutfitPiece("TOP", "👕", "니트"),
        OutfitPiece("OUTER", "🧥", "코트"),
        OutfitPiece("BOTTOM", "👖", "긴바지"),
        OutfitPiece("SHOES", "👟", "운동화")
    )
    temp < 17 -> listOf(
        OutfitPiece("TOP", "👕", "긴팔"),
        OutfitPiece("OUTER", "🧥", "자켓"),
        OutfitPiece("BOTTOM", "👖", "청바지"),
        OutfitPiece("SHOES", "👟", "스니커즈")
    )
    temp < 23 -> listOf(
        OutfitPiece("TOP", "👕", "긴팔티"),
        OutfitPiece("OUTER", "🧶", "가디건"),
        OutfitPiece("BOTTOM", "👖", "면바지"),
        OutfitPiece("SHOES", "👟", "스니커즈")
    )
    temp < 28 -> listOf(
        OutfitPiece("TOP", "👕", "반팔"),
        OutfitPiece("OUTER", "🎽", "얇은 셔츠"),
        OutfitPiece("BOTTOM", "🩳", "면바지"),
        OutfitPiece("SHOES", "👟", "운동화")
    )
    else -> listOf(
        OutfitPiece("TOP", "👕", "민소매"),
        OutfitPiece("OUTER", "🧢", "모자"),
        OutfitPiece("BOTTOM", "🩳", "반바지"),
        OutfitPiece("SHOES", "🩴", "샌들")
    )
}

// 시간대별 가이드 (아침/낮/저녁/밤)
private fun getTimeGuide(hourlyList: List<ForecastItem>, currentTemp: Int): List<TimeGuide> {
    if (hourlyList.isEmpty()) {
        // 폴백: 데이터 없을 때 더미
        return listOf(
            TimeGuide("아침", currentTemp - 3, "🌅", "겉옷 챙기기"),
            TimeGuide("낮", currentTemp + 2, "☀️", "활동하기 좋아요"),
            TimeGuide("저녁", currentTemp - 1, "🌆", "가벼운 외투")
        )
    }

    val result = mutableListOf<TimeGuide>()
    val sdf = SimpleDateFormat("HH", Locale.KOREAN)
    val now = Calendar.getInstance()

    // 시간대 그룹 정의
    val morningItems = mutableListOf<ForecastItem>()
    val afternoonItems = mutableListOf<ForecastItem>()
    val eveningItems = mutableListOf<ForecastItem>()

    hourlyList.take(8).forEach { item ->
        val hour = sdf.format(Date(item.dt * 1000)).toInt()
        when (hour) {
            in 6..11 -> morningItems.add(item)
            in 12..17 -> afternoonItems.add(item)
            in 18..23 -> eveningItems.add(item)
        }
    }

    fun avgTemp(list: List<ForecastItem>): Int? {
        if (list.isEmpty()) return null
        return list.map { it.main.temp }.average().toInt()
    }

    fun mostCommonIcon(list: List<ForecastItem>): String {
        return list.flatMap { it.weather }.firstOrNull()?.icon ?: "01d"
    }

    val morningTemp = avgTemp(morningItems)
    val afternoonTemp = avgTemp(afternoonItems)
    val eveningTemp = avgTemp(eveningItems)

    morningTemp?.let {
        result.add(
            TimeGuide(
                "🌅 아침",
                it,
                weatherEmoji(mostCommonIcon(morningItems)),
                getTimeAdvice(it)
            )
        )
    }
    afternoonTemp?.let {
        result.add(
            TimeGuide(
                "☀️ 낮",
                it,
                weatherEmoji(mostCommonIcon(afternoonItems)),
                getTimeAdvice(it)
            )
        )
    }
    eveningTemp?.let {
        result.add(
            TimeGuide(
                "🌆 저녁",
                it,
                weatherEmoji(mostCommonIcon(eveningItems)),
                getTimeAdvice(it)
            )
        )
    }

    // 비어있을 때 폴백
    if (result.isEmpty()) {
        result.add(TimeGuide("지금", currentTemp, "🌤️", "현재 추천 옷차림"))
    }

    return result
}

private fun getTimeAdvice(temp: Int): String = when {
    temp < 5 -> "두꺼운 외투 필수"
    temp < 12 -> "코트 / 패딩 추천"
    temp < 17 -> "가벼운 외투 챙기기"
    temp < 23 -> "긴팔 한 장으로 OK"
    temp < 28 -> "반팔이 적당해요"
    else -> "시원한 옷 + 자외선 차단"
}

// 오늘 챙길 것 (스마트 추천)
private fun getMustHaveItems(
    temp: Int,
    rainProb: Int,
    tempDiff: Int,
    windSpeed: Int
): List<MustHave> = buildList {
    if (rainProb >= 60) {
        add(
            MustHave(
                emoji = "☔",
                title = "우산 꼭 챙기세요",
                reason = "강수 확률 ${rainProb}% · 방수 신발도 추천",
                bgColor = Color(0xFFDBEAFE),
                textColor = Color(0xFF1E40AF)
            )
        )
    } else if (rainProb >= 30) {
        add(
            MustHave(
                emoji = "🌂",
                title = "접이식 우산 준비",
                reason = "오후에 비 올 수 있어요 (${rainProb}%)",
                bgColor = Color(0xFFDBEAFE),
                textColor = Color(0xFF1E40AF)
            )
        )
    }

    if (tempDiff >= 10) {
        add(
            MustHave(
                emoji = "🧥",
                title = "겉옷 한 벌 더",
                reason = "일교차 ${tempDiff}° · 아침저녁 쌀쌀해요",
                bgColor = Color(0xFFFEF3C7),
                textColor = Color(0xFF92400E)
            )
        )
    }

    if (temp < 5) {
        add(
            MustHave(
                emoji = "🧤",
                title = "장갑 / 목도리",
                reason = "한파 수준 · 보온 액세서리 필수",
                bgColor = Color(0xFFE0E7FF),
                textColor = Color(0xFF3730A3)
            )
        )
    }

    if (temp >= 28) {
        add(
            MustHave(
                emoji = "🧴",
                title = "자외선 차단제 / 모자",
                reason = "체감 ${temp}° · 햇볕 강해요",
                bgColor = Color(0xFFFEE2E2),
                textColor = Color(0xFF991B1B)
            )
        )
    }

    if (windSpeed >= 7) {
        add(
            MustHave(
                emoji = "💨",
                title = "바람 막이 추천",
                reason = "바람 ${windSpeed}m/s · 머리 정리 필요",
                bgColor = Color(0xFFE0F2FE),
                textColor = Color(0xFF075985)
            )
        )
    }
}

fun weatherEmoji(icon: String): String = when {
    icon.startsWith("01") -> "☀️"
    icon.startsWith("02") -> "⛅"
    icon.startsWith("03") || icon.startsWith("04") -> "☁️"
    icon.startsWith("09") || icon.startsWith("10") -> "🌧️"
    icon.startsWith("11") -> "⛈️"
    icon.startsWith("13") -> "❄️"
    icon.startsWith("50") -> "🌫️"
    else -> "🌡️"
}