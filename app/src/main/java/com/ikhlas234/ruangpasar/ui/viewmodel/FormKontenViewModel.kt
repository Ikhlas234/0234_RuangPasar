package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.BeritaForm
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import com.ikhlas234.ruangpasar.data.remote.JurnalForm
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.util.EdisiJurnal
import com.ikhlas234.ruangpasar.util.Teks
import com.ikhlas234.ruangpasar.util.ValidasiKonten
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Nama field sama dengan field di backend supaya galat 400 bisa ditempatkan di bawah field-nya.
enum class FieldKonten(vararg val server: String) {
    JUDUL("title"), KATEGORI("category"), TAG("tag_label"), EDISI("edition"), RINGKASAN("summary"),
    ISI("content"), GAMBAR("image_url", "cover_image_url"), SUMBER("source_url"),
}

// Isian Form Berita dan Form Jurnal. tag dan sumber hanya untuk berita, edisi hanya untuk jurnal.
data class IsianKonten(
    val judul: String = "",
    val kategori: String? = null,
    val tag: String = "",
    val edisi: EdisiJurnal = EdisiJurnal.PAGI,
    val ringkasan: String = "",
    val isi: String = "",
    val gambar: String = "",
    val sumber: String = "",
    val unggulan: Boolean = false,
)

data class FormUiState(
    val isian: IsianKonten = IsianKonten(),
    val galat: Map<FieldKonten, Teks> = emptyMap(),
    val edit: Boolean = false,
    val memuat: Boolean = false,
    val menyimpan: Boolean = false,
    // id konten yang berhasil disimpan
    val tersimpan: Long? = null,
    val pesan: PesanAuth? = null,
)

// Form khusus ADMIN (REQ-22, REQ-24, REQ-32, REQ-33). id null = tulis baru, selain itu edit.
abstract class FormKontenViewModel(private val id: Long?, private val minimalIsi: Int) : ViewModel() {

    private val _state = MutableStateFlow(FormUiState(edit = id != null, memuat = id != null))
    val state: StateFlow<FormUiState> = _state.asStateFlow()
    private var ulangi: () -> Unit = {}

    protected abstract suspend fun ambil(id: Long): Hasil<IsianKonten>
    protected abstract suspend fun simpan(id: Long?, isian: IsianKonten): Hasil<Long>

    // Dipanggil subclass setelah repository-nya siap.
    protected fun muatDataLama() {
        val idLama = id ?: return
        _state.update { it.copy(memuat = true, pesan = null) }
        viewModelScope.launch {
            when (val hasil = ambil(idLama)) {
                is Hasil.Berhasil -> _state.update { it.copy(isian = hasil.data, memuat = false) }
                else -> gagal(hasil, ::muatDataLama)
            }
        }
    }

    // Galat sebuah field hilang begitu isinya diubah.
    fun ubah(field: FieldKonten?, aksi: (IsianKonten) -> IsianKonten) =
        _state.update { s -> s.copy(isian = aksi(s.isian), galat = if (field == null) s.galat else s.galat - field) }

    fun kirim() {
        val s = _state.value
        if (s.menyimpan || s.memuat) return
        val galat = ValidasiKonten.periksa(s.isian, minimalIsi)
        if (galat.isNotEmpty()) {
            _state.update { it.copy(galat = galat, pesan = PesanAuth(Teks.Sumber(R.string.form_periksa))) }
            return
        }
        _state.update { it.copy(menyimpan = true, galat = emptyMap(), pesan = null) }
        viewModelScope.launch {
            when (val hasil = simpan(id, s.isian)) {
                is Hasil.Berhasil -> _state.update { it.copy(menyimpan = false, tersimpan = hasil.data) }
                else -> gagal(hasil, ::kirim)
            }
        }
    }

    fun cobaLagi() = ulangi()
    fun pesanSudahTampil() = _state.update { it.copy(pesan = null) }

    private fun gagal(hasil: Hasil<*>, aksi: () -> Unit) {
        ulangi = aksi
        val galat = (hasil as? Hasil.Gagal)?.galat.orEmpty().mapNotNull { (nama, pesan) ->
            FieldKonten.entries.find { nama in it.server }?.let { it to Teks.Isi(pesan) }
        }.toMap()
        val pesan = when {
            galat.isNotEmpty() -> PesanAuth(Teks.Sumber(R.string.form_periksa))
            hasil is Hasil.Gagal && hasil.kode == 401 -> null
            hasil is Hasil.Gagal -> PesanAuth(Teks.Isi(hasil.pesan), bisaCobaLagi = hasil.kode >= 500)
            else -> PesanAuth(Teks.Sumber(R.string.galat_jaringan), bisaCobaLagi = true)
        }
        _state.update { it.copy(memuat = false, menyimpan = false, galat = galat, pesan = pesan) }
    }
}

private fun <A, B> Hasil<A>.ubah(aksi: (A) -> B): Hasil<B> = when (this) {
    is Hasil.Berhasil -> Hasil.Berhasil(aksi(data))
    is Hasil.Gagal -> this
    Hasil.TidakTerhubung -> Hasil.TidakTerhubung
}

private fun String.atauNull() = trim().ifEmpty { null }

class NewsFormViewModel(id: Long?, private val news: NewsRepository) : FormKontenViewModel(id, minimalIsi = 100) {
    init {
        muatDataLama()
    }

    override suspend fun ambil(id: Long) = news.detail(id).ubah { b: BeritaDto ->
        IsianKonten(
            judul = b.title, kategori = b.category, tag = b.tagLabel.orEmpty(), ringkasan = b.summary,
            isi = b.content.orEmpty(), gambar = b.imageUrl.orEmpty(), sumber = b.sourceUrl.orEmpty(), unggulan = b.isFeatured,
        )
    }

    override suspend fun simpan(id: Long?, isian: IsianKonten) = news.simpan(
        id,
        BeritaForm(
            title = isian.judul.trim(),
            category = isian.kategori.orEmpty(),
            // Tag disimpan tanpa '#'; tandanya ditambahkan saat ditampilkan.
            tagLabel = isian.tag.trim().removePrefix("#").atauNull(),
            summary = isian.ringkasan.trim(),
            content = isian.isi.trim(),
            imageUrl = isian.gambar.atauNull(),
            sourceUrl = isian.sumber.atauNull(),
            isFeatured = isian.unggulan,
        ),
    ).ubah { it.idNews }
}

class JournalFormViewModel(id: Long?, private val journals: JournalRepository) : FormKontenViewModel(id, minimalIsi = 200) {
    init {
        muatDataLama()
    }

    override suspend fun ambil(id: Long) = journals.detail(id).ubah { j: JurnalDto ->
        IsianKonten(
            judul = j.title, kategori = j.category, ringkasan = j.summary, isi = j.content.orEmpty(),
            edisi = EdisiJurnal.entries.find { it.name == j.edition } ?: EdisiJurnal.PAGI,
            gambar = j.coverImageUrl.orEmpty(), unggulan = j.isFeatured,
        )
    }

    override suspend fun simpan(id: Long?, isian: IsianKonten) = journals.simpan(
        id,
        JurnalForm(
            title = isian.judul.trim(),
            category = isian.kategori.orEmpty(),
            edition = isian.edisi.name,
            summary = isian.ringkasan.trim(),
            content = isian.isi.trim(),
            coverImageUrl = isian.gambar.atauNull(),
            isFeatured = isian.unggulan,
        ),
    ).ubah { it.idJournal }
}
