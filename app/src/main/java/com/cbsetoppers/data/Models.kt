package com.cbsetoppers.data

data class StudyMaterial(
    val id: String,
    val title: String,
    val subject: String,
    val classLevel: String,
    val fileUrl: String,
    val fileSize: String,
    val isDownloaded: Boolean = false,
    val description: String = ""
)

data class VideoLecture(
    val id: String,
    val title: String,
    val subject: String,
    val classLevel: String,
    val youtubeVideoId: String,
    val duration: String,
    val instructor: String,
    val description: String = "",
    val thumbnailUrl: String = ""
)
