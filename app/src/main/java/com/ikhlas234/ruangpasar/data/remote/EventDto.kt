package com.ikhlas234.ruangpasar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Event dari WebSocket /ws (REQ-76): news.created, news.updated, news.deleted, dan yang sama untuk journal.
@Serializable
data class EventDto(val event: String, val data: DataEventDto)

// Ringkasan kartu. Untuk event deleted hanya id yang terisi.
@Serializable
data class DataEventDto(
    val id: Long,
    val title: String = "",
    val category: String = "",
    val summary: String = "",
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("cover_image_url") val coverImageUrl: String? = null,
    @SerialName("read_minutes") val readMinutes: Int = 1,
    @SerialName("is_featured") val isFeatured: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
) {
    fun keBerita() = BeritaDto(id, title, category, null, summary, imageUrl, readMinutes, isFeatured, createdAt)
    fun keJurnal() = JurnalDto(id, title, category, "", summary, coverImageUrl, readMinutes, isFeatured, null, createdAt)
}

// REQ-78: event tidak memuat tag, edisi, penulis, isi lengkap, dan status bookmark, jadi bagian itu
// dipertahankan dari data lama. Data dari GET /:id sudah lengkap (content terisi) dan dipakai seluruhnya.
fun BeritaDto.gabungDengan(lama: BeritaDto) = if (content != null) this else copy(
    tagLabel = lama.tagLabel,
    content = lama.content,
    sourceUrl = lama.sourceUrl,
    penulis = lama.penulis,
    isBookmarked = lama.isBookmarked,
    bookmarkId = lama.bookmarkId,
)

fun JurnalDto.gabungDengan(lama: JurnalDto) = if (content != null) this else copy(
    edition = lama.edition,
    content = lama.content,
    penulis = lama.penulis,
    isBookmarked = lama.isBookmarked,
    bookmarkId = lama.bookmarkId,
)
