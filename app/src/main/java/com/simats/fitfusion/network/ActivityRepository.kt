package com.simats.fitfusion.network

import com.simats.fitfusion.AppState
import com.simats.fitfusion.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate

object ActivityRepository {

    fun saveActivity() {

        if (SessionManager.userId <= 0) {
            return
        }

        // Do not send empty data
        if (
            AppState.stepsToday.intValue == 0 &&
            AppState.waterMl.intValue == 0 &&
            AppState.caloriesKcal.intValue == 0
        ) {
            return
        }

        CoroutineScope(Dispatchers.IO).launch {

            try {

                ApiClient.apiService.saveActivity(
                    ActivityRequest(
                        userId = SessionManager.userId,   // FIXED
                        steps = AppState.stepsToday.intValue,
                        waterMl = AppState.waterMl.intValue,
                        calories = AppState.caloriesKcal.intValue,
                        date = LocalDate.now().toString()
                    )
                )

            } catch (e: Exception) {
                e.printStackTrace()
            }

        }

    }
}