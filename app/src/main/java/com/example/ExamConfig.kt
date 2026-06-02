package com.example

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ExamConfig(
    val token: String,
    val schoolName: String,
    val examName: String,
    val examUrl: String,
    val logoUrl: String,
    val isActive: Boolean = true
)
