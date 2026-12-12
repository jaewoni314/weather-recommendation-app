# WearCast: 날씨 기반 코디 추천 앱

> **"오늘 뭐 입지?"** 매일 아침의 고민을 날씨 데이터로 해결합니다.
> 현재 위치의 날씨와 예보를 분석해 **기온, 강수 확률, 일교차, 바람에 맞는 옷차림**을 추천하는 안드로이드 앱입니다.

**2025-2학기 안드로이드 프로그래밍 프로젝트**로 진행했습니다.

<p>
  <img alt="Kotlin 1.9.24" src="https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?logo=kotlin&logoColor=white"/>
  <img alt="Jetpack Compose Material 3" src="https://img.shields.io/badge/Jetpack%20Compose-Material3-4285F4?logo=jetpackcompose&logoColor=white"/>
  <img alt="minSdk 24" src="https://img.shields.io/badge/Android-minSdk%2024-3DDC84?logo=android&logoColor=white"/>
  <img alt="OpenWeatherMap API" src="https://img.shields.io/badge/API-OpenWeatherMap-EB6E4B"/>
</p>

## 시연 영상

<p align="center">
  <a href="docs/demo/wearcast-demo.mp4"><img alt="WearCast 시연 영상" src="docs/demo/wearcast-demo.gif" width="300"/></a>
</p>

<p align="center"><a href="docs/demo/wearcast-demo.mp4">원본 영상 보기 (MP4, 41초)</a></p>

오늘 화면 → 시간별 예보 → 주간 예보에서 요일별 코디 펼치기 → 알림 설정 → 부산 검색과 즐겨찾기 → 홈 화면 위젯 순서입니다. 위 GIF는 1.4배속입니다.

> 시연 영상과 아래 스크린샷은 모든 상황을 한 번에 보여주기 위해 **예시 날씨 데이터**로 촬영했습니다. 실제 앱은 OpenWeatherMap의 날씨를 사용합니다.

## 목차

1. [프로젝트 정보](#프로젝트-정보)
2. [주요 기능](#주요-기능)
3. [화면 소개](#화면-소개)
4. [디자인](#디자인)
5. [코디 추천 로직](#코디-추천-로직)
6. [기술 스택](#기술-스택)
7. [아키텍처와 프로젝트 구조](#아키텍처와-프로젝트-구조)
8. [실행 방법](#실행-방법)
9. [알려진 제한과 개선 계획](#알려진-제한과-개선-계획)

## 프로젝트 정보

| 항목 | 내용 |
| --- | --- |
| 과목 | 안드로이드 프로그래밍 |
| 학기 | 2025-2학기 |
| 주제 | 날씨 데이터를 이용한 옷차림 추천 |
| 플랫폼 | Android 7.0 (API 24) 이상 |

## 주요 기능

| 기능 | 설명 |
| --- | --- |
| **현재 위치 날씨** | GPS로 위치를 받아 `서울특별시 동작구`처럼 구 단위 주소와 함께 표시 |
| **오늘의 코디** | 기온에 맞는 아우터, 상의, 하의, 신발 한 벌을 그림으로 추천 |
| **하루 기온 곡선** | 지금부터 약 15시간의 기온 변화를 곡선 하나로 표시 |
| **챙길 것 안내** | 비, 일교차, 한파, 더위, 강한 바람에 맞춰 우산이나 겉옷 등을 안내 |
| **시간별 예보** | 3시간 간격 24시간 예보, 어울리는 색과 스타일, 상황별 옷차림 |
| **주간 예보** | 5일 예보와 기온 범위 막대, 날짜를 누르면 펼쳐지는 요일별 코디 |
| **위치 검색과 즐겨찾기** | 도시나 구 이름으로 검색하고 최대 10곳까지 저장 |
| **설정** | 알림 시간과 종류, 온도 단위 선택을 기기에 저장 |
| **홈 화면 위젯** | 앱을 열지 않고 날씨와 옷차림 확인, 크기에 따라 두 가지 배치 |

## 화면 소개

### 1. 오늘

<p>
  <img alt="오늘 화면의 날씨, 기온 곡선, 추천 코디" src="docs/screenshots/main.png" width="260"/>
  &nbsp;&nbsp;
  <img alt="오늘 화면의 챙길 것과 시간대별 옷차림" src="docs/screenshots/main_more.png" width="260"/>
</p>

- **지금 날씨**: 날씨 그림, 현재 기온, 날씨 설명, 체감 온도를 가장 크게 보여줍니다.
- **기온 곡선**: 현재 기온과 이어지는 다섯 번의 3시간 예보를 Compose `Canvas`로 그립니다. 파란 점이 지금입니다.
- **추천 코디**: `많이 추워요, 패딩 입으세요` 같은 한 줄 안내와 옷 네 가지를 보여줍니다.
- **챙기면 좋아요**: 조건에 맞을 때만 나타나는 준비물 목록입니다.
- **시간대별 옷차림**: 아침, 낮, 저녁의 평균 기온과 그에 맞는 옷을 안내합니다.
- **자세한 날씨**: 최고/최저 기온, 강수 확률, 습도, 바람을 확인합니다.

위치 권한이 없거나 날씨를 불러오지 못하면 지역 검색이나 다시 시도 버튼이 나옵니다.

### 2. 시간별 예보

<p>
  <img alt="24시간 예보 목록" src="docs/screenshots/hourly.png" width="260"/>
  &nbsp;&nbsp;
  <img alt="어울리는 색, 상황별 추천, 추천 기준" src="docs/screenshots/hourly_more.png" width="260"/>
</p>

- 3시간마다 날씨, 강수 확률, 기온을 한 줄씩 보여주고 현재 시간대는 파란색 `지금`으로 표시합니다.
- 24시간의 최고, 최저 기온과 일교차를 맨 위에 요약합니다.
- 기온에 어울리는 색 네 가지와 스타일, 출근/데이트/운동 상황별 옷차림을 추천합니다.
- `이렇게 추천해요`에서 앱이 어떤 기준으로 옷을 고르는지 볼 수 있습니다.

### 3. 주간 예보

<p>
  <img alt="5일 예보와 펼쳐진 요일별 코디" src="docs/screenshots/weekly.png" width="260"/>
  &nbsp;&nbsp;
  <img alt="이번 주 요약" src="docs/screenshots/weekly_more.png" width="260"/>
</p>

- 날짜마다 날씨, 30% 이상인 강수 확률, 최저/최고 기온을 표시합니다.
- **기온 범위 막대**는 한 주 전체 기온 중 그날의 위치를 보여줍니다. 파랑은 추운 쪽, 노랑은 더운 쪽입니다.
- **날짜를 누르면** 그날의 한 줄 안내와 옷 네 가지가 펼쳐집니다.
- 주 후반의 기온 변화, 외출하기 좋은 날, 주의할 날, 비 오는 날, 자주 입을 옷을 요약합니다.

> 하루의 최저/최고 기온은 3시간 단위 예보를 날짜별로 묶어 계산하고, 대표 날씨는 정오 예보를 우선 사용합니다.

### 4. 위치 검색과 즐겨찾기

<p>
  <img alt="부산 검색 결과와 즐겨찾기 별" src="docs/screenshots/search.png" width="260"/>
  &nbsp;&nbsp;
  <img alt="부산으로 바뀐 오늘 화면" src="docs/screenshots/search_busan.png" width="260"/>
</p>

- 입력을 멈추면 0.4초 뒤 자동으로 검색합니다. 좌표와 주소는 Android `Geocoder`로 찾습니다.
- 별을 누르면 즐겨찾기에 저장되고, 검색창을 비우면 저장한 지역이 나옵니다.
- 다른 지역을 보는 동안에는 새로고침 버튼이 **현재 위치로 돌아가기** 버튼으로 바뀝니다.

### 5. 설정

<p>
  <img alt="알림 설정" src="docs/screenshots/settings.png" width="260"/>
  &nbsp;&nbsp;
  <img alt="위치, 온도 단위, 앱 정보" src="docs/screenshots/settings_more.png" width="260"/>
</p>

- 코디 알림과 알림 시간, 비 예보/한파/일교차 알림을 고릅니다.
- 현재 위치를 다시 받아오고 온도 단위를 선택합니다.
- 모든 값은 바꾸는 즉시 `SharedPreferences`에 저장됩니다.

설정값을 저장하는 단계까지 구현했습니다. 실제 알림 발송과 화씨 표시는 [개선 계획](#알려진-제한과-개선-계획)에 있습니다.

### 6. 홈 화면 위젯

<p>
  <img alt="2×2 위젯" src="docs/screenshots/widget.png" width="380"/>
  &nbsp;
  <img alt="가로로 넓힌 위젯" src="docs/screenshots/widget_wide.png" width="380"/>
</p>

- 기본 2×2 크기에서는 위치, 날씨, 기온, 옷차림을 보여줍니다.
- 가로로 넓히면 습도, 강수 확률, 바람이 추가됩니다.
- 앱에서 마지막으로 본 지역을 사용하며, 30분 주기로 갱신을 요청합니다. 누르면 앱이 열립니다.

## 디자인

날씨를 먼저 읽고 바로 옷으로 시선이 이어지도록 구성했습니다.

- **색**: 흰 바탕과 옅은 회색 면을 쓰고, 노란색은 해에, 파란색은 현재 시각과 강수 확률 등 눈여겨볼 값에 사용합니다.
- **그림**: 옷과 준비물 20종, 날씨 8종을 같은 스타일의 벡터 이미지로 직접 제작했습니다. 기기마다 모양이 달라지는 이모지는 쓰지 않습니다.
- **정보량**: 첫 화면에는 날씨와 코디만 두고, 자세한 내용은 스크롤하거나 날짜를 눌렀을 때 보여줍니다.
- **접근성**: 아이콘 버튼과 기온 곡선에 화면 낭독용 설명을 넣었습니다.

| 이름 | 값 | 쓰임 |
| --- | --- | --- |
| Ink | `#191F28` | 제목, 본문 |
| Gray | `#5C6672` | 보조 설명 |
| Panel | `#F3F5F7` | 코디 영역, 입력창 |
| Blue | `#1F6FEB` | 현재 시각, 강수 확률, 스위치 |
| Sun | `#FFB822` | 해, 즐겨찾기 |

## 코디 추천 로직

핵심 기준은 **현재 기온 구간**입니다. 여기에 강수 확률, 일교차, 바람을 더해 안내 문구와 준비물을 조정합니다.

### 오늘의 코디

| 기온 | 아우터 | 상의 | 하의 | 신발 |
| --- | --- | --- | --- | --- |
| 5°C 미만 | 롱패딩 | 기모티 | 기모바지 | 방한부츠 |
| 5 ~ 12°C 미만 | 코트 | 니트 | 긴바지 | 운동화 |
| 12 ~ 17°C 미만 | 자켓 | 긴팔 | 청바지 | 스니커즈 |
| 17 ~ 23°C 미만 | 가디건 | 긴팔티 | 면바지 | 스니커즈 |
| 23 ~ 28°C 미만 | 얇은 셔츠 | 반팔 | 면바지 | 운동화 |
| 28°C 이상 | 모자 | 민소매 | 반바지 | 샌들 |

### 챙길 것

| 조건 | 안내 |
| --- | --- |
| 강수 확률 60% 이상 | 우산, 방수 신발 |
| 강수 확률 30 ~ 59% | 접이식 우산 |
| 일교차 10° 이상 | 겉옷 한 벌 더 |
| 기온 5°C 미만 | 장갑, 목도리 |
| 기온 28°C 이상 | 자외선 차단제, 모자 |
| 바람 7m/s 이상 | 바람막이 |

시간별 화면과 위젯의 한 줄 추천은 [`CodiRecommender`](app/src/main/java/com/example/project/util/CodiRecommender.kt)가 만들고, 화면별 세부 추천은 각 화면 파일의 함수가 담당합니다.

## 기술 스택

| 분류 | 사용 기술 |
| --- | --- |
| 언어 | Kotlin 1.9.24 |
| UI | Jetpack Compose, Material 3, Navigation Compose, Compose `Canvas` |
| 구조 | MVVM (`AndroidViewModel` + `StateFlow`) |
| 비동기 | Kotlin Coroutines |
| 네트워크 | Retrofit 2, Gson Converter, OkHttp Logging Interceptor |
| 위치 | Google Play Services Fused Location, Android `Geocoder` |
| 저장 | SharedPreferences (설정, 즐겨찾기, 마지막 위치) |
| 위젯 | `AppWidgetProvider` + `RemoteViews` |
| API | [OpenWeatherMap](https://openweathermap.org/api) Current Weather, 5 Day / 3 Hour Forecast |
| 빌드 | AGP 8.5.0, Gradle 8.7, compileSdk 34, minSdk 24 |

## 아키텍처와 프로젝트 구조

```
MainActivity (Compose + Navigation)
   └─ AppRoot ── 하단 메뉴: 오늘 / 시간별 / 주간 / 설정
         │
         ▼  state: StateFlow<WeatherUiState>
   WeatherViewModel
         │  loadWeather()            현재 위치
         │  loadWeatherForLocation() 검색한 위치
         ▼
   WeatherRepository ──► WeatherApi (Retrofit) ──► OpenWeatherMap
   LocationHelper    ──► FusedLocationProvider / Geocoder / SharedPreferences
```

```
app/src/main
├── java/com/example/project
│   ├── MainActivity.kt            # 진입점, 위치 권한 요청, 하단 메뉴
│   ├── WeatherViewModel.kt        # 화면 상태, 시간별/주간 예보 가공
│   ├── WeatherWidgetProvider.kt   # 홈 화면 위젯
│   ├── LocationSearchDialog.kt    # 위치 검색과 즐겨찾기
│   ├── SettingsManager.kt         # 설정 저장
│   ├── data/
│   │   ├── WeatherApi.kt          # Retrofit API 정의
│   │   ├── WeatherModels.kt       # 응답 데이터 클래스
│   │   ├── WeatherRepository.kt   # API 호출과 Result 래핑
│   │   └── LocationHelper.kt      # GPS, 주소 변환, 검색, 즐겨찾기
│   ├── ui/
│   │   ├── Components.kt          # 기온 곡선, 코디 줄 등 공통 화면 요소
│   │   ├── MainScreen.kt          # 오늘
│   │   ├── HourlyScreen.kt        # 시간별 예보
│   │   ├── WeeklyScreen.kt        # 주간 예보와 요일별 코디
│   │   ├── SettingsScreen.kt      # 설정
│   │   └── theme/Theme.kt         # 앱 색상과 Material 3 테마
│   └── util/CodiRecommender.kt    # 기온과 강수 기반 한 줄 추천
└── res
    ├── drawable/ic_wear_*.xml     # 옷과 준비물 그림
    ├── drawable/ic_weather_*.xml  # 날씨 그림
    ├── drawable/ic_ui_*.xml       # 메뉴와 버튼 아이콘
    └── layout/widget_*.xml        # 위젯 배치 2종
```

## 실행 방법

### 1. 준비

- Android Studio Koala 이상 권장
- JDK 17 ~ 21
- Android 7.0 (API 24) 이상 기기 또는 Google Play가 포함된 에뮬레이터

### 2. 프로젝트 받기

```bash
git clone https://github.com/jaewoni314/weather-recommendation-app.git
cd weather-recommendation-app
```

### 3. OpenWeatherMap API 키 설정

[OpenWeatherMap](https://home.openweathermap.org/api_keys)에서 무료 API 키를 발급받아 프로젝트 루트의 `local.properties`에 추가합니다.

```properties
OPENWEATHER_API_KEY=발급받은_API_키
```

이 값은 빌드할 때 `BuildConfig.OPENWEATHER_API_KEY`로 들어갑니다. `local.properties`는 `.gitignore`에 포함되어 저장소에 올라가지 않습니다.

### 4. 설치

```bash
./gradlew installDebug
```

또는 Android Studio에서 프로젝트를 열고 Run을 누릅니다.

### 5. 위치 권한

처음 실행하면 위치 권한을 요청합니다. 허용하면 현재 위치의 날씨를 바로 불러오고, 거부해도 지역 검색으로 사용할 수 있습니다.

### 문제 해결

| 증상 | 확인할 것 |
| --- | --- |
| 날씨를 불러오지 못함 (HTTP 401) | `local.properties`의 API 키. 새로 발급한 키는 활성화까지 시간이 걸릴 수 있습니다. |
| 에뮬레이터에서 위치를 못 찾음 | Extended Controls의 Location에서 좌표를 지정하거나 `adb emu geo fix 126.95 37.51` 실행 |
| 위젯에 `앱 먼저 실행`이 나옴 | 앱을 한 번 열어 위치를 저장한 뒤 위젯을 다시 추가 |

## 알려진 제한과 개선 계획

- [ ] 설정한 시간에 실제 코디 알림 보내기 (WorkManager 또는 AlarmManager)
- [ ] 화씨(°F) 선택을 모든 화면의 기온에 반영
- [ ] 추위나 더위를 많이 타는 사용자에 맞춘 추천 보정
- [ ] 어두운 테마 지원

## 데이터 출처

날씨 데이터: [OpenWeatherMap](https://openweathermap.org/)
