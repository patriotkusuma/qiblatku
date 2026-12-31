package id.qiblatku.app.hafalan

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import java.time.LocalDate
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
import id.qiblatku.app.backup.*
import id.qiblatku.app.belajar.*
import id.qiblatku.app.calendar.*
import id.qiblatku.app.developer.*
import id.qiblatku.app.halal.*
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
 * Hafalan dan murajaah ayat utuh.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// =====================================================================
// Hafalan dan murajaah terjadwal (v2.5.0)
// Pengguna menilai sendiri kelancarannya; aplikasi hanya
// menjadwalkan pengulangan berikutnya. Tidak ada klaim koreksi
// bacaan otomatis. Data lokal di SharedPreferences dan ikut
// cadangan JSON/terenkripsi yang sudah ada.
// =====================================================================

internal fun MainActivity.hafalanState(): HafalanLogic.State =
    HafalanLogic.decode(
        getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
            .getString(HafalanLogic.PREFS_KEY, null)
    )

internal fun MainActivity.saveHafalanState(hafalan: HafalanLogic.State) {
    getSharedPreferences("qiblatku", Context.MODE_PRIVATE).edit()
        .putString(HafalanLogic.PREFS_KEY, HafalanLogic.encode(hafalan))
        .apply()
}

/** Batang kemajuan sederhana selebar kartu. */
internal fun MainActivity.hafalanProgressBar(persen: Int): View {
    val track = FrameLayout(this).apply {
        background = roundedBg(themed("#EAF4F2"), 6f)
    }
    val isi = View(this).apply {
        background = roundedBg(darkGreen, 6f)
    }
    track.addView(
        isi,
        FrameLayout.LayoutParams(0, dp(8))
    )
    track.post {
        val lebar = (track.width *
            AnimationLogic.progressFraction(persen)).toInt()
        if (animationsEnabled() && lebar > 0) {
            // Batang kemajuan terisi bergerak dari kosong.
            val animator = android.animation.ValueAnimator
                .ofInt(0, lebar)
            animator.duration = 650L
            animator.interpolator =
                android.view.animation.DecelerateInterpolator()
            animator.addUpdateListener { anim ->
                isi.layoutParams = FrameLayout.LayoutParams(
                    anim.animatedValue as Int, dp(8)
                )
            }
            animator.start()
        } else {
            isi.layoutParams = FrameLayout.LayoutParams(lebar, dp(8))
        }
    }
    track.layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, dp(8)
    )
    return track
}

/** Tombol pilihan sama lebar dalam satu baris (simetris 320dp). */
internal fun MainActivity.hafalanChoiceRow(
    labels: List<String>, selectedIndex: Int,
    onChosen: (Int) -> Unit
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        background = roundedBg(cardColor, 18f)
        setPadding(dp(6), dp(6), dp(6), dp(6))
    }
    for ((index, label) in labels.withIndex()) {
        val selected = index == selectedIndex
        val chip = text(
            label, 13.5f,
            if (selected) Color.WHITE else teal, bold = true
        ).apply {
            gravity = Gravity.CENTER
            background = roundedBg(
                if (selected) tealBg else Color.TRANSPARENT, 14f
            )
            setPadding(dp(4), dp(10), dp(4), dp(10))
            minimumHeight = dp(48)
            maxLines = 2
            contentDescription = label
            isClickable = true
            isFocusable = true
            setOnClickListener { onChosen(index) }
        }
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lp.setMargins(
            if (index == 0) 0 else dp(3), 0,
            if (index == labels.lastIndex) 0 else dp(3), 0
        )
        row.addView(chip, lp)
    }
    return row
}

internal fun MainActivity.buildHafalan(): View {
    val (scroll, col) = scrollColumn()
    val today = LocalDate.now()
    val hafalan = hafalanState()
    val due = HafalanLogic.murajaahHariIni(hafalan, today)
    val runtunan = HafalanLogic.runtunanHari(hafalan, today)

    col.addView(screenHeader("Hafalan & Murajaah") {
        goBackOr(Screen.BELAJAR)
    })
    col.addView(spacer(6))
    col.addView(text(
        "Hafal ayat demi ayat, lalu ulangi pada jadwalnya. " +
            "Kamu menilai sendiri kelancarannya; aplikasi ini " +
            "tidak mengoreksi bacaan. Setor dan talaqqi dengan " +
            "guru tetap yang terbaik.",
        12.5f, muted
    ).apply {
        setPadding(dp(54), 0, 0, 0)
        setLineSpacing(0f, 1.35f)
    })
    col.addView(spacer(14))

    // Kartu murajaah hari ini: isi utama langsung terlihat.
    val hero = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(darkGreen, 22f)
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }
    hero.addView(text(
        "MURAJAAH HARI INI", 11.5f, goldOnGreen, bold = true
    ))
    hero.addView(spacer(6))
    hero.addView(text(
        when {
            hafalan.targets.isEmpty() -> "Belum ada target hafalan"
            due.isNotEmpty() -> "${due.size} ayat menunggu diulang"
            else -> "Sudah selesai untuk hari ini"
        },
        19f, Color.WHITE, bold = true
    ))
    hero.addView(spacer(4))
    hero.addView(text(
        when {
            hafalan.targets.isEmpty() ->
                "Pilih surah pertamamu di bawah, mulai dari " +
                    "yang pendek saja."
            due.isNotEmpty() ->
                "Sedikit saja cukup, yang penting istiqamah." +
                    if (runtunan > 0) {
                        " Runtunan latihanmu $runtunan hari."
                    } else {
                        ""
                    }
            else -> {
                val berikut = HafalanLogic
                    .jatuhTempoBerikutnya(hafalan, today)
                if (berikut != null) {
                    "Murajaah berikutnya " +
                        "${gregorianLabel(berikut)}. " +
                        "Istirahat dulu, hafalanmu terjaga."
                } else {
                    "Istirahat dulu, hafalanmu terjaga."
                }
            }
        },
        13f, themed("#CFE8D8")
    ).apply { setLineSpacing(0f, 1.35f) })
    if (due.isNotEmpty()) {
        hero.addView(spacer(12))
        hero.addView(actionButton(
            "Mulai murajaah", R.drawable.ic_repeat,
            gold, onGold
        ) {
            mulaiSesiHafalan(
                "Murajaah hari ini",
                due.map { it.surah to it.ayah }
            )
        })
    }
    col.addView(hero)
    col.addView(spacer(16))

    // Target hafalan.
    col.addView(text("Target hafalan", 17f, ink, bold = true))
    col.addView(spacer(10))
    if (hafalan.targets.isEmpty()) {
        val mulai = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val btnFatihah = compactActionButton(
            "Al-Fatihah", R.drawable.ic_book
        ) { tambahTargetHafalan(1, 1, 7) }
        val btnIkhlas = compactActionButton(
            "Al-Ikhlas", R.drawable.ic_book
        ) { tambahTargetHafalan(112, 1, 4) }
        mulai.addView(
            btnFatihah,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ).apply { setMargins(0, 0, dp(5), 0) }
        )
        mulai.addView(
            btnIkhlas,
            LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
            ).apply { setMargins(dp(5), 0, 0, 0) }
        )
        col.addView(mulai)
        col.addView(spacer(10))
    }
    for (target in hafalan.targets) {
        col.addView(hafalanTargetCard(hafalan, target))
        col.addView(spacer(10))
    }
    col.addView(actionButton(
        "Tambah target hafalan", R.drawable.ic_plus,
        tealBg, Color.WHITE
    ) { pilihSurahTarget() })
    col.addView(spacer(16))

    // Kemajuan per surah.
    val kemajuan = HafalanLogic.kemajuanPerSurah(hafalan)
    if (kemajuan.isNotEmpty()) {
        col.addView(text("Kemajuan per surah", 17f, ink, bold = true))
        col.addView(spacer(10))
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(cardColor, 22f)
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }
        for ((index, item) in kemajuan.withIndex()) {
            if (index > 0) card.addView(spacer(12))
            val info = QuranData.surah(item.surah)
            val baris = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            baris.addView(
                text(info.latinName, 14.5f, ink, bold = true),
                LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
                )
            )
            baris.addView(text(
                "${item.lancar} dari ${item.totalAyat} ayat lancar",
                12.5f, muted
            ))
            card.addView(baris)
            card.addView(spacer(6))
            card.addView(hafalanProgressBar(item.persenLancar))
        }
        if (runtunan > 0) {
            card.addView(spacer(12))
            card.addView(text(
                "Runtunan latihan: $runtunan hari berturut-turut. " +
                    "Teruskan pelan-pelan.",
                13f, ink
            ).apply { setLineSpacing(0f, 1.35f) })
        }
        col.addView(card)
        col.addView(spacer(16))
    }

    // Pengingat harian opsional.
    val reminderCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    reminderCard.addView(
        sectionHeader(R.drawable.ic_bell, "Pengingat murajaah")
    )
    reminderCard.addView(spacer(6))
    reminderCard.addView(text(
        "Pengingat lembut sekali sehari pada jam pilihanmu. " +
            "Bisa dimatikan kapan saja.",
        13f, ink
    ).apply { setLineSpacing(0f, 1.35f) })
    reminderCard.addView(switchRow(
        "Ingatkan murajaah tiap hari", hafalan.pengingatAktif
    ) { on ->
        saveHafalanState(hafalanState().copy(pengingatAktif = on))
        if (on) ensureNotificationPermission()
        AdhanScheduler.scheduleAll(this)
        toast(
            if (on) "Pengingat murajaah aktif"
            else "Pengingat murajaah mati"
        )
        showScreen(Screen.HAFALAN)
    })
    if (hafalan.pengingatAktif) {
        reminderCard.addView(spacer(4))
        reminderCard.addView(hafalanChoiceRow(
            HafalanLogic.PILIHAN_JAM_PENGINGAT.map {
                HafalanLogic.labelJamPengingat(it)
            },
            HafalanLogic.PILIHAN_JAM_PENGINGAT
                .indexOf(hafalan.menitPengingat)
        ) { index ->
            saveHafalanState(
                hafalanState().copy(
                    menitPengingat =
                        HafalanLogic.PILIHAN_JAM_PENGINGAT[index]
                )
            )
            AdhanScheduler.scheduleAll(this)
            showScreen(Screen.HAFALAN)
        })
    }
    col.addView(reminderCard)

    if (hafalan.targets.isNotEmpty()) {
        col.addView(spacer(16))
        col.addView(actionButton(
            "Hapus data hafalan", R.drawable.ic_trash,
            themed("#F7E3E3"), themed("#9B2C2C")
        ) { konfirmasiHapusDataHafalan() })
    }
    return scroll
}

internal fun MainActivity.hafalanTargetCard(
    state: HafalanLogic.State, target: HafalanLogic.Target
): View {
    val info = QuranData.surah(target.surah)
    val kemajuan = HafalanLogic.kemajuanTarget(state, target)
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    val kepala = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    kepala.addView(
        iconCircle(
            R.drawable.ic_book, 44, 22,
            themed("#DFF3E4"), greenText
        ),
        LinearLayout.LayoutParams(dp(44), dp(44))
    )
    val judul = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), 0, dp(8), 0)
    }
    judul.addView(text(
        info.latinName, 15.5f, ink, bold = true
    ).apply { maxLines = 1 })
    judul.addView(text(
        if (target.dari == 1 && target.sampai == info.ayahCount) {
            "Seluruh surah, ${info.ayahCount} ayat"
        } else {
            "Ayat ${target.dari} sampai ${target.sampai}"
        },
        12.5f, muted
    ).apply { maxLines = 1 })
    kepala.addView(
        judul,
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
    )
    val hapus = icon(
        R.drawable.ic_trash, 22, muted, "Hapus target ${info.latinName}"
    ).apply {
        isClickable = true
        isFocusable = true
        setPadding(dp(11), dp(11), dp(11), dp(11))
        setOnClickListener { konfirmasiHapusTarget(target) }
    }
    kepala.addView(hapus, LinearLayout.LayoutParams(dp(44), dp(44)))
    card.addView(kepala)
    card.addView(spacer(10))
    card.addView(hafalanProgressBar(kemajuan.persenLancar))
    card.addView(spacer(6))
    card.addView(text(
        "${kemajuan.lancar} dari ${kemajuan.totalAyat} ayat " +
            "lancar (${kemajuan.persenLancar}%)",
        12.5f, muted
    ))
    card.addView(spacer(10))
    card.addView(actionButton(
        "Hafalkan ayat demi ayat", R.drawable.ic_play,
        tealBg, Color.WHITE
    ) {
        mulaiSesiHafalan(
            "Hafalan ${info.latinName}", target.ayatList()
        )
    })
    return card
}

internal fun MainActivity.mulaiSesiHafalan(
    judul: String, ayat: List<Pair<Int, Int>>
) {
    if (ayat.isEmpty()) return
    state.hafalanSesiJudul = judul
    state.hafalanSesiAyat = ayat
    state.hafalanSesiIndex = 0
    state.hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
    showScreen(Screen.HAFALAN_SESI)
}

internal fun MainActivity.tambahTargetHafalan(surah: Int, dari: Int, sampai: Int) {
    saveHafalanState(
        HafalanLogic.tambahTarget(
            hafalanState(), surah, dari, sampai, LocalDate.now()
        )
    )
    toast(
        "Target ${QuranData.surah(surah).latinName} ditambahkan"
    )
    showScreen(Screen.HAFALAN)
}

internal fun MainActivity.pilihSurahTarget() {
    val labels = QuranData.SURAHS.map {
        "${it.number}. ${it.latinName} (${it.ayahCount} ayat)"
    }.toTypedArray()
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Pilih surah target"))
        .setItems(labels) { _, which ->
            pilihRentangTarget(QuranData.SURAHS[which].number)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.pilihRentangTarget(surah: Int) {
    val info = QuranData.surah(surah)
    val box = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(20), dp(8), dp(20), dp(4))
    }
    box.addView(text(
        "${info.latinName} punya ${info.ayahCount} ayat. " +
            "Pilih rentang ayat yang ingin dihafal, atau " +
            "seluruh surah.",
        13.5f, ink
    ).apply { setLineSpacing(0f, 1.35f) })
    box.addView(spacer(12))
    fun numberField(label: String, value: Int): EditText {
        box.addView(text(label, 13f, muted, bold = true))
        val field = EditText(this).apply {
            setText(value.toString())
            setSelection(text.length)
            textSize = 16f
            setTextColor(ink)
            setHintTextColor(muted)
            background = roundedBg(themed("#EAF4F2"), 14f)
            inputType = InputType.TYPE_CLASS_NUMBER
            maxLines = 1
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
            minimumHeight = dp(52)
        }
        box.addView(field)
        box.addView(spacer(10))
        return field
    }
    val dariField = numberField("Dari ayat", 1)
    val sampaiField = numberField("Sampai ayat", info.ayahCount)
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Target ${info.latinName}"))
        .setView(box)
        .setPositiveButton(Lang.tr("Simpan target")) { _, _ ->
            val dari = dariField.text.toString().toIntOrNull() ?: 1
            val sampai = sampaiField.text.toString().toIntOrNull()
                ?: info.ayahCount
            tambahTargetHafalan(surah, dari, sampai)
        }
        .setNeutralButton(Lang.tr("Seluruh surah")) { _, _ ->
            tambahTargetHafalan(surah, 1, info.ayahCount)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.konfirmasiHapusTarget(target: HafalanLogic.Target) {
    val info = QuranData.surah(target.surah)
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Hapus target ${info.latinName}?"))
        .setMessage(
            "Target ayat ${target.dari} sampai ${target.sampai} " +
                "dan jadwal murajaahnya dihapus dari HP ini. " +
                "Target lain tidak berubah."
        )
        .setPositiveButton(Lang.tr("Hapus target")) { _, _ ->
            saveHafalanState(
                HafalanLogic.hapusTarget(hafalanState(), target.id)
            )
            AdhanScheduler.scheduleAll(this)
            toast("Target ${info.latinName} dihapus")
            showScreen(Screen.HAFALAN)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.konfirmasiHapusDataHafalan() {
    QiblatDialogBuilder(this)
        .setTitle(Lang.tr("Hapus data hafalan?"))
        .setMessage(
            "Semua target hafalan, jadwal murajaah, kemajuan, " +
                "dan runtunan latihan dihapus dari HP ini. " +
                "Data lain seperti jadwal dan catatan tidak " +
                "berubah. Tindakan ini tidak dapat dibatalkan."
        )
        .setPositiveButton(Lang.tr("Hapus data hafalan")) { _, _ ->
            getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
                .edit().remove(HafalanLogic.PREFS_KEY).apply()
            AdhanScheduler.scheduleAll(this)
            toast("Data hafalan dihapus")
            showScreen(Screen.HAFALAN)
        }
        .setNegativeButton(Lang.tr("Batal"), null)
        .show()
}

internal fun MainActivity.buildHafalanSesi(): View {
    val (scroll, col) = scrollColumn()
    col.addView(screenHeader(state.hafalanSesiJudul) {
        goBackOr(Screen.HAFALAN)
    })
    col.addView(spacer(12))

    if (state.hafalanSesiAyat.isEmpty() ||
        state.hafalanSesiIndex >= state.hafalanSesiAyat.size
    ) {
        val selesai = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(darkGreen, 22f)
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        val doneStar = icon(
            R.drawable.ic_star, 34, gold, "Sesi selesai"
        )
        selesai.addView(
            doneStar, LinearLayout.LayoutParams(dp(34), dp(34))
        )
        popIn(doneStar, 120L)
        selesai.addView(spacer(8))
        selesai.addView(text(
            "Sesi selesai", 19f, Color.WHITE, bold = true
        ))
        selesai.addView(spacer(6))
        selesai.addView(text(
            "Barakallahu fiik. Jadwal murajaah berikutnya " +
                "sudah diatur mengikuti penilaianmu.",
            13.5f, themed("#CFE8D8")
        ).apply { setLineSpacing(0f, 1.35f) })
        col.addView(selesai)
        col.addView(spacer(14))
        col.addView(actionButton(
            "Kembali ke Hafalan", R.drawable.ic_chevron_left,
            tealBg, Color.WHITE
        ) { goBackOr(Screen.HAFALAN) })
        return scroll
    }

    val (surah, ayah) = state.hafalanSesiAyat[state.hafalanSesiIndex]
    val info = QuranData.surah(surah)
    val total = state.hafalanSesiAyat.size

    col.addView(text(
        "Ayat ${state.hafalanSesiIndex + 1} dari $total",
        13f, muted, bold = true
    ))
    col.addView(spacer(6))
    col.addView(
        hafalanProgressBar(
            (state.hafalanSesiIndex + 1) * 100 / total
        )
    )
    col.addView(spacer(14))

    // Kartu ayat: utuh menyambung dari kanan saat ditampilkan;
    // mode sembunyi hanya menyembunyikan tampilan.
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }
    card.addView(text(
        "QS. ${info.latinName} ayat $ayah",
        12.5f, teal, bold = true
    ))
    card.addView(spacer(10))
    val rawArabic = quranArabic()[surah]?.getOrNull(ayah - 1)
    val displayArabic = rawArabic?.let {
        QuranData.displayAyahText(surah, ayah, it)
    }
    when (state.hafalanSembunyi) {
        HafalanLogic.Sembunyi.TAMPIL -> {
            if (ayah == 1 && QuranData.hasBasmalahHeader(surah)) {
                card.addView(
                    arabicText(QuranData.BASMALAH, 24f, muted)
                )
                card.addView(spacer(6))
            }
            if (displayArabic != null) {
                card.addView(arabicText(displayArabic, 30f, ink))
            }
            val translation =
                quranTranslation()[surah]?.getOrNull(ayah - 1)
            if (translation != null) {
                card.addView(spacer(10))
                card.addView(text(translation, 13.5f, muted).apply {
                    setLineSpacing(0f, 1.4f)
                })
            }
        }
        HafalanLogic.Sembunyi.PETUNJUK -> {
            if (displayArabic != null) {
                card.addView(arabicText(
                    HafalanLogic.petunjukKataAwal(displayArabic),
                    30f, ink
                ))
            }
            card.addView(spacer(10))
            card.addView(text(
                "Itu kata awalnya. Coba lanjutkan dari ingatan, " +
                    "lalu ketuk Tampil untuk memeriksa.",
                13.5f, muted
            ).apply { setLineSpacing(0f, 1.35f) })
        }
        HafalanLogic.Sembunyi.SEMBUNYI -> {
            card.addView(
                iconCircle(
                    R.drawable.ic_book, 52, 26,
                    themed("#EAF4F2"), teal
                ),
                LinearLayout.LayoutParams(dp(52), dp(52)).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                }
            )
            card.addView(spacer(10))
            card.addView(text(
                "Ayat disembunyikan. Bacakan dari ingatan, " +
                    "lalu ketuk Tampil untuk memeriksa.",
                14f, ink
            ).apply {
                gravity = Gravity.CENTER
                setLineSpacing(0f, 1.35f)
            })
        }
    }
    col.addView(card)
    col.addView(spacer(12))

    col.addView(hafalanChoiceRow(
        HafalanLogic.Sembunyi.entries.map { it.label },
        state.hafalanSembunyi.ordinal
    ) { index ->
        state.hafalanSembunyi = HafalanLogic.Sembunyi.entries[index]
        showScreen(Screen.HAFALAN_SESI)
    })
    col.addView(spacer(12))

    // Dengar murottal ayat ini berulang, atau berhenti.
    val dengarRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    dengarRow.addView(
        compactActionButton("Dengar ayat", R.drawable.ic_headphones) {
            playMurottal(
                surah, ayah, ayah, ayah,
                sessionRepeats = 3,
                touchReadingPosition = false
            )
        },
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ).apply { setMargins(0, 0, dp(5), 0) }
    )
    dengarRow.addView(
        compactActionButton("Berhenti", R.drawable.ic_stop) {
            MurottalService.send(
                this,
                Intent(this, MurottalService::class.java).apply {
                    action = MurottalService.ACTION_STOP
                }
            )
        },
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ).apply { setMargins(dp(5), 0, 0, 0) }
    )
    col.addView(dengarRow)
    col.addView(spacer(16))

    col.addView(text(
        "Bagaimana hafalanmu untuk ayat ini?",
        16f, ink, bold = true
    ))
    col.addView(spacer(4))
    col.addView(text(
        "Nilai dengan jujur untuk dirimu sendiri. " +
            "Jadwal murajaah berikutnya mengikuti pilihanmu.",
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    col.addView(spacer(10))

    val nilaiRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val pilihan = listOf(
        Triple(
            HafalanLogic.Penilaian.LANCAR,
            themed("#DFF3E4"), greenText
        ),
        Triple(
            HafalanLogic.Penilaian.RAGU,
            themed("#FFF3D6"), themed("#9A6B12")
        ),
        Triple(
            HafalanLogic.Penilaian.ULANG,
            themed("#F7E3E3"), themed("#9B2C2C")
        )
    )
    for ((index, item) in pilihan.withIndex()) {
        val (penilaian, bg, fg) = item
        val btn = text(penilaian.label, 13.5f, fg, bold = true)
            .apply {
                gravity = Gravity.CENTER
                background = roundedBg(bg, 16f)
                setPadding(dp(6), dp(12), dp(6), dp(12))
                minimumHeight = dp(56)
                maxLines = 2
                contentDescription = penilaian.label
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    nilaiAyatHafalan(surah, ayah, penilaian)
                }
            }
        val lp = LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        )
        lp.setMargins(
            if (index == 0) 0 else dp(4), 0,
            if (index == pilihan.lastIndex) 0 else dp(4), 0
        )
        nilaiRow.addView(btn, lp)
    }
    col.addView(nilaiRow)
    col.addView(spacer(12))

    // Pindah ayat tanpa menilai.
    val navRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    navRow.addView(
        compactActionButton(
            "Sebelumnya", R.drawable.ic_chevron_left
        ) {
            if (state.hafalanSesiIndex > 0) {
                state.hafalanSesiIndex--
                state.hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
                showScreen(Screen.HAFALAN_SESI)
            }
        },
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ).apply { setMargins(0, 0, dp(5), 0) }
    )
    navRow.addView(
        compactActionButton("Lewati ayat", R.drawable.ic_chevron_right) {
            state.hafalanSesiIndex++
            state.hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
            showScreen(Screen.HAFALAN_SESI)
        },
        LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ).apply { setMargins(dp(5), 0, 0, 0) }
    )
    col.addView(navRow)
    return scroll
}

internal fun MainActivity.nilaiAyatHafalan(
    surah: Int, ayah: Int, penilaian: HafalanLogic.Penilaian
) {
    val today = LocalDate.now()
    val hafalan = HafalanLogic.nilai(
        hafalanState(), surah, ayah, penilaian, today
    )
    saveHafalanState(hafalan)
    val jatuhTempo = hafalan.ayat[surah to ayah]
        ?.jatuhTempoEpochDay ?: today.toEpochDay()
    toast(
        when (penilaian) {
            HafalanLogic.Penilaian.LANCAR ->
                "Alhamdulillah, " +
                    HafalanLogic.labelJatuhTempo(jatuhTempo, today)
            HafalanLogic.Penilaian.RAGU ->
                "Tidak apa-apa, " +
                    HafalanLogic.labelJatuhTempo(jatuhTempo, today)
            HafalanLogic.Penilaian.ULANG ->
                "Pelan-pelan saja, " +
                    HafalanLogic.labelJatuhTempo(jatuhTempo, today)
        }
    )
    state.hafalanSesiIndex++
    state.hafalanSembunyi = HafalanLogic.Sembunyi.TAMPIL
    showScreen(Screen.HAFALAN_SESI)
}
