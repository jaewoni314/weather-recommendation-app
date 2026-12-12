package com.example.project.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project.R
import com.example.project.data.ForecastItem
import com.example.project.ui.theme.AppColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** 단색 선 아이콘 (메뉴, 버튼) */
@Composable
fun LineIcon(
    @DrawableRes icon: Int,
    contentDescription: String?,
    size: Dp = 22.dp,
    tint: Color = AppColors.Ink,
    modifier: Modifier = Modifier
) {
    Icon(painterResource(icon), contentDescription, modifier.size(size), tint)
}

/** 색이 있는 옷·날씨 그림. 옆에 이름이 함께 나오므로 화면 낭독에서는 건너뜁니다. */
@Composable
fun Art(@DrawableRes art: Int, size: Dp, modifier: Modifier = Modifier) {
    Image(painterResource(art), contentDescription = null, modifier = modifier.size(size))
}

/** OpenWeatherMap 아이콘 코드 → 날씨 그림 */
@DrawableRes
fun weatherArt(code: String): Int = when {
    code == "01n" -> R.drawable.ic_weather_moon
    code.startsWith("01") -> R.drawable.ic_weather_sun
    code.startsWith("02") -> R.drawable.ic_weather_partly
    code.startsWith("03") || code.startsWith("04") -> R.drawable.ic_weather_cloud
    code.startsWith("09") || code.startsWith("10") -> R.drawable.ic_weather_rain
    code.startsWith("11") -> R.drawable.ic_weather_thunder
    code.startsWith("13") -> R.drawable.ic_weather_snow
    code.startsWith("50") -> R.drawable.ic_weather_fog
    else -> R.drawable.ic_weather_cloud
}

fun ForecastItem.art(): Int = weatherArt(weather.firstOrNull()?.icon ?: "01d")

fun ForecastItem.hourLabel(): String =
    SimpleDateFormat("HH시", Locale.KOREAN).format(Date(dt * 1000))

/** 스크롤되는 하위 화면의 공통 틀 */
@Composable
fun ScreenColumn(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Text(
            title,
            color = AppColors.Ink,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 24.dp, bottom = 20.dp)
        )
        content()
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = AppColors.Ink,
        fontSize = 19.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

@Composable
fun Hairline() = HorizontalDivider(thickness = 1.dp, color = AppColors.Line)

@Composable
fun Panel(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(AppColors.Panel)
            .padding(horizontal = 14.dp, vertical = 20.dp),
        content = content
    )
}

/** 옷 여러 벌을 한 줄로 */
@Composable
fun OutfitRow(items: List<Pair<Int, String>>, artSize: Dp = 64.dp) {
    Row(Modifier.fillMaxWidth()) {
        items.forEach { (art, name) ->
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Art(art, artSize)
                Spacer(Modifier.height(8.dp))
                Text(
                    name,
                    color = AppColors.Ink,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/** 그림 + 제목 + 설명 한 줄 */
@Composable
fun ArtRow(@DrawableRes art: Int?, title: String, desc: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (art != null) {
            Art(art, 44.dp)
            Spacer(Modifier.width(16.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = AppColors.Ink, fontSize = 16.sp, lineHeight = 23.sp, fontWeight = FontWeight.Medium)
            Text(desc, color = AppColors.Gray, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}

/** 왼쪽 이름, 오른쪽 값 */
@Composable
fun ValueRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = AppColors.Gray, fontSize = 15.sp)
        Spacer(Modifier.width(16.dp))
        Text(
            value,
            color = AppColors.Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

/** 하루 기온 곡선. 첫 점이 기준 시각(지금)입니다. */
@Composable
fun TempCurve(points: List<Pair<String, Int>>, modifier: Modifier = Modifier) {
    if (points.isEmpty()) return
    val measurer = rememberTextMeasurer()
    val style = TextStyle(color = AppColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    val summary = points.joinToString(", ") { "${it.first} ${it.second}도" }

    Column(modifier.clearAndSetSemantics { contentDescription = "기온 변화: $summary" }) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(112.dp)
        ) {
            val min = points.minOf { it.second }
            val range = (points.maxOf { it.second } - min).coerceAtLeast(1)
            val cell = size.width / points.size
            val topY = 40.dp.toPx()
            val bottomY = size.height - 12.dp.toPx()
            val dots = points.mapIndexed { i, (_, t) ->
                Offset(cell * (i + 0.5f), bottomY - (t - min).toFloat() / range * (bottomY - topY))
            }
            val path = Path().apply {
                moveTo(dots[0].x, dots[0].y)
                dots.zipWithNext { a, b ->
                    val mid = (a.x + b.x) / 2
                    cubicTo(mid, a.y, mid, b.y, b.x, b.y)
                }
            }
            drawPath(path, AppColors.Curve, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(Color.White, 8.dp.toPx(), dots[0])
            drawCircle(AppColors.Blue, 5.dp.toPx(), dots[0])
            points.forEachIndexed { i, (_, t) ->
                val label = measurer.measure("$t°", style)
                drawText(
                    label,
                    topLeft = Offset(
                        dots[i].x - label.size.width / 2f,
                        dots[i].y - label.size.height - 10.dp.toPx()
                    )
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            points.forEach { (label, _) ->
                Text(
                    label,
                    color = AppColors.Gray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun LoadingBox() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 120.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            color = AppColors.Blue,
            modifier = Modifier.clearAndSetSemantics { contentDescription = "날씨를 불러오는 중" }
        )
    }
}

@Composable
fun MessageBox(title: String, desc: String, action: String? = null, onAction: () -> Unit = {}) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 96.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Art(R.drawable.ic_weather_cloud, 96.dp)
        Spacer(Modifier.height(12.dp))
        SectionTitle(title)
        Spacer(Modifier.height(6.dp))
        Text(desc, color = AppColors.Gray, fontSize = 15.sp, lineHeight = 22.sp, textAlign = TextAlign.Center)
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            Button(onClick = onAction, modifier = Modifier.height(48.dp)) {
                Text(action, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
