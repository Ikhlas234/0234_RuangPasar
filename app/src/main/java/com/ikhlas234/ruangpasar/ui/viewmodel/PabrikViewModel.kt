package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.ikhlas234.ruangpasar.RuangPasarApp

// SRS 5.4: ViewModel menerima Repository melalui konstruktor.
val PabrikViewModel = viewModelFactory {
    initializer { AuthViewModel(aplikasi().authRepository) }
    initializer { HomeViewModel(aplikasi().newsRepository, aplikasi().authRepository) }
}

private fun CreationExtras.aplikasi() = this[APPLICATION_KEY] as RuangPasarApp
