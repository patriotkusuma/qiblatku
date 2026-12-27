package id.qiblatku.app

/**
 * Data pelajaran tajwid Qiblatku (logika murni, tanpa Android, agar dapat
 * diuji dengan unit test JVM).
 *
 * Pendekatan sumber: materi disusun ulang dengan bahasa awam dari matan
 * klasik domain publik, terutama Tuhfatul Athfal karya Sulaiman al-Jamzuri
 * (w. sekitar 1198 H) dan Muqaddimah al-Jazariyyah karya Ibn al-Jazari
 * (w. 833 H). Tidak menyalin buku, modul, atau aplikasi tajwid modern mana
 * pun. Kaidah yang diajarkan adalah riwayat Hafs 'an 'Ashim, riwayat yang
 * dipakai mushaf cetakan Indonesia (standar Kementerian Agama RI).
 * Contoh ayat adalah potongan ayat Al-Qur'an yang nyata; nomor surah dan
 * ayat dicantumkan pada setiap contoh agar dapat ditelusuri di mushaf.
 */

/** Satu contoh potongan ayat yang mengandung hukum yang dibahas. */
data class TajwidExample(
    /** Potongan ayat berharakat. */
    val arabic: String,
    /** Bagian dari [arabic] yang mengandung hukum, untuk disorot di UI. */
    val highlight: String,
    /** Cara baca potongan itu dengan huruf Latin. */
    val transliteration: String,
    val surah: Int,
    val ayah: Int
)

/** Satu pelajaran tajwid dwibahasa (Indonesia dan Inggris). */
data class TajwidLesson(
    val id: String,
    val title: String,
    val titleEn: String,
    val summary: String,
    val summaryEn: String,
    /** Penjelasan Bahasa Indonesia, 3-6 paragraf awam. */
    val body: List<String>,
    /** Penjelasan Bahasa Inggris ringkas, 2-4 paragraf. */
    val bodyEn: List<String>,
    /** Huruf-huruf yang terkait dengan pelajaran ini, dipisah spasi. */
    val letters: String,
    val examples: List<TajwidExample>
)

/** Satu soal kuis pilihan ganda mengenali hukum pada potongan ayat. */
data class TajwidQuiz(
    val id: String,
    val question: String,
    val questionEn: String,
    /** Potongan ayat yang ditanyakan. */
    val arabic: String,
    val options: List<String>,
    val optionsEn: List<String>,
    /** Indeks jawaban benar di dalam [options] dan [optionsEn]. */
    val answerIndex: Int,
    val explanation: String,
    val explanationEn: String,
    val surah: Int,
    val ayah: Int
)

object TajwidData {

    val LESSONS: List<TajwidLesson> = listOf(
        TajwidLesson(
            id = "pengantar",
            title = "Pengantar Tajwid dan Riwayat Hafs",
            titleEn = "Introduction to Tajwid and the Hafs Reading",
            summary = "Apa itu tajwid, mengapa bacaan perlu dijaga, dan riwayat apa yang dipakai mushaf Indonesia.",
            summaryEn = "What tajwid is, why recitation is guarded, and which reading Indonesian mushafs use.",
            body = listOf(
                "Tajwid artinya membaguskan. Dalam membaca Al-Qur'an, tajwid adalah cara mengucapkan setiap huruf dari tempat keluarnya yang benar, memberi huruf itu sifat dan panjang-pendeknya yang semestinya, tanpa berlebihan dan tanpa mengurangi. Tujuannya sederhana: bacaan kita terdengar sebagaimana bacaan itu diterima dan diajarkan turun-temurun, bukan sekadar membaca tulisan Arab apa adanya.",
                "Al-Qur'an sampai kepada kita bukan hanya lewat tulisan, melainkan juga lewat bacaan yang didengar dan ditirukan dari guru ke murid, bersambung sampai kepada Nabi Muhammad shallallahu 'alaihi wa sallam. Karena itu ada beberapa riwayat bacaan yang sah. Yang paling luas dipakai di dunia, termasuk di Indonesia, adalah riwayat Hafs dari Imam 'Ashim. Mushaf cetakan Indonesia yang distandarkan Kementerian Agama RI memakai riwayat Hafs ini, jadi pelajaran di aplikasi ini mengikuti riwayat tersebut.",
                "Belajar tajwid tidak harus langsung menghafal istilah Arab yang banyak. Mulailah dari hal yang paling sering muncul: tempat keluar huruf, hukum nun dan mim yang mati, panjang-pendek bacaan (mad), huruf yang memantul (qalqalah), serta tanda berhenti (waqaf). Lima hal itu sudah mencakup sebagian besar yang kita temui setiap hari dalam salat dan tilawah.",
                "Satu hal penting: tajwid adalah ilmu bunyi, bukan hanya ilmu tulisan. Aplikasi dapat menunjukkan kaidah dan contoh, tetapi telinga dan lidah tetap perlu dilatih di hadapan guru yang mendengar dan membetulkan bacaan kita (talaqqi). Anggap pelajaran ini peta jalannya, dan guru sebagai penunjuk jalan yang memastikan kita tidak salah arah.",
                "Dalam contoh-contoh di pelajaran ini, bagian ayat yang mengandung hukum akan disorot, dan setiap contoh disertai nomor surah dan ayatnya. Biasakan membuka mushaf dan menemukan sendiri potongan itu; kebiasaan kecil ini membuat kaidah lebih mudah melekat."
            ),
            bodyEn = listOf(
                "Tajwid means to make something good. In Qur'an recitation it is the art of pronouncing every letter from its correct place of articulation, giving each letter its proper qualities and length, without exaggeration or neglect.",
                "The Qur'an reached us through recitation heard and imitated from teacher to student, not through writing alone, so several authentic readings exist. The most widespread, and the one used in Indonesian printed mushafs standardized by the Ministry of Religious Affairs, is the reading of Hafs from Imam 'Asim. These lessons follow that reading.",
                "Start with what appears most often: where letters come from, the rules of silent nun and mim, vowel lengthening (mad), the echoing letters (qalqalah), and stopping signs (waqf). An app can show the rules, but your ear and tongue still need a teacher who listens and corrects you."
            ),
            letters = "ا ب ت ث ج ح خ د ذ ر ز س ش ص ض ط ظ ع غ ف ق ك ل م ن ه و ي",
            examples = listOf(
                TajwidExample("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "اللَّهِ", "bismillaahir-rahmaanir-rahiim", 1, 1),
                TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "رَبِّ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2),
                TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1)
            )
        ),
        TajwidLesson(
            id = "makhraj",
            title = "Makhraj: Tempat Keluarnya Huruf",
            titleEn = "Makhraj: Where Letters Come From",
            summary = "Lima daerah umum tempat huruf keluar: rongga mulut, tenggorokan, lidah, bibir, dan rongga hidung.",
            summaryEn = "The five general areas letters come from: mouth cavity, throat, tongue, lips, and nasal cavity.",
            body = listOf(
                "Makhraj adalah tempat keluarnya bunyi huruf. Kalau tempatnya tepat, huruf terdengar jelas dan tidak tertukar dengan huruf lain; misalnya ح yang keluar dari tengah tenggorokan terdengar berbeda dari ه yang keluar dari pangkal tenggorokan. Para ulama membagi makhraj menjadi belasan titik yang rinci, tetapi untuk permulaan cukup kenali lima daerah umumnya.",
                "Pertama, rongga mulut (al-jauf): tempat keluar huruf mad, yaitu alif setelah fathah, wau mati setelah dhammah, dan ya mati setelah kasrah, seperti bunyi panjang pada قَالَ dan فِي. Bunyinya mengalir bebas tanpa hambatan, itulah sebabnya huruf mad dapat dipanjangkan.",
                "Kedua, tenggorokan (al-halq), tempat enam huruf: ء dan ه dari pangkal tenggorokan (paling bawah, dekat dada), ع dan ح dari tengah tenggorokan, serta غ dan خ dari ujung tenggorokan (paling atas, dekat mulut). Enam huruf inilah yang kelak menjadi huruf izhar pada hukum nun sakinah.",
                "Ketiga, lidah (al-lisan), daerah tersibuk: delapan belas huruf keluar dari berbagai bagian lidah, dari pangkalnya untuk ق dan ك, tengahnya untuk ج ش ي, tepinya untuk ض dan ل, sampai ujungnya untuk ن ر ت د ط ص س ز ث ذ ظ. Keempat, bibir (asy-syafatan): ف dari bibir bawah yang menyentuh gigi seri atas, sedangkan ب م و dari kedua bibir. Kelima, rongga hidung (al-khaisyum): tempat keluar dengung (ghunnah) yang menyertai nun dan mim yang bertasydid.",
                "Cara melatihnya: ucapkan huruf satu per satu dengan harakat fathah, misalnya بَ تَ ثَ, sambil merasakan bagian mulut mana yang bergerak. Lalu bandingkan huruf yang mirip, seperti س dan ص, atau ذ dan ز. Sedikit demi sedikit, dengan koreksi guru, tempat keluar huruf akan terasa dengan sendirinya."
            ),
            bodyEn = listOf(
                "Makhraj is the place a letter's sound comes from. When it is right, letters stay distinct: ح from the middle of the throat sounds different from ه from its deepest part. Scholars detail many points, but beginners only need the five general areas.",
                "They are: the mouth cavity, for the lengthening letters alif, waw, and ya; the throat, for ء ه ع ح غ خ; the tongue, the busiest area with eighteen letters from its back (ق ك) to its tip; the lips, for ف ب م و; and the nasal cavity, where the hum (ghunnah) of doubled nun and mim resonates.",
                "Practice by pronouncing letters one by one with a fathah and noticing what moves, then compare similar letters such as س and ص. A teacher's correction makes the places click much faster."
            ),
            letters = "ء ا ب ت ث ج ح خ د ذ ر ز س ش ص ض ط ظ ع غ ف ق ك ل م ن ه و ي",
            examples = listOf(
                TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "قُلْ", "qul huwallaahu ahad", 112, 1),
                TajwidExample("أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "نَشْرَحْ", "alam nasyrah laka shadrak", 94, 1),
                TajwidExample("إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "أَعْطَيْنَاكَ", "innaa a'thainaakal-kautsar", 108, 1)
            )
        ),
        TajwidLesson(
            id = "nun-sakinah",
            title = "Nun Sakinah dan Tanwin",
            titleEn = "Silent Nun and Tanwin",
            summary = "Lima hukum nun mati dan tanwin: izhar, idgham bighunnah, idgham bilaghunnah, iqlab, dan ikhfa.",
            summaryEn = "The five rules of silent nun and tanwin: izhar, idgham with and without ghunnah, iqlab, and ikhfa.",
            body = listOf(
                "Nun sakinah adalah huruf nun yang mati (نْ), dan tanwin adalah bunyi nun di akhir kata yang ditandai harakat ganda (ً ٍ ٌ). Keduanya berperilaku sama: bunyinya berubah-ubah tergantung huruf sesudahnya. Ada lima hukum yang perlu dikenal, dan semuanya ditentukan oleh huruf yang datang setelah nun atau tanwin itu.",
                "Pertama, izhar (jelas): bila sesudahnya huruf tenggorokan yang enam, yaitu ء ه ع ح غ خ, bunyi nun diucapkan jelas apa adanya, tanpa dengung yang dipanjangkan. Contohnya أَنْعَمْتَ, nun dibaca terang sebelum ع. Kedua, idgham (melebur): nun dilebur ke huruf sesudahnya. Bila hurufnya ي ن م و, peleburan disertai dengung (ghunnah) sekitar dua harakat, disebut idgham bighunnah, seperti مَن يَقُولُ yang dibaca may-yaquul dengan dengung. Bila hurufnya ل atau ر, nun melebur tanpa dengung, disebut idgham bilaghunnah, seperti هُدًى لِّلْمُتَّقِينَ.",
                "Ketiga, iqlab (menukar): bila sesudahnya huruf ب, bunyi nun diganti menjadi bunyi mim yang samar disertai dengung, dan kedua bibir merapat ringan tanpa ditekan. Contohnya مِنْ بَعْدِ yang dibaca mim-ba'di dengan dengung. Di mushaf, hukum ini biasanya ditandai mim kecil di atas nun atau tanwin.",
                "Keempat, ikhfa (samar): bila sesudahnya salah satu dari lima belas huruf ص ذ ث ك ج ش ق س د ط ز ف ت ض ظ, bunyi nun disamarkan, tidak jelas dan tidak pula melebur penuh, sambil berdengung sekitar dua harakat dan lidah bersiap ke huruf berikutnya. Contohnya أَنْزَلْنَاهُ, nun sebelum ز dibaca samar berdengung. Kelima belas huruf ini adalah sisa huruf hijaiyah setelah dikurangi huruf izhar, idgham, dan iqlab.",
                "Kunci menghafalnya bukan menghafal daftar sekaligus, melainkan mengenali huruf sesudah nun atau tanwin setiap kali membaca. Dengung (ghunnah) pada idgham bighunnah, iqlab, dan ikhfa lamanya kira-kira dua harakat, yaitu selama dua ketukan jari, tidak lebih. Latih telinga dengan contoh-contoh di bawah, lalu cari contoh lain di surah pendek yang sudah hafal."
            ),
            bodyEn = listOf(
                "A silent nun (نْ) and tanwin (the doubled vowel marks ً ٍ ٌ, which sound like a nun) behave the same way: their sound changes depending on the letter that follows. There are five rules.",
                "Izhar (clear): before the six throat letters ء ه ع ح غ خ, pronounce the nun plainly, as in أَنْعَمْتَ. Idgham (merging): the nun merges into ي ن م و with a hum of about two beats (idgham bighunnah, as in مَن يَقُولُ), or into ل and ر without a hum (idgham bilaghunnah, as in هُدًى لِّلْمُتَّقِينَ).",
                "Iqlab (converting): before ب, the nun becomes a light mim sound with a hum, as in مِنْ بَعْدِ. Ikhfa (hiding): before the remaining fifteen letters ص ذ ث ك ج ش ق س د ط ز ف ت ض ظ, the nun is veiled with a two-beat hum, as in أَنْزَلْنَاهُ.",
                "The trick is not memorizing lists at once but noticing the letter after every silent nun or tanwin as you read."
            ),
            letters = "ء ه ع ح غ خ ي ن م و ل ر ب ص ذ ث ك ج ش ق س د ط ز ف ت ض ظ",
            examples = listOf(
                TajwidExample("صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ", "أَنْعَمْتَ", "shiraathal-ladziina an'amta 'alaihim", 1, 7),
                TajwidExample("وَمِنَ النَّاسِ مَن يَقُولُ", "مَن يَقُولُ", "wa minan-naasi may-yaquul", 2, 8),
                TajwidExample("هُدًى لِّلْمُتَّقِينَ", "هُدًى لِّلْمُتَّقِينَ", "hudal-lil-muttaqiin", 2, 2),
                TajwidExample("مِنْ بَعْدِ مِيثَاقِهِ", "مِنْ بَعْدِ", "mim-ba'di miitsaaqih", 2, 27),
                TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1)
            )
        ),
        TajwidLesson(
            id = "mim-sakinah",
            title = "Mim Sakinah",
            titleEn = "Silent Mim",
            summary = "Tiga hukum mim mati: ikhfa syafawi, idgham mitslain, dan izhar syafawi.",
            summaryEn = "The three rules of silent mim: ikhfa syafawi, idgham mitslain, and izhar syafawi.",
            body = listOf(
                "Mim sakinah adalah huruf mim yang mati (مْ). Hukumnya lebih sederhana daripada nun sakinah, hanya tiga, dan semuanya ditentukan oleh huruf sesudahnya. Karena mim keluar dari bibir, dua dari tiga hukum ini menyandang nama syafawi, yang artinya berkaitan dengan bibir.",
                "Pertama, ikhfa syafawi: bila sesudah mim mati ada huruf ب, bunyi mim disamarkan dengan dengung sekitar dua harakat, kedua bibir merapat ringan tanpa ditekan kuat, lalu langsung masuk ke huruf ba. Contohnya تَرْمِيهِم بِحِجَارَةٍ. Kedua, idgham mitslain (melebur dua huruf yang sama): bila sesudahnya huruf م juga, mim pertama melebur ke mim kedua dan dibaca bertasydid dengan dengung, seperti لَهُم مَّا yang dibaca lahum-maa.",
                "Ketiga, izhar syafawi: bila sesudahnya huruf selain ب dan م, mim dibaca jelas apa adanya, misalnya أَلَمْ نَشْرَحْ dan عَلَيْهِمْ وَلَا. Hati-hati terutama sebelum huruf و dan ف, karena ketiganya sama-sama keluar dari bibir sehingga mim mudah ikut samar atau melebur; jaga agar mim tetap terdengar terang sebelum kedua huruf itu.",
                "Ringkasnya: mim mati bertemu ba dibaca samar berdengung, bertemu mim melebur berdengung, bertemu huruf lain dibaca jelas. Tiga kaidah ini muncul sangat sering, terutama pada kata-kata seperti لَهُمْ, عَلَيْهِمْ, dan هُمْ, jadi menguasainya terasa sekali manfaatnya dalam bacaan sehari-hari."
            ),
            bodyEn = listOf(
                "A silent mim (مْ) has only three rules, decided by the letter after it. Because mim comes from the lips, two of them carry the name syafawi, meaning lip-related.",
                "Ikhfa syafawi: before ب, veil the mim with a two-beat hum and lightly closed lips, as in تَرْمِيهِم بِحِجَارَةٍ. Idgham mitslain: before another م, merge the two into one doubled mim with a hum, as in لَهُم مَّا. Izhar syafawi: before any other letter, pronounce the mim clearly, as in أَلَمْ نَشْرَحْ; take extra care before و and ف, which share the lips and tempt the mim to blur."
            ),
            letters = "م ب و ف",
            examples = listOf(
                TajwidExample("تَرْمِيهِم بِحِجَارَةٍ مِنْ سِجِّيلٍ", "تَرْمِيهِم بِحِجَارَةٍ", "tarmiihim-bihijaaratim-min sijjiil", 105, 4),
                TajwidExample("لَهُم مَّا يَشَاءُونَ عِنْدَ رَبِّهِمْ", "لَهُم مَّا", "lahum-maa yasyaa'uuna 'inda rabbihim", 42, 22),
                TajwidExample("أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "أَلَمْ نَشْرَحْ", "alam nasyrah laka shadrak", 94, 1),
                TajwidExample("عَلَيْهِمْ وَلَا الضَّالِّينَ", "عَلَيْهِمْ وَلَا", "'alaihim wa lad-dhaalliin", 1, 7)
            )
        ),
        TajwidLesson(
            id = "mad",
            title = "Mad: Panjang Pendek Bacaan",
            titleEn = "Mad: Lengthening the Vowel",
            summary = "Mad thabi'i dua harakat, dan mad-mad cabang yang lebih panjang karena hamzah atau sukun.",
            summaryEn = "Natural lengthening of two beats, and the longer branches caused by hamzah or sukun.",
            body = listOf(
                "Mad artinya memanjangkan bunyi. Huruf mad ada tiga: alif setelah fathah, wau mati setelah dhammah, dan ya mati setelah kasrah. Panjang dasarnya, yang disebut mad thabi'i atau mad asli, adalah dua harakat, kira-kira selama dua ketukan jari, seperti bunyi aa pada قَالَ dan ii pada فِي. Mad thabi'i tidak boleh kurang dari dua harakat dan tidak boleh ditambah-tambah.",
                "Bila sesudah huruf mad ada hamzah dalam satu kata yang sama, mad dipanjangkan empat sampai lima harakat; ini mad wajib muttashil, contohnya السَّمَاءِ. Bila hamzah berada di awal kata berikutnya, namanya mad jaiz munfashil, boleh dibaca dua, empat, atau lima harakat, contohnya بِمَا أُنزِلَ. Dalam riwayat Hafs jalur yang masyhur, munfashil umumnya dibaca empat atau lima harakat bila muttashil dibaca lima; yang penting konsisten dan mengikuti guru.",
                "Bila sesudah huruf mad ada huruf bertasydid atau huruf mati yang asli dalam satu kata, mad dipanjangkan enam harakat; ini mad lazim, contoh paling terkenal الضَّالِّينَ di akhir Al-Fatihah. Enam harakat adalah panjang maksimum, jadi jangan sampai الضَّالِّينَ dibaca terburu-buru seperti mad biasa.",
                "Ada pula mad yang muncul karena berhenti. Mad 'aridh lissukun terjadi bila kita berhenti pada akhir kata yang huruf sebelum terakhirnya adalah huruf mad, seperti berhenti pada نَسْتَعِينُ; boleh dibaca dua, empat, atau enam harakat. Mirip dengannya mad layyin: huruf wau atau ya mati yang didahului fathah lalu kita berhenti sesudahnya, seperti قُرَيْشٍ, juga boleh dua, empat, atau enam harakat.",
                "Kesalahan yang paling sering adalah tidak konsisten: mad yang sama kadang dua, kadang empat harakat tanpa sebab. Gunakan ketukan jari atau tepukan ringan saat berlatih, dan jaga agar bacaan dalam satu majelis memakai ukuran yang sama."
            ),
            bodyEn = listOf(
                "Mad means lengthening. Its letters are alif after fathah, silent waw after dhammah, and silent ya after kasrah. The natural length, mad thabi'i, is two beats, as in قَالَ; never shorten or stretch it without cause.",
                "A hamzah after the mad letter in the same word gives mad wajib muttashil, four to five beats, as in السَّمَاءِ. A hamzah starting the next word gives mad jaiz munfashil, two, four, or five beats, as in بِمَا أُنزِلَ. A doubled or originally silent letter after mad in one word gives mad lazim, a full six beats, as in الضَّالِّينَ.",
                "Stopping creates two more: mad 'aridh lissukun, when you stop after a mad letter as in نَسْتَعِينُ, and mad layyin, stopping after a silent waw or ya preceded by fathah as in قُرَيْشٍ; both may be two, four, or six beats. Whatever you choose, stay consistent."
            ),
            letters = "ا و ي ء",
            examples = listOf(
                TajwidExample("وَإِذْ قَالَ رَبُّكَ لِلْمَلَائِكَةِ", "قَالَ", "wa idz qaala rabbuka lil-malaa'ikah", 2, 30),
                TajwidExample("أَوْ كَصَيِّبٍ مِنَ السَّمَاءِ", "السَّمَاءِ", "au kashayyibim-minas-samaa'", 2, 19),
                TajwidExample("بِمَا أُنزِلَ إِلَيْكَ", "بِمَا أُنزِلَ", "bimaa unzila ilaika", 2, 4),
                TajwidExample("وَلَا الضَّالِّينَ", "الضَّالِّينَ", "wa lad-dhaalliin", 1, 7),
                TajwidExample("إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "نَسْتَعِينُ", "iyyaaka na'budu wa iyyaaka nasta'iin", 1, 5),
                TajwidExample("لِإِيلَافِ قُرَيْشٍ", "قُرَيْشٍ", "li-iilaafi quraiisy", 106, 1)
            )
        ),
        TajwidLesson(
            id = "qalqalah-tafkhim",
            title = "Qalqalah, Tafkhim, dan Tarqiq",
            titleEn = "Qalqalah, Heavy and Light Letters",
            summary = "Huruf yang memantul, serta kapan lam jalalah dan ra dibaca tebal atau tipis.",
            summaryEn = "The echoing letters, and when the lam of Allah's name and the letter ra are heavy or light.",
            body = listOf(
                "Qalqalah adalah bunyi pantulan atau getaran ringan yang muncul ketika huruf-huruf tertentu dalam keadaan mati. Hurufnya lima: ق ط ب ج د, mudah diingat dengan rangkaian bunyi quthbu-jadin. Pantulannya kecil saja, sekadar membuka kembali tempat keluar huruf, bukan menambah harakat baru; misalnya ق pada الْفَلَقِ saat kita berhenti di akhir ayat.",
                "Qalqalah yang pantulannya lebih terasa disebut qalqalah kubra, yaitu ketika huruf qalqalah mati karena berhenti (waqaf) di akhir kata, apalagi bila bertasydid. Yang lebih ringan disebut qalqalah shughra, yaitu ketika huruf qalqalah mati di tengah kata atau di tengah bacaan, seperti د pada قَدْ أَفْلَحَ dan ب pada يَبْعَثُهُمُ. Keduanya sama-sama dipantulkan, hanya kadarnya berbeda.",
                "Selain pantulan, huruf juga punya sifat tebal (tafkhim) dan tipis (tarqiq). Huruf-huruf isti'la, yaitu خ ص ض غ ط ق ظ, selalu dibaca tebal dengan pangkal lidah terangkat. Huruf lain umumnya tipis, kecuali lam pada lafaz Allah (lam jalalah) dan huruf ra yang dapat berubah-ubah tergantung harakat di sekitarnya.",
                "Lam jalalah dibaca tebal bila huruf sebelumnya berharakat fathah atau dhammah, seperti pada قُلْ هُوَ اللَّهُ: lam didahului dhammah sehingga dibaca tebal, huwallaah. Sebaliknya, lam dibaca tipis bila huruf sebelumnya berharakat kasrah, seperti pada بِسْمِ اللَّهِ dan بِاللَّهِ: bismillaah, billaah. Jadi perhatikan harakat sebelum lafaz Allah, bukan harakat lam itu sendiri.",
                "Huruf ra dibaca tebal bila ia berharakat fathah atau dhammah, seperti رَبِّ pada رَبِّ الْعَالَمِينَ, dan dibaca tipis bila berharakat kasrah, seperti رِزْقًا. Bila ra mati, lihat harakat huruf sebelumnya: bila fathah atau dhammah dibaca tebal, bila kasrah dibaca tipis, dengan beberapa pengecualian yang dipelajari lebih lanjut bersama guru."
            ),
            bodyEn = listOf(
                "Qalqalah is the slight echo released when five letters, ق ط ب ج د, are silent. The echo is small, just reopening the articulation point, not adding a new vowel, as with the ق of الْفَلَقِ when you stop at the verse end. It is stronger (kubra) when stopping, lighter (shughra) mid-word.",
                "Letters also have heaviness (tafkhim) and lightness (tarqiq). The seven isti'la letters خ ص ض غ ط ق ظ are always heavy. Most others are light, except the lam in Allah's name and the letter ra, which change with context.",
                "The lam of Allah is heavy after fathah or dhammah, as in هُوَ اللَّهُ, and light after kasrah, as in بِسْمِ اللَّهِ and بِاللَّهِ. Ra is heavy with fathah or dhammah, as in رَبِّ, and light with kasrah; a silent ra follows the vowel before it."
            ),
            letters = "ق ط ب ج د خ ص ض غ ظ ل ر",
            examples = listOf(
                TajwidExample("قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "الْفَلَقِ", "qul a'uudzu birabbil-falaq", 113, 1),
                TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "اللَّهُ", "qul huwallaahu ahad", 112, 1),
                TajwidExample("مَن يَقُولُ آمَنَّا بِاللَّهِ", "بِاللَّهِ", "may-yaquulu aamannaa billaah", 2, 8),
                TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "رَبِّ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2)
            )
        ),
        TajwidLesson(
            id = "waqaf",
            title = "Tanda Waqaf: Berhenti dan Memulai",
            titleEn = "Waqf Signs: Stopping and Starting",
            summary = "Arti tanda-tanda berhenti di mushaf dan cara berhenti serta memulai bacaan dengan benar.",
            summaryEn = "What the stopping signs in the mushaf mean, and how to stop and resume correctly.",
            body = listOf(
                "Waqaf artinya berhenti sejenak di akhir kata untuk mengambil napas, dengan niat melanjutkan bacaan. Mushaf Indonesia memberi tanda-tanda kecil di atas kata untuk menolong pembaca memilih tempat berhenti yang tidak merusak makna. Mengenal tanda ini membuat bacaan lebih tenang dan makna ayat tetap utuh.",
                "Tanda yang paling penting: مـ (mim kecil) artinya wajib berhenti, karena menyambungnya dapat mengubah makna. لا artinya jangan berhenti di situ, lanjutkan bacaan. ج artinya boleh berhenti dan boleh lanjut, keduanya sama baik. صلى artinya lebih baik lanjut, tetapi berhenti pun boleh. قلى artinya lebih baik berhenti, tetapi lanjut pun boleh. Terakhir, tanda ۛ yang muncul berpasangan disebut mu'anaqah: boleh berhenti pada salah satu dari dua tempat itu, tetapi tidak pada keduanya.",
                "Contoh mu'anaqah yang terkenal ada di awal Al-Baqarah: لَا رَيْبَ ۛ فِيهِ ۛ هُدًى. Kita boleh berhenti setelah رَيْبَ lalu mulai dari فِيهِ, atau menyambung sampai فِيهِ lalu berhenti di sana; yang tidak boleh adalah berhenti di kedua tempat itu. Contoh قلى ada pada بَشَرٌ ۗ لِسَانُ الَّذِي di surah An-Nahl, berhenti di sana lebih baik agar tidak tercampur ucapan orang kafir dengan penjelasan Allah. Contoh صلى ada pada إِنَّ اللَّهَ مَعَنَا ۖ فَأَنْزَلَ di surah At-Taubah, lebih baik disambung. Contoh مـ ada pada يَسْمَعُونَ ۘ وَالْمَوْتَىٰ di surah Al-An'am, wajib berhenti agar tidak disangka orang mati ikut mendengar.",
                "Cara berhenti: matikan harakat huruf terakhir kata tempat berhenti, kecuali tanwin fathah yang diganti bunyi alif panjang dua harakat, dan ta marbuthah yang berubah menjadi ha mati. Cara memulai lagi: mulailah dari kata yang maknanya utuh; bila terpaksa berhenti di tengah kalimat karena napas habis, ulangi dari beberapa kata sebelumnya yang masih berkaitan, jangan mulai dari kata yang menggantung.",
                "Berhenti di akhir ayat selalu baik, mengikuti sunnah membaca ayat demi ayat. Dan ingat, berhenti bukan sekadar soal napas: tempat berhenti yang salah dapat memotong makna, karena itu tanda-tanda waqaf adalah penolong yang patut dipatuhi, terutama bagi pemula."
            ),
            bodyEn = listOf(
                "Waqf means pausing at the end of a word to breathe, intending to continue. Indonesian mushafs print small signs above words to help you stop without breaking the meaning.",
                "The main signs: مـ means you must stop; لا means do not stop; ج means either is fine; صلى means continuing is better; قلى means stopping is better; and the paired sign ۛ (mu'anaqah) means stop at one of the two places, not both, as in لَا رَيْبَ ۛ فِيهِ ۛ at the start of Al-Baqarah.",
                "When stopping, silence the final vowel, except tanwin fathah which becomes a two-beat alif, and ta marbuthah which becomes a silent ha. When resuming after running out of breath, restart from a few words back where the meaning is whole. Stopping at verse ends is always good."
            ),
            letters = "مـ لا ج صلى قلى ۛ",
            examples = listOf(
                TajwidExample("ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ", "لَا رَيْبَ ۛ فِيهِ ۛ", "dzaalikal-kitaabu laa raiba fiih, hudal-lil-muttaqiin", 2, 2),
                TajwidExample("إِنَّمَا يُعَلِّمُهُ بَشَرٌ ۗ لِسَانُ الَّذِي يُلْحِدُونَ إِلَيْهِ أَعْجَمِيٌّ", "بَشَرٌ ۗ", "innamaa yu'allimuhuu basyar, lisaanul-ladzii yulhiduuna ilaihi a'jamiyy", 16, 103),
                TajwidExample("لَا تَحْزَنْ إِنَّ اللَّهَ مَعَنَا ۖ فَأَنْزَلَ اللَّهُ سَكِينَتَهُ عَلَيْهِ", "مَعَنَا ۖ", "laa tahzan innallaaha ma'anaa, fa-anzalallaahu sakiinatahuu 'alaih", 9, 40),
                TajwidExample("إِنَّمَا يَسْتَجِيبُ الَّذِينَ يَسْمَعُونَ ۘ وَالْمَوْتَىٰ يَبْعَثُهُمُ اللَّهُ", "يَسْمَعُونَ ۘ", "innamaa yastajiibul-ladziina yasma'uun, wal-mautaa yab'atsuhumullaah", 6, 36)
            )
        ),
        TajwidLesson(
            id = "latihan-talaqqi",
            title = "Latihan dan Talaqqi dengan Guru",
            titleEn = "Practice and Learning Face to Face with a Teacher",
            summary = "Cara berlatih yang efektif dan mengapa bacaan tetap perlu disetorkan kepada guru.",
            summaryEn = "How to practice effectively and why recitation still needs a teacher's ear.",
            body = listOf(
                "Tajwid pada akhirnya adalah keterampilan, seperti berenang: membaca teorinya saja tidak cukup. Latihan yang efektif itu singkat tetapi rutin. Misalnya sepuluh menit sehari membaca satu halaman dengan tartil, perlahan dan jelas, sambil memperhatikan satu kaidah saja, jauh lebih bermanfaat daripada membaca banyak halaman terburu-buru tanpa perhatian.",
                "Urutan latihan yang disarankan: pertama, dengarkan bacaan qari yang bacaannya jelas sambil mengikuti mushaf dengan mata. Kedua, tirukan ayat demi ayat dengan suara yang terdengar oleh telinga sendiri, jangan hanya dalam hati. Ketiga, rekam bacaan sendiri sesekali dan dengarkan kembali; banyak kesalahan yang baru terdengar saat diputar ulang. Keempat, tandai kata-kata yang sering salah dan ulangi khusus kata itu.",
                "Namun ada batas latihan mandiri: telinga kita sering tidak menangkap kesalahan sendiri, terutama makhraj huruf yang mirip. Di sinilah talaqqi berperan, yaitu membaca di hadapan guru yang mendengar, membetulkan, dan memberi contoh. Inilah cara Al-Qur'an diajarkan sejak masa Nabi, dan sanad bacaan para guru bersambung dengan cara itu. Carilah guru di masjid atau majelis terdekat, atau kelas daring dengan guru yang benar-benar menyimak bacaan, bukan hanya memberi materi.",
                "Saat menyetor bacaan, jangan malu dikoreksi; koreksi adalah inti talaqqi. Catat koreksi guru, misalnya huruf tertentu yang masih tertukar atau mad yang kurang panjang, lalu latih khusus hal itu sebelum pertemuan berikutnya. Kemajuan tajwid biasanya terasa setelah beberapa pekan latihan yang jujur seperti ini.",
                "Terakhir, jaga adab membaca: berwudu bila mampu, menghadap kiblat, membaca dengan tartil dan suara yang baik tanpa dibuat-buat, serta merenungi makna ayat yang dibaca. Tujuan tajwid bukan memamerkan suara, melainkan menjaga bacaan dan menghadirkan hati di hadapan kalam Allah."
            ),
            bodyEn = listOf(
                "Tajwid is a skill, like swimming: theory alone is not enough. Short daily practice beats rare long sessions. Read one page slowly and clearly for ten minutes, focusing on a single rule at a time.",
                "A good routine: listen to a clear reciter while following the mushaf, imitate verse by verse out loud, record yourself now and then, and drill the words you often miss.",
                "But self-practice has limits, because we rarely hear our own mistakes. Talaqqi, reciting before a teacher who listens and corrects, is how the Qur'an has always been taught. Find a teacher at a nearby mosque or an online class where your recitation is actually heard, note every correction, and drill it before the next session."
            ),
            letters = "ن م ق ط ب ج د ا و ي",
            examples = listOf(
                TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الْحَمْدُ لِلَّهِ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2),
                TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "قُلْ هُوَ اللَّهُ", "qul huwallaahu ahad", 112, 1),
                TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "إِنَّا أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1)
            )
        )
    )

    val QUIZ: List<TajwidQuiz> = listOf(
        TajwidQuiz(
            id = "kuis-izhar",
            question = "Nun mati pada potongan ayat ini bertemu huruf ع. Hukum bacaannya adalah...",
            questionEn = "The silent nun in this phrase is followed by the letter ع. Its rule is...",
            arabic = "أَنْعَمْتَ عَلَيْهِمْ",
            options = listOf("Izhar", "Ikhfa", "Iqlab", "Idgham bighunnah"),
            optionsEn = listOf("Izhar (clear)", "Ikhfa (hidden)", "Iqlab (converted)", "Idgham with ghunnah"),
            answerIndex = 0,
            explanation = "ع adalah huruf tenggorokan, jadi nun dibaca jelas apa adanya. Ini hukum izhar.",
            explanationEn = "ع is a throat letter, so the nun is pronounced clearly. This is izhar.",
            surah = 1, ayah = 7
        ),
        TajwidQuiz(
            id = "kuis-idgham-bighunnah",
            question = "Nun mati pada مَنْ bertemu huruf ي. Hukum bacaannya adalah...",
            questionEn = "The silent nun of مَنْ is followed by ي. Its rule is...",
            arabic = "مَن يَقُولُ",
            options = listOf("Izhar", "Iqlab", "Idgham bighunnah", "Ikhfa syafawi"),
            optionsEn = listOf("Izhar (clear)", "Iqlab (converted)", "Idgham with ghunnah", "Ikhfa syafawi"),
            answerIndex = 2,
            explanation = "ي adalah salah satu huruf idgham bighunnah (ي ن م و), jadi nun melebur ke ya disertai dengung dua harakat.",
            explanationEn = "ي is one of the idgham bighunnah letters (ي ن م و), so the nun merges into the ya with a two-beat hum.",
            surah = 2, ayah = 8
        ),
        TajwidQuiz(
            id = "kuis-idgham-bilaghunnah",
            question = "Tanwin pada هُدًى bertemu huruf ل. Hukum bacaannya adalah...",
            questionEn = "The tanwin of هُدًى is followed by ل. Its rule is...",
            arabic = "هُدًى لِّلْمُتَّقِينَ",
            options = listOf("Idgham bighunnah", "Idgham bilaghunnah", "Ikhfa", "Izhar syafawi"),
            optionsEn = listOf("Idgham with ghunnah", "Idgham without ghunnah", "Ikhfa (hidden)", "Izhar syafawi"),
            answerIndex = 1,
            explanation = "ل dan ر adalah huruf idgham bilaghunnah: tanwin melebur ke lam tanpa dengung.",
            explanationEn = "ل and ر take idgham without ghunnah: the tanwin merges into the lam with no hum.",
            surah = 2, ayah = 2
        ),
        TajwidQuiz(
            id = "kuis-iqlab",
            question = "Nun mati pada مِنْ bertemu huruf ب. Hukum bacaannya adalah...",
            questionEn = "The silent nun of مِنْ is followed by ب. Its rule is...",
            arabic = "مِنْ بَعْدِ",
            options = listOf("Ikhfa", "Izhar", "Idgham mitslain", "Iqlab"),
            optionsEn = listOf("Ikhfa (hidden)", "Izhar (clear)", "Idgham mitslain", "Iqlab (converted)"),
            answerIndex = 3,
            explanation = "Nun mati bertemu ba berubah menjadi bunyi mim yang samar disertai dengung. Ini hukum iqlab.",
            explanationEn = "A silent nun before ba turns into a veiled mim sound with a hum. This is iqlab.",
            surah = 2, ayah = 27
        ),
        TajwidQuiz(
            id = "kuis-ikhfa",
            question = "Nun mati pada أَنْزَلْنَاهُ bertemu huruf ز. Hukum bacaannya adalah...",
            questionEn = "The silent nun in أَنْزَلْنَاهُ is followed by ز. Its rule is...",
            arabic = "إِنَّا أَنْزَلْنَاهُ",
            options = listOf("Ikhfa", "Izhar", "Iqlab", "Idgham bilaghunnah"),
            optionsEn = listOf("Ikhfa (hidden)", "Izhar (clear)", "Iqlab (converted)", "Idgham without ghunnah"),
            answerIndex = 0,
            explanation = "ز adalah salah satu dari lima belas huruf ikhfa, jadi nun dibaca samar disertai dengung dua harakat.",
            explanationEn = "ز is one of the fifteen ikhfa letters, so the nun is veiled with a two-beat hum.",
            surah = 97, ayah = 1
        ),
        TajwidQuiz(
            id = "kuis-ikhfa-syafawi",
            question = "Mim mati pada تَرْمِيهِمْ bertemu huruf ب. Hukum bacaannya adalah...",
            questionEn = "The silent mim of تَرْمِيهِمْ is followed by ب. Its rule is...",
            arabic = "تَرْمِيهِم بِحِجَارَةٍ",
            options = listOf("Izhar syafawi", "Idgham mitslain", "Ikhfa syafawi", "Iqlab"),
            optionsEn = listOf("Izhar syafawi", "Idgham mitslain", "Ikhfa syafawi", "Iqlab (converted)"),
            answerIndex = 2,
            explanation = "Mim mati bertemu ba dibaca samar dengan dengung dan bibir merapat ringan. Ini ikhfa syafawi.",
            explanationEn = "A silent mim before ba is veiled with a hum and lightly closed lips. This is ikhfa syafawi.",
            surah = 105, ayah = 4
        ),
        TajwidQuiz(
            id = "kuis-idgham-mitslain",
            question = "Mim mati pada لَهُمْ bertemu huruf م. Hukum bacaannya adalah...",
            questionEn = "The silent mim of لَهُمْ is followed by م. Its rule is...",
            arabic = "لَهُم مَّا يَشَاءُونَ",
            options = listOf("Ikhfa syafawi", "Idgham mitslain", "Izhar syafawi", "Idgham bilaghunnah"),
            optionsEn = listOf("Ikhfa syafawi", "Idgham mitslain", "Izhar syafawi", "Idgham without ghunnah"),
            answerIndex = 1,
            explanation = "Dua mim bertemu: mim pertama melebur ke mim kedua dan dibaca bertasydid dengan dengung. Ini idgham mitslain.",
            explanationEn = "Two mims meet: the first merges into the second as a doubled mim with a hum. This is idgham mitslain.",
            surah = 42, ayah = 22
        ),
        TajwidQuiz(
            id = "kuis-izhar-syafawi",
            question = "Mim mati pada أَلَمْ bertemu huruf ن. Hukum bacaannya adalah...",
            questionEn = "The silent mim of أَلَمْ is followed by ن. Its rule is...",
            arabic = "أَلَمْ نَشْرَحْ",
            options = listOf("Ikhfa syafawi", "Idgham mitslain", "Iqlab", "Izhar syafawi"),
            optionsEn = listOf("Ikhfa syafawi", "Idgham mitslain", "Iqlab (converted)", "Izhar syafawi"),
            answerIndex = 3,
            explanation = "Mim mati bertemu huruf selain ba dan mim dibaca jelas. Ini izhar syafawi.",
            explanationEn = "A silent mim before any letter other than ba or mim is pronounced clearly. This is izhar syafawi.",
            surah = 94, ayah = 1
        ),
        TajwidQuiz(
            id = "kuis-mad-lazim",
            question = "Berapa harakat panjang mad pada kata الضَّالِّينَ?",
            questionEn = "How many beats is the mad in the word الضَّالِّينَ?",
            arabic = "وَلَا الضَّالِّينَ",
            options = listOf("Dua harakat", "Empat harakat", "Enam harakat", "Lima harakat"),
            optionsEn = listOf("Two beats", "Four beats", "Six beats", "Five beats"),
            answerIndex = 2,
            explanation = "Huruf mad bertemu huruf bertasydid dalam satu kata adalah mad lazim, dibaca enam harakat.",
            explanationEn = "A mad letter followed by a doubled letter in one word is mad lazim, read for six beats.",
            surah = 1, ayah = 7
        ),
        TajwidQuiz(
            id = "kuis-mad-wajib-muttashil",
            question = "Mad pada kata السَّمَاءِ, yang huruf madnya bertemu hamzah dalam satu kata, disebut...",
            questionEn = "The mad in السَّمَاءِ, where the mad letter meets a hamzah in one word, is called...",
            arabic = "مِنَ السَّمَاءِ",
            options = listOf("Mad thabi'i", "Mad wajib muttashil", "Mad jaiz munfashil", "Mad layyin"),
            optionsEn = listOf("Mad thabi'i", "Mad wajib muttashil", "Mad jaiz munfashil", "Mad layyin"),
            answerIndex = 1,
            explanation = "Huruf mad bertemu hamzah dalam satu kata adalah mad wajib muttashil, dibaca empat sampai lima harakat.",
            explanationEn = "A mad letter meeting a hamzah in the same word is mad wajib muttashil, read for four to five beats.",
            surah = 2, ayah = 19
        ),
        TajwidQuiz(
            id = "kuis-mad-jaiz-munfashil",
            question = "Mad pada بِمَا yang bertemu hamzah di awal kata berikutnya disebut...",
            questionEn = "The mad of بِمَا meeting a hamzah at the start of the next word is called...",
            arabic = "بِمَا أُنزِلَ",
            options = listOf("Mad jaiz munfashil", "Mad lazim", "Mad wajib muttashil", "Mad 'aridh lissukun"),
            optionsEn = listOf("Mad jaiz munfashil", "Mad lazim", "Mad wajib muttashil", "Mad 'aridh lissukun"),
            answerIndex = 0,
            explanation = "Huruf mad di akhir kata bertemu hamzah di awal kata berikutnya adalah mad jaiz munfashil, boleh dua, empat, atau lima harakat.",
            explanationEn = "A mad letter at a word's end meeting a hamzah starting the next word is mad jaiz munfashil: two, four, or five beats.",
            surah = 2, ayah = 4
        ),
        TajwidQuiz(
            id = "kuis-qalqalah",
            question = "Huruf ق pada الْفَلَقِ ketika berhenti di akhir ayat dibaca dengan pantulan. Sifat ini disebut...",
            questionEn = "The ق of الْفَلَقِ echoes when stopping at the verse end. This quality is called...",
            arabic = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
            options = listOf("Ghunnah", "Qalqalah", "Tafkhim", "Ikhfa"),
            optionsEn = listOf("Ghunnah (hum)", "Qalqalah (echo)", "Tafkhim (heaviness)", "Ikhfa (hiding)"),
            answerIndex = 1,
            explanation = "ق adalah salah satu huruf qalqalah (ق ط ب ج د); saat mati karena berhenti, bunyinya dipantulkan ringan.",
            explanationEn = "ق is one of the qalqalah letters (ق ط ب ج د); when silenced by stopping, it is released with a light echo.",
            surah = 113, ayah = 1
        ),
        TajwidQuiz(
            id = "kuis-waqaf-muanaqah",
            question = "Tanda ۛ yang muncul berpasangan pada potongan ayat ini artinya...",
            questionEn = "The paired sign ۛ in this phrase means...",
            arabic = "لَا رَيْبَ ۛ فِيهِ ۛ",
            options = listOf(
                "Wajib berhenti di kedua tempat",
                "Tidak boleh berhenti sama sekali",
                "Lebih baik lanjut di kedua tempat",
                "Boleh berhenti pada salah satu tempat, tidak pada keduanya"
            ),
            optionsEn = listOf(
                "You must stop at both places",
                "You must not stop at all",
                "Continuing at both places is better",
                "Stop at one of the two places, not both"
            ),
            answerIndex = 3,
            explanation = "Tanda ۛ disebut mu'anaqah: pilih berhenti di salah satu dari dua tempat itu, jangan berhenti di keduanya.",
            explanationEn = "The sign ۛ is mu'anaqah: stop at one of the two places, not at both.",
            surah = 2, ayah = 2
        )
    )

    /** Pelajaran dengan [id] tertentu, atau null bila tidak ada. */
    fun lesson(id: String): TajwidLesson? = LESSONS.firstOrNull { it.id == id }

    /**
     * Mencari pelajaran yang judul, ringkasan, isi, atau hurufnya memuat
     * [query] (tidak peka huruf besar-kecil). Query kosong mengembalikan
     * semua pelajaran.
     */
    fun search(query: String): List<TajwidLesson> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return LESSONS
        return LESSONS.filter { lesson ->
            lesson.id.contains(q) ||
                lesson.title.lowercase().contains(q) ||
                lesson.titleEn.lowercase().contains(q) ||
                lesson.summary.lowercase().contains(q) ||
                lesson.summaryEn.lowercase().contains(q) ||
                lesson.letters.contains(q) ||
                lesson.body.any { it.lowercase().contains(q) } ||
                lesson.bodyEn.any { it.lowercase().contains(q) }
        }
    }
}
