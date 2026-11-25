# 👕 WearCast — 날씨 기반 코디 추천 앱

> **"오늘 뭐 입지?"** 매일 아침의 고민을 날씨 데이터로 해결합니다.
> 현재 위치의 실시간 날씨와 예보를 분석해 **기온·강수 확률·일교차에 맞는 옷차림**을 추천하는 안드로이드 앱입니다.

<p align="center">
  <img src="docs/screenshots/main.png" width="200"/>
  <img src="docs/screenshots/hourly.png" width="200"/>
  <img src="docs/screenshots/weekly.png" width="200"/>
  <img src="docs/screenshots/settings.png" width="200"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white"/>
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material3-4285F4?logo=jetpackcompose&logoColor=white"/>
  <img src="https://img.shields.io/badge/Android-minSdk%2024-3DDC84?logo=android&logoColor=white"/>
  <img src="https://img.shields.io/badge/API-OpenWeatherMap-EB6E4B"/>
</p>

---

## 📌 목차

1. [주요 기능](#-주요-기능)
2. [화면 소개](#-화면-소개)
3. [코디 추천 로직](#-코디-추천-로직)
4. [기술 스택](#-기술-스택)
5. [아키텍처 & 프로젝트 구조](#-아키텍처--프로젝트-구조)
6. [실행 방법](#-실행-방법)

---

## ✨ 주요 기능

| 기능 | 설명 |
| --- | --- |
| 📍 **현재 위치 날씨** | GPS(Fused Location)로 위치를 받아 `서울특별시 동작구`처럼 구 단위 주소로 표시 |
| 🔍 **위치 검색 & 즐겨찾기** | 도시·구 이름으로 다른 지역을 검색하고, 자주 보는 지역은 최대 10개까지 즐겨찾기 |
| 👕 **오늘의 추천 코디** | 기온·체감온도·강수 확률·일교차를 조합해 상의/아우터/하의/신발 한 세트를 추천 |
| ⏰ **시간별 예보** | 앞으로 24시간 기온 변화 그래프, 3시간 단위 예보, 시간대별 체감 가이드 |
| 📅 **주간 예보** | 5일간의 최고/최저 기온 막대, 주간 요약(평균 기온·비 오는 날), 요일별 추천 코디 |
| 🎨 **스타일 가이드** | 기온에 맞는 추천 컬러 팔레트, 스타일 태그, 상황별(출근·데이트·운동) 추천 |
| ⚙️ **맞춤 설정** | 코디 알림 시간, 비 예보/한파/일교차 알림 ON·OFF, 온도 단위(°C/°F) 저장 |
| 🧩 **홈 화면 위젯** | 앱을 열지 않아도 현재 기온과 한 줄 코디 팁을 확인 (2×2 / 3×2 크기 대응) |

---

## 📱 화면 소개

### 1. 메인 화면 — 오늘의 날씨 & 추천 코디

<p>
  <img src="docs/screenshots/main.png" width="260"/>
  &nbsp;&nbsp;
  <img src="docs/screenshots/main_codi.png" width="260"/>
</p>

앱을 열면 가장 먼저 보이는 화면입니다.

- **상단 헤더**: 현재 위치(구 단위)와 시간대별 인사말(`좋은 아침이에요 ☀️` / `좋은 오후예요` / `좋은 저녁이에요`)을 보여주고, 오른쪽에 **위치 검색**·**새로고침** 버튼이 있습니다.
- **현재 날씨**: 날씨 아이콘, 현재 기온, 날씨 설명(맑음·흐림 등), 앞으로 24시간 기준 **최고/최저 기온**과 **체감 온도**를 크게 표시합니다.
- **미니 시간별 예보**: 3시간 간격으로 다음 6개 시간대의 날씨를 한 줄로 요약합니다.
- **상세 카드**: 습도, 강수 확률, 풍속, 체감 온도를 4개의 카드로 보여줍니다.
- **TODAY'S LOOK 카드** (오른쪽 화면)
  - `많이 추워요, 패딩 입으세요`처럼 체감 온도·일교차를 반영한 **한 줄 헤드라인**
  - **지금 추천하는 한 세트**: TOP / OUTER / BOTTOM / SHOES 네 가지 아이템
  - **시간대별 체감 가이드**: 아침·낮·저녁의 평균 기온과 그 시간에 맞는 옷차림
  - **오늘 챙기면 좋아요**: 우산, 장갑/목도리, 자외선 차단제처럼 날씨에 따라 꼭 챙길 물건

### 2. 위치 검색 & 즐겨찾기

<p>
  <img src="docs/screenshots/search.png" width="220"/>
  &nbsp;
  <img src="docs/screenshots/search_result.png" width="220"/>
  &nbsp;
  <img src="docs/screenshots/search_busan.png" width="220"/>
</p>

- 메인 화면의 🔍 버튼을 누르면 **위치 검색 다이얼로그**가 열립니다.
- `서울`, `부산`, `강남구`처럼 도시나 구/군 이름으로 검색하면 Android `Geocoder`로 좌표를 찾아 결과를 보여줍니다.
- 결과 옆의 ☆을 누르면 **즐겨찾기**에 저장되고(최대 10개), 다음에 다이얼로그를 열 때 바로 선택할 수 있습니다.
- 결과를 탭하면 해당 지역의 날씨와 코디로 화면 전체가 바뀝니다. 이때 새로고침 버튼이 **📍 현재 위치로 돌아가기** 버튼으로 바뀝니다 (세 번째 화면, 부산광역시).

### 3. 시간별 예보

<p>
  <img src="docs/screenshots/hourly.png" width="200"/>
  <img src="docs/screenshots/hourly_criteria.png" width="200"/>
  <img src="docs/screenshots/hourly_codi.png" width="200"/>
  <img src="docs/screenshots/hourly_checklist.png" width="200"/>
</p>

앞으로 24시간 동안의 날씨 흐름과 그에 맞는 코디를 자세히 보여줍니다.

- **기온 변화 그래프**: Compose `Canvas`로 직접 그린 꺾은선 그래프로 3시간 간격 기온 변화를 보여주고, 아래에 **최고·최저·일교차**를 요약합니다.
- **시간대별 상세**: 가로 스크롤 카드로 시간별 날씨 아이콘·기온·강수 확률을 표시하며, 현재 시간대는 `NOW` 배지로 강조됩니다.
- **추천 기준**: 앱이 어떤 조건으로 코디를 고르는지 보여줍니다.
  - `기온 < 10°C` → 코트/패딩 추천
  - `강수확률 > 50%` → 우산 챙기기 알림
  - `풍속 > 5m/s` → 방풍 자켓 추천
- **오늘의 추천 코디 (OUTFIT GUIDE)**
  - **추천 아이템**: 기온 구간별 4가지 아이템 (예: 패딩·목도리·기모바지·장갑)
  - **스타일링 팁**과 **추천 컬러** 팔레트 (추운 날은 차콜·버건디·브라운, 더운 날은 화이트·민트·스카이블루)
  - **어울리는 스타일** 해시태그 (`#모던` `#클래식` `#따뜻한` 등)
  - **상황별 추천**: 출근/회사, 데이트/카페, 운동/활동에 맞는 옷차림
  - **오늘 꼭 챙기세요** 체크리스트

### 4. 주간 예보

<p>
  <img src="docs/screenshots/weekly.png" width="260"/>
  &nbsp;&nbsp;
  <img src="docs/screenshots/weekly_codi.png" width="260"/>
</p>

5일 예보를 날짜별로 묶어 한 주의 옷차림을 미리 계획할 수 있습니다.

- **이번 주 요약**: 주간 최고·최저·평균 기온과 **비 오는 날 수**를 한눈에 보여줍니다.
- **일별 상세**: 요일마다 날씨 아이콘, 최저/최고 기온, 그리고 **기온 범위 막대**(기온에 따라 파랑 → 초록 → 주황으로 색이 변하는 그라디언트)를 표시합니다. 오른쪽 아래에는 그날의 대표 아우터(코트, 두꺼운 패딩 등)가 붙습니다.
- **요일별 추천 코디 (WEEKLY OUTFIT)**: 날마다 `추워요, 따뜻하게 입으세요` 같은 한 줄 설명과 상의·아우터·하의·소품 4가지 아이템을 추천합니다.
- 이 밖에 주 후반 기온 추세(`주 후반으로 갈수록 따뜻해져요 +3°`), 외출하기 좋은 날/주의할 날 등 **주간 인사이트**도 함께 제공합니다.

> 하루의 최저/최고 기온은 OpenWeatherMap 5일 예보(3시간 단위)를 날짜별로 그룹화해 **실제 그날의 최솟값·최댓값**으로 계산하고, 대표 날씨는 정오(12시) 예보를 사용합니다.

### 5. 설정

<p>
  <img src="docs/screenshots/settings.png" width="260"/>
  &nbsp;&nbsp;
  <img src="docs/screenshots/settings_more.png" width="260"/>
</p>

- **코디 미리 알림**: 날씨에 맞는 옷차림 알림을 켜고 끕니다.
- **알림 시간**: 시간 선택기로 직접 고르거나, `아침 7시` / `저녁 9시` / `밤 10시` 빠른 설정 칩으로 바로 지정합니다.
- **특별 알림**: 비 예보 알림(강수 확률이 높을 때), 한파 알림(기온 5°C 미만), 일교차 알림(10°C 이상)을 각각 설정합니다.
- **위치 정보**: 현재 감지된 위치를 보여주고, `현재 위치로 업데이트` 버튼으로 GPS 위치를 다시 받아옵니다.
- **온도 단위**: 섭씨(°C) / 화씨(°F) 선택
- **앱 정보**: 앱 이름, 버전, 데이터 출처(OpenWeatherMap)

모든 설정은 `SharedPreferences`에 **변경 즉시 자동 저장**됩니다.

### 6. 홈 화면 위젯

- 앱 위젯(`WeatherWidgetProvider`)으로 홈 화면에서 **현재 위치·날씨 아이콘·기온·최고/최저 기온·한 줄 코디 팁**을 볼 수 있습니다.
- 위젯 크기에 따라 레이아웃이 바뀌며, **3×2 크기**에서는 습도·강수 확률·풍속까지 추가로 표시합니다.
- 30분마다 자동으로 갱신되고, 위젯을 누르면 앱이 열립니다.

---

## 🧠 코디 추천 로직

추천은 `CodiRecommender`와 각 화면의 규칙 기반 함수들이 담당합니다. 핵심 기준은 **기온 구간**이며, 여기에 강수 확률·풍속·일교차를 더해 아이템과 메시지를 조정합니다.

| 기온 | 기본 추천 |
| --- | --- |
| 5°C 미만 | 두꺼운 패딩, 목도리 |
| 5 ~ 10°C | 코트, 패딩 |
| 10 ~ 17°C | 가벼운 자켓, 가디건 |
| 17 ~ 23°C | 긴팔 셔츠, 얇은 니트 |
| 23 ~ 28°C | 반팔, 얇은 셔츠 |
| 28°C 이상 | 민소매, 반팔, 반바지 |

| 추가 조건 | 반영 방식 |
| --- | --- |
| 강수 확률 > 50% | `우산 챙기기!` 문구 추가, 소품을 우산·방수 신발로 교체 |
| 풍속 > 5m/s | 방풍 자켓 추천 |
| 일교차 ≥ 10°C | 레이어드(겹쳐 입기)와 겉옷 챙기기 안내 |
| 체감 온도 | 헤드라인과 시간대별 가이드는 실제 기온 대신 체감 온도 기준 |

```kotlin
object CodiRecommender {
    fun recommend(temp: Double, rainProb: Int): String {
        val base = when {
            temp < 5  -> "두꺼운 패딩, 목도리"
            temp < 10 -> "코트, 패딩"
            temp < 17 -> "가벼운 자켓, 가디건"
            temp < 23 -> "긴팔 셔츠, 얇은 니트"
            temp < 28 -> "반팔, 얇은 셔츠"
            else      -> "민소매, 반팔, 반바지"
        }
        val umbrella = if (rainProb > 50) " 우산 챙기기!" else ""
        return "$base$umbrella"
    }
}
```

---

## 🛠 기술 스택

| 분류 | 사용 기술 |
| --- | --- |
| Language | Kotlin 1.9.24 |
| UI | Jetpack Compose, Material 3, Navigation Compose, Compose `Canvas` (그래프 직접 구현) |
| Architecture | MVVM (`AndroidViewModel` + `StateFlow`) |
| Async | Kotlin Coroutines |
| Network | Retrofit 2, Gson Converter, OkHttp Logging Interceptor |
| Location | Google Play Services Fused Location, Android `Geocoder` |
| Storage | SharedPreferences (설정, 즐겨찾기, 마지막 위치 캐시) |
| Widget | `AppWidgetProvider` + `RemoteViews` |
| API | [OpenWeatherMap](https://openweathermap.org/api) — Current Weather, 5 Day / 3 Hour Forecast |
| Build | AGP 8.5.0, Gradle 8.7, JDK 17+ / compileSdk 34, minSdk 24 |

---

## 🏗 아키텍처 & 프로젝트 구조

```
MainActivity (Compose + Navigation)
   └─ AppRoot ── BottomNavigation: 메인 / 시간별 / 주간 / 설정
         │
         ▼  state: StateFlow<WeatherUiState>
   WeatherViewModel
         │  loadWeather()            ← GPS 현재 위치
         │  loadWeatherForLocation() ← 검색한 위치
         ▼
   WeatherRepository ──► WeatherApi (Retrofit) ──► OpenWeatherMap
   LocationHelper    ──► FusedLocationProvider / Geocoder / SharedPreferences
```

```
app/src/main/java/com/example/project
├── MainActivity.kt            # 진입점, 위치 권한 요청, 하단 네비게이션
├── WeatherViewModel.kt        # UI 상태 관리, 시간별·주간 예보 가공
├── WeatherWidgetProvider.kt   # 홈 화면 위젯
├── LocationSearchDialog.kt    # 위치 검색 + 즐겨찾기 다이얼로그
├── SettingsManager.kt         # 알림·단위 설정 저장 (SharedPreferences)
├── data/
│   ├── WeatherApi.kt          # Retrofit API 정의
│   ├── WeatherModels.kt       # 응답 데이터 클래스
│   ├── WeatherRepository.kt   # API 호출 + Result 래핑
│   └── LocationHelper.kt      # GPS, 역지오코딩, 검색, 즐겨찾기, 위치 캐시
├── ui/
│   ├── MainScreen.kt          # 메인 (현재 날씨 + TODAY'S LOOK)
│   ├── HourlyScreen.kt        # 시간별 예보 + 기온 그래프 + 코디 가이드
│   ├── WeeklyScreen.kt        # 주간 예보 + 인사이트 + 요일별 코디
│   ├── SettingsScreen.kt      # 설정
│   └── theme/Theme.kt         # 공통 색상
└── util/
    └── CodiRecommender.kt     # 기온·강수 기반 코디 추천
```

---

## 🚀 실행 방법

### 1. 요구 사항
- Android Studio (Koala 이상 권장)
- JDK 17 ~ 21
- Android 7.0 (API 24) 이상 기기 또는 에뮬레이터

### 2. OpenWeatherMap API 키 설정
[OpenWeatherMap](https://home.openweathermap.org/api_keys)에서 무료 API 키를 발급받은 뒤,
프로젝트 루트의 `local.properties`에 아래 한 줄을 추가합니다.

```properties
OPENWEATHER_API_KEY=발급받은_API_키
```

빌드할 때 이 값이 `BuildConfig.OPENWEATHER_API_KEY`로 주입되어 `WeatherApi`에서 사용됩니다.
`local.properties`는 `.gitignore`에 포함되어 있어 **API 키가 GitHub에 올라가지 않습니다.**

### 3. 빌드 & 실행
```bash
git clone https://github.com/jaewoni314/weather-recommendation-app.git
cd weather-recommendation-app
./gradlew installDebug
```
또는 Android Studio에서 프로젝트를 열고 ▶ Run을 누르면 됩니다.

### 4. 권한
처음 실행하면 **위치 권한**을 요청합니다. 허용하면 현재 위치의 날씨를 자동으로 불러오고,
거부하더라도 🔍 위치 검색으로 원하는 지역의 날씨를 볼 수 있습니다.

> 에뮬레이터에서는 Extended Controls → Location에서 좌표를 지정하거나
> `adb emu geo fix <경도> <위도>` 명령으로 위치를 설정할 수 있습니다.

---

## 🔭 향후 개선 사항

- [ ] 설정한 시간에 실제 코디 푸시 알림 발송 (WorkManager / AlarmManager)
- [ ] 온도 단위(°F) 설정을 전체 화면에 반영
- [ ] 사용자 성향(추위를 많이 탐/더위를 많이 탐)에 따른 추천 보정

---

## 📄 데이터 출처

날씨 데이터: [OpenWeatherMap](https://openweathermap.org/)
