package com.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.project.R
import com.example.project.data.LocationData
import com.example.project.data.LocationHelper
import com.example.project.ui.theme.AppColors
import kotlinx.coroutines.delay

@Composable
fun LocationSearchDialog(
    onDismiss: () -> Unit,
    onLocationSelected: (LocationData) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var query by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<LocationData>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var favorites by remember { mutableStateOf(LocationHelper.getFavorites(context)) }

    // 자동 검색 (디바운싱)
    LaunchedEffect(query) {
        if (query.isBlank()) {
            searchResults = emptyList()
            return@LaunchedEffect
        }
        delay(400) // 400ms 후 검색 (타이핑 중에는 검색 안 함)
        isSearching = true
        searchResults = LocationHelper.searchLocations(context, query)
        isSearching = false
    }

    val select: (LocationData) -> Unit = {
        onLocationSelected(it)
        onDismiss()
    }
    val toggleFavorite: (LocationData) -> Unit = {
        if (LocationHelper.isFavorite(context, it.addressName)) {
            LocationHelper.removeFavorite(context, it.addressName)
        } else {
            LocationHelper.addFavorite(context, it)
        }
        favorites = LocationHelper.getFavorites(context)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            Modifier
                .fillMaxWidth(0.92f)
                .heightIn(min = 400.dp, max = 560.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(AppColors.Background)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SectionTitle("위치 검색", Modifier.weight(1f))
                IconButton(onClick = onDismiss) { LineIcon(R.drawable.ic_ui_close, "닫기") }
            }

            TextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                placeholder = { Text("예: 부산, 강남구", fontSize = 16.sp) },
                leadingIcon = { LineIcon(R.drawable.ic_ui_search, null, tint = AppColors.Gray) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            LineIcon(R.drawable.ic_ui_close, "지우기", size = 18.dp, tint = AppColors.Gray)
                        }
                    }
                },
                singleLine = true,
                textStyle = TextStyle(fontSize = 16.sp, color = AppColors.Ink),
                shape = RoundedCornerShape(16.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = AppColors.Panel,
                    unfocusedContainerColor = AppColors.Panel,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedPlaceholderColor = AppColors.Gray,
                    unfocusedPlaceholderColor = AppColors.Gray,
                    cursorColor = AppColors.Blue
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                    }
                )
            )

            Spacer(Modifier.height(12.dp))

            Box(Modifier.weight(1f)) {
                when {
                    query.isBlank() && favorites.isEmpty() ->
                        Hint("즐겨찾는 지역이 없어요", "검색 결과에서 별을 누르면 여기에 모여요")
                    query.isBlank() ->
                        LocationList("즐겨찾기 ${favorites.size}/10", favorites, favorites, select, toggleFavorite)
                    isSearching ->
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = AppColors.Blue)
                        }
                    searchResults.isEmpty() ->
                        Hint("검색 결과가 없어요", "다른 이름으로 검색해보세요")
                    else ->
                        LocationList(null, searchResults, favorites, select, toggleFavorite)
                }
            }
        }
    }
}

@Composable
private fun Hint(title: String, desc: String) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = AppColors.Ink, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(6.dp))
        Text(desc, color = AppColors.Gray, fontSize = 14.sp)
    }
}

@Composable
private fun LocationList(
    title: String?,
    locations: List<LocationData>,
    favorites: List<LocationData>,
    onSelect: (LocationData) -> Unit,
    onToggleFavorite: (LocationData) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 12.dp)) {
        if (title != null) item {
            Text(
                title,
                color = AppColors.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
            )
        }
        itemsIndexed(locations) { _, item ->
            val isFavorite = favorites.any { it.addressName == item.addressName }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(onClickLabel = "이 지역 날씨 보기") { onSelect(item) }
                    .padding(start = 24.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    item.addressName,
                    color = AppColors.Ink,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onToggleFavorite(item) }) {
                    Icon(
                        if (isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                        if (isFavorite) "즐겨찾기에서 빼기" else "즐겨찾기에 넣기",
                        tint = if (isFavorite) AppColors.Sun else AppColors.Gray
                    )
                }
            }
        }
    }
}
