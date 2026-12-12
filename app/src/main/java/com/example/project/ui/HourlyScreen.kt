package com.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.R
import com.example.project.WeatherUiState
import com.example.project.data.ForecastItem
import com.example.project.ui.theme.AppColors
import java.util.Calendar

@Composable
fun HourlyScreen(state: WeatherUiState) {
    ScreenColumn("시간별 예보") {
        when {
            state.isLoading -> LoadingBox()
            state.hourlyList.isEmpty() -> MessageBox("아직 예보가 없어요", "오늘 탭에서 지역을 먼저 선택하세요")
            else -> HourlyContent(state)
        }
    }
}

@Composable
private fun HourlyContent(state: WeatherUiState) {
    val hours = state.hourlyList.take(8)
    val temps = hours.map { it.main.temp }

    Text(
        "24시간 동안 최고 ${temps.max().toInt()}°, 최저 ${temps.min().toInt()}°, " +
                "일교차 ${(temps.max() - temps.min()).toInt()}°",
        color = AppColors.Gray,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )
    Spacer(Modifier.height(12.dp))

    hours.forEachIndexed { i, item ->
        if (i > 0) Hairline()
        HourRow(item)
    }

    Spacer(Modifier.height(32.dp))
    OutfitGuide(state)

    Spacer(Modifier.height(32.dp))
    SectionTitle("이렇게 추천해요")
    Spacer(Modifier.height(6.dp))
    ValueRow("기온 10° 미만", "코트, 패딩")
    Hairline()
    ValueRow("강수 확률 50% 초과", "우산")
    Hairline()
    ValueRow("바람 5m/s 초과", "방풍 자켓")
}

@Composable
private fun HourRow(item: ForecastItem) {
    val now = isCurrentHour(item.dt)
    val rain = (item.pop * 100).toInt()
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (now) "지금" else item.hourLabel(),
            color = if (now) AppColors.Blue else AppColors.Ink,
            fontSize = 16.sp,
            fontWeight = if (now) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.width(56.dp)
        )
        Art(item.art(), 36.dp)
        Spacer(Modifier.width(12.dp))
        Text(
            item.weather.firstOrNull()?.description ?: "-",
            color = AppColors.Gray,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f)
        )
        if (rain > 0) {
            Text("비 $rain%", color = AppColors.Blue, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        Text(
            "${item.main.temp.toInt()}°",
            color = AppColors.Ink,
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.width(52.dp)
        )
    }
}

@Composable
private fun OutfitGuide(state: WeatherUiState) {
    val temp = state.currentTemp.toInt()

    Panel {
        SectionTitle(getOutfitSubtitle(temp), Modifier.padding(horizontal = 8.dp))
        Spacer(Modifier.height(18.dp))
        OutfitRow(getOutfitItems(temp, state.rainProb))
        Spacer(Modifier.height(16.dp))
        Text(
            "추천: ${state.codiRecommendation}",
            color = AppColors.Gray,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }

    Spacer(Modifier.height(32.dp))
    SectionTitle("어울리는 색과 스타일")
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth()) {
        getColorPalette(temp).forEach { (color, name) ->
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(1.dp, AppColors.Line, CircleShape)
                )
                Spacer(Modifier.height(8.dp))
                Text(name, color = AppColors.Ink, fontSize = 14.sp)
            }
        }
    }
    Spacer(Modifier.height(14.dp))
    Text(
        getStyleTags(temp, state.rainProb).joinToString(", "),
        color = AppColors.Gray,
        fontSize = 15.sp
    )

    Spacer(Modifier.height(32.dp))
    SectionTitle("상황별 추천")
    Spacer(Modifier.height(6.dp))
    ArtRow(R.drawable.ic_wear_shirt, "출근, 회사", "단정한 셔츠와 자켓")
    ArtRow(R.drawable.ic_wear_cardigan, "데이트, 카페", "트렌디한 가벼운 옷차림")
    ArtRow(R.drawable.ic_wear_sneaker, "운동, 활동", "통기성 좋은 스포츠웨어")

    Spacer(Modifier.height(32.dp))
    SectionTitle("오늘 꼭 챙기세요")
    Spacer(Modifier.height(10.dp))
    getCheckList(temp, state.rainProb).forEach {
        Text(it, color = AppColors.Ink, fontSize = 16.sp, lineHeight = 30.sp)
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
private fun getOutfitItems(temp: Int, rainProb: Int): List<Pair<Int, String>> = when {
    temp < 5 -> listOf(
        R.drawable.ic_wear_padding to "패딩",
        R.drawable.ic_wear_scarf to "목도리",
        R.drawable.ic_wear_pants to "기모바지",
        R.drawable.ic_wear_gloves to "장갑"
    )
    temp < 12 -> listOf(
        R.drawable.ic_wear_coat to "코트",
        R.drawable.ic_wear_knit to "니트",
        R.drawable.ic_wear_pants to "긴바지",
        if (rainProb > 50) R.drawable.ic_wear_umbrella to "우산" else R.drawable.ic_wear_socks to "양말"
    )
    temp < 17 -> listOf(
        R.drawable.ic_wear_jacket to "자켓",
        R.drawable.ic_wear_cardigan to "가디건",
        R.drawable.ic_wear_pants to "청바지",
        if (rainProb > 50) R.drawable.ic_wear_umbrella to "우산" else R.drawable.ic_wear_sneaker to "운동화"
    )
    temp < 23 -> listOf(
        R.drawable.ic_wear_longsleeve to "긴팔",
        R.drawable.ic_wear_cardigan to "가디건",
        R.drawable.ic_wear_pants to "면바지",
        if (rainProb > 50) R.drawable.ic_wear_umbrella to "우산" else R.drawable.ic_wear_sneaker to "운동화"
    )
    temp < 28 -> listOf(
        R.drawable.ic_wear_tee to "반팔",
        R.drawable.ic_wear_shirt to "셔츠",
        R.drawable.ic_wear_shorts to "반바지",
        R.drawable.ic_wear_cap to "모자"
    )
    else -> listOf(
        R.drawable.ic_wear_tank to "민소매",
        R.drawable.ic_wear_shorts to "반바지",
        R.drawable.ic_wear_sandal to "샌들",
        R.drawable.ic_wear_cap to "모자"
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
}