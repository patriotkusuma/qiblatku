package id.qiblatku.app

import android.content.Context

/**
 * Bahasa antarmuka v2.0: Bahasa Indonesia (bawaan) dan English.
 *
 * Teks UI ditulis dalam Bahasa Indonesia di kode; [tr] menerjemahkannya
 * saat bahasa Inggris dipilih. Label pendek memakai kamus persis,
 * kalimat memakai penggantian frasa UI yang dikenal. Konten keagamaan
 * (arti do'a, terjemahan ayat, arti Asmaul Husna, judul do'a) tidak
 * diterjemahkan: teks yang sama persis dengan konten dilindungi, dan
 * kalimat tanpa frasa UI yang dikenal dibiarkan apa adanya.
 */
object Lang {
    const val PREF_KEY = "app_language"
    const val ID = "id"
    const val EN = "en"

    @Volatile
    var english: Boolean = false

    fun init(context: Context) {
        english = context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
            .getString(PREF_KEY, ID) == EN
    }

    fun setEnglish(context: Context, value: Boolean) {
        english = value
        context.getSharedPreferences("qiblatku", Context.MODE_PRIVATE)
            .edit().putString(PREF_KEY, if (value) EN else ID).apply()
    }

    /** Nama sholat mengikuti bahasa; indeks 0..5 seperti array Rust. */
    fun prayerName(index: Int): String =
        if (english) listOf("Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha")[index]
        else listOf("Subuh", "Syuruq", "Dzuhur", "Ashar", "Maghrib", "Isya")[index]

    fun prayerNames(): List<String> = (0..5).map { prayerName(it) }

    fun tr(s: String): String {
        if (!english || s.isBlank()) return s
        exact[s]?.let { return it }
        if (s in protectedContent) return s
        var out = s
        var changed = false
        for ((id, en) in phrases) {
            if (out.contains(id)) {
                out = out.replace(id, en)
                changed = true
            }
        }
        if (!changed) return s
        for ((id, en) in words) {
            out = out.replace(Regex("\\b" + Regex.escape(id) + "\\b"), en)
        }
        return out
    }

    /** Konten keagamaan yang tetap Bahasa Indonesia apa adanya. */
    private val protectedContent: Set<String> by lazy {
        val set = mutableSetOf<String>()
        runCatching {
            for (dua in DuaData.ALL) {
                set += dua.title; set += dua.translation; set += dua.category
            }
            set += DuaData.CATEGORIES
            for (name in BelajarData.ASMAUL_HUSNA) {
                set += name.meaning; set += name.latin
            }
            for (hadith in BelajarData.HADITHS) set += hadith.translation
        }
        set
    }

    private val exact: Map<String, String> = mapOf(
        // Tentang pengembang & kontak kolaborasi (v2.2.2)
        "Tentang pengembang" to "About the developer",
        "Kenalan dan hubungi Patriot Kusuma Sejati" to
            "Meet and contact Patriot Kusuma Sejati",
        "Kritik, saran, koreksi isi, dan kolaborasi" to
            "Feedback, suggestions, content corrections, collaboration",
        "Pengembang Qiblatku • Software engineer, Yogyakarta" to
            "Qiblatku developer • Software engineer, Yogyakarta",
        "Gratis" to "Free",
        "Tanpa iklan" to "No ads",
        "Tanpa akun" to "No account",
        "Assalamu'alaikum. Qiblatku saya bangun agar jadwal " +
            "sholat, Al-Qur'an, dan belajar tajwid mudah dipakai " +
            "siapa saja, termasuk di HP sederhana, tanpa iklan " +
            "dan tanpa akun. Semoga bermanfaat dan menjadi " +
            "amal jariyah bagi kita semua." to
            "Assalamu'alaikum. I built Qiblatku so prayer times, " +
            "the Qur'an, and tajwid learning are easy for anyone " +
            "to use, including on a simple phone, with no ads " +
            "and no account. May it be beneficial and a lasting " +
            "charity for us all.",
        "Mari silaturahmi" to "Let's stay in touch",
        "Kritik, saran, dan koreksi isi sangat saya sambut. " +
            "Khusus untuk para ustadz dan guru: bila ada materi " +
            "yang keliru atau bisa diperbaiki, mohon berkenan " +
            "mengabari saya langsung. Itu bantuan besar agar " +
            "aplikasi ini makin benar dan bermanfaat." to
            "Feedback, suggestions, and content corrections are " +
            "warmly welcome. Especially for ustadz and teachers: " +
            "if any material is mistaken or could be improved, " +
            "please let me know directly. It is a great help in " +
            "making this app more correct and beneficial.",
        "Pengembang, desainer, dan penerjemah yang ingin " +
            "berkolaborasi juga dipersilakan menghubungi saya." to
            "Developers, designers, and translators who would " +
            "like to collaborate are also welcome to contact me.",
        "Hubungi saya" to "Contact me",
        "Ketuk kartu untuk membuka. Email terisi subjek dan " +
            "contoh isi, tinggal dilengkapi." to
            "Tap a card to open it. The email comes with a " +
            "subject and a sample message to complete.",
        "Kritik, saran, koreksi isi, kolaborasi" to
            "Feedback, suggestions, corrections, collaboration",
        "Profil dan proyek lain" to "Profile and other projects",
        "Kode Qiblatku" to "Qiblatku code",
        "Kode sumber Qiblatku, silakan berkolaborasi" to
            "Qiblatku source code, collaboration welcome",
        "Sapaan dan kabar terbaru" to "Greetings and latest news",
        "Situs pribadi" to "Personal site",
        "Profil dan tulisan pribadi" to "Profile and personal writing",
        "Salin alamat email" to "Copy email address",
        "Gratis, tanpa donasi" to "Free, no donations",
        "Qiblatku tidak menerima donasi lewat aplikasi. " +
            "Dukungan terbaik adalah kritik, saran, koreksi " +
            "isi, dan doa." to
            "Qiblatku does not accept donations through the app. " +
            "The best support is feedback, suggestions, content " +
            "corrections, and prayers.",
        "Tidak ada aplikasi untuk membuka tautan ini di HP kamu" to
            "No app on this phone can open this link",
        "Tidak ada aplikasi email di HP ini. Ketuk ikon salin " +
            "untuk menyalin alamat emailnya" to
            "No email app on this phone. Tap the copy icon to " +
            "copy the email address",
        "Alamat email tersalin" to "Email address copied",
        "Alamat email belum bisa disalin di HP ini" to
            "The email address could not be copied on this phone",
        "Panduan, tentang aplikasi, kontak pengembang" to
            "Guide, about the app, developer contact",
        // Panduan ke masjid dalam aplikasi (v2.3.0)
        "Panduan ke masjid" to "Guide to the mosque",
        "Panduan ke sini" to "Guide me there",
        "Peta panduan ke masjid" to "Mosque guidance map",
        "Cara jalan" to "Travel mode",
        "Jalan kaki" to "Walking",
        "Motor atau mobil" to "Motorbike or car",
        "Titik awal dan tujuan dikirim ke layanan rute " +
            "OpenStreetMap hanya saat kamu menekan Mulai " +
            "panduan, agar jalannya bisa digambar. Selama " +
            "panduan, posisimu hanya dibaca di HP ini dan " +
            "berhenti begitu kamu keluar layar ini." to
            "Your start point and destination are sent to the " +
            "OpenStreetMap routing service only when you tap " +
            "Start guidance, so the road can be drawn. During " +
            "guidance your position is only read on this phone " +
            "and stops as soon as you leave this screen.",
        "Mulai panduan" to "Start guidance",
        "Buka di aplikasi peta lain" to "Open in another maps app",
        "Mengambil rute dan gambar jalan..." to
            "Fetching the route and road drawing...",
        "Ikuti saya" to "Follow me",
        "Hitung ulang" to "Recalculate",
        "Coba rute lagi" to "Retry route",
        "Selesai" to "Done",
        "Peta dan rute dari OpenStreetMap. Bila jalan di " +
            "lapangan berbeda, utamakan keadaan sebenarnya." to
            "Map and route from OpenStreetMap. If the road on " +
            "the ground differs, trust the real situation.",
        "Izinkan lokasi, lalu ketuk Mulai panduan lagi" to
            "Allow location, then tap Start guidance again",
        "Rute jalan belum bisa diambil, panduan arah " +
            "lurus ditampilkan" to
            "The road route could not be fetched, straight-line " +
            "guidance is shown",
        "Mengambil rute..." to "Fetching route...",
        "Sebentar, jalan sedang digambar" to
            "One moment, the road is being drawn",
        "Sudah sampai. Selamat beribadah" to
            "You have arrived. Happy worship",
        "Kamu keluar dari rute. Ketuk Hitung ulang" to
            "You left the route. Tap Recalculate",
        "Ikuti panah putus-putus ke arah masjid" to
            "Follow the dashed arrow towards the mosque",
        "Dengar ayat ini" to "Listen to this verse",
        "Buka pelajaran tajwid" to "Open the tajwid lesson",
        "Cara membacanya" to "How to read it",
        "Contoh lain" to "Another example",
        "Potongan ayatnya" to "Part of the verse",
        "Ayatnya" to "The verse",
        "Arti warna tajwid" to "What the tajwid colors mean",
        "Rapat" to "Compact", "Nyaman" to "Comfortable",
        "Lega" to "Spacious",
        "Beranda" to "Home", "Jadwal" to "Schedule", "Kiblat" to "Qibla",
        "Atur" to "Settings", "Pengaturan" to "Settings", "Belajar" to "Learn",
        "Menu" to "Menu", "Ibadah" to "Worship", "Lokasi" to "Location",
        "Do'a" to "Du'a", "Do'a Harian" to "Daily Du'a", "Dzikir" to "Dhikr",
        "Tracker" to "Tracker", "Tracker Sholat" to "Prayer Tracker",
        "Catatan" to "Notes", "Ramadhan" to "Ramadan", "Zakat" to "Zakat",
        "Kalender" to "Calendar", "Masjid" to "Mosque",
        "Masjid Terdekat" to "Nearest Mosque", "Musholla" to "Prayer Room",
        "Semua" to "All", "Favorit" to "Favorites", "Batal" to "Cancel",
        "Simpan" to "Save", "Hapus" to "Delete", "Tutup" to "Close",
        "Pilih" to "Choose", "Pakai" to "Use", "Kembali" to "Back",
        "Berikutnya" to "Next", "Berikut" to "Next", "Sebelumnya" to "Previous",
        "Selesai" to "Done", "Mengerti" to "Got it", "Coba lagi" to "Try again",
        "Bagikan" to "Share", "Putar" to "Play", "Jeda" to "Pause",
        "Berhenti" to "Stop", "Ulang" to "Repeat", "Unduh" to "Download",
        "Ekspor" to "Export", "Impor" to "Import", "Pulihkan" to "Restore",
        "Tema" to "Theme", "Tampilan" to "Appearance", "Mati" to "Off",
        "Nyala" to "On", "Otomatis" to "Automatic", "Manual" to "Manual",
        "Terpilih" to "Selected", "Belum" to "Not yet", "Sudah" to "Done",
        "Kosong" to "Empty", "Qadha" to "Qadha (make-up)",
        "Hari ini" to "Today", "Hari Ini" to "Today", "Besok" to "Tomorrow",
        "Kemarin" to "Yesterday", "HARI INI" to "TODAY",
        "Bulan ini" to "This month", "Bulanan" to "Monthly",
        "Tahunan" to "Yearly", "Fitrah" to "Fitrah", "Puasa" to "Fasting",
        "Sahur" to "Sahur", "Berbuka" to "Iftar", "Imsak" to "Imsak",
        "Iqamah" to "Iqamah", "Adzan" to "Adhan", "Murottal" to "Recitation",
        "Al-Qur'an" to "Qur'an", "Asmaul Husna" to "99 Names of Allah",
        "Arah Kiblat" to "Qibla Direction", "Arah kiblat" to "Qibla direction",
        "Jadwal Sholat" to "Prayer Times",
        "Jadwal Sholat & Arah Kiblat" to "Prayer Times & Qibla Direction",
        "Qiblatku — Jadwal Sholat & Arah Kiblat" to
            "Qiblatku — Prayer Times & Qibla Direction",
        "Bantuan & tentang" to "Help & About",
        "Sumber & terima kasih" to "Sources & Thanks",
        "Cadangan data" to "Data Backup", "Tanpa internet" to "Works offline",
        "Jadwal dihitung di HP" to "Calculated on your phone",
        "Lokasi GPS" to "GPS location", "Lokasi aktif" to "Active location",
        "Lokasi tersimpan" to "Saved locations",
        "Lokasi manual" to "Manual location", "Koordinat" to "Coordinates",
        "Koordinat manual" to "Manual coordinates",
        "GPS sekarang" to "GPS now", "Mencari dari" to "Searching from",
        "Jarak pencarian" to "Search distance", "Rute" to "Route",
        "Cari sekarang" to "Search now", "Cari masjid terdekat" to "Find nearest mosque",
        "Cari di aplikasi peta" to "Search in maps app",
        "Terakhir dibaca" to "Last read", "Penanda ayat" to "Bookmarked verses",
        "Lanjutkan membaca" to "Continue reading",
        "Ayat berikutnya" to "Next verse", "Ayat sebelumnya" to "Previous verse",
        "Ayat awal" to "First verse", "Ayat akhir" to "Last verse",
        "Terjemahan" to "Translation", "Transliterasi" to "Transliteration",
        "Huruf Arab" to "Arabic text", "Arti: tampil" to "Meaning: shown",
        "Arti: sembunyi" to "Meaning: hidden",
        "Ukuran huruf Arab" to "Arabic text size",
        "Ukuran huruf aplikasi" to "App text size",
        "Metode perhitungan" to "Calculation method",
        "Mazhab Ashar" to "Asr school", "Kustom" to "Custom",
        "Suara muadzin" to "Adhan voice", "Berkas saya" to "My file",
        "Berkas audio saya" to "My audio file",
        "Pilih yang mau diatur" to "Choose what to set up",
        "Cari pengaturan, misalnya adzan" to "Search settings, for example adhan",
        "Cari pengaturan" to "Search settings",
        "Adzan dan pengingat" to "Adhan and reminders",
        "Suara muadzin, pengingat, iqamah, izin dan uji adzan" to "Muadzin voice, reminders, iqamah, permissions and adhan test",
        "Lokasi dan jadwal" to "Location and schedule",
        "Tempat tinggal dan cara hitung waktu sholat" to "Where you live and how prayer times are calculated",
        "Tampilan dan bahasa" to "Appearance and language",
        "Tema, ukuran huruf, bahasa, widget layar utama" to "Theme, text size, language, home screen widget",
        "Data dan cadangan" to "Data and backup",
        "Simpan dan pulihkan data ibadahmu" to "Save and restore your worship data",
        "Bantuan dan tentang" to "Help and about",
        "Panduan, izin adzan, dan tentang aplikasi" to "Guides, adhan permissions, and about the app",
        "Di HP ini" to "On this phone",
        "Tidak ketemu. Coba kata lain, misalnya adzan atau tema." to "Not found. Try another word, for example adhan or theme.",
        "Atur bunyi adzan, pengingat, dan iqamah" to "Set the adhan sound, reminders, and iqamah",
        "Tema, huruf, bahasa, dan widget" to "Theme, text, language, and widget",
        "Panduan dan tentang Qiblatku" to "Guides and about Qiblatku",
        "Kembali ke Pengaturan" to "Back to Settings",
        "Adzan otomatis" to "Automatic adhan",
        "Pengingat & iqamah" to "Reminders & iqamah",
        "Pengingat sebelum adzan" to "Reminder before adhan",
        "Getar pengingat & iqamah" to "Vibrate for reminders & iqamah",
        "Uji & izin" to "Test & permissions", "Uji Coba" to "Try it",
        "Uji adzan 1 menit lagi" to "Test adhan in 1 minute",
        "Uji pengingat" to "Test reminder", "Uji iqamah" to "Test iqamah",
        "Keadaan izin" to "Permission status", "Notifikasi" to "Notifications",
        "Alarm tepat waktu" to "Exact alarms", "Hemat baterai" to "Battery saving",
        "Diizinkan" to "Allowed", "Belum diizinkan" to "Not allowed yet",
        "Bebas pembatasan" to "Unrestricted", "Masih dibatasi" to "Still restricted",
        "Tepat waktu" to "On time", "Tidak diketahui" to "Unknown",
        "Izinkan notifikasi" to "Allow notifications",
        "Izinkan alarm tepat waktu" to "Allow exact alarms",
        "Bebaskan dari hemat baterai" to "Exempt from battery saving",
        "Buka pengaturan baterai" to "Open battery settings",
        "Widget layar utama" to "Home screen widgets",
        "Widget Kecil" to "Small Widget", "Widget Jadwal" to "Schedule Widget",
        "Qiblatku Kecil" to "Qiblatku Small", "Qiblatku Jadwal" to "Qiblatku Schedule",
        "Kebiasaan pekan ini" to "This week's habits",
        "Target mingguan" to "Weekly target", "Atur target" to "Set target",
        "Ringkasan Ibadah" to "Worship Summary",
        "Bagikan ringkasan" to "Share summary",
        "Catatan qadha" to "Qadha notes", "Catatan Baru" to "New Note",
        "Judul catatan" to "Note title", "Tanpa judul" to "Untitled",
        "Sematkan" to "Pin", "Lepas Sematan" to "Unpin",
        "Lepas sematan" to "Unpin", "Sematkan catatan" to "Pin note",
        "Bagikan catatan" to "Share note", "Hapus Catatan" to "Delete Note",
        "Hapus catatan?" to "Delete this note?",
        "Tasbih" to "Tasbih counter", "Kurang satu" to "Minus one",
        "Mulai Lagi" to "Start Over", "Mulai ulang" to "Restart",
        "Setelah Sholat" to "After Prayer", "Pengaturan dzikir" to "Dhikr settings",
        "Getar tiap ketukan" to "Vibrate on each tap",
        "Layar tetap menyala" to "Keep screen on",
        "Kalender Masehi & Hijriah" to "Gregorian & Hijri Calendar",
        "Masehi" to "Gregorian", "Hijriah" to "Hijri",
        "Bulan Hijriah" to "Hijri month", "Tanggal Hijriah" to "Hijri date",
        "Bulan berikutnya" to "Next month", "Bulan sebelumnya" to "Previous month",
        "Hari berikutnya" to "Next day", "Hari sebelumnya" to "Previous day",
        "Hari penting bulan ini" to "Important days this month",
        "Puasa sunnah" to "Sunnah fasting",
        "Ingatkan puasa sunnah" to "Remind me of sunnah fasts",
        "AYAT HARIAN" to "VERSE OF THE DAY",
        "HADITS HARIAN" to "HADITH OF THE DAY",
        "Mode & pengingat" to "Mode & reminders",
        "Pengingat sahur" to "Sahur reminder",
        "Pengingat berbuka" to "Iftar reminder",
        "Tracker puasa" to "Fasting tracker",
        "Puasa hari ini" to "Fasting today",
        "Tarawih malam ini" to "Tarawih tonight",
        "Rakaat tarawih" to "Tarawih rak'ahs",
        "Jumlah rakaat tarawih" to "Number of tarawih rak'ahs",
        "Catatan qadha puasa" to "Fasting qadha notes",
        "Penghasilan" to "Income", "Tabungan" to "Savings",
        "Zakat penghasilan" to "Income zakat",
        "Zakat tabungan/emas" to "Savings/gold zakat",
        "Zakat fitrah" to "Zakat al-fitr", "Hitung" to "Calculate",
        "Harga acuan" to "Reference prices",
        "Simpan Harga & Hitung" to "Save Prices & Calculate",
        "Pengingat zakat" to "Zakat reminder",
        "Aktifkan pengingat zakat" to "Enable zakat reminder",
        "Jumlah jiwa" to "Number of people",
        "Beras per jiwa (kg)" to "Rice per person (kg)",
        "Harga emas per gram (Rp)" to "Gold price per gram (Rp)",
        "Harga beras per kg (Rp)" to "Rice price per kg (Rp)",
        "Penghasilan per bulan (Rp)" to "Monthly income (Rp)",
        "Total tabungan & emas (Rp)" to "Total savings & gold (Rp)",
        "Bagikan Hasil" to "Share Result", "Bagikan Gambar" to "Share Image",
        "Bagikan Teks" to "Share Text",
        "Bagikan sebagai gambar" to "Share as image",
        "Jadwal Bulanan" to "Monthly Schedule",
        "Bagikan jadwal bulanan" to "Share monthly schedule",
        "Unduhan murottal" to "Recitation downloads",
        "Kelola unduhan murottal" to "Manage recitation downloads",
        "Unduh surah ini" to "Download this surah",
        "Unduh hanya lewat Wi-Fi" to "Download on Wi-Fi only",
        "Batalkan unduhan" to "Cancel download",
        "Hapus unduhan surah ini" to "Delete this surah download",
        "Hapus semua" to "Delete all",
        "Kecepatan murottal" to "Recitation speed",
        "Ulang ayat" to "Repeat verses",
        "Ulang ayat untuk hafalan" to "Repeat verses for memorization",
        "Jumlah ulangan" to "Number of repeats",
        "Putar dari awal surah" to "Play from start of surah",
        "Kembali ke ayat yang dibaca" to "Back to current verse",
        "Menyiapkan audio..." to "Preparing audio...",
        "Mencari..." to "Searching...", "Mengunduh..." to "Downloading...",
        "Tidak ada internet" to "No internet connection",
        "Koordinat tidak valid" to "Invalid coordinates",
        "Tidak ada aplikasi pemilih berkas" to "No file picker app found",
        "Aplikasi peta tidak ditemukan" to "No maps app found",
        "Aplikasi peta tidak ditemukan di HP ini" to "No maps app on this phone",
        "Cadangan disimpan" to "Backup saved",
        "Cadangan dipulihkan" to "Backup restored",
        "Pulihkan cadangan ini?" to "Restore this backup?",
        "Bagikan berkas cadangan" to "Share backup file",
        "Bagikan cadangan Qiblatku" to "Share Qiblatku backup",
        "Gagal menyimpan cadangan" to "Could not save backup",
        "Gagal membuat berkas cadangan" to "Could not create backup file",
        "Berkas cadangan tidak valid" to "Invalid backup file",
        "Berkas cadangan terlalu besar" to "Backup file is too large",
        "Berkas cadangan tidak dapat dibaca" to "Backup file cannot be read",
        "Berkas tidak dapat dibaca" to "File cannot be read",
        "Nama lokasi" to "Location name",
        "Nama lokasi disimpan" to "Location name saved",
        "Tambah lokasi manual" to "Add location manually",
        "Tambah lokasi baru dari GPS" to "Add new location from GPS",
        "Kelola lokasi tersimpan" to "Manage saved locations",
        "Simpan sebagai baru" to "Save as new",
        "Timpa lokasi aktif" to "Replace active location",
        "Hapus lokasi?" to "Delete this location?",
        "Kembali ke lokasi contoh" to "Back to example location",
        "Ubah koordinat lokasi aktif" to "Change active location coordinates",
        "Perbarui lokasi aktif dengan GPS" to "Update active location with GPS",
        "Perbarui lokasi sekarang" to "Update location now",
        "Lokasi otomatis" to "Automatic location",
        "Izinkan lokasi" to "Allow location",
        "Nanti saja" to "Not now",
        "Tidak apa-apa, jadwal tetap memakai lokasi saat ini" to
            "That is fine, the schedule keeps using the current location",
        "Lokasi baru disimpan, mencari nama tempat..." to
            "New location saved, finding the place name...",
        "Lokasi sekarang dipakai, mencari nama tempat..." to
            "Current location in use, finding the place name...",
        "Lokasi diperbarui" to "Location updated",
        "Mencari lokasi GPS..." to "Finding GPS location...",
        "Pengaturan adzan" to "Adhan settings",
        "Logo Qiblatku" to "Qiblatku logo",
        "Rentetan" to "Streak", "Rincian" to "Details",
        "Tampilkan" to "Show", "Favoritkan" to "Add to favorites",
        "Simpan ke favorit" to "Save to favorites",
        "Hapus dari favorit" to "Remove from favorites",
        "Disimpan ke favorit" to "Saved to favorites",
        "Dihapus dari favorit" to "Removed from favorites",
        "Buka arah kiblat" to "Open qibla direction",
        "Buka mode Ramadhan" to "Open Ramadan mode",
        "Aktifkan adzan otomatis" to "Enable automatic adhan",
        "Adzan otomatis aktif" to "Automatic adhan on",
        "Adzan otomatis mati" to "Automatic adhan off",
        "Memperbarui aplikasi" to "Updating the app",
        "Laporkan masalah" to "Report a problem",
        "Bagikan laporan masalah" to "Share problem report",
        "Bagikan contoh laporan masalah" to "Share sample problem report",
        "Panduan hemat baterai per merek" to "Battery guide by phone brand",
        "Android lainnya" to "Other Android phones",
        "Senin" to "Monday", "Selasa" to "Tuesday", "Rabu" to "Wednesday",
        "Kamis" to "Thursday", "Jumat" to "Friday", "Sabtu" to "Saturday",
        "Minggu" to "Sunday",
        "Januari" to "January", "Februari" to "February", "Maret" to "March",
        "April" to "April", "Mei" to "May", "Juni" to "June",
        "Juli" to "July", "Agustus" to "August", "September" to "September",
        "Oktober" to "October", "November" to "November",
        "Desember" to "December",
        "Subuh" to "Fajr", "Syuruq" to "Sunrise", "Dzuhur" to "Dhuhr",
        "Ashar" to "Asr", "Maghrib" to "Maghrib", "Isya" to "Isha",
        "pagi" to "morning", "siang" to "midday", "sore" to "afternoon",
        "malam" to "night", "berbuka" to "iftar", "sahur" to "sahur",
        "Kebaikan" to "Goodness", "Nilai lain..." to "Other value...",
        "Target tercapai" to "Target reached",
        "Tampilkan pencapaian" to "Show achievements",
        "Ingatkan menandai sholat malam hari" to "Remind me to mark prayers at night",
        "Ingatkan catatan qadha tiap Minggu" to "Remind me of qadha notes every Sunday",
        "Hari lima waktu lengkap" to "Days with all five prayers",
        "Hari berdzikir" to "Days with dhikr",
        "Sholat berjamaah (kali)" to "Congregational prayers (times)",
        "Catatan sholat hari ini" to "Today's prayer notes",
        "Waktunya berbuka" to "Time to break the fast",
        "Sebelum" to "Before", "Tidak" to "No", "Nanti saja" to "Later",
        "Basmalah pembuka surah, bukan ayat" to
            "Opening basmalah of the surah, not a verse",
        "Surah ini dimulai tanpa basmalah" to
            "This surah begins without the basmalah",
        "Assalamu'alaikum" to "Assalamu'alaikum",
        "Bahasa" to "Language",
        "Cadangan dikunci kata sandi pilihanmu, lalu kamu simpan" to
            "The backup is locked with a password you choose, then you save it",
        "sendiri di tempat pilihanmu, misalnya penyimpanan" to
            "yourself wherever you like, for example your own",
        "pribadimu. Tanpa akun dan tanpa unggahan otomatis." to
            "storage. No account and no automatic upload.",
        "Kata sandi tidak dapat dipulihkan bila lupa." to
            "The password cannot be recovered if forgotten.",
        "Buat kata sandi minimal 6 karakter. Kata sandi ini" to
            "Create a password of at least 6 characters. This password",
        "tidak dapat dipulihkan bila lupa, jadi simpan baik-baik." to
            "cannot be recovered if forgotten, so keep it safe.",
        "Berkas ini terkunci. Masukkan kata sandi yang kamu" to
            "This file is locked. Enter the password you",
        "buat saat mengekspor cadangan ini." to
            "created when exporting this backup.",
        "Cadangan tidak dapat dibuka. Kata sandi" to
            "The backup cannot be opened. The password",
        "mungkin salah atau berkas rusak." to
            "may be wrong or the file is damaged.",
        "Lihat panduan lagi" to "See the guide again",
        "Lewati" to "Skip",
        "Cadangan terenkripsi" to "Encrypted backup",
        "Ekspor terkunci" to "Export locked",
        "Bagikan terkunci" to "Share locked",
        "Lanjut" to "Continue", "Buka" to "Open",
        "Kata sandi baru" to "New password",
        "Ulangi kata sandi" to "Repeat password",
        "Kata sandi cadangan" to "Backup password",
        "Kata sandi minimal 6 karakter." to
            "Password must be at least 6 characters.",
        "Kata sandi tidak sama. Coba lagi." to
            "Passwords do not match. Try again.",
        "Cadangan terenkripsi disimpan" to "Encrypted backup saved",
        "Belajar Tajwid" to "Learn Tajwid",
        "Latihan kuis" to "Quiz practice",
        // Halal dan tempat (v2.7.0)
        "Tempat" to "Places",
        "Makanan" to "Food",
        "Cek Halal" to "Halal Check",
        "Makanan Terdekat" to "Nearby Food",
        "Yang menentukan resmi: BPJPH" to "The official source: BPJPH",
        "Buka situs resmi BPJPH" to "Open the official BPJPH site",
        "Cara memeriksa di situs BPJPH" to "How to check on the BPJPH site",
        "Membaca label dan wajib halal" to "Reading labels and halal rules",
        "Catat hasil cekmu" to "Record your check result",
        "Hasil menurut situs BPJPH" to "Result on the BPJPH site",
        "Cocok" to "Match",
        "Tidak ada" to "Not found",
        "Belum yakin" to "Not sure",
        "Simpan catatan" to "Save note",
        "Catatanmu" to "Your notes",
        "Cek lagi di BPJPH" to "Check again at BPJPH",
        "Hapus catatan ini?" to "Delete this note?",
        "Cari tempat makan" to "Find food places",
        "Periksa sertifikat di BPJPH" to "Check certificates at BPJPH",
        "Direktori masjid resmi SIMAS" to "Official SIMAS mosque directory",
        "Koreksi data peta" to "Fix map data",
        "Panduan perjalanan" to "Trip guide",
        "Data tempat dari OpenStreetMap" to "Place data from OpenStreetMap",
        "Bertanda halal di data peta — bukan sertifikat halal." to
            "Marked halal in map data — not a halal certificate."
    )

    /** Frasa kalimat UI; diurutkan terpanjang dulu saat dipakai. */
    private val phrases: List<Pair<String, String>> = listOf(
        "Teman ibadah harianmu: jadwal sholat, arah kiblat," to
            "Your daily worship companion: prayer times, qibla direction,",
        "Al-Qur'an, do'a, dan pengingat adzan." to
            "the Qur'an, du'as, and adhan reminders.",
        "Gratis, tanpa akun, tanpa iklan. Data ibadah tersimpan" to
            "Free, no account, no ads. Your worship data stays",
        "di HP kamu. Internet hanya dipakai murottal saat" to
            "on your phone. Internet is only used for recitation when",
        "kamu memutar atau mengunduh audio." to
            "you play or download audio.",
        "Adzan, metode, lokasi, tampilan, dan cadangan" to
            "Adhan, method, location, appearance, and backup",
        "Al-Qur'an, Asmaul Husna, kalender Masehi & Hijriah," to
            "Qur'an, 99 Names, Gregorian & Hijri calendar,",
        "puasa sunnah. Semuanya bisa dibaca tanpa internet." to
            "sunnah fasting. Everything can be read offline.",
        "114 surah dengan terjemahan Bahasa Indonesia" to
            "114 surahs with Indonesian translation",
        "99 nama Allah dan artinya" to "99 names of Allah and their meanings",
        "99 nama Allah yang indah beserta artinya." to
            "The 99 beautiful names of Allah with their meanings.",
        "do'a pilihan, bisa dibaca tanpa internet dengan" to
            "selected du'as, readable offline with",
        "teks Arab, transliterasi, terjemahan, dan rujukan." to
            "Arabic text, transliteration, translation, and sources.",
        "Cari do'a..." to "Search du'as...",
        "Cari catatan..." to "Search notes...",
        "Cari nama atau arti..." to "Search name or meaning...",
        "Cari surah, arti, atau nomor..." to "Search surah, meaning, or number...",
        "Tidak ada do'a yang cocok dengan pencarian." to
            "No du'a matches your search.",
        "Tidak ada catatan yang cocok dengan pencarian." to
            "No notes match your search.",
        "Belum ada catatan. Ketuk Catatan Baru untuk mulai." to
            "No notes yet. Tap New Note to start.",
        "Catatan target, kajian, dan pengingat ibadah. Tersimpan" to
            "Notes on goals, lessons, and worship reminders. Stored",
        "lokal di HP, tanpa akun." to "locally on your phone, no account.",
        "Tulis catatan di sini..." to "Write your note here...",
        "tersimpan otomatis" to "saved automatically",
        "Catatan dihapus." to "Note deleted.",
        "Ketuk kartunya untuk menandai terakhir dibaca." to
            "Tap its card to mark it as last read.",
        "Ikon penanda menyimpan ayat ke daftar penanda." to
            "The bookmark icon saves a verse to your bookmarks.",
        "Terjemahan Al-Qur'an dari Kementerian Agama RI." to
            "Qur'an translation by the Indonesian Ministry of Religious Affairs (in Indonesian).",
        "114 surah, teks Arab Utsmani dan terjemahan Bahasa" to
            "114 surahs, Uthmani Arabic text and Indonesian",
        "Indonesia, bisa dibaca tanpa internet." to
            "translation, readable offline.",
        "Teks Al-Qur'an belum dapat dimuat. Coba buka lagi" to
            "The Qur'an text could not be loaded. Try opening",
        "Surah tidak ditemukan. Coba nama atau nomor lain." to
            "Surah not found. Try another name or number.",
        "Nama tidak ditemukan. Coba kata lain." to
            "Name not found. Try another word.",
        "Ketuk tombol putar pada ayat untuk mendengar ayat itu;" to
            "Tap the play button on a verse to hear that verse;",
        "ayat itu diputar." to "that verse is playing.",
        "sedang dibaca akan tersorot dan layar mengikutinya." to
            "being read is highlighted and the screen follows it.",
        "Dengarkan bacaan" to "Listen to the recitation of",
        "Ayat yang" to "The verse",
        "Adzan tetap didahulukan: murottal jeda saat adzan berbunyi." to
            "The adhan comes first: recitation pauses when the adhan sounds.",
        "Audio tidak dapat diputar. Periksa koneksi internet lalu coba lagi." to
            "Audio cannot be played. Check your internet connection and try again.",
        "Audio tidak dapat diputar. Periksa koneksi internet," to
            "Audio cannot be played. Check your internet connection,",
        "atau unduh surah ini dulu, lalu coba lagi." to
            "or download this surah first, then try again.",
        "Audio tidak dapat diputar. Ketuk putar sekali lagi." to
            "Audio cannot be played. Tap play once more.",
        "Audio tidak dapat dilanjutkan. Ketuk putar sekali lagi." to
            "Audio cannot be resumed. Tap play once more.",
        "Data waktu ayat surah ini belum dapat dimuat," to
            "Verse timing for this surah could not be loaded yet,",
        "jadi murottal belum bisa mulai tepat di ayat" to
            "so recitation cannot start exactly at the verse",
        "Sambungkan internet sekali lalu coba lagi." to
            "Connect to the internet once, then try again.",
        "Surah ini belum diunduh dan HP sedang tidak" to
            "This surah is not downloaded and your phone is not",
        "Bisa didengar tanpa internet." to "Can be heard offline.",
        "bisa didengar tanpa internet dan dapat" to
            "can be heard offline and can be",
        "dihapus kapan pun." to "deleted anytime.",
        "Memeriksa ukuran unduhan..." to "Checking download size...",
        "ukuran" to "size",
        "Setelah selesai, surah ini" to "When finished, this surah",
        "Unduhan ini besar. Sebaiknya memakai Wi-Fi" to
            "This is a large download. Wi-Fi is recommended",
        "dan pastikan ruang penyimpanan cukup." to
            "and make sure you have enough storage.",
        "Pengaturanmu mengunduh hanya lewat Wi-Fi agar" to
            "Your setting downloads on Wi-Fi only so",
        "kuota aman. Sambungkan Wi-Fi, atau matikan" to
            "your data stays safe. Connect to Wi-Fi, or turn off",
        "pilihan \"Unduh hanya lewat Wi-Fi\" bila tetap" to
            "the \"Download on Wi-Fi only\" option if you still",
        "ingin memakai kuota seluler." to "want to use mobile data.",
        "Belum terhubung Wi-Fi" to "Not connected to Wi-Fi yet",
        "Tidak ada internet. Sambungkan dulu untuk mengunduh." to
            "No internet. Connect first to download.",
        "Unduhan gagal. Periksa koneksi internet lalu coba lagi." to
            "Download failed. Check your internet connection and try again.",
        "Unduhan terputus di tengah jalan. Periksa" to
            "Download was interrupted. Check your",
        "koneksi lalu coba lagi." to "connection and try again.",
        "Unduhan dibatalkan." to "Download cancelled.",
        "selesai diunduh." to "download finished.",
        "Sudah diunduh" to "Downloaded",
        "Belum ada unduhan murottal" to "No recitation downloads yet",
        "Ketuk satu unduhan untuk menghapusnya. Total:" to
            "Tap a download to delete it. Total:",
        "Total unduhan murottal:" to "Total recitation downloads:",
        "Semua unduhan murottal dihapus" to "All recitation downloads deleted",
        "unduhan dihapus" to "download deleted",
        "Pilih rentang ayat yang diulang untuk hafalan," to
            "Choose a verse range to repeat for memorization,",
        "misalnya ayat 1 sampai 5 diulang 5 kali." to
            "for example verses 1 to 5 repeated 5 times.",
        "Ulangan:" to "Repeats:",
        "Putaran" to "Round",
        "Kontrol pemutar murottal Al-Qur'an" to "Qur'an recitation player controls",
        "Cari masjid dan musholla di sekitar lokasimu." to
            "Find mosques and prayer rooms near you.",
        "Untuk mencari masjid terdekat, lokasimu dipakai" to
            "To find the nearest mosque, your location is used",
        "sekali saat kamu menekan tombol cari. Qiblatku" to
            "once when you tap search. Qiblatku",
        "Lokasimu hanya dipakai saat kamu menekan tombol cari." to
            "Your location is only used when you tap search.",
        "Nama dan alamat bisa belum lengkap di sebagian daerah." to
            "Names and addresses may be incomplete in some areas.",
        "Titik tengah adalah lokasimu. Ketuk Panduan ke" to
            "The center point is your location. Tap Guide me",
        "sini pada masjid tujuan untuk dipandu sampai" to
            "there on the mosque you choose to be guided",
        "tujuan di dalam Qiblatku." to
            "to your destination inside Qiblatku.",
        "Mencari masjid dan musholla di sekitar" to
            "Searching for mosques and prayer rooms around",
        "tempat terdekat" to "nearest places",
        "Belum ditemukan masjid atau musholla" to
            "No mosque or prayer room found yet",
        "dalam" to "within",
        "Belum ada hasil untuk saringan ini. Coba tampilkan" to
            "No results for this filter yet. Try showing",
        "Semua, atau perbesar jarak pencarian lalu cari lagi." to
            "All, or widen the search distance and search again.",
        "Ini hasil pencarian terakhir dari" to
            "These are the last search results from",
        "Belum bisa mengambil data terbaru." to
            "Could not fetch the latest data yet.",
        "Belum bisa mencari sekarang." to "Cannot search right now.",
        "Periksa internetmu, lalu ketuk" to "Check your internet, then tap",
        "Coba lagi." to "Try again.",
        "Perbesar jarak jadi 20 km lalu cari" to
            "Widen to 20 km and search again",
        "Cari dari lokasi tersimpan" to "Search from a saved location",
        "Lokasi GPS diperbarui, lalu ketuk Cari masjid" to
            "GPS location updated, now tap Find mosque",
        "GPS/lokasi perangkat belum aktif" to
            "GPS/device location is not active yet",
        "berada" to "is",
        "ke arah" to "towards",
        "Alamat di data peta:" to "Address in map data:",
        "Gambar arah masjid terdekat" to "Nearest mosque direction image",
        "dari lokasimu. Panduan di dalam Qiblatku tetap" to
            "from your location. Guidance inside Qiblatku still",
        "bisa dipakai tanpa aplikasi peta lain." to
            "works without another maps app.",
        "Adzan berbunyi sendiri saat waktu sholat tiba," to
            "The adhan sounds by itself when prayer time comes,",
        "meskipun aplikasi ditutup." to "even when the app is closed.",
        "Bila aplikasi dihentikan paksa dari pengaturan HP, atau" to
            "If the app is force-stopped from phone settings, or",
        "HP mati, adzan tidak bisa berbunyi sampai aplikasi" to
            "the phone is off, the adhan cannot sound until the app",
        "dibuka lagi." to "is opened again.",
        "Bila aplikasi dihentikan paksa dari pengaturan HP, atau HP mati, adzan tidak bisa berbunyi sampai aplikasi dibuka lagi." to
            "If the app is force-stopped from phone settings, or the phone is off, the adhan cannot sound until the app is opened again.",
        "Pilih suara adzan yang kamu suka, atau pakai berkas suara dari HP." to
            "Choose an adhan voice you like, or use an audio file from your phone.",
        "Pilih rekaman adzan dari HP kamu" to
            "Choose an adhan recording from your phone",
        "Muadzin dipilih:" to "Muadzin chosen:",
        "Berkas adzan saya dipilih" to "My adhan file chosen",
        "Gagal memutar pratinjau" to "Could not play preview",
        "Pengingat ringan beberapa menit sebelum waktu sholat" to
            "A gentle reminder a few minutes before prayer time",
        "Pengingat ringan sebelum adzan dan jeda iqamah setelah" to
            "Gentle reminder before the adhan and iqamah pause after",
        "adzan, diatur per sholat. Terpisah dari saklar adzan" to
            "the adhan, set per prayer. Separate from the adhan switch",
        "Pengingat sebelum" to "Reminder before",
        "Jeda iqamah" to "Iqamah pause",
        "Hitung mundur menuju iqamah setelah adzan" to
            "Countdown to iqamah after the adhan",
        "Hitung mundur menuju iqamah" to "Countdown to iqamah",
        "Hitung mundur iqamah" to "Iqamah countdown",
        "Penanda singkat saat iqamah tiba" to
            "Short signal when iqamah time comes",
        "Iqamah (tanpa getar)" to "Iqamah (no vibration)",
        "Pengingat sebelum adzan (tanpa getar)" to
            "Reminder before adhan (no vibration)",
        "Tekan tombol uji, lalu tutup aplikasi. Adzan harus" to
            "Tap the test button, then close the app. The adhan should",
        "berbunyi sendiri sekitar 1 menit kemudian." to
            "sound by itself about 1 minute later.",
        "Adzan uji dijadwalkan 1 menit lagi — silakan tutup aplikasi" to
            "Test adhan scheduled in 1 minute — you may close the app",
        "Pengingat uji muncul 15 detik lagi" to
            "Test reminder appears in 15 seconds",
        "Hitung mundur iqamah uji 1 menit dimulai" to
            "Test iqamah countdown of 1 minute started",
        "Semua izin penting sudah beres. Adzan siap berbunyi" to
            "All important permissions are ready. The adhan is ready to sound",
        "tepat waktu, termasuk saat aplikasi ditutup." to
            "on time, including when the app is closed.",
        "Ada yang belum beres:" to "Something is not ready yet:",
        "sholat berikutnya. Ketuk tombol di bawah untuk" to
            "next prayer. Tap the button below to",
        "memperbaikinya." to "fix it.",
        "Ketuk tombol di bawah untuk memperbaikinya." to
            "Tap the button below to fix it.",
        "Notifikasi saat adzan berkumandang" to
            "Notification when the adhan sounds",
        "Alarm tepat waktu sudah tersedia di perangkat ini" to
            "Exact alarms are already available on this device",
        "Buka Pengaturan HP > Baterai > Qiblatku > Tidak dibatasi" to
            "Open Phone Settings > Battery > Qiblatku > Unrestricted",
        "Panduan hemat baterai" to "Battery guide",
        "HP ini terdeteksi:" to "This phone is detected as:",
        "Pilih merek untuk melihat" to "Choose a brand to see",
        "langkahnya." to "the steps.",
        "Widget berilustrasi pagi/siang/sore/malam dengan jadwal" to
            "Widget with morning/midday/afternoon/night illustration and",
        "dan widget. GPS hanya dibaca saat kamu menekan tombolnya." to
            "and widgets. GPS is only read when you tap its button.",
        "Ikuti petunjuk di layar untuk memasang" to
            "Follow the on-screen instructions to add",
        "ke layar utama." to "to your home screen.",
        "Layar utama HP kamu tidak mendukung penambahan widget" to
            "Your home screen does not support adding widgets",
        "dari aplikasi. Cara manual: tekan lama layar" to
            "from the app. Manual way: long-press your home",
        "menambahkannya, atau tekan lama layar utama HP," to
            "to add it, or long-press your home screen,",
        "pilih Widget, lalu cari Qiblatku." to
            "choose Widgets, then find Qiblatku.",
        "Tidak dapat meminta widget. Tekan lama layar utama," to
            "Cannot request the widget. Long-press your home screen,",
        "Tema berlaku di semua layar; ilustrasi kartu dan widget" to
            "The theme applies to all screens; card and widget illustrations",
        "tetap tampil. Ukuran huruf mengalikan ukuran huruf sistem." to
            "stay visible. Text size multiplies the system text size.",
        "Tema" to "Theme",
        "dipakai" to "applied",
        "Ukuran huruf" to "Text size",
        "Satu berkas cadangan berisi pengaturan, lokasi tersimpan," to
            "One backup file contains settings, saved locations,",
        "tracker, catatan, favorit, riwayat dzikir, dan penanda" to
            "tracker, notes, favorites, dhikr history, and bookmarks in",
        "Al-Qur'an. Berkas hanya disimpan/dibagikan olehmu;" to
            "the Qur'an. The file is only saved/shared by you;",
        "aplikasi tidak mengunggah apa pun." to
            "the app uploads nothing.",
        "Data saat ini akan diganti dengan isi" to
            "Current data will be replaced with the contents of the",
        "cadangan. Tindakan ini tidak dapat dibatalkan." to
            "backup. This cannot be undone.",
        "Gagal memulihkan cadangan; data lama tidak berubah" to
            "Could not restore backup; old data is unchanged",
        "Metode aktif:" to "Active method:",
        "Perubahan langsung" to "Changes immediately",
        "menghitung ulang jadwal, alarm, dan widget." to
            "recalculate the schedule, alarms, and widgets.",
        "Ganti lokasi langsung menghitung ulang jadwal, alarm," to
            "Changing location immediately recalculates schedule, alarms,",
        "Sudut matahari di bawah ufuk, dalam derajat." to
            "Sun angle below the horizon, in degrees.",
        "Sudut Subuh (10-25)" to "Fajr angle (10-25)",
        "Sudut Isya (10-25)" to "Isha angle (10-25)",
        "Sudut harus antara 10 dan 25 derajat" to
            "Angle must be between 10 and 25 degrees",
        "Sudut kustom" to "Custom angles",
        "ketuk untuk mengubah" to "tap to change",
        "Penyesuaian ihtiyath per sholat (menit, menimpa bawaan metode)" to
            "Ihtiyath adjustment per prayer (minutes, overrides method default)",
        "Bawaan metode" to "Method default",
        "Bawaan" to "Default",
        "Ihtiyath harus antara -30 dan 30 menit" to
            "Ihtiyath must be between -30 and 30 minutes",
        "Menit (-30 sampai 30)" to "Minutes (-30 to 30)",
        "disimpan" to "saved",
        "Catatan: Isya Makkah adalah Maghrib + 90 menit. Pada bulan" to
            "Note: Makkah Isha is Maghrib + 90 minutes. In the month of",
        "Ramadhan sebagian kalender memakai +120 menit; mode" to
            "Ramadan some calendars use +120 minutes; mode",
        "manual untuk uji dan perbedaan penetapan." to
            "manual is for testing and differing official decisions.",
        "Aktif:" to "Active:",
        "lokasi tersimpan." to "saved locations.",
        "Belum ada lokasi tersimpan" to "No saved locations yet",
        "Lokasi aktif:" to "Active location:",
        "Lokasi aktif tidak berubah." to "Active location unchanged.",
        "Lokasi contoh — ketuk menu Lokasi untuk memakai lokasimu" to
            "Example location — tap Location to use your own",
        "Lokasi GPS dipakai, mencari nama tempat..." to
            "GPS location used, finding place name...",
        "Lokasi GPS baru ditambahkan, mencari nama tempat..." to
            "New GPS location added, finding place name...",
        "Lokasi baru dipakai, mencari nama tempat..." to
            "New location used, finding place name...",
        "Lokasi baru ditambahkan dan dipakai" to
            "New location added and used",
        "Lokasi GPS jauh dari lokasi aktif" to
            "GPS location is far from the active location",
        "Titik GPS sekarang sekitar" to "Current GPS point is about",
        "dari" to "from",
        "Simpan sebagai lokasi" to "Save as a location",
        "baru dan pakai sekarang, atau timpa lokasi aktif?" to
            "new and use it now, or replace the active location?",
        "Izin lokasi ditolak — aplikasi tetap jalan dengan lokasi saat ini" to
            "Location permission denied — the app keeps using the current location",
        "Nama tampilan (mis. Rumah, Kantor)" to
            "Display name (e.g. Home, Office)",
        "Kosongkan untuk memakai nama tempat lagi." to
            "Leave empty to use the place name again.",
        "Bila nama dikosongkan, nama tempat dicari otomatis dari koordinat." to
            "If the name is left empty, the place name is found from coordinates.",
        "Nama lokasi (kosongkan untuk otomatis)" to
            "Location name (leave empty for automatic)",
        "Nama tempat:" to "Place name:",
        "akan dihapus dari daftar tersimpan." to
            "will be removed from the saved list.",
        "dihapus" to "deleted",
        "Lintang (mis. -6.2088)" to "Latitude (e.g. -6.2088)",
        "Bujur (mis. 106.8456)" to "Longitude (e.g. 106.8456)",
        "Sumber:" to "Source:",
        "akurasi" to "accuracy",
        "nama tempat belum tersedia" to "place name not available yet",
        "Jarak ke Ka'bah" to "Distance to the Kaaba",
        "ke Ka'bah" to "to the Kaaba",
        "dari utara" to "from north",
        "Bearing kiblat" to "Qibla bearing",
        "Sudah menghadap kiblat" to "You are facing the qibla",
        "Putar ke kanan" to "Turn right",
        "Putar ke kiri" to "Turn left",
        "lagi • arah hadap" to "more • facing",
        "menunggu sensor" to "waiting for sensor",
        "sensor kompas" to "compass sensor",
        "simulasi manual" to "manual simulation",
        "Geser untuk mencoba manual, atau pakai sensor kompas perangkat." to
            "Slide to try manually, or use the device compass sensor.",
        "Gunakan sensor kompas" to "Use compass sensor",
        "Mode sensor kompas aktif" to "Compass sensor mode active",
        "Simulasi arah perangkat" to "Simulate device direction",
        "Perangkat ini tidak terdeteksi punya sensor kompas — gunakan geseran ini untuk simulasi arah hadap." to
            "This device has no compass sensor detected — use this slider to simulate your facing direction.",
        "Kompas kurang akurat — coba gerakan angka 8 untuk kalibrasi" to
            "Compass is inaccurate — try a figure-8 motion to calibrate",
        "Tips: pegang HP mendatar, jauhkan dari benda logam/magnet," to
            "Tip: hold your phone flat, away from metal/magnets,",
        "dan kalibrasi dengan gerakan angka 8 bila arah terasa meleset." to
            "and calibrate with a figure-8 motion if the direction feels off.",
        "menuju" to "towards",
        "pukul" to "at",
        "dan pengingat" to "and reminders for",
        "Bahasa" to "Language",
        "Cadangan dikunci kata sandi pilihanmu, lalu kamu simpan" to
            "The backup is locked with a password you choose, then you save it",
        "sendiri di tempat pilihanmu, misalnya penyimpanan" to
            "yourself wherever you like, for example your own",
        "pribadimu. Tanpa akun dan tanpa unggahan otomatis." to
            "storage. No account and no automatic upload.",
        "Kata sandi tidak dapat dipulihkan bila lupa." to
            "The password cannot be recovered if forgotten.",
        "Buat kata sandi minimal 6 karakter. Kata sandi ini" to
            "Create a password of at least 6 characters. This password",
        "tidak dapat dipulihkan bila lupa, jadi simpan baik-baik." to
            "cannot be recovered if forgotten, so keep it safe.",
        "Berkas ini terkunci. Masukkan kata sandi yang kamu" to
            "This file is locked. Enter the password you",
        "buat saat mengekspor cadangan ini." to
            "created when exporting this backup.",
        "Cadangan tidak dapat dibuka. Kata sandi" to
            "The backup cannot be opened. The password",
        "mungkin salah atau berkas rusak." to
            "may be wrong or the file is damaged.",
        "menit lagi" to "minutes to",
        "mnt lagi" to "min left",
        "lagi" to "left",
        "Berikutnya (besok)" to "Next (tomorrow)",
        "(besok)" to "(tomorrow)", "(hari ini)" to "(today)",
        "(contoh)" to "(example)",
        "Zona waktu mengikuti HP ini." to "Time zone follows this phone.",
        "Gambar dibuat di perangkat, tanpa unggahan." to
            "Image is made on your device, with no upload.",
        "Gagal membuat gambar jadwal. Coba Bagikan Teks." to
            "Could not create schedule image. Try Share Text.",
        "Gagal membuat gambar. Coba Bagikan ringkasan." to
            "Could not create image. Try sharing the summary.",
        "Tandai yang sudah dikerjakan, pelan-pelan saja." to
            "Mark what you have done, gently and at your pace.",
        "Catatan tracker tersimpan hanya di HP ini, tidak dikirim" to
            "Tracker notes stay only on this phone, never sent",
        "ke mana pun. Hari lampau dapat diubah sampai 30 hari." to
            "anywhere. Past days can be edited up to 30 days back.",
        "Hanya 30 hari terakhir yang dapat diubah" to
            "Only the last 30 days can be edited",
        "Tanggal ini sudah lewat 30 hari, tidak dapat diubah" to
            "This date is more than 30 days ago and cannot be edited",
        "Ketuk tanggal untuk melihat/mengubah tanda (30 hari terakhir)." to
            "Tap a date to view/edit marks (last 30 days).",
        "Sudah ditandai (dapat diubah)" to "Marked (can be changed)",
        "Belum ada tanda" to "No marks yet",
        "dari 5 ditandai" to "of 5 marked",
        "Baru" to "So far",
        "dari 5 yang ditandai." to "of 5 marked.",
        "Satu-satu saja, semampumu." to "One at a time, as you are able.",
        "Jumlah sholat yang ingin kamu qadha. Menandai status" to
            "Number of prayers you want to make up. Marking a status",
        "Qadha di atas mengurangi catatan ini satu." to
            "as Qadha above reduces this note by one.",
        "Menandai hari sebagai Qadha mengurangi catatan ini satu." to
            "Marking a day as Qadha reduces this note by one.",
        "Ada" to "There are",
        "sholat pada catatan qadhammu." to "prayers in your qadha notes.",
        "Catatan qadhammu kosong. Semoga istiqamah." to
            "Your qadha notes are empty. May you stay steadfast.",
        "Sasaran kecil pilihanmu sendiri untuk satu pekan" to
            "Your own small goal for one week",
        "(Senin sampai Minggu). Isi 0 untuk mematikan." to
            "(Monday to Sunday). Enter 0 to turn it off.",
        "Target mingguan sedang mati. Nyalakan bila ingin" to
            "Weekly target is off. Turn it on if you want",
        "punya sasaran kecil yang menyemangati." to
            "a small encouraging goal.",
        "Sholat tercatat" to "Prayers recorded",
        "Hari lengkap" to "Complete days",
        "Berjamaah" to "In congregation",
        "kali" to "times",
        "Dzikir" to "Dhikr",
        "hitungan dalam" to "counts in",
        "pekan ini" to "this week",
        "tercatat" to "recorded",
        "Yang paling sering belum ditandai minggu ini:" to
            "Most often unmarked this week:",
        "Tidak apa-apa," to "That is okay,",
        "kita jaga pelan-pelan." to "we will keep at it gently.",
        "hari" to "days",
        "malam tarawih tercatat. Pelan-pelan," to
            "tarawih nights recorded. Gently,",
        "semoga istiqamah." to "may you stay steadfast.",
        "Pekan ini • Qiblatku" to "This week • Qiblatku",
        "Ketuk untuk menghitung dzikir," to "Tap to count dhikr,",
        "hitungan" to "count",
        "Target" to "Target",
        "tercapai. Ketuk lingkaran" to "reached. Tap the circle",
        "di atas. Ketuk angka untuk mengubah." to
            "above. Tap the number to change it.",
        "Target kustom (1-100.000)" to "Custom target (1-100,000)",
        "Target harus angka mulai dari 1." to
            "Target must be a number starting from 1.",
        "Putaran selesai:" to "Rounds finished:",
        "Dzikir setelah sholat selesai. Semoga diterima." to
            "Dhikr after prayer finished. May it be accepted.",
        "Dzikir setelah sholat selesai." to "Dhikr after prayer finished.",
        "Total dzikir hari ini:" to "Total dhikr today:",
        "Ketuk lingkaran besar" to "Tap the big circle",
        "Angka besar tanggal Masehi, angka kecil tanggal" to
            "Large number: Gregorian date, small number:",
        "Angka besar tanggal Hijriah, angka kecil tanggal" to
            "Large number: Hijri date, small number:",
        "Hijriah. Sel hijau tua: hari ini. Titik emas:" to
            "Hijri date. Dark green cell: today. Gold dot:",
        "Masehi. Sel hijau tua: hari ini. Titik emas:" to
            "Gregorian date. Dark green cell: today. Gold dot:",
        "hari penting Islam. Sel hijau muda: Ayyamul" to
            "important Islamic days. Light green cell: Ayyamul",
        "Bidh, puasa sunnah tanggal 13-15 Hijriah." to
            "Bidh, sunnah fasting on 13-15 Hijri.",
        "Ketuk tanggal untuk melihat rinciannya." to
            "Tap a date to see its details.",
        "TANGGAL DIPILIH" to "SELECTED DATE",
        "Bertepatan dengan" to "Coincides with",
        "bertepatan dengan" to "coincides with",
        "Tanggal" to "Date",
        "Hari penting:" to "Important day:",
        "Hijriah hasil perhitungan dapat berbeda 1 hari" to
            "Calculated Hijri dates may differ by 1 day",
        "dari penetapan resmi." to "from the official decision.",
        "hasil perhitungan dapat berbeda 1 hari dari" to
            "calculation may differ by 1 day from",
        "penetapan resmi." to "the official decision.",
        "dari kalender perhitungan ini." to "from this calculated calendar.",
        "Ayyamul Bidh: puasa sunnah tanggal 13-15" to
            "Ayyamul Bidh: sunnah fasting on the 13th-15th",
        "(kalender Islam)." to "(Islamic calendar).",
        "Senin, Kamis, dan Ayyamul Bidh (13-15 Hijriah)." to
            "Monday, Thursday, and Ayyamul Bidh (13-15 Hijri).",
        "Pengingat berbunyi pukul 19.30 malam sebelumnya." to
            "Reminder sounds at 19:30 the night before.",
        "Pengingat puasa sunnah aktif" to "Sunnah fasting reminder on",
        "Pengingat puasa sunnah mati" to "Sunnah fasting reminder off",
        "Berikutnya:" to "Next:",
        "Besok hari" to "Tomorrow is",
        "Siapkan sahur dan niatnya malam ini." to
            "Prepare sahur and your intention tonight.",
        "Hari ini" to "Today",
        "Semoga puasanya lancar" to "May your fast go smoothly",
        "Puasa sunnah:" to "Sunnah fast:",
        "Otomatis mengikuti bulan Hijriah perangkat. Nyala/Mati" to
            "Follows the device Hijri month automatically. On/Off is",
        "Penetapan resmi awal Ramadhan dapat berbeda 1 hari" to
            "The official start of Ramadan may differ by 1 day",
        "Ramadhan aktif." to "Ramadan is active.",
        "Ramadhan tidak aktif; nyalakan manual di bawah" to
            "Ramadan is not active; turn it on manually below",
        "Pengingat sahur dan berbuka berbunyi meski aplikasi" to
            "Sahur and iftar reminders sound even when the app is",
        "ditutup, selama mode Ramadhan aktif." to
            "closed, while Ramadan mode is active.",
        "Pengingat sahur sebelum imsak" to "Sahur reminder before imsak",
        "Jeda imsak sebelum Subuh" to "Imsak gap before Fajr",
        "Imsak sebelum Subuh" to "Imsak before Fajr",
        "hari puasa," to "fasting days,",
        "malam tarawih" to "tarawih nights",
        "Kalkulator bantu hitung zakat penghasilan, tabungan/emas," to
            "Calculator for income zakat, savings/gold zakat,",
        "dan fitrah. Hasilnya perkiraan dengan asumsi terbuka," to
            "and fitrah. Results are estimates with open assumptions,",
        "bukan fatwa; untuk kepastian tanyakan lembaga amil" to
            "not a fatwa; for certainty ask a zakat institution",
        "atau ulama setempat." to "or a local scholar.",
        "Perkiraan bantu hitung, bukan fatwa." to
            "An estimating aid, not a fatwa.",
        "Nilai awal di bawah ini contoh, bukan harga pasar" to
            "The starting values below are examples, not market prices",
        "lalu ubah sesuai harga setempat." to
            "then adjust them to local prices.",
        "Harga acuan disimpan" to "Reference prices saved",
        "Harga beras acuan:" to "Reference rice price:",
        "Nisab 85 gram emas:" to "Nisab of 85 grams of gold:",
        "per tahun (85 x" to "per year (85 x",
        "atau" to "or",
        "per bulan." to "per month.",
        "Nisab bulanan adalah nisab tahunan dibagi 12." to
            "Monthly nisab is the yearly nisab divided by 12.",
        "Rumus: penghasilan x 2,5% bila mencapai nisab." to
            "Formula: income x 2.5% if it reaches the nisab.",
        "Rumus: harta x 2,5% bila mencapai nisab dan haul." to
            "Formula: wealth x 2.5% if it reaches nisab and haul.",
        "Rumus: jumlah jiwa x kg beras per jiwa; uangnya" to
            "Formula: people x kg of rice per person; in money",
        "kg beras x harga beras per kg." to
            "kg of rice x rice price per kg.",
        "Contoh: penghasilan Rp10.000.000/bulan, emas" to
            "Example: income Rp10,000,000/month, gold",
        "Rp1.000.000/gram, zakat bulanannya Rp250.000." to
            "Rp1,000,000/gram, monthly zakat Rp250,000.",
        "Contoh: harta Rp100.000.000, emas" to
            "Example: wealth Rp100,000,000, gold",
        "Rp1.000.000/gram, haul tercapai, zakatnya" to
            "Rp1,000,000/gram, haul reached, zakat is",
        "Contoh: 4 jiwa x 2,5 kg = 10 kg beras, atau" to
            "Example: 4 people x 2.5 kg = 10 kg of rice, or",
        "Rp150.000 pada harga beras Rp15.000/kg." to
            "Rp150,000 at a rice price of Rp15,000/kg.",
        "Di bawah nisab, belum wajib zakat menurut" to
            "Below the nisab, zakat is not yet due by",
        "Di bawah nisab, belum wajib zakat menurut hitungan ini." to
            "Below the nisab, zakat is not yet due by this calculation.",
        "Mencapai nisab, zakat wajib menurut hitungan ini." to
            "Reaches the nisab, zakat is due by this calculation.",
        "Mencapai nisab dan haul, zakat wajib" to
            "Reaches nisab and haul, zakat is due",
        "Belum mencapai haul, zakat belum wajib" to
            "Haul not reached yet, zakat is not yet due",
        "Sudah mencapai haul (satu tahun)" to
            "Haul reached (one full year)",
        "hitungan ini." to "this calculation.",
        "Penghasilan per" to "Income per",
        "Nisab per" to "Nisab per",
        "Zakat per" to "Zakat per",
        "Harta:" to "Wealth:",
        "Fitrah:" to "Fitrah:",
        "kg beras atau" to "kg of rice or",
        "jiwa x" to "people x",
        "kg beras, atau" to "kg of rice, or",
        "Buka kalkulator zakat untuk menghitungnya." to
            "Open the zakat calculator to calculate it.",
        "Hari ini tanggal pengingat zakat pilihanmu." to
            "Today is your chosen zakat reminder date.",
        "Notifikasi pukul 19.30 pada tanggal Hijriah pilihanmu," to
            "Notification at 19:30 on your chosen Hijri date,",
        "setiap tahun." to "every year.",
        "Bulan Hijriah pengingat zakat" to "Zakat reminder Hijri month",
        "Tanggal Hijriah pengingat zakat" to "Zakat reminder Hijri date",
        "Terima kasih kepada semua penyedia sumber bacaan dan data." to
            "Thank you to all providers of reading and data sources.",
        "Terima kasih kepada:" to "Thanks to:",
        "Suara adzan:" to "Adhan voices:",
        "dan" to "and",
        "rekaman Masjid Nabawi dari Wikimedia Commons" to
            "the Prophet's Mosque recording from Wikimedia Commons",
        "Teks Al-Qur'an: Tanzil Project (CC BY 3.0)." to
            "Qur'an text: Tanzil Project (CC BY 3.0).",
        "Terjemahan: Kementerian Agama RI." to
            "Translation: Indonesian Ministry of Religious Affairs.",
        "Huruf Arab: Amiri Quran." to "Arabic font: Amiri Quran.",
        "Data masjid: OpenStreetMap (ODbL)." to
            "Mosque data: OpenStreetMap (ODbL).",
        "Ikon: Lucide." to "Icons: Lucide.",
        "melalui MP3Quran.net." to "via MP3Quran.net.",
        "Ada catatan gangguan tersimpan di HP ini. Kamu" to
            "There is a saved problem note on this phone. You",
        "boleh membagikannya bila mau; tidak ada yang" to
            "may share it if you wish; nothing is",
        "Tidak ada catatan gangguan di HP ini. Bila ada" to
            "No problem notes on this phone. If there is a",
        "masalah, bagikan laporan di bawah beserta" to
            "problem, share the report below along with a",
        "tangkapan layar." to "screenshot.",
        "Laporan tidak memuat lokasi pribadi, data ibadah," to
            "The report contains no personal location, worship data,",
        "catatan, atau isi cadangan." to "notes, or backup contents.",
        "Catatan gangguan dihapus" to "Problem note deleted",
        "Hapus catatan gangguan" to "Delete problem note",
        "Waktu" to "Time",
        "telah tiba" to "has arrived",
        "Adzan berkumandang • Qiblatku" to "Adhan is sounding • Qiblatku",
        "Siapkan diri untuk sholat." to "Prepare yourself for prayer.",
        "Waktunya iqamah. Semoga sholatnya khusyuk." to
            "It is iqamah time. May your prayer be focused.",
        "Segera selesaikan sahur dan niat puasa." to
            "Finish sahur and your fasting intention soon.",
        "Selamat berbuka puasa." to "Happy iftar.",
        "Ilustrasi masjid waktu" to "Mosque illustration,",
        "Ilustrasi masjid malam Ramadhan berlentera" to
            "Ramadan night mosque illustration with lanterns",
        "Kategori" to "Category",
        "Rujukan:" to "Source:",
        "Bagikan do'a" to "Share du'a",
        "Hapus penanda ayat" to "Remove verse bookmark",
        "Tandai ayat" to "Bookmark verse",
        "Ayat ditandai" to "Verse bookmarked",
        "Penanda ayat dihapus" to "Verse bookmark removed",
        "Terakhir dibaca:" to "Last read:",
        "Terakhir:" to "Last:",
        "ayat" to "verse",
        "dari" to "of",
        "Surah ke-" to "Surah no. ",
        "Surah" to "Surah",
        "Qari:" to "Reciter:",
        "Qari" to "Reciter",
        "Bacaan" to "Recitation by",
        "Tempo" to "Speed",
        "Kecepatan" to "Speed",
        "Dijeda" to "Paused",
        "Sedang dibaca" to "Now reading",
        "Jeda ayat" to "Pause verse",
        "Putar ayat" to "Play verse",
        "Putar lagi ayat" to "Play verse again",
        "Dengar" to "Listen to",
        "Kurangi" to "Reduce",
        "Tambah" to "Add",
        "Tambahkan" to "Add",
        "Hapus" to "Delete",
        "Buka catatan" to "Open note",
        "Buka do'a" to "Open du'a",
        "Jadikan" to "Make",
        "favorit" to "a favorite",
        "dari favorit" to "from favorites",
        "Lokasi" to "Location",
        "akan dihapus" to "will be deleted",
        "Ukuran" to "Size",
        "Metode" to "Method",
        "Ihtiyath" to "Ihtiyath",
        "Pengingat sebelum adzan" to "Reminder before adhan",
        "menit" to "minutes",
        "mnt" to "min",
        "bulan" to "month",
        "tahun" to "year",
        "sekarang" to "now",
        "selesai" to "done",
        "Bahasa aplikasi" to "App language",
        "Pilih bahasa tampilan aplikasi." to
            "Choose the app display language.",
        "Terjemahan ayat dan arti do'a tetap Bahasa Indonesia." to
            "Verse translations and du'a meanings stay in Indonesian.",
        "Besok hari" to "Tomorrow is",
        "Besok" to "Tomorrow",
        "Puasa Senin" to "Monday fast",
        "Puasa Kamis" to "Thursday fast",
        "Waktunya berbuka" to "Time to break the fast",
        "menit lagi imsak" to "minutes to imsak",
        "Imsak pukul" to "Imsak at",
        "Maghrib pukul" to "Maghrib at",
        "pukul" to "at",
        "dan pengingat" to "and reminders for",
        "Bahasa" to "Language",
        "Cadangan dikunci kata sandi pilihanmu, lalu kamu simpan" to
            "The backup is locked with a password you choose, then you save it",
        "sendiri di tempat pilihanmu, misalnya penyimpanan" to
            "yourself wherever you like, for example your own",
        "pribadimu. Tanpa akun dan tanpa unggahan otomatis." to
            "storage. No account and no automatic upload.",
        "Kata sandi tidak dapat dipulihkan bila lupa." to
            "The password cannot be recovered if forgotten.",
        "Buat kata sandi minimal 6 karakter. Kata sandi ini" to
            "Create a password of at least 6 characters. This password",
        "tidak dapat dipulihkan bila lupa, jadi simpan baik-baik." to
            "cannot be recovered if forgotten, so keep it safe.",
        "Berkas ini terkunci. Masukkan kata sandi yang kamu" to
            "This file is locked. Enter the password you",
        "buat saat mengekspor cadangan ini." to
            "created when exporting this backup.",
        "Cadangan tidak dapat dibuka. Kata sandi" to
            "The backup cannot be opened. The password",
        "mungkin salah atau berkas rusak." to
            "may be wrong or the file is damaged."
    ).sortedByDescending { it.first.length }

    private val words: List<Pair<String, String>> = listOf(
        "Subuh" to "Fajr", "Syuruq" to "Sunrise", "Dzuhur" to "Dhuhr",
        "Ashar" to "Asr", "Isya" to "Isha",
        "Senin" to "Monday", "Selasa" to "Tuesday", "Rabu" to "Wednesday",
        "Kamis" to "Thursday", "Jumat" to "Friday", "Sabtu" to "Saturday",
        "Minggu" to "Sunday",
        "Januari" to "January", "Februari" to "February", "Maret" to "March",
        "April" to "April", "Mei" to "May", "Juni" to "June",
        "Juli" to "July", "Agustus" to "August", "September" to "September",
        "Oktober" to "October", "November" to "November",
        "Desember" to "December",
        "Ramadhan" to "Ramadan", "sholat" to "prayer", "Sholat" to "Prayer",
        "masjid" to "mosque", "Masjid" to "Mosque",
        "musholla" to "prayer room", "Musholla" to "Prayer room",
        "lokasi" to "location", "Lokasi" to "Location",
        "kamu" to "you", "Kamu" to "You", "HP" to "phone"
    )
}
