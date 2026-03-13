package com.simats.fitfusion.network

import com.google.gson.annotations.SerializedName

data class TodayActivityResponse(

    val steps: Int,

    @SerializedName("water_ml")
    val waterMl: Int,

    val calories: Int
)