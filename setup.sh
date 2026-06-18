#!/bin/bash
set -e
cd ~/AndroidStudioProjects/Project

sed -i '' 's/com.example.weathercodi/com.example.project/g' app/build.gradle.kts

mkdir -p app/src/main/java/com/example/project/data
mkdir -p app/src/main/java/com/example/project/ui
mkdir -p app/src/main/java/com/example/project/util

BASE="app/src/main/java/com/example/project"

cat > $BASE/data/WeatherModels.kt << 'KOTLIN_EOF'
package com.example.project.data

data class WeatherResponse(
    val main: Main,
    val weather: List<Weather>,
    val name: String
)

data class Main(
    val temp: Double,
    val humidity: Int,
    val temp_min: Double,
    val temp_max: Double
)

data class Weather(
    val main: String,
    val description: String,
    val icon: String
)

data class ForecastResponse(val list: List<ForecastItem>)

data class ForecastItem(
    val dt: Long,
    val main: Main,
    val weather: List<Weather>,
    val pop: Double,
    val dt_txt: String
)
KOTLIN_EOF

cat > $BASE/data/WeatherApi.kt << 'KOTLIN_EOF'
package com.example.project.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("weather")
    suspend fun getCurrent(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") key: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String = "kr"
    ): WeatherResponse

    @GET("forecast")
    suspend fun getForecast(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("appid") key: String,
        @Query("units") units: String = "metric",
        @Query("lang") lang: String = "kr"
    ): ForecastResponse

    companion object {
        const val API_KEY = "YOUR_OPENWEATHERMAP_API_KEY"

        fun create(): WeatherApi = Retrofit.Builder()
            .baseUrl("https://api.openweathermap.org/data/2.5/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }
}
KOTLIN_EOF

cat > $BASE/util/CodiRecommender.kt << 'KOTLIN_EOF'
package com.example.project.util

object CodiRecommender {
    fun recommend(temp: Double, rainProb: Int): String {
        val base = when {
            temp < 5 -> "두꺼운 패딩, 목도리"
            temp < 10 -> "코트, 패딩"
            temp < 17 -> "가벼운 자켓, 가디건"
            temp < 23 -> "긴팔 셔츠, 얇은 니트"
            temp < 28 -> "반팔, 얇은 셔츠"
            else -> "민소매, 반팔, 반바지"
        }
        val umbrella = if (rainProb > 50) " 우산 챙기기!" else ""
        return "$base$umbrella"
    }
}
KOTLIN_EOF

cat > $BASE/ui/MainScreen.kt << 'KOTLIN_EOF'
package com.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Umbrella
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainScreen() {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.LocationOn, null, tint = Color.Gray)
            Spacer(Modifier.width(4.dp))
            Text("서울특별시 동작구", fontSize = 14.sp, color = Color.Gray)
        }

        Spacer(Modifier.height(24.dp))
        Text("맑음", fontSize = 60.sp)
        Text("14°C", fontSize = 48.sp, fontWeight = FontWeight.Bold)
        Text("대체로 맑음", color = Color.Gray)
        Spacer(Modifier.height(24.dp))

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                InfoCol(Icons.Default.WaterDrop, "습도", "45%", Modifier.weight(1f))
                InfoCol(Icons.Default.Umbrella, "강수 확률", "10%", Modifier.weight(1f))
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("추천 의상", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(12.dp))
                Text("오늘은 가벼운 자켓이나 가디건을 챙기세요!", color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text("일교차가 크니 얇은 옷을 여러 겹 입는 것을 추천해요.", color = Color.LightGray, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun InfoCol(icon: ImageVector, title: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Color(0xFF6366F1))
        Spacer(Modifier.height(4.dp))
        Text(title, color = Color.Gray, fontSize = 12.sp)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}
KOTLIN_EOF

cat > $BASE/ui/HourlyScreen.kt << 'KOTLIN_EOF'
package com.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HourlyScreen() {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            HourCard("오후 2시", "맑음", "16°", "맑음", Modifier.weight(1f))
            HourCard("오후 5시", "흐림", "13°", "흐림", Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("조건문 Logic 설명", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                LogicLine("temp < 10:", "추천 의상 = 코트/패딩")
                Spacer(Modifier.height(8.dp))
                LogicLine("rain_prob > 50:", "우산 챙기기 알림 표시")
            }
        }
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TempCard("최저 기온", "4°C", "오전 5시", Modifier.weight(1f))
            TempCard("최고 기온", "16°C", "오후 2시", Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF))
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("추천 의상", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("일교차가 12°C로 크니 아침에는 코트나 패딩을, 낮에는 가디건을 준비하세요.")
            }
        }
    }
}

@Composable
private fun HourCard(time: String, emoji: String, temp: String, desc: String, m: Modifier) {
    Card(m, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(
            Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(time, color = Color.Gray, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Text(emoji, fontSize = 20.sp)
            Spacer(Modifier.height(8.dp))
            Text(temp, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun LogicLine(cond: String, action: String) {
    Column {
        Row {
            Text("IF ", color = Color(0xFF6366F1), fontWeight = FontWeight.Bold)
            Text(cond, fontWeight = FontWeight.SemiBold)
        }
        Text("    " + action, color = Color.DarkGray, fontSize = 13.sp)
    }
}

@Composable
private fun TempCard(title: String, value: String, sub: String, m: Modifier) {
    Card(m, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = Color.Gray, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = Color.Gray, fontSize = 11.sp)
        }
    }
}
KOTLIN_EOF

cat > $BASE/ui/WeeklyScreen.kt << 'KOTLIN_EOF'
package com.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class DayForecast(
    val day: String, val date: String, val icon: String,
    val desc: String, val high: String, val low: String, val rain: String
)

@Composable
fun WeeklyScreen() {
    val days = listOf(
        DayForecast("금요일", "5/8", "구름", "구름조금", "19°", "9°", "20%"),
        DayForecast("토요일", "5/9", "맑음", "맑음", "21°", "11°", "10%"),
        DayForecast("일요일", "5/10", "맑음", "맑음", "22°", "13°", "5%")
    )

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        days.forEach {
            Card(
                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(it.day, fontWeight = FontWeight.Bold)
                        Text(it.date, color = Color.Gray, fontSize = 12.sp)
                    }
                    Text(it.icon, fontSize = 14.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(it.desc, fontSize = 12.sp, color = Color.Gray)
                    Spacer(Modifier.width(12.dp))
                    Text(it.high + "/" + it.low, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))
                    Text(it.rain, color = Color(0xFF6366F1), fontSize = 12.sp)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("이번 주 코디 팁", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                TipRow("맑은 날:", "맑은 날씨! 가벼운 봄 옷차림 추천")
                TipRow("비 오는 날:", "비 예보, 우산과 방수 자켓 필수!")
                TipRow("일교차 주의:", "아침/저녁 쌀쌀, 겉옷 챙기기")
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallCodi("맑은 날", "가벼운 셔츠", Modifier.weight(1f))
            SmallCodi("흐린 날", "자켓/가디건", Modifier.weight(1f))
            SmallCodi("비 오는 날", "우산 필수", Modifier.weight(1f))
        }
    }
}

@Composable
private fun TipRow(title: String, body: String) {
    Row(Modifier.padding(vertical = 6.dp)) {
        Column {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(body, color = Color.DarkGray, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SmallCodi(title: String, sub: String, m: Modifier) {
    Card(m, shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(
            Modifier.padding(12.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Text(sub, color = Color.Gray, fontSize = 11.sp)
        }
    }
}
KOTLIN_EOF

cat > $BASE/ui/SettingsScreen.kt << 'KOTLIN_EOF'
package com.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen() {
    var alarmOn by remember { mutableStateOf(true) }
    var time by remember { mutableStateOf("오후 09:00") }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F4F6))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("맞춤 알림 설정", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Notifications, null, tint = Color(0xFF6366F1))
                    Spacer(Modifier.width(8.dp))
                    Text("내일 코디 미리 알림", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text("내일 날씨에 맞는 옷차림을 전날 저녁에 알려드립니다.",
                    color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = alarmOn, onCheckedChange = { alarmOn = it })
                    Text("알림 활성화")
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("알림 시간 설정", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("매일 저녁") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = Color(0xFF6366F1))
                    Spacer(Modifier.width(8.dp))
                    Text("위치 정보", fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text("현재 위치: 서울특별시 동작구", color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Button(onClick = {}, modifier = Modifier.fillMaxWidth()) {
                    Text("위치 정보 업데이트")
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("설정 저장하기", color = Color.White)
        }
        Spacer(Modifier.height(16.dp))
    }
}
KOTLIN_EOF

cat > $BASE/MainActivity.kt << 'KOTLIN_EOF'
package com.example.project

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.project.ui.HourlyScreen
import com.example.project.ui.MainScreen
import com.example.project.ui.SettingsScreen
import com.example.project.ui.WeeklyScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppRoot()
            }
        }
    }
}

data class NavItem(val route: String, val label: String, val icon: ImageVector)

@Composable
fun AppRoot() {
    val nav = rememberNavController()
    val items = listOf(
        NavItem("main", "메인", Icons.Default.Home),
        NavItem("hourly", "시간별", Icons.Default.Schedule),
        NavItem("weekly", "주간", Icons.Default.CalendarMonth),
        NavItem("settings", "알림", Icons.Default.Notifications)
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val current by nav.currentBackStackEntryAsState()
                val route = current?.destination?.route
                items.forEach { item ->
                    NavigationBarItem(
                        selected = route == item.route,
                        onClick = {
                            nav.navigate(item.route) {
                                launchSingleTop = true
                                popUpTo("main")
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = "main",
            modifier = Modifier.padding(padding)
        ) {
            composable("main") { MainScreen() }
            composable("hourly") { HourlyScreen() }
            composable("weekly") { WeeklyScreen() }
            composable("settings") { SettingsScreen() }
        }
    }
}
KOTLIN_EOF

echo "DONE"
find app/src/main/java -name "*.kt"
