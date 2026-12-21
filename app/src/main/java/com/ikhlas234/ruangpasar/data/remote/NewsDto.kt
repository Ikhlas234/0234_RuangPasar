package com.ikhlas234.ruangpasar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Kartu berita dari GET /api/news dan GET /api/dashboard (REQ-17, REQ-19).
// content, source_url, dan penulis hanya terisi pada GET /api/news/:id (REQ-20).
@Serializable
data class BeritaDto(
    @SerialName("id_news") val idNews: Long,
    val title: String,
    val category: String,
    @SerialName("tag_label") val tagLabel: String? = null,
    val summary: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("read_minutes") val readMinutes: Int,
    @SerialName("is_featured") val isFeatured: Boolean = false,
    @SerialName("created_at") val createdAt: String,
    @SerialName("is_bookmarked") val isBookmarked: Boolean = false,
    @SerialName("bookmark_id") val bookmarkId: Long? = null,
    val content: String? = null,
    @SerialName("source_url") val sourceUrl: String? = null,
    val penulis: String? = null,
)

// GET /api/dashboard (REQ-14, REQ-16)
@Serializable
data class DashboardDto(
    @SerialName("news_today") val newsToday: Int,
    @SerialName("journals_today") val journalsToday: Int,
    @SerialName("latest_news") val latestNews: List<BeritaDto>,
)
