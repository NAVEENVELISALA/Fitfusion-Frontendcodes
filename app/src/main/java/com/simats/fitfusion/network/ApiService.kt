package com.simats.fitfusion.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    // -------------------------
    // AUTH APIs
    // -------------------------

    @POST("api/auth/signup")
    suspend fun signup(
        @Body req: SignupRequest
    ): Response<AuthResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body req: LoginRequest
    ): Response<AuthResponse>

    @POST("forgot-password")
    suspend fun forgotPassword(
        @Body req: Map<String, String>
    ): Response<AuthResponse>

    @POST("verify-otp")
    suspend fun verifyOtp(
        @Body req: Map<String, String>
    ): Response<AuthResponse>

    @POST("reset-password")
    suspend fun resetPassword(
        @Body req: Map<String, String>
    ): Response<AuthResponse>


    // -------------------------
    // PROFILE APIs
    // -------------------------

    @POST("update_profile/{user_id}")
    suspend fun updateProfile(
        @Path("user_id") userId: Int,
        @Body req: Map<String, String>
    ): Response<ApiMessageResponse>


    // -------------------------
    // DAILY ACTIVITY APIs
    // -------------------------

    // Save steps / water / calories
    @POST("save_activity")
    suspend fun saveActivity(
        @Body request: ActivityRequest
    ): Response<ApiMessageResponse>


    // Get today's activity when app opens
    @GET("get_today_activity/{user_id}")
    suspend fun getTodayActivity(
        @Path("user_id") userId: Int
    ): Response<TodayActivityResponse>


    // Weekly progress for charts
    @GET("weekly_progress/{user_id}")
    suspend fun getWeeklyProgress(
        @Path("user_id") userId: Int
    ): Response<List<WeeklyActivityResponse>>

}
