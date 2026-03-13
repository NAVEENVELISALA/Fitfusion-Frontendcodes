package com.simats.fitfusion.network

import com.google.gson.annotations.SerializedName

data class WeeklyActivityResponse(
    val steps: Int,

    @SerializedName("water")
    val waterMl: Int,

    val calories: Int,
    val date: String
)