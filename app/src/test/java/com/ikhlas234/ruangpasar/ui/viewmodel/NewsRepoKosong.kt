package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import java.lang.reflect.Proxy

// Pengganti Repository yang tidak boleh dipanggil dalam uji.
object NewsRepoKosong {
    val news = tiruan(NewsRepository::class.java)
    val journals = tiruan(JournalRepository::class.java)

    private fun <T> tiruan(jenis: Class<T>): T = jenis.cast(
        Proxy.newProxyInstance(jenis.classLoader, arrayOf(jenis)) { _, fungsi, _ -> error("${fungsi.name} tidak boleh dipanggil") }
    )!!
}
