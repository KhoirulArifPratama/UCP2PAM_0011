package com.example.ternakku.data.remote

import com.example.ternakku.data.remote.dto.DeleteResponse
import com.example.ternakku.data.remote.dto.HewanDetailResponse
import com.example.ternakku.data.remote.dto.HewanListResponse
import com.example.ternakku.data.remote.dto.HewanRequest
import com.example.ternakku.data.remote.dto.LoginRequest
import com.example.ternakku.data.remote.dto.LoginResponse
import com.example.ternakku.data.remote.dto.RegisterRequest
import com.example.ternakku.data.remote.dto.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Endpoint mengikuti repository backend (https://github.com/PascalPPshaa/ternak-be).
 * Login & register tidak memakai token; seluruh endpoint /hewan dilindungi JWT.
 */
interface ApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("api/v1/auth/register")
    suspend fun register(@Body body: RegisterRequest): RegisterResponse

    @GET("api/v1/hewan")
    suspend fun getHewanList(): HewanListResponse

    @GET("api/v1/hewan/{id}")
    suspend fun getHewanById(@Path("id") id: Int): HewanDetailResponse

    @POST("api/v1/hewan")
    suspend fun createHewan(@Body body: HewanRequest): HewanDetailResponse

    @PUT("api/v1/hewan/{id}")
    suspend fun updateHewan(
        @Path("id") id: Int,
        @Body body: HewanRequest
    ): HewanDetailResponse

    @DELETE("api/v1/hewan/{id}")
    suspend fun deleteHewan(@Path("id") id: Int): DeleteResponse
}
