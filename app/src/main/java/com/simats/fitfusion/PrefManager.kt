package com.simats.fitfusion

import android.content.Context
import android.content.SharedPreferences

object PrefManager {

    private const val PREFS_NAME = "FitFusionPrefs"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_HEIGHT = "user_height"
    private const val KEY_WEIGHT = "user_weight"
    private const val KEY_NAME = "user_name"
    private const val KEY_GENDER = "user_gender"
    private const val KEY_GOAL = "user_goal"

    private fun getPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun saveUserId(context: Context, userId: Int) {
        val editor = getPreferences(context).edit()
        editor.putInt(KEY_USER_ID, userId)
        editor.apply()
    }

    fun getUserId(context: Context): Int {
        return getPreferences(context).getInt(KEY_USER_ID, -1)
    }

    fun saveHeight(context: Context, height: Int) {
        val editor = getPreferences(context).edit()
        editor.putInt(KEY_HEIGHT, height)
        editor.apply()
    }

    fun getHeight(context: Context): Int? {
        if (!getPreferences(context).contains(KEY_HEIGHT)) {
            return null
        }
        return getPreferences(context).getInt(KEY_HEIGHT, 0)
    }

    fun saveWeight(context: Context, weight: Int) {
        val editor = getPreferences(context).edit()
        editor.putInt(KEY_WEIGHT, weight)
        editor.apply()
    }

    fun getWeight(context: Context): Int? {
        if (!getPreferences(context).contains(KEY_WEIGHT)) {
            return null
        }
        return getPreferences(context).getInt(KEY_WEIGHT, 0)
    }

    fun saveName(context: Context, name: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_NAME, name)
        editor.apply()
    }

    fun getName(context: Context): String? {
        return getPreferences(context).getString(KEY_NAME, null)
    }

    fun saveGender(context: Context, gender: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_GENDER, gender)
        editor.apply()
    }

    fun getGender(context: Context): String? {
        return getPreferences(context).getString(KEY_GENDER, null)
    }

    fun saveGoal(context: Context, goal: String) {
        val editor = getPreferences(context).edit()
        editor.putString(KEY_GOAL, goal)
        editor.apply()
    }

    fun getGoal(context: Context): String? {
        return getPreferences(context).getString(KEY_GOAL, null)
    }

    fun clear(context: Context) {
        getPreferences(context).edit().clear().apply()
    }

    fun isProfileComplete(context: Context): Boolean {
        val prefs = getPreferences(context)
        return prefs.contains(KEY_GENDER) && 
               prefs.contains(KEY_HEIGHT) && 
               prefs.contains(KEY_WEIGHT) && 
               prefs.contains(KEY_GOAL)
    }
}
