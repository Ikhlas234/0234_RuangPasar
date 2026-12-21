package com.ikhlas234.ruangpasar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Jurnal dari GET /api/journals dan GET /api/journals/:id (REQ-28 sampai REQ-31).
// content hanya terisi pada detail.
@Serializable
data class JurnalDto(
    @SerialName("id_journal") val idJournal: Long,
    val title: String,
    val category: String,
    val edition: String,
    val summary: String,
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
    @SerialName("read_minutes") val readMinutes: Int,
    @SerialName("is_featured") val isFeatured: Boolean = false,
    val penulis: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("is_bookmarked") val isBookmarked: Boolean = false,
    @SerialName("bookmark_id") val bookmarkId: Long? = null,
    val content: String? = null,
)

// meta paging pada daftar (SRS 4.4)
@Serializable
data class MetaHalaman(val page: Int, val limit: Int, val total: Int)

// Satu halaman daftar beserta jumlah seluruh hasil.
data class Halaman<T>(val isi: List<T>, val total: Int)
