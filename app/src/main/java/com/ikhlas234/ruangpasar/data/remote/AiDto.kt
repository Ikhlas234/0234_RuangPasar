package com.ikhlas234.ruangpasar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// POST /api/ai/discussions (REQ-47)
@Serializable
data class TanyaRequest(
    @SerialName("news_id") val newsId: Long? = null,
    @SerialName("journal_id") val journalId: Long? = null,
    val mode: String,
    @SerialName("user_prompt") val userPrompt: String,
    val style: String,
)

// PUT /api/ai/discussions/:id (REQ-53)
@Serializable
data class UbahRiwayatRequest(val title: String, @SerialName("personal_note") val personalNote: String)

// Konten asal; null bila pertanyaan umum atau kontennya sudah dihapus (REQ-52)
@Serializable
data class KonteksDto(val type: String, val id: Long, val title: String, val category: String, val summary: String)

// Riwayat AI (REQ-50 sampai REQ-52). Pertanyaan, jawaban, dan disclaimer hanya terisi pada detail.
@Serializable
data class RiwayatDto(
    val id: Long,
    val title: String,
    val mode: String,
    @SerialName("konten_title") val kontenTitle: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("user_prompt") val userPrompt: String? = null,
    @SerialName("ai_answer") val aiAnswer: String? = null,
    val disclaimer: String? = null,
    @SerialName("personal_note") val personalNote: String? = null,
    val konteks: KonteksDto? = null,
)
