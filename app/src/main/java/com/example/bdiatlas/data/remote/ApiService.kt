package com.example.bdiatlas.data.remote

import retrofit2.http.*
import com.example.bdiatlas.data.remote.dto.*

interface ApiService {

    @GET("api/v1/auth/provinces/")
    suspend fun getProvinces(): ProvincesResponse

    @GET("api/v1/auth/communes/")
    suspend fun getCommunesByProvince(@Query("province_id") provinceId: Int): CommunesResponse

    @POST("api/v1/auth/provinces/")
    suspend fun createProvince(@Body body: ProvinceCreateBody): ProvinceDto

    @POST("api/v1/auth/communes/")
    suspend fun createCommune(@Body body: CommuneCreateBody): CommuneDto

    // Si ton backend les expose (DRF standard) — sinon on ignorera côté appel
    @DELETE("api/v1/auth/provinces/{id}/")
    suspend fun deleteProvince(@Path("id") id: Int)

    @DELETE("api/v1/auth/communes/{id}/")
    suspend fun deleteCommune(@Path("id") id: Int)
}
