package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ikhlas234.ruangpasar.RuangPasarApp

// SRS 5.4: ViewModel menerima Repository melalui konstruktor.
val PabrikViewModel = viewModelFactory {
    initializer { AuthViewModel(aplikasi().authRepository) }
    initializer { HomeViewModel(aplikasi().newsRepository, aplikasi().authRepository) }
    initializer { ExploreViewModel(aplikasi().newsRepository) }
    initializer { JournalViewModel(aplikasi().journalRepository) }
    initializer { NewsDetailViewModel(idDariRute(), aplikasi().newsRepository) }
    initializer { JournalDetailViewModel(idDariRute(), aplikasi().journalRepository) }
}

// news_detail/{id} dan journal_detail/{id} (Tabel 4.1)
private fun CreationExtras.idDariRute(): Long = createSavedStateHandle().get<String>("id")?.toLongOrNull() ?: 0L

private fun CreationExtras.aplikasi() = this[APPLICATION_KEY] as RuangPasarApp
