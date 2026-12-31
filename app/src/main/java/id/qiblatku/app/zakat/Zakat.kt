package id.qiblatku.app.zakat

import android.content.Context
import android.graphics.Color
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import java.util.Locale
import id.qiblatku.app.*
import id.qiblatku.app.adhan.*
import id.qiblatku.app.animation.*
import id.qiblatku.app.backup.*
import id.qiblatku.app.belajar.*
import id.qiblatku.app.calendar.*
import id.qiblatku.app.developer.*
import id.qiblatku.app.hafalan.*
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

/**
 * Kalkulator zakat bersumber BAZNAS dan Kementerian Agama.
 * Fungsi di berkas ini adalah extension function MainActivity;
 * keadaan bersama tetap di MainActivity (internal).
 */

// ---- Kalkulator zakat ----

internal fun MainActivity.parseMoneyInput(value: String): Double =
    value.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0

/** Masukan angka berlabel dengan target sentuh besar. */
internal fun MainActivity.numberInput(
    label: String, initial: String, decimal: Boolean,
    onChange: (String) -> Unit
): View {
    val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
    box.addView(text(label, 13f, muted, bold = true))
    box.addView(spacer(4))
    val input = EditText(this).apply {
        setText(initial)
        hint = "0"
        textSize = 16f
        setTextColor(ink)
        setHintTextColor(muted)
        background = roundedBg(themed("#F1E4C8"), 14f)
        inputType = InputType.TYPE_CLASS_NUMBER or
            if (decimal) InputType.TYPE_NUMBER_FLAG_DECIMAL else 0
        maxLines = 1
        setPadding(dp(14), dp(12), dp(14), dp(12))
        contentDescription = label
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
    box.addView(input)
    return box
}

/**
 * Kartu hasil zakat (v2.7.2): hijau Qiblatku, angka hasil
 * menghitung naik dengan animasi halus, status wajib/belum,
 * lalu langkah hitung bernomor bahasa awam. Ukuran huruf
 * mengikuti pengaturan huruf aplikasi (sp).
 */
internal fun MainActivity.zakatResultCard(
    status: String,
    wajib: Boolean,
    duePrefix: String,
    dueAmount: Double,
    dueSuffix: String,
    steps: List<String>
): View {
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(darkGreen, 24f)
        setPadding(dp(18), dp(16), dp(18), dp(16))
    }
    val topRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    topRow.addView(
        text("Zakat yang dikeluarkan", 12.5f, goldOnGreen, bold = true)
            .apply { maxLines = 1 },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
    )
    topRow.addView(text(
        if (wajib) "Mencapai nisab" else "Belum wajib",
        11.5f, onGold, bold = true
    ).apply {
        maxLines = 1
        background = roundedBg(gold, 999f)
        setPadding(dp(10), dp(5), dp(10), dp(5))
    })
    card.addView(topRow)
    card.addView(spacer(6))
    val dueText = text(
        duePrefix + ZakatLogic.formatRupiah(dueAmount) + dueSuffix,
        26f, Color.WHITE, bold = true
    ).apply { maxLines = 2 }
    card.addView(dueText)
    // Animasi angka menghitung naik 0 -> hasil, sekali tampil.
    if (dueAmount > 0 && animationsEnabled()) {
        val animator = android.animation.ValueAnimator.ofFloat(
            0f, dueAmount.toFloat()
        )
        animator.duration = 900L
        animator.interpolator =
            android.view.animation.DecelerateInterpolator()
        animator.addUpdateListener { anim ->
            val value = (anim.animatedValue as Float).toDouble()
            dueText.text = duePrefix +
                ZakatLogic.formatRupiah(value) + dueSuffix
        }
        dueText.post { animator.start() }
    }
    card.addView(spacer(6))
    card.addView(text(status, 13f, Color.WHITE).apply {
        setLineSpacing(0f, 1.35f)
    })
    card.addView(spacer(12))
    card.addView(text("Cara menghitungnya", 13f, goldOnGreen, bold = true))
    card.addView(spacer(6))
    for ((index, step) in steps.withIndex()) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        row.addView(text(
            (index + 1).toString(), 12f, onGold, bold = true
        ).apply {
            gravity = Gravity.CENTER
            background = roundedBg(gold, 999f)
        }, LinearLayout.LayoutParams(dp(24), dp(24)))
        row.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
        row.addView(text(step, 13f, Color.WHITE).apply {
            setLineSpacing(0f, 1.35f)
        }, LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
        ))
        card.addView(row)
        if (index < steps.lastIndex) card.addView(spacer(8))
    }
    return card
}

internal fun MainActivity.buildZakat(): View {
    val (scroll, col) = scrollColumn()
    val settings = ZakatSettings(this)
    col.addView(screenHeader("Zakat") { goBackOr(Screen.HOME) })
    col.addView(spacer(6))
    col.addView(text(
        "Bantu hitung zakat penghasilan, tabungan/emas, dan " +
            "fitrah mengikuti cara BAZNAS dan Kementerian Agama. " +
            "Hasilnya perkiraan, bukan fatwa.",
        12.5f, muted
    ).apply {
        setPadding(dp(54), 0, 0, 0)
        setLineSpacing(0f, 1.35f)
    })
    col.addView(spacer(14))

    val goldPrice = settings.goldPrice.toDouble()
    val nisab = ZakatLogic.nisabRupiah(goldPrice)

    // Kartu nisab ringkas di atas, senada kartu Al-Qur'an Beranda.
    val hero = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(darkGreen, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    val heroHead = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    heroHead.addView(
        icon(R.drawable.ic_doa, 22, goldOnGreen, "Zakat"),
        LinearLayout.LayoutParams(dp(22), dp(22))
    )
    heroHead.addView(View(this), LinearLayout.LayoutParams(dp(10), 1))
    heroHead.addView(text(
        "Nisab 85 gram emas", 16f, Color.WHITE, bold = true
    ).apply { maxLines = 1 })
    hero.addView(heroHead)
    hero.addView(spacer(6))
    hero.addView(text(
        ZakatLogic.formatRupiah(nisab) + " per tahun, atau " +
            ZakatLogic.formatRupiah(nisab / 12) + " per bulan. " +
            "Kadar zakatnya 2,5%. Harga emas acuan " +
            ZakatLogic.formatRupiah(goldPrice) + " per gram, " +
            "bisa diubah di bawah.",
        13f, themed("#CFE8D8")
    ).apply { setLineSpacing(0f, 1.35f) })
    col.addView(hero)
    col.addView(spacer(14))

    col.addView(segmentedRow(
        listOf("Penghasilan", "Tabungan", "Fitrah"),
        listOf("penghasilan", "tabungan", "fitrah").indexOf(state.zakatTab)
    ) { index ->
        state.zakatTab = listOf("penghasilan", "tabungan", "fitrah")[index]
        showScreen(Screen.ZAKAT)
    })
    col.addView(spacer(14))

    var shareTextContent = ""
    when (state.zakatTab) {
        "tabungan" -> {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(cardColor, 22f)
                setPadding(dp(16), dp(14), dp(16), dp(14))
            }
            card.addView(sectionHeader(R.drawable.ic_doa, "Zakat tabungan/emas"))
            card.addView(spacer(4))
            card.addView(text(
                "Untuk tabungan, emas, dan harta simpanan yang " +
                    "sudah dimiliki satu tahun (haul).",
                12f, muted
            ).apply { setLineSpacing(0f, 1.35f) })
            card.addView(spacer(10))
            card.addView(numberInput(
                "Total tabungan & emas (Rp)", state.zakatWealth, decimal = false
            ) { state.zakatWealth = it })
            card.addView(switchRow(
                "Sudah mencapai haul (satu tahun)", state.zakatHaul
            ) { on ->
                state.zakatHaul = on
                showScreen(Screen.ZAKAT)
            })
            card.addView(actionButton(
                "Hitung", R.drawable.ic_check, tealBg, Color.WHITE
            ) { showScreen(Screen.ZAKAT) })
            col.addView(card)
            col.addView(spacer(12))
            val result = ZakatLogic.wealthZakat(
                parseMoneyInput(state.zakatWealth), goldPrice, state.zakatHaul
            )
            val status = when {
                !state.zakatHaul -> "Belum mencapai haul satu tahun, " +
                    "zakat belum wajib menurut hitungan ini."
                result.wajib -> "Harta mencapai nisab dan haul, " +
                    "zakat wajib menurut hitungan ini."
                else -> "Harta di bawah nisab, belum wajib zakat " +
                    "menurut hitungan ini."
            }
            shareTextContent = "Zakat tabungan/emas Qiblatku\n" +
                "Harta: ${ZakatLogic.formatRupiah(result.base)}\n" +
                "Nisab 85 gram emas: ${ZakatLogic.formatRupiah(result.nisab)}\n" +
                "Zakat 2,5%: ${ZakatLogic.formatRupiah(result.due)}\n" +
                "Cara hitung mengikuti BAZNAS/Kementerian Agama. " +
                "Perkiraan bantu hitung, bukan fatwa."
            col.addView(zakatResultCard(
                status = status,
                wajib = result.wajib,
                duePrefix = "",
                dueAmount = result.due,
                dueSuffix = " per tahun",
                steps = listOf(
                    "Harta simpananmu " +
                        ZakatLogic.formatRupiah(result.base) + ".",
                    "Nisabnya 85 gram emas: 85 x " +
                        ZakatLogic.formatRupiah(goldPrice) + " = " +
                        ZakatLogic.formatRupiah(nisab) + ".",
                    if (state.zakatHaul) {
                        "Harta sudah dimiliki satu tahun (haul)."
                    } else {
                        "Harta belum genap satu tahun (haul), " +
                            "jadi belum wajib."
                    },
                    "Zakatnya 2,5% x " +
                        ZakatLogic.formatRupiah(result.base) + " = " +
                        ZakatLogic.formatRupiah(result.due) + "."
                )
            ))
        }
        "fitrah" -> {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(cardColor, 22f)
                setPadding(dp(16), dp(14), dp(16), dp(14))
            }
            card.addView(sectionHeader(R.drawable.ic_doa, "Zakat fitrah"))
            card.addView(spacer(4))
            card.addView(text(
                "Untuk setiap jiwa, ditunaikan pada bulan Ramadhan " +
                    "sebelum sholat Idulfitri. Takarannya 2,5 kg " +
                    "beras per jiwa.",
                12f, muted
            ).apply { setLineSpacing(0f, 1.35f) })
            card.addView(spacer(10))
            card.addView(numberInput(
                "Jumlah jiwa", state.zakatPersons, decimal = false
            ) { state.zakatPersons = it })
            card.addView(spacer(10))
            card.addView(numberInput(
                "Beras per jiwa (kg)", state.zakatKgPerPerson, decimal = true
            ) { state.zakatKgPerPerson = it })
            card.addView(spacer(12))
            card.addView(actionButton(
                "Hitung", R.drawable.ic_check, tealBg, Color.WHITE
            ) { showScreen(Screen.ZAKAT) })
            col.addView(card)
            col.addView(spacer(12))
            val persons = state.zakatPersons.filter { it.isDigit() }
                .toIntOrNull() ?: 0
            val kgPerPerson = state.zakatKgPerPerson.replace(',', '.')
                .toDoubleOrNull() ?: ZakatLogic.DEFAULT_FITRAH_KG
            val riceKg = ZakatLogic.fitrahRiceKg(persons, kgPerPerson)
            val money = ZakatLogic.fitrahMoney(
                persons, settings.ricePrice.toDouble(), kgPerPerson
            )
            fun kgLabel(value: Double): String =
                if (value == value.toLong().toDouble()) {
                    value.toLong().toString()
                } else {
                    String.format(Locale.US, "%.1f", value)
                        .replace('.', ',')
                }
            shareTextContent = "Zakat fitrah Qiblatku\n" +
                "$persons jiwa x ${kgLabel(kgPerPerson)} kg = " +
                "${kgLabel(riceKg)} kg beras, atau " +
                "${ZakatLogic.formatRupiah(money)} " +
                "(beras ${ZakatLogic.formatRupiah(settings.ricePrice.toDouble())}/kg).\n" +
                "Cara hitung mengikuti BAZNAS/Kementerian Agama. " +
                "Perkiraan bantu hitung, bukan fatwa."
            col.addView(zakatResultCard(
                status = "Fitrah ${kgLabel(riceKg)} kg beras untuk " +
                    "$persons jiwa, atau uang senilai harga " +
                    "berasnya.",
                wajib = persons > 0,
                duePrefix = "${kgLabel(riceKg)} kg beras atau ",
                dueAmount = money,
                dueSuffix = "",
                steps = listOf(
                    "Jumlah jiwa yang ditanggung: $persons jiwa.",
                    "Tiap jiwa ${kgLabel(kgPerPerson)} kg beras, " +
                        "jadi $persons x ${kgLabel(kgPerPerson)} kg = " +
                        "${kgLabel(riceKg)} kg beras.",
                    "Bila dibayar uang: ${kgLabel(riceKg)} kg x " +
                        ZakatLogic.formatRupiah(
                            settings.ricePrice.toDouble()
                        ) + " per kg = " +
                        ZakatLogic.formatRupiah(money) + ".",
                    "Harga beras mengikuti harga setempat; " +
                        "penetapan daerah bisa berbeda."
                )
            ))
        }
        else -> {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedBg(cardColor, 22f)
                setPadding(dp(16), dp(14), dp(16), dp(14))
            }
            card.addView(sectionHeader(R.drawable.ic_doa, "Zakat penghasilan"))
            card.addView(spacer(4))
            card.addView(text(
                "Untuk gaji, honor, dan penghasilan rutin. " +
                    "Dihitung dari penghasilan kotor sebelum " +
                    "dipotong pengeluaran.",
                12f, muted
            ).apply { setLineSpacing(0f, 1.35f) })
            card.addView(spacer(10))
            card.addView(numberInput(
                "Penghasilan per bulan (Rp)", state.zakatIncome, decimal = false
            ) { state.zakatIncome = it })
            card.addView(spacer(10))
            card.addView(segmentedRow(
                listOf("Bulanan", "Tahunan"), if (state.zakatMonthly) 0 else 1
            ) { index ->
                state.zakatMonthly = index == 0
                showScreen(Screen.ZAKAT)
            })
            card.addView(spacer(12))
            card.addView(actionButton(
                "Hitung", R.drawable.ic_check, tealBg, Color.WHITE
            ) { showScreen(Screen.ZAKAT) })
            col.addView(card)
            col.addView(spacer(12))
            val result = ZakatLogic.incomeZakat(
                parseMoneyInput(state.zakatIncome), goldPrice, state.zakatMonthly
            )
            val period = if (state.zakatMonthly) "bulan" else "tahun"
            val status = if (result.wajib) {
                "Penghasilan mencapai nisab, zakat wajib " +
                    "menurut hitungan ini."
            } else {
                "Penghasilan di bawah nisab, belum wajib zakat " +
                    "menurut hitungan ini."
            }
            shareTextContent = "Zakat penghasilan Qiblatku\n" +
                "Penghasilan per $period: " +
                "${ZakatLogic.formatRupiah(result.base)}\n" +
                "Nisab per $period: ${ZakatLogic.formatRupiah(result.nisab)}\n" +
                "Zakat 2,5%: ${ZakatLogic.formatRupiah(result.due)}\n" +
                "Cara hitung mengikuti BAZNAS/Kementerian Agama. " +
                "Perkiraan bantu hitung, bukan fatwa."
            col.addView(zakatResultCard(
                status = status,
                wajib = result.wajib,
                duePrefix = "",
                dueAmount = result.due,
                dueSuffix = " per $period",
                steps = listOf(
                    "Penghasilanmu " +
                        ZakatLogic.formatRupiah(result.base) +
                        " per $period.",
                    "Nisabnya 85 gram emas: " +
                        ZakatLogic.formatRupiah(nisab) +
                        " per tahun, atau " +
                        ZakatLogic.formatRupiah(nisab / 12) +
                        " per bulan.",
                    if (result.wajib) {
                        "Penghasilan mencapai nisab per $period " +
                            "sebesar " +
                            ZakatLogic.formatRupiah(result.nisab) + "."
                    } else {
                        "Penghasilan belum mencapai nisab per " +
                            "$period sebesar " +
                            ZakatLogic.formatRupiah(result.nisab) + "."
                    },
                    "Zakatnya 2,5% x " +
                        ZakatLogic.formatRupiah(result.base) + " = " +
                        ZakatLogic.formatRupiah(result.due) +
                        " per $period."
                )
            ))
        }
    }
    col.addView(spacer(12))
    // Salin | Bagikan, sama lebar.
    val copyShare = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
    }
    val copyBtn = actionButton(
        "Salin hasil", R.drawable.ic_copy, themed("#EAF4F2"), teal
    ) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE)
            as android.content.ClipboardManager
        clipboard.setPrimaryClip(
            android.content.ClipData.newPlainText(
                "Hasil zakat Qiblatku", shareTextContent
            )
        )
        toast("Hasil zakat disalin")
    }
    val shareBtn = actionButton(
        "Bagikan hasil", R.drawable.ic_share, themed("#EAF4F2"), teal
    ) { shareText(shareTextContent, "Bagikan hasil zakat") }
    val lpCopy = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    lpCopy.setMargins(0, 0, dp(4), 0)
    val lpShare = LinearLayout.LayoutParams(
        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f
    )
    lpShare.setMargins(dp(4), 0, 0, 0)
    copyShare.addView(copyBtn, lpCopy)
    copyShare.addView(shareBtn, lpShare)
    col.addView(copyShare)
    col.addView(spacer(16))

    // Harga acuan yang dapat diubah pengguna
    val priceCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    priceCard.addView(sectionHeader(R.drawable.ic_doa, "Harga acuan"))
    priceCard.addView(spacer(4))
    priceCard.addView(text(
        "Nilai awal contoh, bukan harga pasar terkini. " +
            "Periksa harga emas dan beras hari ini, lalu ubah " +
            "sesuai harga setempat.",
        12f, muted
    ).apply { setLineSpacing(0f, 1.35f) })
    priceCard.addView(spacer(10))
    var goldInput = settings.goldPrice.toString()
    var riceInput = settings.ricePrice.toString()
    priceCard.addView(numberInput(
        "Harga emas per gram (Rp)", goldInput, decimal = false
    ) { goldInput = it })
    priceCard.addView(spacer(10))
    priceCard.addView(numberInput(
        "Harga beras per kg (Rp)", riceInput, decimal = false
    ) { riceInput = it })
    priceCard.addView(spacer(12))
    priceCard.addView(actionButton(
        "Simpan Harga & Hitung", R.drawable.ic_check, tealBg, Color.WHITE
    ) {
        settings.goldPrice = parseMoneyInput(goldInput).toLong()
        settings.ricePrice = parseMoneyInput(riceInput).toLong()
        toast("Harga acuan disimpan")
        showScreen(Screen.ZAKAT)
    })
    col.addView(priceCard)
    col.addView(spacer(16))

    // Sumber cara perhitungan, bahasa awam.
    val sourceCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    sourceCard.addView(sectionHeader(R.drawable.ic_info, "Sumber cara hitung"))
    sourceCard.addView(spacer(6))
    sourceCard.addView(text(
        "Mengikuti BAZNAS dan Kementerian Agama. Nisab zakat " +
            "penghasilan dan tabungan/emas setara 85 gram emas, " +
            "kadarnya 2,5%. BAZNAS menetapkan nisab penghasilan " +
            "tahun 2026 sebesar Rp91.681.728 per tahun atau " +
            "Rp7.640.144 per bulan (SK Ketua BAZNAS Nomor 15 " +
            "Tahun 2026, mengacu Peraturan Menteri Agama Nomor " +
            "31 Tahun 2019 dan Fatwa MUI Nomor 3 Tahun 2003). " +
            "Zakat tabungan/emas wajib bila mencapai nisab dan " +
            "haul satu tahun. Zakat fitrah 2,5 kg atau 3,5 liter " +
            "beras per jiwa; BAZNAS RI menetapkan Rp50.000 per " +
            "jiwa untuk 1447 H/2026 M, sedangkan penetapan " +
            "Kementerian Agama daerah mengikuti harga beras " +
            "setempat. Di aplikasi ini nisab rupiah mengikuti " +
            "harga emas acuan yang kamu isi, jadi bisa berbeda " +
            "dari angka tetap BAZNAS. Ini bantu hitung, bukan " +
            "fatwa; untuk kepastian tanyakan lembaga amil atau " +
            "ulama setempat.",
        12.5f, muted
    ).apply { setLineSpacing(0f, 1.4f) })
    col.addView(sourceCard)
    col.addView(spacer(16))

    // Pengingat zakat tahunan Hijriah
    val reminderCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = roundedBg(cardColor, 22f)
        setPadding(dp(16), dp(14), dp(16), dp(14))
    }
    reminderCard.addView(sectionHeader(R.drawable.ic_bell, "Pengingat zakat"))
    reminderCard.addView(spacer(4))
    reminderCard.addView(text(
        "Notifikasi pukul 19.30 pada tanggal Hijriah pilihanmu, " +
            "setiap tahun.",
        12f, muted
    ))
    reminderCard.addView(switchRow(
        "Aktifkan pengingat zakat", settings.reminderEnabled
    ) { on ->
        settings.reminderEnabled = on
        ensureNotificationPermission()
        AdhanScheduler.scheduleAll(this)
    })
    reminderCard.addView(choiceRow(
        "Bulan Hijriah",
        BelajarLogic.HIJRI_MONTHS[settings.reminderMonth - 1],
        "Bulan Hijriah pengingat zakat"
    ) {
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Bulan Hijriah"))
            .setSingleChoiceItems(
                BelajarLogic.HIJRI_MONTHS.toTypedArray(),
                settings.reminderMonth - 1
            ) { dialog, which ->
                dialog.dismiss()
                settings.reminderMonth = which + 1
                AdhanScheduler.scheduleAll(this)
                showScreen(Screen.ZAKAT)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    })
    reminderCard.addView(choiceRow(
        "Tanggal Hijriah", settings.reminderDay.toString(),
        "Tanggal Hijriah pengingat zakat"
    ) {
        val days = (1..30).map { it.toString() }.toTypedArray()
        QiblatDialogBuilder(this)
            .setTitle(Lang.tr("Tanggal Hijriah"))
            .setSingleChoiceItems(days, settings.reminderDay - 1) {
                    dialog, which ->
                dialog.dismiss()
                settings.reminderDay = which + 1
                AdhanScheduler.scheduleAll(this)
                showScreen(Screen.ZAKAT)
            }
            .setNegativeButton(Lang.tr("Batal"), null)
            .show()
    })
    col.addView(reminderCard)
    return scroll
}
