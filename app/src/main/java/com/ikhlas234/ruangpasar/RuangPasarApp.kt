package com.ikhlas234.ruangpasar

import android.app.Application
import com.ikhlas234.ruangpasar.data.local.SesiStore
import com.ikhlas234.ruangpasar.data.remote.ApiClient
import com.ikhlas234.ruangpasar.data.repository.AiRepository
import com.ikhlas234.ruangpasar.data.repository.AiRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.AuthRepository
import com.ikhlas234.ruangpasar.data.repository.AuthRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.BookmarkRepository
import com.ikhlas234.ruangpasar.data.repository.BookmarkRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.HelpRepository
import com.ikhlas234.ruangpasar.data.repository.HelpRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.JournalRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.LocalFileRepository
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.data.repository.NewsRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.ProfileRepository
import com.ikhlas234.ruangpasar.data.repository.ProfileRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.RealtimeRepository
import com.ikhlas234.ruangpasar.data.repository.RealtimeRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.SettingsRepository
import com.ikhlas234.ruangpasar.data.repository.SettingsRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.StatusBookmark

// Menyediakan satu objek Repository untuk seluruh aplikasi.
class RuangPasarApp : Application() {
    private val sesi by lazy { SesiStore(this) }
    private val api by lazy { ApiClient(sesi) }
    private val statusBookmark = StatusBookmark()
    val aiRepository: AiRepository by lazy { AiRepositoryImpl(api.ai, sesi) }
    val localFileRepository by lazy { LocalFileRepository(this) }
    val bookmarkRepository: BookmarkRepository by lazy { BookmarkRepositoryImpl(api.bookmarks, statusBookmark) }
    val authRepository: AuthRepository by lazy { AuthRepositoryImpl(api.auth, sesi, api.pembaru) }
    val journalRepository: JournalRepository by lazy { JournalRepositoryImpl(api.journals, statusBookmark) }
    val profileRepository: ProfileRepository by lazy { ProfileRepositoryImpl(api.auth, sesi, api.pembaru, localFileRepository) }
    val helpRepository: HelpRepository by lazy { HelpRepositoryImpl(this) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepositoryImpl(this, sesi) }
    val newsRepository: NewsRepository by lazy { NewsRepositoryImpl(api.news, sesi, statusBookmark) }
    val realtimeRepository: RealtimeRepository by lazy { RealtimeRepositoryImpl(api::bukaRealtime, newsRepository, journalRepository) }
}
