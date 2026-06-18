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
