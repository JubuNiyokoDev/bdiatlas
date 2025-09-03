package com.example.bdiatlas.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CommuneCreateBody(
    val name: String,
    @Json(name = "province_id") val provinceId: Int
)
