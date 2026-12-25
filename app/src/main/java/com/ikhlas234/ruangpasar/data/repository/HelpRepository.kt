package com.ikhlas234.ruangpasar.data.repository

import android.content.Context
import com.ikhlas234.ruangpasar.data.remote.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import java.io.IOException

// Satu pertanyaan beserta jawabannya, atau satu istilah beserta artinya
@Serializable
data class ButirBantuan(val judul: String, val isi: String)

@Serializable
data class IsiBantuan(val disclaimer: String, val faq: List<ButirBantuan>, val istilah: List<ButirBantuan>)

interface HelpRepository {
    // null bila berkasnya tidak bisa dibaca
    suspend fun muat(bahasa: BahasaAplikasi): IsiBantuan?
}

// REQ-72: isi Pusat Bantuan dibaca dari assets/help_center.json, jadi tetap terbuka tanpa internet.
class HelpRepositoryImpl(private val context: Context) : HelpRepository {
    override suspend fun muat(bahasa: BahasaAplikasi) = withContext(Dispatchers.IO) {
        try {
            urai(context.assets.open("help_center.json").use { it.readBytes().decodeToString() })[bahasa.kode]
        } catch (e: IOException) {
            null
        } catch (e: SerializationException) {
            null
        }
    }

    companion object {
        // Kunci teratas pada berkas adalah kode bahasa: "id" dan "en".
        fun urai(teks: String): Map<String, IsiBantuan> = ApiClient.json.decodeFromString(teks)
    }
}
