package com.example.project.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.project.data.LocationData
import com.example.project.data.LocationHelper
import com.example.project.ui.theme.AppColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val AccentBlue = Color(0xFF3B82F6)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSearchDialog(
    onDismiss: () -> Unit,
    onLocationSelected: (LocationData) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            Modifier
                .fillMaxWidth(0.95f)
                .heightIn(min = 400.dp, max = 600.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
        ) {
            Column(Modifier.fillMaxSize()) {
                // 헤더
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "위치 검색",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = AppColors.TextDark
                    )
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, "닫기", tint = AppColors.TextGray)
                    }
                }

                // 검색창
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    placeholder = { Text("도시, 구/군 검색 (예: 서울, 부산, 강남구)") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, null, tint = AccentBlue)
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Default.Close, "지우기", tint = AppColors.TextGray)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentBlue,
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSearch = {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                        }
                    )
                )

                Spacer(Modifier.height(16.dp))

                // 본문: 검색 결과 또는 즐겨찾기
                Box(Modifier.weight(1f)) {
                    when {
                        query.isBlank() -> {
                            // 즐겨찾기 표시
                            FavoritesList(
                                favorites = favorites,
                                onSelect = {
                                    onLocationSelected(it)
                                    onDismiss()
                                },
                                onRemove = { item ->
                                    LocationHelper.removeFavorite(context, item.addressName)
                                    favorites = LocationHelper.getFavorites(context)
                                }
                            )
                        }
                        isSearching -> {
                            Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = AccentBlue)
                            }
                        }
                        searchResults.isEmpty() -> {
                            Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("🔍", fontSize = 40.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "검색 결과가 없습니다",
                                        color = AppColors.TextGray,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "다른 검색어를 입력해보세요",
                                        color = AppColors.TextLight,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                        else -> {
                            SearchResultsList(
                                results = searchResults,
                                favorites = favorites,
                                onSelect = {
                                    onLocationSelected(it)
                                    onDismiss()
                                },
                                onToggleFavorite = { item ->
                                    if (LocationHelper.isFavorite(context, item.addressName)) {
                                        LocationHelper.removeFavorite(context, item.addressName)
                                    } else {
                                        LocationHelper.addFavorite(context, item)
                                    }
                                    favorites = LocationHelper.getFavorites(context)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoritesList(
    favorites: List<LocationData>,
    onSelect: (LocationData) -> Unit,
    onRemove: (LocationData) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Star,
                null,
                tint = Color(0xFFFBBF24),
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "즐겨찾기",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = AppColors.TextDark
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${favorites.size}/10",
                color = AppColors.TextLight,
                fontSize = 11.sp
            )
        }

        if (favorites.isEmpty()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⭐", fontSize = 40.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "저장된 즐겨찾기가 없습니다",
                        color = AppColors.TextGray,
                        fontSize = 14.sp
                    )
                    Text(
                        "검색 결과에서 별표를 눌러 추가하세요",
                        color = AppColors.TextLight,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favorites) { fav ->
                    FavoriteItem(
                        location = fav,
                        onSelect = { onSelect(fav) },
                        onRemove = { onRemove(fav) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteItem(
    location: LocationData,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFEF9E7))
            .clickable { onSelect() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Star,
                null,
                tint = Color(0xFFFBBF24),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                location.addressName,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = AppColors.TextDark
            )
            Text(
                "탭하여 이 위치 날씨 보기",
                color = AppColors.TextGray,
                fontSize = 11.sp
            )
        }
        IconButton(
            onClick = onRemove,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                Icons.Default.Close,
                "삭제",
                tint = AppColors.TextGray,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SearchResultsList(
    results: List<LocationData>,
    favorites: List<LocationData>,
    onSelect: (LocationData) -> Unit,
    onToggleFavorite: (LocationData) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(results) { item ->
            val isFav = favorites.any { it.addressName == item.addressName }
            SearchResultItem(
                location = item,
                isFavorite = isFav,
                onSelect = { onSelect(item) },
                onToggleFavorite = { onToggleFavorite(item) }
            )
        }
    }
}

@Composable
private fun SearchResultItem(
    location: LocationData,
    isFavorite: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF8FAFC))
            .clickable { onSelect() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(AccentBlue.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.LocationOn,
                null,
                tint = AccentBlue,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                location.addressName,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = AppColors.TextDark
            )
            Text(
                "탭하여 날씨 보기",
                color = AppColors.TextGray,
                fontSize = 11.sp
            )
        }
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                if (isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                "즐겨찾기",
                tint = if (isFavorite) Color(0xFFFBBF24) else AppColors.TextGray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}