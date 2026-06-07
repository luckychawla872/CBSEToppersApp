package com.cbsetoppers.data

import android.content.Context

object HistoryTracker {
    private const val PREFS_NAME = "cbse_toppers_history"
    private const val KEY_LAST_PDF = "last_pdf_id"
    private const val KEY_LAST_VIDEO = "last_video_id"

    fun saveLastPdf(context: Context, pdfId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_PDF, pdfId).apply()
    }

    fun getLastPdf(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_PDF, null)
    }

    fun saveLastVideo(context: Context, videoId: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_VIDEO, videoId).apply()
    }

    fun getLastVideo(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_VIDEO, null)
    }

    private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
    private const val KEY_CLASS = "user_class"
    private const val KEY_STREAM = "user_stream"
    private const val KEY_EXAM = "user_exam"

    fun isOnboardingComplete(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false)
    }

    fun setOnboardingComplete(context: Context, isComplete: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETE, isComplete).apply()
    }

    fun saveUserProfile(context: Context, userClass: String, stream: String, targetExam: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_CLASS, userClass)
            .putString(KEY_STREAM, stream)
            .putString(KEY_EXAM, targetExam)
            .apply()
    }

    fun getUserClass(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_CLASS, null)
    }

    fun getUserStream(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_STREAM, null)
    }

    fun getUserExam(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_EXAM, null)
    }
}
