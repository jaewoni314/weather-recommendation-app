package com.example.project.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.R
import com.example.project.WeatherUiState
import com.example.project.data.ForecastItem
import com.example.project.data.LocationData
import com.example.project.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
    ) {
        TopBar(state, onSearch = { showSearchDialog = true }, onRefresh = onRefresh)

        when {
            state.isLoading -> LoadingBox()
            state.error != null -> MessageBox("날씨를 불러오지 못했어요", state.error, "다시 시도", onRefresh)
            !state.hasWeather -> MessageBox(
                "어느 지역의 날씨를 볼까요?",
                "위치 권한을 허용하거나 지역을 검색하세요",
                "지역 검색"
            ) { showSearchDialog = true }
            else -> TodayContent(state)
        }
    }

    if (showSearchDialog) {
        LocationSearchDialog(
            onDismiss = { showSearchDialog = false },
            onLocationSelected = onSearchLocation
        )
    }
}

@Composable
private fun TopBar(state: WeatherUiState, onSearch: () -> Unit, onRefresh: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 12.dp, top = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LineIcon(R.drawable.ic_ui_pin, null, size = 18.dp)
        Spacer(Modifier.width(6.dp))
        Text(
            state.locationName,
            color = AppColors.Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onSearch) { LineIcon(R.drawable.ic_ui_search, "위치 검색") }
        IconButton(onClick = onRefresh) {
            if (state.isCustomLocation) LineIcon(R.drawable.ic_ui_locate, "현재 위치로 돌아가기")
            else LineIcon(R.drawable.ic_ui_refresh, "새로고침")
        }
    }
}

@Composable
private fun TodayContent(state: WeatherUiState) {
    val temp = state.currentTemp.toInt()
    val tempDiff = (state.tempMax - state.tempMin).toInt()

    // 지금 날씨
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Art(weatherArt(state.iconCode), 112.dp)
        Text(
            "$temp°",
            color = AppColors.Ink,
            fontSize = 92.sp,
            lineHeight = 100.sp,
            letterSpacing = (-3).sp,
            // ° 기호 폭만큼 밀어 숫자가 가운데 오도록
            modifier = Modifier.padding(start = 24.dp)
        )
        Text(
            "${state.description}, 체감 ${state.feelsLike.toInt()}°",
            color = AppColors.Gray,
            fontSize = 17.sp,
            lineHeight = 26.sp
        )
    }

    // 오늘 기온 곡선
    if (state.hourlyList.isNotEmpty()) {
        TempCurve(
            listOf("지금" to temp) +
                    state.hourlyList.take(5).map { it.hourLabel() to it.main.temp.toInt() },
            Modifier.padding(top = 20.dp)
        )
    }

    Spacer(Modifier.height(24.dp))

    // 오늘 입을 옷
    Panel(Modifier.padding(horizontal = 16.dp)) {
        SectionTitle(
            getMainHeadline(temp, state.rainProb, tempDiff),
            Modifier.padding(horizontal = 8.dp)
        )
        Spacer(Modifier.height(18.dp))
        OutfitRow(getOutfitSet(temp), artSize = 72.dp)
    }

    Column(Modifier.padding(horizontal = 24.dp)) {
        val mustHaves = getMustHaveItems(temp, state.rainProb, tempDiff, state.windSpeed.toInt())
        if (mustHaves.isNotEmpty()) {
            Spacer(Modifier.height(32.dp))
            SectionTitle("챙기면 좋아요")
            Spacer(Modifier.height(6.dp))
            mustHaves.forEach { ArtRow(it.art, it.title, it.reason) }
        }

        Spacer(Modifier.height(32.dp))
        SectionTitle("시간대별 옷차림")
        Spacer(Modifier.height(6.dp))
        getTimeGuide(state.hourlyList, temp).forEach {
            ArtRow(it.art, "${it.timeLabel} ${it.temp}°", it.guide)
        }

        Spacer(Modifier.height(32.dp))
        SectionTitle("자세한 날씨")
        Spacer(Modifier.height(6.dp))
        ValueRow("최고 / 최저", "${state.tempMax.toInt()}° / ${state.tempMin.toInt()}°")
        Hairline()
        ValueRow("강수 확률", "${state.rainProb}%")
        Hairline()
        ValueRow("습도", "${state.humidity}%")
        Hairline()
        ValueRow("바람", "${state.windSpeed.toInt()}m/s")
        Spacer(Modifier.height(24.dp))
    }
}

private data class TimeGuide(
    val timeLabel: String,
    val temp: Int,
    @DrawableRes val art: Int,
    val guide: String
)

private data class MustHave(
    @DrawableRes val art: Int,
    val title: String,
    val reason: String
)

// 메인 헤드라인
private fun getMainHeadline(temp: Int, rainProb: Int, tempDiff: Int): String {
    return when {
        rainProb >= 60 -> "비 오는 날, 방수 챙겨요"
        temp < 5 -> "많이 추워요, 패딩 입으세요"
        temp < 12 -> "쌀쌀한 날, 코트가 좋아요"
        tempDiff >= 10 -> "일교차 큰 날, 레이어드 추천"
        temp < 17 -> "선선한 날씨, 가벼운 자켓"
        temp < 23 -> "포근한 봄가을, 긴팔 한 장"
        temp < 28 -> "따뜻해요, 반팔이 적당해요"
        else -> "더운 날, 시원하게 입어요"
    }
}

// 코디 세트 (아우터/상의/하의/신발)
private fun getOutfitSet(temp: Int): List<Pair<Int, String>> = when {
    temp < 5 -> listOf(
        R.drawable.ic_wear_padding to "롱패딩",
        R.drawable.ic_wear_longsleeve to "기모티",
        R.drawable.ic_wear_pants to "기모바지",
        R.drawable.ic_wear_boots to "방한부츠"
    )
    temp < 12 -> listOf(
        R.drawable.ic_wear_coat to "코트",
        R.drawable.ic_wear_knit to "니트",
        R.drawable.ic_wear_pants to "긴바지",
        R.drawable.ic_wear_sneaker to "운동화"
    )
    temp < 17 -> listOf(
        R.drawable.ic_wear_jacket to "자켓",
        R.drawable.ic_wear_longsleeve to "긴팔",
        R.drawable.ic_wear_pants to "청바지",
        R.drawable.ic_wear_sneaker to "스니커즈"
    )
    temp < 23 -> listOf(
        R.drawable.ic_wear_cardigan to "가디건",
        R.drawable.ic_wear_longsleeve to "긴팔티",
        R.drawable.ic_wear_pants to "면바지",
        R.drawable.ic_wear_sneaker to "스니커즈"
    )
    temp < 28 -> listOf(
        R.drawable.ic_wear_shirt to "얇은 셔츠",
        R.drawable.ic_wear_tee to "반팔",
        R.drawable.ic_wear_pants to "면바지",
        R.drawable.ic_wear_sneaker to "운동화"
    )
    else -> listOf(
        R.drawable.ic_wear_cap to "모자",
        R.drawable.ic_wear_tank to "민소매",
        R.drawable.ic_wear_shorts to "반바지",
        R.drawable.ic_wear_sandal to "샌들"
    )
}

// 시간대별 가이드 (아침/낮/저녁/밤)
private fun getTimeGuide(hourlyList: List<ForecastItem>, currentTemp: Int): List<TimeGuide> {
    val result = mutableListOf<TimeGuide>()
    val sdf = SimpleDateFormat("HH", Locale.KOREAN)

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
                "아침",
                it,
                weatherArt(mostCommonIcon(morningItems)),
                getTimeAdvice(it)
            )
        )
    }
    afternoonTemp?.let {
        result.add(
            TimeGuide(
                "낮",
                it,
                weatherArt(mostCommonIcon(afternoonItems)),
                getTimeAdvice(it)
            )
        )
    }
    eveningTemp?.let {
        result.add(
            TimeGuide(
                "저녁",
                it,
                weatherArt(mostCommonIcon(eveningItems)),
                getTimeAdvice(it)
            )
        )
    }

    // 비어있을 때 폴백
    if (result.isEmpty()) {
        result.add(TimeGuide("지금", currentTemp, R.drawable.ic_weather_cloud, "현재 추천 옷차림"))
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
                art = R.drawable.ic_wear_umbrella,
                title = "우산 꼭 챙기세요",
                reason = "강수 확률 ${rainProb}% · 방수 신발도 추천"
            )
        )
    } else if (rainProb >= 30) {
        add(
            MustHave(
                art = R.drawable.ic_wear_umbrella,
                title = "접이식 우산 준비",
                reason = "오후에 비 올 수 있어요 (${rainProb}%)"
            )
        )
    }

    if (tempDiff >= 10) {
        add(
            MustHave(
                art = R.drawable.ic_wear_coat,
                title = "겉옷 한 벌 더",
                reason = "일교차 ${tempDiff}° · 아침저녁 쌀쌀해요"
            )
        )
    }

    if (temp < 5) {
        add(
            MustHave(
                art = R.drawable.ic_wear_gloves,
                title = "장갑 / 목도리",
                reason = "한파 수준 · 보온 액세서리 필수"
            )
        )
    }

    if (temp >= 28) {
        add(
            MustHave(
                art = R.drawable.ic_wear_sunscreen,
                title = "자외선 차단제 / 모자",
                reason = "체감 ${temp}° · 햇볕 강해요"
            )
        )
    }

    if (windSpeed >= 7) {
        add(
            MustHave(
                art = R.drawable.ic_wear_jacket,
                title = "바람막이 추천",
                reason = "바람 ${windSpeed}m/s로 강해요"
            )
        )
    }
}
