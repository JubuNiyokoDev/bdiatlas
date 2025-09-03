package com.example.bdiatlas.data.remote.dto

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ProvinceCreateBody(
    val name: String
)
