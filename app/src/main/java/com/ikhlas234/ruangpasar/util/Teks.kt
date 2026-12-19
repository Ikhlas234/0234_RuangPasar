package com.ikhlas234.ruangpasar.util

import android.content.Context
import androidx.annotation.StringRes

// Teks untuk layar: dari string resource (siap diterjemahkan, REQ-70) atau pesan dari backend.
sealed interface Teks {
    data class Sumber(@StringRes val id: Int) : Teks
    data class Isi(val nilai: String) : Teks

    fun baca(context: Context): String = when (this) {
        is Sumber -> context.getString(id)
        is Isi -> nilai
    }
}
