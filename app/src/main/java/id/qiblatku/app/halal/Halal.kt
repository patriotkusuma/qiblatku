package id.qiblatku.app.halal

import android.graphics.Color
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import java.time.LocalDate
import java.util.Locale
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
import id.qiblatku.app.backup.*
import id.qiblatku.app.belajar.*
import id.qiblatku.app.calendar.*
import id.qiblatku.app.developer.*
import id.qiblatku.app.hafalan.*
import id.qiblatku.app.help.*
import id.qiblatku.app.home.*
import id.qiblatku.app.ibadah.*
import id.qiblatku.app.location.*
import id.qiblatku.app.mosque.*
import id.qiblatku.app.navigation.*
import id.qiblatku.app.onboarding.*
import id.qiblatku.app.prayer.*
import id.qiblatku.app.qibla.*
import id.qiblatku.app.quran.*
import id.qiblatku.app.ramadan.*
import id.qiblatku.app.settings.*
import id.qiblatku.app.tajwid.*
import id.qiblatku.app.ui.*
import id.qiblatku.app.widget.*
import id.qiblatku.app.zakat.*

/**
 * Tempat: cek halal resmi BPJPH dan makanan terdekat bertanda halal.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

internal fun MainActivity.tanggalJam(millis: Long): String =
    java.text.SimpleDateFormat(
        "d MMMM yyyy HH:mm", Locale("in", "ID")
    ).format(java.util.Date(millis))

internal fun MainActivity.tanggalPanjang(iso: String): String = try {
    val date = java.time.LocalDate.parse(iso)
    date.format(
        java.time.format.DateTimeFormatter.ofPattern(
            "d MMMM yyyy", Locale("in", "ID")
        )
    )
} catch (_: Exception) {
    iso
}

internal fun MainActivity.halalNotes(): MutableList<HalalLogic.HalalNote> =
    HalalLogic.parseNotes(
        mosquePrefs().getString("halal_notes", "") ?: ""
    ).toMutableList()

internal fun MainActivity.saveHalalNotes(notes: List<HalalLogic.HalalNote>) {
    mosquePrefs().edit()
        .putString("halal_notes", HalalLogic.serializeNotes(notes))
        .apply()
}

internal fun MainActivity.halalInput(
    hint: String, initial: String, onChange: (String) -> Unit
): View {
    val input = EditText(this).apply {
        setText(initial)
        setSelection(text.length)
        this.hint = Lang.tr(hint)
        textSize = 15f
        setTextColor(ink)
        setHintTextColor(muted)
        background = roundedBg(cardColor, 16f)
        inputType = InputType.TYPE_CLASS_TEXT
        maxLines = 1
        setPadding(dp(14), dp(12), dp(14), dp(12))
        minimumHeight = dp(52)
        addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, a: Int, b: Int, c: Int
            ) {}
            override fun onTextChanged(
                s: CharSequence?, a: Int, b: Int, c: Int
            ) {}
            override fun afterTextChanged(s: Editable?) {
                onChange(s?.toString() ?: "")
            }
        })
    }
    return input
}

internal fun MainActivity.halalCard(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    background = roundedBg(cardColor, 20f)
    setPadding(dp(16), dp(14), dp(16), dp(14))
}

internal fun MainActivity.buildHalal(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Cek Halal") { goBackOr(Screen.HOME) })
    col.addView(spacer(10))
    col.addView(tempatTabs(Screen.HALAL))
    col.addView(spacer(12))

    val intro = halalCard()
    intro.addView(sectionHeader(
        R.drawable.ic_shield, "Yang menentukan resmi: BPJPH"
    ))
    intro.addView(spacer(6))
    intro.addView(text(
        "Qiblatku tidak menentukan produk halal atau tidak. " +
            "Hasil resmi ada di situs BPJPH, lembaga pemerintah " +
            "yang menerbitkan sertifikat halal. Tombol di bawah " +
            "membuka halaman pencarian resminya di peramban " +
            "HP-mu, gratis dan tanpa akun.",
        13.5f, ink
    ).apply { setLineSpacing(0f, 1.4f) })
    intro.addView(spacer(12))
    intro.addView(actionButton(
        "Buka situs resmi BPJPH", R.drawable.ic_globe,
        tealBg, Color.WHITE
    ) { openExternalUrl(HalalLogic.BPJPH_SEARCH_URL) })
    intro.addView(spacer(6))
    intro.addView(text(
        "Alamat resminya: bpjph.halal.go.id/cari/sertifikat",
        12f, muted
    ))
    col.addView(intro)
    col.addView(spacer(12))

    val steps = halalCard()
    steps.addView(sectionHeader(
        R.drawable.ic_list_music, "Cara memeriksa di situs BPJPH"
    ))
    val langkah = listOf(
        "Lihat kemasan: nomor sertifikat tercetak di dekat " +
            "logo Halal Indonesia. Catat juga nama produk dan " +
            "nama produsennya.",
        "Di situs BPJPH, isi kolom Nomor Sertifikat bila ada. " +
            "Kalau tidak ada, isi Nama Produk dan Pelaku Usaha.",
        "Tekan Cari, lalu cocokkan hasilnya: nama produk, " +
            "produsen, dan nomor sertifikat harus sama persis " +
            "dengan kemasan.",
        "Kalau tidak ditemukan atau tidak cocok, jangan " +
            "langsung menyimpulkan. Tanyakan ke penjual atau " +
            "produsennya, atau periksa lagi ejaan namanya."
    )
    langkah.forEachIndexed { index, isi ->
        steps.addView(spacer(10))
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.TOP
        }
        row.addView(
            text(
                "${index + 1}", 14f, Color.WHITE, bold = true
            ).apply {
                gravity = Gravity.CENTER
                background = roundedBg(tealBg, 14f)
            },
            LinearLayout.LayoutParams(dp(28), dp(28))
        )
        row.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
        row.addView(
            text(isi, 13.5f, ink).apply {
                setLineSpacing(0f, 1.4f)
            },
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            )
        )
        steps.addView(row)
    }
    col.addView(steps)
    col.addView(spacer(12))

    val edu = halalCard()
    edu.addView(sectionHeader(
        R.drawable.ic_info, "Membaca label dan wajib halal"
    ))
    edu.addView(spacer(6))
    edu.addView(text(
        "Label halal resmi memuat logo Halal Indonesia dan " +
            "nomor sertifikat atau nomor registrasi. Logo saja " +
            "belum cukup; nomornya yang bisa diperiksa. " +
            "Kewajiban sertifikat halal berjalan bertahap: " +
            "makanan dan minuman usaha menengah dan besar " +
            "sudah wajib sejak 18 Oktober 2024, sedangkan " +
            "usaha mikro dan kecil sampai 17 Oktober 2028. " +
            "Jadi produk usaha kecil yang belum bersertifikat " +
            "belum tentu tidak halal.",
        13.5f, ink
    ).apply { setLineSpacing(0f, 1.4f) })
    edu.addView(spacer(6))
    edu.addView(text(
        "Sumber: BPJPH (bpjph.halal.go.id), dicek " +
            "30 Desember 2026.",
        12f, muted
    ))
    col.addView(edu)
    col.addView(spacer(16))

    col.addView(sectionHeader(
        R.drawable.ic_notes, "Catat hasil cekmu"
    ))
    col.addView(spacer(6))
    col.addView(text(
        "Sesudah memeriksa di situs BPJPH, catat hasilnya di " +
            "sini supaya tidak perlu memeriksa ulang. Catatan " +
            "ini tulisanmu sendiri, tersimpan hanya di HP ini " +
            "dan ikut cadangan Qiblatku.",
        13f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    col.addView(spacer(10))
    if (state.halalDraftDate.isBlank()) {
        state.halalDraftDate = java.time.LocalDate.now().toString()
    }
    col.addView(halalInput(
        "Nama produk, contoh: Keripik Pisang",
        state.halalDraftProduct
    ) { state.halalDraftProduct = it })
    col.addView(spacer(8))
    col.addView(halalInput(
        "Nomor sertifikat (boleh kosong)",
        state.halalDraftCertificate
    ) { state.halalDraftCertificate = it })
    col.addView(spacer(8))
    col.addView(halalInput(
        "Tanggal cek, contoh: 2026-12-30",
        state.halalDraftDate
    ) { state.halalDraftDate = it })
    col.addView(spacer(10))
    col.addView(text(
        "Hasil menurut situs BPJPH", 13f, muted, bold = true
    ))
    col.addView(spacer(6))
    val hasilLabels = listOf(
        "Cocok" to HalalLogic.HasilCek.DITEMUKAN_COCOK,
        "Tidak ada" to HalalLogic.HasilCek.TIDAK_DITEMUKAN,
        "Belum yakin" to HalalLogic.HasilCek.BELUM_YAKIN
    )
    val hasilRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    hasilLabels.forEachIndexed { index, (label, hasil) ->
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        if (index > 0) lp.setMargins(dp(6), 0, 0, 0)
        hasilRow.addView(
            mosqueChip(label, state.halalDraftResult == hasil) {
                state.halalDraftResult = hasil
                showScreen(Screen.HALAL)
            }, lp
        )
    }
    col.addView(hasilRow)
    col.addView(spacer(12))
    col.addView(actionButton(
        "Simpan catatan", R.drawable.ic_check, tealBg, Color.WHITE
    ) {
        val error = HalalLogic.validateNote(
            state.halalDraftProduct, state.halalDraftDate
        )
        if (error != null) {
            toast(error)
        } else {
            val notes = halalNotes()
            notes.add(
                HalalLogic.HalalNote(
                    id = System.currentTimeMillis(),
                    product = state.halalDraftProduct.trim(),
                    certificate = HalalLogic.normalizeCertificate(
                        state.halalDraftCertificate
                    ),
                    checkedDate = state.halalDraftDate.trim(),
                    result = state.halalDraftResult,
                    favorite = false
                )
            )
            saveHalalNotes(notes)
            state.halalDraftProduct = ""
            state.halalDraftCertificate = ""
            toast("Catatan hasil cek disimpan")
            showScreen(Screen.HALAL)
        }
    })

    val notes = HalalLogic.sortNotes(halalNotes())
    col.addView(spacer(18))
    col.addView(text(
        if (notes.isEmpty()) "Catatanmu" else
            "Catatanmu (${notes.size})",
        17f, ink, bold = true
    ))
    col.addView(spacer(8))
    if (notes.isEmpty()) {
        col.addView(text(
            "Belum ada catatan. Periksa produk di situs BPJPH, " +
                "lalu catat hasilnya di atas.",
            13.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
    } else {
        for (note in notes) {
            col.addView(halalNoteCard(note))
            col.addView(spacer(10))
        }
    }
    col.addView(spacer(4))
    col.addView(text(
        "Catatan di atas adalah hasil pemeriksaanmu sendiri " +
            "di situs resmi BPJPH, bukan penentuan dari " +
            "Qiblatku. Bila ragu, periksa lagi di situs resminya.",
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    return scroll
}

internal fun MainActivity.halalNoteCard(note: HalalLogic.HalalNote): View {
    val card = halalCard()
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(
        text(note.product, 16f, ink, bold = true),
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    val star = FrameLayout(this).apply {
        background = roundedBg(
            if (note.favorite) themed("#FFF3D6")
            else themed("#F1E4C8"), 14f
        )
        contentDescription = if (note.favorite) {
            "Hapus dari favorit"
        } else {
            "Simpan ke favorit"
        }
        isClickable = true
        isFocusable = true
        setOnClickListener {
            val notes = halalNotes()
            val idx = notes.indexOfFirst { it.id == note.id }
            if (idx >= 0) {
                notes[idx] = note.copy(favorite = !note.favorite)
                saveHalalNotes(notes)
            }
            toast(
                if (note.favorite) "Dihapus dari favorit"
                else "Disimpan ke favorit"
            )
            showScreen(Screen.HALAL)
        }
        addView(
            icon(
                R.drawable.ic_star, 20,
                if (note.favorite) themed("#9A6B12") else muted, null
            ),
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    head.addView(star, LinearLayout.LayoutParams(dp(44), dp(44)))
    card.addView(head)
    if (note.certificate.isNotBlank()) {
        card.addView(spacer(3))
        card.addView(text(
            "Nomor sertifikat: ${note.certificate}", 13f, muted
        ))
    }
    card.addView(spacer(3))
    card.addView(text(
        "Dicek ${tanggalPanjang(note.checkedDate)} • " +
            "menurut catatanmu: ${note.result.label} " +
            "di situs BPJPH",
        13.5f, teal, bold = true
    ).apply { setLineSpacing(0f, 1.35f) })
    card.addView(spacer(10))
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val againBtn = compactActionButton(
        "Cek lagi di BPJPH", R.drawable.ic_globe
    ) { openExternalUrl(HalalLogic.BPJPH_SEARCH_URL) }
    val deleteBtn = compactActionButton(
        "Hapus", R.drawable.ic_trash
    ) {
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Hapus catatan ini?"))
            .setMessage(
                "Catatan \"${note.product}\" akan dihapus " +
                    "dari HP ini."
            )
            .setPositiveButton(Lang.tr("Hapus")) { _, _ ->
                saveHalalNotes(
                    halalNotes().filter { it.id != note.id }
                )
                toast("Catatan dihapus")
                showScreen(Screen.HALAL)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    }
    val llp = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    llp.setMargins(0, 0, dp(4), 0)
    val rlp = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    rlp.setMargins(dp(4), 0, 0, 0)
    row.addView(againBtn, llp)
    row.addView(deleteBtn, rlp)
    card.addView(row)
    return card
}

// ---- Tempat makan bertanda halal di data peta ----

internal fun MainActivity.foodFavorites(): MutableSet<String> =
    mosquePrefs().getStringSet("food_favorites", emptySet())
        ?.toMutableSet() ?: mutableSetOf()

internal fun MainActivity.buildMakanan(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader("Makanan Terdekat") {
        goBackOr(Screen.HOME)
    })
    col.addView(spacer(10))
    col.addView(tempatTabs(Screen.MAKANAN))
    col.addView(spacer(12))
    col.addView(text(
        "Tempat makan di sekitar yang di data peta bertanda " +
            "halal. Tanda itu dari data peta komunitas, bukan " +
            "sertifikat halal. Untuk memastikan, periksa " +
            "sertifikatnya di situs resmi BPJPH.",
        13.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    col.addView(spacer(12))

    val centerLabel = state.mosqueCenterLabel ?: locationTitle()
    val locationCard = halalCard()
    locationCard.addView(text("Mencari dari", 12.5f, muted, bold = true))
    locationCard.addView(spacer(2))
    locationCard.addView(text(centerLabel, 16f, ink, bold = true))
    locationCard.addView(spacer(10))
    val locRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val gpsBtn = compactActionButton("GPS sekarang", R.drawable.ic_locate) {
        state.mosqueCenterLat = null
        state.mosqueCenterLng = null
        state.mosqueCenterLabel = null
        requestGps()
        toast("Lokasi GPS diperbarui, lalu ketuk Cari tempat makan")
        showScreen(Screen.MAKANAN)
    }
    val savedBtn = compactActionButton(
        "Lokasi tersimpan", R.drawable.ic_map_pin
    ) { showMosqueSavedLocationDialog(Screen.MAKANAN) }
    val llp = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    llp.setMargins(0, 0, dp(4), 0)
    val rlp = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    rlp.setMargins(dp(4), 0, 0, 0)
    locRow.addView(gpsBtn, llp)
    locRow.addView(savedBtn, rlp)
    locationCard.addView(locRow)
    col.addView(locationCard)
    col.addView(spacer(12))

    col.addView(text("Jarak pencarian", 13f, muted, bold = true))
    col.addView(spacer(6))
    col.addView(mosqueChipRow(
        listOf("1 km", "2 km", "5 km", "10 km", "20 km"),
        "${state.mosqueRadiusM / 1000} km"
    ) { label ->
        state.mosqueRadiusM = label.removeSuffix(" km").toInt() * 1000
        showScreen(Screen.MAKANAN)
    })
    col.addView(spacer(12))
    col.addView(text("Tampilkan", 13f, muted, bold = true))
    col.addView(spacer(6))
    col.addView(mosqueChipRow(
        listOf("Semua", "Makan", "Kafe", "Favorit"), state.foodFilter
    ) { label ->
        state.foodFilter = label
        showScreen(Screen.MAKANAN)
    })
    col.addView(spacer(14))
    col.addView(compactActionButton(
        if (state.foodSearching) "Mencari..." else "Cari tempat makan",
        R.drawable.ic_search
    ) {
        if (!state.foodSearching) confirmFoodSearch()
    })
    col.addView(spacer(8))
    col.addView(text(
        "Lokasimu hanya dipakai saat kamu menekan tombol cari.",
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })

    state.foodStatus?.let { status ->
        col.addView(spacer(12))
        col.addView(text(status, 13.5f, ink).apply {
            setLineSpacing(0f, 1.35f)
            background = roundedBg(themed("#FFF8E6"), 16f)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        })
        if (!state.foodSearching) {
            col.addView(spacer(10))
            col.addView(compactActionButton(
                "Coba lagi", R.drawable.ic_reset
            ) { confirmFoodSearch() })
        }
    }

    val favorites = foodFavorites()
    val visible = HalalLogic.filterFood(
        state.foodPlaces, state.foodFilter, favorites
    )
    if (visible.isNotEmpty()) {
        col.addView(spacer(16))
        col.addView(text(
            "${visible.size} tempat terdekat", 17f, ink, bold = true
        ))
        col.addView(spacer(8))
        for (place in visible) {
            col.addView(foodPlaceCard(place, place.id in favorites))
            col.addView(spacer(10))
        }
    } else if (!state.foodSearching && state.foodCacheAtMs > 0 &&
        state.foodStatus == null
    ) {
        col.addView(spacer(16))
        col.addView(text(
            "Belum ada hasil untuk saringan ini. Coba tampilkan " +
                "Semua, atau perbesar jarak pencarian lalu cari lagi.",
            13.5f, muted
        ).apply { setLineSpacing(0f, 1.35f) })
    }

    col.addView(spacer(10))
    col.addView(text(HalalLogic.ATTRIBUTION, 12f, muted, bold = true))
    if (state.foodCacheAtMs > 0) {
        col.addView(text(
            "Hasil diambil " + tanggalJam(state.foodCacheAtMs) + ".",
            12f, muted
        ))
    }
    col.addView(text(
        "Belum semua tempat tercatat di data peta, dan tanda " +
            "halal di data peta bukan sertifikat halal.",
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    col.addView(spacer(12))
    col.addView(compactActionButton(
        "Periksa sertifikat di BPJPH", R.drawable.ic_shield
    ) { showScreen(Screen.HALAL) })
    return scroll
}

internal fun MainActivity.foodPlaceCard(
    place: HalalLogic.FoodPlace, favorite: Boolean
): View {
    val card = halalCard()
    card.isClickable = true
    card.isFocusable = true
    card.contentDescription = place.displayName
    card.setOnClickListener { showFoodDetail(place) }
    val head = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    head.addView(
        text(place.displayName, 16f, ink, bold = true),
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    val star = FrameLayout(this).apply {
        background = roundedBg(
            if (favorite) themed("#FFF3D6") else themed("#F1E4C8"),
            14f
        )
        contentDescription = if (favorite) {
            "Hapus dari favorit"
        } else {
            "Simpan ke favorit"
        }
        isClickable = true
        isFocusable = true
        setOnClickListener {
            val favorites = foodFavorites()
            if (favorite) favorites.remove(place.id)
            else favorites.add(place.id)
            mosquePrefs().edit()
                .putStringSet("food_favorites", favorites).apply()
            toast(
                if (favorite) "Dihapus dari favorit"
                else "Disimpan ke favorit"
            )
            showScreen(Screen.MAKANAN)
        }
        addView(
            icon(
                R.drawable.ic_star, 20,
                if (favorite) themed("#9A6B12") else muted, null
            ),
            FrameLayout.LayoutParams(dp(20), dp(20), Gravity.CENTER)
        )
    }
    head.addView(star, LinearLayout.LayoutParams(dp(44), dp(44)))
    card.addView(head)
    card.addView(spacer(4))
    card.addView(text(
        "${place.kindLabel} • " +
            "${MosqueLogic.formatDistance(place.distanceM)} " +
            "ke arah ${MosqueLogic.cardinal(place.bearingDeg)}",
        13.5f, teal, bold = true
    ))
    if (place.address.isNotBlank()) {
        card.addView(spacer(3))
        card.addView(text(place.address, 13f, muted))
    }
    card.addView(spacer(6))
    card.addView(text(
        "Bertanda halal di data peta — bukan sertifikat halal.",
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    card.addView(spacer(10))
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val routeBtn = compactActionButton(
        "Panduan ke sini", R.drawable.ic_navigation
    ) { openFoodGuide(place) }
    val detailBtn = compactActionButton("Rincian", R.drawable.ic_info) {
        showFoodDetail(place)
    }
    val llp = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    llp.setMargins(0, 0, dp(4), 0)
    val rlp = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    rlp.setMargins(dp(4), 0, 0, 0)
    row.addView(routeBtn, llp)
    row.addView(detailBtn, rlp)
    card.addView(row)
    return card
}

internal fun MainActivity.showFoodDetail(place: HalalLogic.FoodPlace) {
    val message = buildString {
        append(place.kindLabel)
        append(" • ")
        append(MosqueLogic.formatDistance(place.distanceM))
        append(" ke arah ")
        append(MosqueLogic.cardinal(place.bearingDeg))
        if (place.address.isNotBlank()) {
            append("\n\nAlamat di data peta: ")
            append(place.address)
        }
        append(
            "\n\nTempat ini bertanda halal di data peta " +
                "OpenStreetMap. Itu bukan sertifikat halal; " +
                "untuk memastikan, tanyakan sertifikatnya " +
                "atau periksa di situs resmi BPJPH."
        )
    }
    QiblatDialogBuilder(this)
        .setTitle(place.displayName)
        .setMessage(message)
        .setPositiveButton(Lang.tr("Panduan ke sini")) { _, _ ->
            openFoodGuide(place)
        }
        .setNeutralButton(Lang.tr("Koreksi data peta")) { _, _ ->
            openExternalUrl(HalalLogic.osmPlaceUrl(place.id))
        }
        .setNegativeButton(Lang.tr("Tutup"), null)
        .show()
}

internal fun MainActivity.openFoodGuide(place: HalalLogic.FoodPlace) {
    val asPlace = MosqueLogic.Place(
        id = place.id,
        name = place.displayName,
        kind = MosqueLogic.Kind.MASJID,
        lat = place.lat,
        lng = place.lng,
        address = place.address,
        distanceM = place.distanceM,
        bearingDeg = place.bearingDeg
    )
    openGuide(asPlace)
    state.guideKindLabel = place.kindLabel
    state.guideReturnScreen = Screen.MAKANAN
    // openGuide sudah berpindah layar; gambar ulang agar label
    // jenis tempatnya benar sejak awal.
    showScreen(Screen.GUIDE, recordHistory = false)
}

internal fun MainActivity.confirmFoodSearch() {
    if (mosquePrefs().getBoolean("food_privacy_ok", false)) {
        runFoodSearch()
        return
    }
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Sebelum mencari"))
        .setMessage(
            "Untuk mencari tempat makan terdekat, lokasimu " +
                "dipakai sekali saat kamu menekan tombol cari. " +
                "Qiblatku tidak mengikuti lokasimu di latar " +
                "belakang."
        )
        .setPositiveButton(Lang.tr("Cari sekarang")) { _, _ ->
            mosquePrefs().edit()
                .putBoolean("food_privacy_ok", true).apply()
            runFoodSearch()
        }
        .setNegativeButton(Lang.tr("Nanti saja"), null)
        .show()
}

internal fun MainActivity.runFoodSearch() {
    val centerLat = state.mosqueCenterLat ?: state.lat
    val centerLng = state.mosqueCenterLng ?: state.lng
    val centerLabel = state.mosqueCenterLabel ?: locationTitle()
    val radius = state.mosqueRadiusM
    state.foodSearching = true
    state.foodStatus =
        "Mencari tempat makan bertanda halal di sekitar " +
            "$centerLabel..."
    showScreen(Screen.MAKANAN)
    kotlin.concurrent.thread(name = "makanan-search") {
        val result = if (MurottalDownloads.isOnline(this)) {
            FoodSearch.search(centerLat, centerLng, radius)
        } else {
            FoodSearch.Result.Failure
        }
        runOnUiThread {
            state.foodSearching = false
            when (result) {
                is FoodSearch.Result.Success -> {
                    state.foodPlaces = result.places
                    state.foodCacheAtMs = System.currentTimeMillis()
                    if (result.places.isNotEmpty()) {
                        FoodSearch.saveCache(
                            filesDir,
                            HalalLogic.FoodCache(
                                state.foodCacheAtMs, centerLat, centerLng,
                                radius, centerLabel, result.places
                            )
                        )
                    }
                    state.foodStatus = if (result.places.isEmpty()) {
                        "Belum ada tempat makan bertanda halal " +
                            "di data peta dalam " +
                            "${radius / 1000} km dari " +
                            "$centerLabel. Itu bukan berarti " +
                            "tidak ada tempat halal di sana; " +
                            "data petanya saja yang belum " +
                            "mencatat. Coba perbesar jarak."
                    } else {
                        null
                    }
                }
                is FoodSearch.Result.Failure -> {
                    val cache = FoodSearch.loadCache(filesDir)
                    val cacheNear = cache != null &&
                        LocationLogic.haversineKm(
                            centerLat, centerLng,
                            cache.centerLat, cache.centerLng
                        ) < 2.0 && cache.places.isNotEmpty()
                    if (cache != null && cacheNear) {
                        state.foodPlaces = cache.places
                        state.foodCacheAtMs = cache.fetchedAtMs
                        state.foodStatus =
                            "Belum bisa mengambil data terbaru. " +
                                "Ini hasil pencarian terakhir " +
                                "dari ${cache.centerLabel} pada " +
                                tanggalJam(cache.fetchedAtMs) + "."
                    } else {
                        state.foodPlaces = emptyList()
                        state.foodStatus =
                            "Belum bisa mencari sekarang. " +
                                "Periksa internetmu, lalu ketuk " +
                                "Coba lagi."
                    }
                }
            }
            if (state.screen == Screen.MAKANAN) showScreen(Screen.MAKANAN)
        }
    }
}
