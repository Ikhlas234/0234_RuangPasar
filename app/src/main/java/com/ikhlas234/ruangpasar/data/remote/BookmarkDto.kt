package com.ikhlas234.ruangpasar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// POST /api/bookmarks (REQ-37): tepat satu dari news_id atau journal_id
@Serializable
data class SimpanBookmarkRequest(
    @SerialName("news_id") val newsId: Long? = null,
    @SerialName("journal_id") val journalId: Long? = null,
    @SerialName("personal_note") val personalNote: String? = null,
)

// PUT /api/bookmarks/:id (REQ-41)
@Serializable
data class CatatanRequest(@SerialName("personal_note") val personalNote: String)

// Koleksi dari GET /api/bookmarks dan /:id (REQ-38, REQ-40). summary hanya terisi pada detail.
@Serializable
data class KoleksiDto(
    @SerialName("id_bookmark") val idBookmark: Long,
    val type: String,
    @SerialName("news_id") val newsId: Long? = null,
    @SerialName("journal_id") val journalId: Long? = null,
    val title: String,
    val category: String,
    @SerialName("personal_note") val personalNote: String? = null,
    @SerialName("created_at") val createdAt: String,
    val summary: String? = null,
)

// POST /api/news dan PUT /api/news/:id (REQ-22, REQ-24). created_by dan read_minutes diisi server.
@Serializable
data class BeritaForm(
    val title: String,
    val category: String,
    @SerialName("tag_label") val tagLabel: String?,
    val summary: String,
    val content: String,
    @SerialName("image_url") val imageUrl: String?,
    @SerialName("source_url") val sourceUrl: String?,
    @SerialName("is_featured") val isFeatured: Boolean,
)

// POST /api/journals dan PUT /api/journals/:id (REQ-32, REQ-33)
@Serializable
data class JurnalForm(
    val title: String,
    val category: String,
    val edition: String,
    val summary: String,
    val content: String,
    @SerialName("cover_image_url") val coverImageUrl: String?,
    @SerialName("is_featured") val isFeatured: Boolean,
)
