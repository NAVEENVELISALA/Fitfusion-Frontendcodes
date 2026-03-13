package com.simats.fitfusion.network

import com.google.gson.annotations.SerializedName

data class ActivityRequest(

    @SerializedName("user_id")
    val userId: Int,

    val steps: Int,

    @SerializedName("water_ml")
    val waterMl: Int,

    val calories: Int,

    val date: String

)