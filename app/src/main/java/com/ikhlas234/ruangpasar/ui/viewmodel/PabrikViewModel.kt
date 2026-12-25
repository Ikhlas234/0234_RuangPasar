package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.RuangPasarApp
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.ModeAlya

// SRS 5.4: ViewModel menerima Repository melalui konstruktor.
val PabrikViewModel = viewModelFactory {
    initializer { AuthViewModel(aplikasi().authRepository) }
    initializer { with(aplikasi()) { HomeViewModel(newsRepository, authRepository, profileRepository, realtimeRepository) } }
    initializer { with(aplikasi()) { ExploreViewModel(newsRepository, realtimeRepository) } }
    initializer { with(aplikasi()) { NotificationViewModel(newsRepository, realtimeRepository) } }
    initializer { with(aplikasi()) { JournalViewModel(journalRepository, realtimeRepository) } }
    initializer { with(aplikasi()) { RealtimeViewModel(realtimeRepository, authRepository.pengguna) } }
    initializer { NewsDetailViewModel(idDariRute(), aplikasi().newsRepository, aplikasi().realtimeRepository) }
    initializer { NewsFormViewModel(idDariRute().takeIf { it > 0 }, aplikasi().newsRepository) }
    initializer { JournalFormViewModel(idDariRute().takeIf { it > 0 }, aplikasi().journalRepository) }
    initializer { with(aplikasi()) { BookmarkViewModel(bookmarkRepository, newsRepository, journalRepository) } }
    initializer { with(aplikasi()) { CollectionViewModel(bookmarkRepository, realtimeRepository) } }
    initializer {
        val rute = createSavedStateHandle()
        val berita = rute.get<String>("newsId")?.toLongOrNull()?.let { KunciKonten(JenisKonten.BERITA, it) }
        val jurnal = rute.get<String>("journalId")?.toLongOrNull()?.let { KunciKonten(JenisKonten.JURNAL, it) }
        val mode = if (rute.get<String>("mode") == ModeAlya.RINGKAS.name) ModeAlya.RINGKAS else ModeAlya.TANYA
        with(aplikasi()) { AiViewModel(berita ?: jurnal, mode, ContextCompat.getContextForLanguage(this).getString(R.string.saran_ringkas), aiRepository, newsRepository, journalRepository) }
    }
    initializer { HistoryViewModel(aplikasi().aiRepository) }
    initializer { AiDetailViewModel(idDariRute(), aplikasi().aiRepository) }
    initializer { FileViewModel(aplikasi().localFileRepository) }
    initializer { FileViewerViewModel(createSavedStateHandle().get<String>("name").orEmpty(), aplikasi().localFileRepository) }
    initializer { ProfileViewModel(aplikasi().profileRepository, aplikasi().aiRepository) }
    initializer { EditProfileViewModel(aplikasi().profileRepository) }
    initializer { SecurityViewModel(aplikasi().profileRepository) }
    initializer { LockViewModel(aplikasi().settingsRepository, aplikasi().authRepository.pengguna) }
    initializer { SettingsViewModel(aplikasi().settingsRepository, aplikasi().authRepository.pengguna) }
    initializer { HelpViewModel(aplikasi().helpRepository, aplikasi().settingsRepository.bahasa) }
    initializer { JournalDetailViewModel(idDariRute(), aplikasi().journalRepository, aplikasi().realtimeRepository) }
}

// news_detail/{id}, journal_detail/{id}, news_form?id=, dan journal_form?id= (Tabel 4.1)
private fun CreationExtras.idDariRute(): Long = createSavedStateHandle().get<String>("id")?.toLongOrNull() ?: 0L

private fun CreationExtras.aplikasi() = this[APPLICATION_KEY] as RuangPasarApp
