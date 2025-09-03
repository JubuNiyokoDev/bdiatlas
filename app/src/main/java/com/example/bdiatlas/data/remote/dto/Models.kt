package com.example.bdiatlas.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ProvinceDto(
    val id: Int,
    val name: String
)

@JsonClass(generateAdapter = true)
data class CommuneDto(
    val id: Int,
    val name: String,
    val province: ProvinceDto?,
    @Json(name = "province__name") val provinceName: String? = null
)


@JsonClass(generateAdapter = true)
data class ProvincesResponse(
    val provinces: List<ProvinceDto>
)

@JsonClass(generateAdapter = true)
data class CommunesResponse(
    val communes: List<CommuneDto>
)