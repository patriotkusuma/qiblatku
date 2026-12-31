package id.qiblatku.app

/** Pelajaran tajwid tahap 3-4 (panjang, tebal-tipis, berhenti, praktik).
 *  Sumber dan aturan isi: lihat TajwidData. */
internal val TAJWID_LESSONS_TAHAP_3_4: List<TajwidLesson> = listOf(
    TajwidLesson(
        id = "mad", stage = 3,
        title = "Mad: Panjang Pendek Bacaan",
        titleEn = "Mad: Lengthening the Vowel",
        summary = "Mad thabi'i dua harakat, dan mad-mad cabang yang lebih panjang karena hamzah atau sukun.",
        summaryEn = "Natural lengthening of two beats, and the longer branches caused by hamzah or sukun.",
        body = listOf(
            "Mad artinya memanjangkan bunyi. Huruf mad ada tiga: alif setelah fathah, wau mati setelah dhammah, dan ya mati setelah kasrah. Panjang dasarnya, yang disebut mad thabi'i atau mad asli, adalah dua harakat, kira-kira selama dua ketukan jari, seperti bunyi aa pada قَالَ dan ii pada فِي. Mad thabi'i tidak boleh kurang dari dua harakat dan tidak boleh ditambah-tambah.",
            "Bila sesudah huruf mad ada hamzah dalam satu kata yang sama, mad dipanjangkan empat sampai lima harakat; ini mad wajib muttashil, contohnya السَّمَاءِ. Bila hamzah berada di awal kata berikutnya, namanya mad jaiz munfashil, boleh dibaca dua, empat, atau lima harakat, contohnya بِمَا أُنزِلَ. Dalam riwayat Hafs jalur yang masyhur, munfashil umumnya dibaca empat atau lima harakat bila muttashil dibaca lima; yang penting konsisten dan mengikuti guru.",
            "Bila sesudah huruf mad ada huruf bertasydid atau huruf mati yang asli dalam satu kata, mad dipanjangkan enam harakat; ini mad lazim, contoh paling terkenal الضَّالِّينَ di akhir Al-Fatihah. Enam harakat adalah panjang maksimum, jadi jangan sampai الضَّالِّينَ dibaca terburu-buru seperti mad biasa.",
            "Ada pula mad yang muncul karena berhenti. Mad 'aridh lissukun terjadi bila kita berhenti pada akhir kata yang huruf sebelum terakhirnya adalah huruf mad, seperti berhenti pada نَسْتَعِينُ; boleh dibaca dua, empat, atau enam harakat. Mirip dengannya mad layyin: huruf wau atau ya mati yang didahului fathah lalu kita berhenti sesudahnya, seperti قُرَيْشٍ, juga boleh dua, empat, atau enam harakat. Cabang mad lain seperti badal dan shilah dibahas pada pelajaran berikutnya.",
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
        ),
        source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H).",
        sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH)."
    ),
    TajwidLesson(
        id = "mad-cabang", stage = 3,
        title = "Mad Cabang: Badal, Shilah, Lazim, dan Lainnya",
        titleEn = "Mad Branches: Badal, Shilah, Lazim, and More",
        summary = "Mad badal, shilah qashirah dan thawilah, 'iwadh, tamkin, farq, serta mad lazim kalimi dan harfi.",
        summaryEn = "Mad badal, short and long shilah, 'iwadh, tamkin, farq, and word and letter lazim.",
        body = listOf(
            "Selain mad pokok pada pelajaran sebelumnya, ada cabang-cabang mad yang panjangnya kembali ke kaidah yang sama. Mad badal terjadi bila hamzah mendahului huruf mad dalam satu kata, seperti آمَنُوا, أُوتُوا, dan إِيمَانًا; dibaca dua harakat seperti mad thabi'i, karena huruf madnya adalah pengganti hamzah kedua yang dilunakkan. Jangan dipanjangkan seperti muttashil hanya karena ada hamzah di dekatnya.",
            "Mad shilah berkaitan dengan ha kata ganti (ha dhamir) yang berharakat dhammah atau kasrah dan diapit dua huruf berharakat: bunyinya disambung memanjang seperti wau atau ya kecil. Bila sesudahnya bukan hamzah, panjangnya dua harakat, disebut shilah qashirah, seperti لَهُ مَا pada ayat kursi. Bila sesudahnya hamzah, panjangnya mengikuti munfashil, disebut shilah thawilah, seperti بِهِ أَن يُوصَلَ. Ha pada kata seperti فِيهِ dan عَلَيْهِ tidak dipanjangkan karena huruf sebelumnya mati, dan ada pengecualian terkenal يَرْضَهُ لَكُمْ yang tidak disambung panjang.",
            "Mad 'iwadh adalah pengganti tanwin fathah saat berhenti: kata seperti عَلِيمًا dan كَثِيرًا berhenti dibaca 'aliimaa, kaatsiiraa sepanjang dua harakat, kecuali ta marbuthah yang berhenti menjadi ha mati. Mad tamkin adalah ya bertasydid yang diikuti ya mati, seperti حُيِّيتُم dan النَّبِيِّينَ; kedua ya harus terdengar jelas dan dipanjangkan dua harakat, jangan sampai melebur menjadi satu ya. Mad farq adalah mad pada kata tanya آلذَّكَرَيْنِ dan sejenisnya yang hanya ada enam tempat; dibaca enam harakat untuk membedakannya dari kalimat berita, atau hamzah keduanya dilunakkan (tashil), dan yang masyhur dalam pengajaran adalah enam harakat.",
            "Mad lazim terbagi lagi. Lazim kalimi mutsaqqal: huruf mad bertemu huruf bertasydid dalam kata, seperti الضَّالِّينَ dan الْحَاقَّةُ, enam harakat. Lazim kalimi mukhaffaf: huruf mad bertemu huruf mati asli tanpa tasydid, hanya pada kata آلْآنَ di surah Yunus, enam harakat. Lazim harfi: pada huruf-huruf pembuka surah yang ejaannya tiga huruf dan tengahnya huruf mad, seperti لام pada الم dan سين pada يس, enam harakat; huruf 'ain pada كهيعص dan عسق boleh empat atau enam harakat. Huruf pembuka yang ejaannya dua huruf, seperti حا pada حم dan طا pada طه, dibaca dua harakat.",
            "Ringkasnya untuk dihafal urutannya: thabi'i, badal, shilah qashirah, 'iwadh, dan tamkin dua harakat; muttashil dan munfashil empat sampai lima; lazim dan farq enam; 'aridh dan layyin saat berhenti boleh dua, empat, atau enam. Ukuran yang dipilih harus sama sepanjang satu bacaan."
        ),
        bodyEn = listOf(
            "Mad badal is a hamzah before a mad letter in one word, as in آمَنُوا and إِيمَانًا, read two beats like natural mad. Mad shilah lengthens a pronoun ha between two vowelled letters: two beats when no hamzah follows (qashirah, as in لَهُ مَا), and like munfashil when a hamzah follows (thawilah, as in بِهِ أَن يُوصَلَ).",
            "Mad 'iwadh replaces tanwin fathah when stopping, as in عَلِيمًا read 'aliimaa. Mad tamkin keeps both ya sounds clear in حُيِّيتُم and النَّبِيِّينَ for two beats. Mad farq, in آلذَّكَرَيْنِ and five similar places, is read six beats to mark it as a question.",
            "Mad lazim is six beats: in words with a doubled letter after mad (الضَّالِّينَ), in the single word آلْآنَ, and in surah-opening letters spelled with three letters whose middle is a mad letter, as in الم and يس; the 'ain of كهيعص may be four or six."
        ),
        letters = "ا و ي ء ه ل م س ع",
        examples = listOf(
            TajwidExample("إِنَّ الَّذِينَ آمَنُوا وَالَّذِينَ هَادُوا", "آمَنُوا", "innal-ladziina aamanuu wal-ladziina haaduu", 2, 62),
            TajwidExample("لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ", "لَهُ مَا", "lahuu maa fis-samaawaati wa maa fil-ardh", 2, 255),
            TajwidExample("وَيَقْطَعُونَ مَا أَمَرَ اللَّهُ بِهِ أَن يُوصَلَ", "بِهِ أَن", "wa yaqtha'uuna maa amarallaahu bihii an yuushal", 2, 27),
            TajwidExample("وَإِذَا حُيِّيتُم بِتَحِيَّةٍ فَحَيُّوا بِأَحْسَنَ مِنْهَا", "حُيِّيتُم", "wa idzaa huyyiitum bitahiyyatin fahayyuu bi-ahsana minhaa", 4, 86),
            TajwidExample("الْحَاقَّةُ مَا الْحَاقَّةُ", "الْحَاقَّةُ", "al-haaqqah, mal-haaqqah", 69, 1),
            TajwidExample("الم ذَٰلِكَ الْكِتَابُ", "الم", "alif-laaam-miiim, dzaalikal-kitaab", 2, 1)
        ),
        source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah dan an-Nasyr (Ibn al-Jazari, w. 833 H); Hirz al-Amani (asy-Syathibi, w. 590 H).",
        sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah and an-Nashr (Ibn al-Jazari, d. 833 AH); Hirz al-Amani (ash-Shatibi, d. 590 AH)."
    ),
    TajwidLesson(
        id = "qalqalah-tafkhim", stage = 3,
        title = "Qalqalah, Tafkhim, dan Tarqiq: Gambaran Umum",
        titleEn = "Qalqalah, Heavy and Light Letters: Overview",
        summary = "Huruf yang memantul, serta kapan lam jalalah dan ra dibaca tebal atau tipis.",
        summaryEn = "The echoing letters, and when the lam of Allah's name and the letter ra are heavy or light.",
        body = listOf(
            "Qalqalah adalah bunyi pantulan atau getaran ringan yang muncul ketika huruf-huruf tertentu dalam keadaan mati. Hurufnya lima: ق ط ب ج د, mudah diingat dengan rangkaian bunyi quthbu-jadin. Pantulannya kecil saja, sekadar membuka kembali tempat keluar huruf, bukan menambah harakat baru; misalnya ق pada الْفَلَقِ saat kita berhenti di akhir ayat.",
            "Qalqalah yang pantulannya lebih terasa disebut qalqalah kubra, yaitu ketika huruf qalqalah mati karena berhenti (waqaf) di akhir kata, apalagi bila bertasydid. Yang lebih ringan disebut qalqalah shughra, yaitu ketika huruf qalqalah mati di tengah kata atau di tengah bacaan, seperti د pada قَدْ أَفْلَحَ dan ب pada يَبْعَثُهُمُ. Keduanya sama-sama dipantulkan, hanya kadarnya berbeda. Rinciannya ada pada pelajaran qalqalah berikutnya.",
            "Selain pantulan, huruf juga punya sifat tebal (tafkhim) dan tipis (tarqiq). Huruf-huruf isti'la, yaitu خ ص ض غ ط ق ظ, selalu dibaca tebal dengan pangkal lidah terangkat. Huruf lain umumnya tipis, kecuali lam pada lafaz Allah (lam jalalah) dan huruf ra yang dapat berubah-ubah tergantung harakat di sekitarnya.",
            "Lam jalalah dibaca tebal bila huruf sebelumnya berharakat fathah atau dhammah, seperti pada قُلْ هُوَ اللَّهُ: lam didahului dhammah sehingga dibaca tebal, huwallaah. Sebaliknya, lam dibaca tipis bila huruf sebelumnya berharakat kasrah, seperti pada بِسْمِ اللَّهِ dan بِاللَّهِ: bismillaah, billaah. Jadi perhatikan harakat sebelum lafaz Allah, bukan harakat lam itu sendiri.",
            "Huruf ra dibaca tebal bila ia berharakat fathah atau dhammah, seperti رَبِّ pada رَبِّ الْعَالَمِينَ, dan dibaca tipis bila berharakat kasrah, seperti رِزْقًا. Bila ra mati, lihat harakat huruf sebelumnya: bila fathah atau dhammah dibaca tebal, bila kasrah dibaca tipis, dengan beberapa pengecualian yang dipelajari pada pelajaran ra tersendiri."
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
        ),
        source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); ad-Daqa'iq al-Muhkamah (Zakariya al-Anshari, w. 926 H).",
        sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); ad-Daqa'iq al-Muhkamah (Zakariya al-Ansari, d. 926 AH)."
    ),
    TajwidLesson(
        id = "qalqalah", stage = 3,
        title = "Qalqalah: Pantulan Huruf yang Mati",
        titleEn = "Qalqalah: The Echo of Silent Letters",
        summary = "Lima huruf qalqalah, beda shughra dan kubra, dan kesalahan menambah harakat.",
        summaryEn = "The five qalqalah letters, small versus great echo, and the mistake of adding a vowel.",
        body = listOf(
            "Qalqalah adalah pantulan bunyi yang muncul ketika huruf ق ط ب ج د dalam keadaan mati, baik mati asli di tengah kata maupun mati karena berhenti di akhir kata. Kelima huruf ini bersifat syiddah dan jahr: suaranya tertahan kuat, sehingga tanpa pantulan kecil bunyinya akan terasa terputus dan tidak jelas. Pantulan itu membuka kembali tempat keluar huruf sesaat, tanpa menambah harakat baru dan tanpa bunyi hamzah.",
            "Qalqalah shughra terjadi bila hurufnya mati di tengah bacaan, pantulannya ringan, seperti د pada قَدْ أَفْلَحَ, ج pada يَجْعَلْ, dan ب pada ابْن. Qalqalah kubra terjadi bila hurufnya mati karena berhenti di akhir kata, pantulannya lebih jelas, seperti ق pada الْفَلَقِ dan د pada أَحَدٌ saat berhenti. Bila huruf qalqalah di akhir kata bertasydid lalu kita berhenti, seperti ب pada وَتَبَّ, pantulannya paling kuat karena hurufnya ditekan lebih dahulu baru dilepas.",
            "Kesalahan yang sering terjadi ada tiga. Pertama, menambah harakat setelah pantulan, misalnya membaca قَدْ menjadi qada; pantulan bukan vokal. Kedua, memantulkan huruf yang berharakat, misalnya ba pada بَ; qalqalah hanya untuk huruf mati. Ketiga, mencampur pantulan dengan hamzah atau dengung; qalqalah murni bunyi huruf itu sendiri yang dilepas.",
            "Latihan sederhana: baca surah Al-Ikhlas dan Al-Falaq perlahan, berhenti di akhir setiap ayat, dan rasakan pantulan د, ق, dan ب. Lalu baca قَدْ أَفْلَحَ الْمُؤْمِنُونَ tanpa berhenti dan rasakan pantulan د yang lebih ringan di tengah bacaan. Perbedaan kadar inilah inti pelajaran ini."
        ),
        bodyEn = listOf(
            "Qalqalah is the echo released when ق ط ب ج د are silent, whether originally silent mid-word or silenced by stopping. These letters hold their sound firmly, so a small release keeps them clear. The echo adds no new vowel and no hamzah sound.",
            "The small echo (shughra) occurs mid-recitation, as in قَدْ أَفْلَحَ. The great echo (kubra) occurs when stopping, as in الْفَلَقِ and أَحَدٌ, and is strongest with a doubled letter such as the ب of وَتَبَّ.",
            "Avoid three mistakes: adding a vowel after the echo, echoing a vowelled letter, and mixing the echo with hamzah or hum. Practice by stopping at the ends of Al-Ikhlas and Al-Falaq, then reading قَدْ أَفْلَحَ without stopping."
        ),
        letters = "ق ط ب ج د",
        examples = listOf(
            TajwidExample("قَدْ أَفْلَحَ الْمُؤْمِنُونَ", "قَدْ", "qad aflahal-mu'minuun", 23, 1),
            TajwidExample("قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "الْفَلَقِ", "qul a'uudzu birabbil-falaq", 113, 1),
            TajwidExample("لَمْ يَلِدْ وَلَمْ يُولَدْ", "يَلِدْ", "lam yalid wa lam yuulad", 112, 3),
            TajwidExample("تَبَّتْ يَدَا أَبِي لَهَبٍ وَتَبَّ", "وَتَبَّ", "tabbat yadaa abii lahabiw-wa tabb", 111, 1),
            TajwidExample("أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ", "يَجْعَلْ", "alam yaj'al kaidahum fii tadhliil", 105, 2)
        ),
        source = "Muqaddimah al-Jazariyyah dan at-Tamhid (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, w. 1014 H).",
        sourceEn = "Muqaddimah al-Jazariyyah and at-Tamhid (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, d. 1014 AH)."
    ),
    TajwidLesson(
        id = "tafkhim-tarqiq", stage = 3,
        title = "Tafkhim dan Tarqiq: Tebal dan Tipis",
        titleEn = "Tafkhim and Tarqiq: Heavy and Light",
        summary = "Huruf isti'la yang selalu tebal, tingkatan ketebalan, dan huruf mad yang mengikuti tetangganya.",
        summaryEn = "The always-heavy isti'la letters, degrees of heaviness, and mad letters following their neighbours.",
        body = listOf(
            "Tafkhim adalah menebalkan bunyi huruf dengan mengangkat pangkal lidah, tarqiq adalah menipiskannya dengan menurunkan lidah. Tujuh huruf isti'la, yaitu خ ص ض غ ط ق ظ, selalu tebal dalam keadaan apa pun. Empat di antaranya, ص ض ط ظ, lebih tebal lagi karena lidah juga menempel ke langit-langit (ithbaq). Huruf selebihnya pada dasarnya tipis, kecuali lam jalalah dan ra yang punya kaidah sendiri.",
            "Ketebalan huruf isti'la bertingkat mengikuti harakatnya. Paling tebal bila berharakat fathah dan diikuti alif, seperti طَا pada طَالُوتَ dan صَا pada الصَّابِرِينَ. Di bawahnya fathah tanpa alif, lalu dhammah, lalu mati, dan paling ringan ketebalannya bila berharakat kasrah, seperti قِ pada قِيلَ; tetapi tetap tebal, tidak boleh menjadi tipis seperti ك. Sebaliknya huruf tipis jangan ikut menebal hanya karena berdekatan dengan huruf tebal; misalnya س pada الصِّرَاطَ tetap tipis walaupun ص dan ط tebal.",
            "Huruf mad mengikuti tetangganya. Alif selalu mengikuti huruf sebelumnya: tebal setelah huruf tebal, seperti قَالَ, dan tipis setelah huruf tipis, seperti كَانَ. Wau dan ya mad pada dasarnya tipis, kecuali bunyi panjang setelah huruf tebal yang ikut terasa berat secara alami; yang dijaga adalah jangan sampai wau dan ya dibaca seperti huruf tebal tersendiri.",
            "Dengung ghunnah pun mengikuti huruf sesudahnya: dengung ikhfa sebelum huruf isti'la terdengar lebih tebal, seperti pada مِنْ قَبْلِ, dan lebih tipis sebelum huruf tipis, seperti pada مِنْ تَحْتِهَا. Ini kehalusan yang biasanya baru terasa setelah kaidah pokoknya mantap, dan dibetulkan guru saat talaqqi.",
            "Latihan: bandingkan pasangan kata سَارَ dan صَارَ, تِين dan طِين, serta كَالَ dan قَالَ, dengan suara terdengar. Perbedaan tebal-tipis yang konsisten inilah yang membuat bacaan terdengar mantap dan huruf tidak tertukar makna."
        ),
        bodyEn = listOf(
            "Tafkhim is heaviness from raising the back of the tongue; tarqiq is lightness from lowering it. The seven isti'la letters خ ص ض غ ط ق ظ are always heavy, and ص ض ط ظ are heaviest because the tongue also presses the palate. Other letters are light by default, except the lam of Allah's name and ra.",
            "Heaviness has degrees: strongest with fathah followed by alif, as in طَالُوتَ, then fathah, dhammah, silence, and lightest with kasrah, as in قِيلَ, yet still heavy. Light letters must not thicken next to heavy ones; the س near الصِّرَاطَ stays light.",
            "Alif follows the letter before it: heavy in قَالَ, light in كَانَ. Even the ikhfa hum thickens before heavy letters, as in مِنْ قَبْلِ. Compare سَارَ with صَارَ and كَالَ with قَالَ out loud."
        ),
        letters = "خ ص ض غ ط ق ظ ا و ي",
        examples = listOf(
            TajwidExample("اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "الصِّرَاطَ", "ihdinash-shiraathal-mustaqiim", 1, 6),
            TajwidExample("وَإِذْ قَالَ رَبُّكَ لِلْمَلَائِكَةِ", "قَالَ", "wa idz qaala rabbuka lil-malaa'ikah", 2, 30),
            TajwidExample("وَكَانَ اللَّهُ عَلِيمًا حَكِيمًا", "وَكَانَ", "wa kaanallaahu 'aliiman hakiimaa", 4, 17),
            TajwidExample("مِنْ قَبْلِ أَنْ نَطْمِسَ وُجُوهًا", "مِنْ قَبْلِ", "min qabli an nathmisa wujuuhan", 4, 47)
        ),
        source = "Muqaddimah al-Jazariyyah dan at-Tamhid (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); ad-Daqa'iq al-Muhkamah (Zakariya al-Anshari, w. 926 H).",
        sourceEn = "Muqaddimah al-Jazariyyah and at-Tamhid (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); ad-Daqa'iq al-Muhkamah (Zakariya al-Ansari, d. 926 AH)."
    ),
    TajwidLesson(
        id = "lam-jalalah", stage = 3,
        title = "Lam Jalalah: Lam pada Lafaz Allah",
        titleEn = "Lam Jalalah: The Lam in Allah's Name",
        summary = "Kapan lam pada lafaz Allah dan Allahumma dibaca tebal dan kapan tipis.",
        summaryEn = "When the lam in Allah and Allahumma is read heavy and when light.",
        body = listOf(
            "Lam jalalah adalah lam bertasydid pada lafaz اللَّه dan اللَّهُمَّ. Satu-satunya lam dalam Al-Qur'an yang dapat dibaca tebal adalah lam ini; lam lain selalu tipis. Penentunya bukan harakat lam itu sendiri, melainkan harakat huruf sebelum lafaz Allah.",
            "Bila huruf sebelumnya berharakat fathah atau dhammah, lam dibaca tebal, seperti هُوَ اللَّهُ, نَصْرُ اللَّهِ, dan إِنَّ اللَّهَ. Bila huruf sebelumnya berharakat kasrah, lam dibaca tipis, seperti بِسْمِ اللَّهِ, بِاللَّهِ, dan لِلَّهِ. Kaidah yang sama berlaku untuk اللَّهُمَّ: قُلِ اللَّهُمَّ lamnya tipis karena huruf sebelumnya kasrah, walaupun kasrah itu kasrah tambahan untuk menyambung dua huruf mati.",
            "Bila kita memulai bacaan langsung dari lafaz Allah, lam dibaca tebal, karena hamzah washalnya dimulai fathah. Contohnya memulai dari اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ pada ayat kursi dibaca allaahu laa ilaaha illaa huu dengan lam tebal.",
            "Kesalahan umum: menebalkan lam pada بِسْمِ اللَّهِ karena terbiasa mendengar lafaz Allah yang tebal, atau menipiskan lam pada هُوَ اللَّهُ. Ingat kuncinya satu kalimat: lihat harakat sebelum lafaz Allah; fathah dan dhammah tebal, kasrah tipis."
        ),
        bodyEn = listOf(
            "Lam jalalah is the doubled lam in اللَّه and اللَّهُمَّ, the only lam in the Qur'an that can be heavy. What decides it is not the lam's own vowel but the vowel of the letter before Allah's name.",
            "After fathah or dhammah it is heavy, as in هُوَ اللَّهُ and نَصْرُ اللَّهِ. After kasrah it is light, as in بِسْمِ اللَّهِ, بِاللَّهِ, and لِلَّهِ, including قُلِ اللَّهُمَّ. Starting directly from Allah's name, as in اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ, the lam is heavy."
        ),
        letters = "ل",
        examples = listOf(
            TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "اللَّهُ", "qul huwallaahu ahad", 112, 1),
            TajwidExample("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "اللَّهِ", "bismillaahir-rahmaanir-rahiim", 1, 1),
            TajwidExample("إِذَا جَاءَ نَصْرُ اللَّهِ وَالْفَتْحُ", "نَصْرُ اللَّهِ", "idzaa jaa'a nashrullaahi wal-fath", 110, 1),
            TajwidExample("قُلِ اللَّهُمَّ مَالِكَ الْمُلْكِ", "قُلِ اللَّهُمَّ", "qulillaahumma maalikal-mulk", 3, 26),
            TajwidExample("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ", "اللَّهُ", "allaahu laa ilaaha illaa huwal-hayyul-qayyuum", 2, 255)
        ),
        source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, w. 1014 H).",
        sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, d. 1014 AH)."
    ),
    TajwidLesson(
        id = "ra", stage = 3,
        title = "Huruf Ra: Tebal dan Tipis",
        titleEn = "The Letter Ra: Heavy and Light",
        summary = "Ra berharakat, ra mati, pengecualian huruf isti'la, dan ra saat berhenti.",
        summaryEn = "Vowelled ra, silent ra, the isti'la exception, and ra when stopping.",
        body = listOf(
            "Huruf ra adalah huruf yang paling sering berubah tebal-tipisnya. Kaidah pokoknya: ra berharakat fathah atau dhammah dibaca tebal, seperti رَبِّ dan رُزِقْنَا; ra berharakat kasrah dibaca tipis, seperti رِزْقًا dan بِرِزْقِهِ. Ini berlaku juga saat ra bertasydid.",
            "Bila ra mati, lihat huruf sebelumnya. Bila sebelumnya fathah atau dhammah, ra tebal, seperti مَرْيَمَ dan قُرْآن. Bila sebelumnya kasrah asli dalam kata yang sama dan sesudah ra tidak ada huruf isti'la, ra tipis, seperti فِرْعَوْنَ dan شِرْعَةً. Bila sesudah ra ada huruf isti'la dalam kata yang sama, ra kembali tebal, seperti قِرْطَاسٍ dan إِرْصَادًا. Kata فِرْقَةٍ istimewa: dalam riwayat Hafs boleh dibaca tebal maupun tipis karena huruf isti'la sesudahnya berharakat kasrah.",
            "Bila ra mati didahului hamzah washal, ra dibaca tebal, seperti ارْجِعِي dan ارْتَابُوا, karena kasrah hamzah washal bukan kasrah asli kata itu. Bila ra mati didahului huruf mati lain, lihat huruf sebelum huruf mati itu, seperti pada الْقَدْرِ saat berhenti: dal mati, sebelumnya qaf fathah, maka ra tebal. Sebaliknya خَبِيرٌ saat berhenti ra tipis karena sebelumnya ya mad setelah kasrah.",
            "Getaran ujung lidah pada ra (takrir) dijaga secukupnya: ra yang bertasydid tidak digetarkan berulang-ulang sampai terdengar seperti beberapa ra. Cukup satu tekanan mantap, tebal atau tipisnya mengikuti kaidah di atas.",
            "Latihan: baca bergantian رَبِّ الْعَالَمِينَ yang tebal, رِزْقًا yang tipis, فِرْعَوْنَ yang tipis, dan قِرْطَاسٍ yang tebal, lalu periksakan kepada guru karena telinga sendiri sering tidak menangkap bedanya."
        ),
        bodyEn = listOf(
            "Ra changes heaviness most often. With fathah or dhammah it is heavy, as in رَبِّ; with kasrah it is light, as in رِزْقًا, doubled or not.",
            "A silent ra follows the letter before it: heavy after fathah or dhammah, as in مَرْيَمَ, light after an original kasrah in the same word, as in فِرْعَوْنَ, unless an isti'la letter follows in that word, as in قِرْطَاسٍ, where it is heavy again. فِرْقَةٍ may be read either way in Hafs. A silent ra after hamzah washal is heavy, as in ارْجِعِي.",
            "When stopping, look further back if needed: الْقَدْرِ is heavy, خَبِيرٌ is light. Keep ra's trill controlled, one firm contact, even when doubled."
        ),
        letters = "ر ق ط ص",
        examples = listOf(
            TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "رَبِّ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2),
            TajwidExample("كُلَّمَا رُزِقُوا مِنْهَا مِن ثَمَرَةٍ رِّزْقًا", "رِّزْقًا", "kullamaa ruziqquu minhaa min tsamaratir-rizqaa", 2, 25),
            TajwidExample("إِلَىٰ فِرْعَوْنَ وَمَلَئِهِ", "فِرْعَوْنَ", "ilaa fir'auna wa mala'ih", 11, 97),
            TajwidExample("وَلَوْ نَزَّلْنَا عَلَيْكَ كِتَابًا فِي قِرْطَاسٍ", "قِرْطَاسٍ", "wa lau nazzalnaa 'alaika kitaaban fii qirthaas", 6, 7),
            TajwidExample("ارْجِعِي إِلَىٰ رَبِّكِ رَاضِيَةً مَّرْضِيَّةً", "ارْجِعِي", "irji'ii ilaa rabbiki raadhiyatam-mardhiyyah", 89, 28)
        ),
        source = "Muqaddimah al-Jazariyyah dan an-Nasyr (Ibn al-Jazari, w. 833 H); Hirz al-Amani (asy-Syathibi, w. 590 H); ar-Ri'ayah (Makki, w. 437 H).",
        sourceEn = "Muqaddimah al-Jazariyyah and an-Nashr (Ibn al-Jazari, d. 833 AH); Hirz al-Amani (ash-Shatibi, d. 590 AH); ar-Ri'ayah (Makki, d. 437 AH)."
    ),
    TajwidLesson(
        id = "waqaf", stage = 4,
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
        ),
        source = "'Ilal al-Wuquf (as-Sajawandi, w. 560 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); tanda waqaf Mushaf Standar Indonesia, LPMQ Kemenag RI (rujukan silang).",
        sourceEn = "'Ilal al-Wuquf (as-Sajawandi, d. 560 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); waqf signs of the Indonesian Standard Mushaf, LPMQ (cross-reference)."
    ),
    TajwidLesson(
        id = "tanda-mushaf", stage = 4,
        title = "Tanda-Tanda Kecil di Mushaf",
        titleEn = "The Small Signs in the Mushaf",
        summary = "Alif kecil, wau dan ya kecil, tanda mad, saktah, imalah, isymam, tashil, sajdah, dan juz.",
        summaryEn = "Small alif, waw and ya, mad sign, saktah, imalah, isymam, tashil, sajdah, and juz marks.",
        body = listOf(
            "Mushaf memakai tanda-tanda kecil untuk menolong pembaca. Alif kecil di atas huruf, seperti pada الرَّحْمَٰنِ dan ذَٰلِكَ, dibaca panjang dua harakat walaupun alifnya tidak ditulis penuh. Wau kecil dan ya kecil, seperti pada لَهُۥ dan بِهِۦ, menandakan mad shilah ha kata ganti. Tanda seperti gelombang kecil di atas huruf mad adalah tanda mad yang dipanjangkan lebih dari dua harakat, seperti pada السَّمَآءِ dan الضَّآلِّينَ dalam sebagian cetakan.",
            "Sukun yang ditulis sebagai lingkaran kecil berarti huruf itu mati dan dibaca jelas. Sebaliknya, nun atau tanwin yang tidak diberi sukun dan huruf sesudahnya bertasydid menandakan idgham, sedangkan nun tanpa sukun dan huruf sesudahnya tanpa tasydid menandakan ikhfa. Mim kecil di atas nun atau tanwin menandakan iqlab. Jadi ketiadaan tanda pun adalah tanda.",
            "Tanda khusus bacaan Hafs: saktah ditandai huruf sin kecil atau tanda ۜ di atas kata, seperti pada عِوَجَا ۜ قَيِّمًا; titik belah ketupat di bawah huruf menandakan imalah pada مَجْر۪ىٰهَا; titik di atas nun menandakan isymam pada تَأْمَنَّا; dan titik di atas hamzah kedua menandakan tashil pada أَأَعْجَمِيٌّ. Lingkaran kecil di atas alif, seperti سَلَاسِلَا۟, berarti alif itu hanya dibaca saat berhenti dan gugur saat disambung. Keempat bacaan khusus ini dibahas pada pelajaran tersendiri.",
            "Tanda lain di tepi dan di tengah halaman: ۩ menandakan ayat sajdah, tempat disunnahkan sujud tilawah; ۞ menandakan awal juz atau hizb; dan tanda ع di tepi halaman menandakan ruku', bagian bacaan yang utuh temanya. Nomor ayat berada dalam lingkaran atau ornamen di akhir ayat; basmalah di awal surah bukan ayat bernomor, kecuali Al-Fatihah ayat pertama.",
            "Perlu diketahui, rincian tanda dapat sedikit berbeda antara mushaf cetakan Indonesia standar Kementerian Agama dan mushaf Madinah, misalnya bentuk tanda waqaf dan tanda mad. Isi bacaannya sama; yang berbeda hanya cara menandainya. Bila ragu pada satu tanda, tanyakan kepada guru sambil menunjukkan mushaf yang dipakai."
        ),
        bodyEn = listOf(
            "Small signs help the reader. A small alif, as in الرَّحْمَٰنِ, is read as a two-beat length. Small waw and ya, as in لَهُۥ and بِهِۦ, mark mad shilah. A small wave over a mad letter marks lengthening beyond two beats.",
            "A small circle for sukun means the letter is silent and clear. A nun or tanwin with no sukun before a doubled letter signals idgham, and before an undoubled letter signals ikhfa. A small mim over nun or tanwin signals iqlab. The absence of a sign is itself a sign.",
            "Special Hafs marks: saktah, as in عِوَجَا ۜ قَيِّمًا; a diamond dot for imalah in مَجْر۪ىٰهَا; a dot for isymam in تَأْمَنَّا; a dot for tashil in أَأَعْجَمِيٌّ; and a small circle over an alif read only when stopping, as in سَلَاسِلَا۟. ۩ marks a sajdah verse and ۞ a juz or hizb. Sign details may differ slightly between Indonesian standard mushafs and Madinah mushafs; the recitation is the same."
        ),
        letters = "ٰ ۥ ۦ ٓ ۜ ۟ ۩ ۞",
        examples = listOf(
            TajwidExample("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "الرَّحْمَٰنِ", "bismillaahir-rahmaanir-rahiim", 1, 1),
            TajwidExample("وَلَمْ يَجْعَل لَّهُ عِوَجَا ۜ", "عِوَجَا ۜ", "wa lam yaj'al lahuu 'iwajaa", 18, 1),
            TajwidExample("إِنَّا أَعْتَدْنَا لِلْكَافِرِينَ سَلَاسِلَا وَأَغْلَالًا", "سَلَاسِلَا", "innaa a'tadnaa lil-kaafiriina salaasilaa wa aghlaalaa", 76, 4),
            TajwidExample("ذَٰلِكَ الْكِتَابُ لَا رَيْبَ فِيهِ", "ذَٰلِكَ", "dzaalikal-kitaabu laa raiba fiih", 2, 2)
        ),
        source = "Muqaddimah al-Jazariyyah dan an-Nasyr (Ibn al-Jazari, w. 833 H); 'Ilal al-Wuquf (as-Sajawandi, w. 560 H); Mushaf Standar Indonesia dan Pedoman Tajwid Transliterasi Al-Qur'an, LPMQ Kemenag RI 2007 (rujukan silang tanda dan transliterasi).",
        sourceEn = "Muqaddimah al-Jazariyyah and an-Nashr (Ibn al-Jazari, d. 833 AH); 'Ilal al-Wuquf (as-Sajawandi, d. 560 AH); Indonesian Standard Mushaf and LPMQ transliteration guide 2007 (cross-reference for signs and transliteration)."
    ),
    TajwidLesson(
        id = "waqaf-ibtida", stage = 4,
        title = "Waqaf dan Ibtida: Berhenti dan Memulai dengan Benar",
        titleEn = "Waqf and Ibtida: Stopping and Starting Well",
        summary = "Tingkatan waqaf, cara memulai lagi, dan berhenti karena napas habis.",
        summaryEn = "Levels of stopping, how to resume, and stopping when breath runs out.",
        body = listOf(
            "Para ulama membagi waqaf menurut utuh tidaknya makna. Waqaf tam: makna kalimat selesai sempurna dan tidak berkaitan dengan sesudahnya, seperti berhenti di akhir surah atau akhir kisah. Waqaf kafi: makna selesai tetapi masih berkaitan tema dengan sesudahnya, seperti berhenti pada أُولَٰئِكَ عَلَىٰ هُدًى مِّن رَّبِّهِمْ lalu memulai وَأُولَٰئِكَ هُمُ الْمُفْلِحُونَ. Waqaf hasan: kata yang berhenti padanya baik, tetapi makna belum selesai, seperti berhenti pada الْحَمْدُ لِلَّهِ; berhenti di sini boleh, tetapi memulai lagi sebaiknya mengulang dari kata sebelumnya agar makna utuh, kecuali berhenti di akhir ayat yang tetap baik untuk dilanjutkan dari ayat berikutnya. Waqaf qabih: berhenti yang merusak makna, seperti berhenti pada بِسْمِ saja atau pada لَا إِلَٰهَ tanpa menyambung إِلَّا اللَّه; ini yang harus dihindari.",
            "Ibtida adalah memulai bacaan, baik di awal maupun setelah berhenti. Mulailah dari kata yang maknanya utuh dan dapat berdiri sendiri. Bila kata itu diawali hamzah washal, baca hamzahnya dengan harakat yang benar seperti pada pelajaran hamzah washal. Bila terpaksa berhenti di tengah kalimat karena napas habis, itu waqaf idhthirari, berhenti karena terpaksa; hukumnya boleh, tetapi saat melanjutkan ulangi dari beberapa kata sebelumnya yang masih berkaitan, jangan mulai dari kata yang menggantung seperti kata sambung atau sifat tanpa yang disifati.",
            "Ada pula waqaf ikhtibari, berhenti untuk keperluan belajar, misalnya guru meminta murid berhenti pada kata tertentu untuk memeriksa cara berhenti atau menulis mushaf; dan waqaf intizhari, berhenti untuk mengumpulkan beberapa cara baca dalam ilmu qira'at. Keduanya bukan untuk bacaan harian biasa.",
            "Cara berhenti pada akhir kata mengikuti kaidah yang sudah dikenal: harakat terakhir dimatikan, tanwin fathah menjadi alif panjang, ta marbuthah menjadi ha mati, dan alif maqsurah tetap dibaca panjang dua harakat. Cara canggih seperti rawm, yaitu menyisakan sebagian kecil bunyi harakat, dan isymam, yaitu isyarat bibir untuk dhammah tanpa bunyi, adalah penyempurnaan yang dipelajari langsung dari guru; pemula cukup berhenti dengan sukun yang bersih.",
            "Latihan: baca satu halaman, tandai tempat berhenti pilihan sebelum membaca, lalu baca dengan berhenti hanya di tanda itu dan di akhir ayat. Bila napas tidak cukup, pendekkan jarak berhenti pada bacaan berikutnya; jangan memaksakan napas sampai bacaan terengah dan huruf-hurufnya rusak."
        ),
        bodyEn = listOf(
            "Scholars grade stops by completeness of meaning. Tam: fully complete. Kafi: complete but still linked in theme, as at أُولَٰئِكَ عَلَىٰ هُدًى مِّن رَّبِّهِمْ. Hasan: the word is fine but the meaning is unfinished, as at الْحَمْدُ لِلَّهِ; resume by repeating from earlier. Qabih: a stop that corrupts meaning, such as stopping at لَا إِلَٰهَ without إِلَّا اللَّه; avoid it.",
            "Ibtida is starting, at the beginning or after a stop. Start where the meaning stands on its own, pronouncing hamzah washal correctly. If breath forces a stop mid-sentence, that is allowed, but resume a few words back where the meaning connects.",
            "Stop cleanly: silence the final vowel, turn tanwin fathah into a two-beat alif, and ta marbuthah into a silent ha. Refinements such as rawm and isymam at stops are learned face to face with a teacher."
        ),
        letters = "مـ لا ج صلى قلى",
        examples = listOf(
            TajwidExample("أُولَٰئِكَ عَلَىٰ هُدًى مِّن رَّبِّهِمْ ۖ وَأُولَٰئِكَ هُمُ الْمُفْلِحُونَ", "رَّبِّهِمْ ۖ", "ulaa'ika 'alaa hudam-mir-rabbihim, wa ulaa'ika humul-muflihuun", 2, 5),
            TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الْحَمْدُ لِلَّهِ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2),
            TajwidExample("اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ", "لَا إِلَٰهَ إِلَّا", "allaahu laa ilaaha illaa huu", 2, 255),
            TajwidExample("فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "يُسْرًا", "fa inna ma'al-'usri yusraa", 94, 5)
        ),
        source = "'Ilal al-Wuquf (as-Sajawandi, w. 560 H); Muqaddimah al-Jazariyyah dan an-Nasyr (Ibn al-Jazari, w. 833 H); at-Tahdid (ad-Dani, w. 444 H).",
        sourceEn = "'Ilal al-Wuquf (as-Sajawandi, d. 560 AH); Muqaddimah al-Jazariyyah and an-Nashr (Ibn al-Jazari, d. 833 AH); at-Tahdid (ad-Dani, d. 444 AH)."
    ),
    TajwidLesson(
        id = "bacaan-khusus-hafs", stage = 4,
        title = "Bacaan Khusus Riwayat Hafs",
        titleEn = "Special Readings in the Hafs Transmission",
        summary = "Empat saktah, imalah, isymam, tashil, dan alif yang hanya dibaca saat berhenti.",
        summaryEn = "The four saktahs, imalah, isymam, tashil, and alifs read only when stopping.",
        body = listOf(
            "Ada beberapa tempat dalam Al-Qur'an yang dibaca dengan cara khusus dalam riwayat Hafs dan ditandai di mushaf. Yang pertama saktah: berhenti sejenak tanpa mengambil napas baru, kira-kira selama dua harakat, lalu melanjutkan. Dalam jalur asy-Syathibiyyah yang masyhur diajarkan, saktah Hafs ada empat tempat: pada عِوَجَا ۜ قَيِّمًا di awal Al-Kahfi, مَرْقَدِنَا ۜ هَٰذَا di Yasin, مَنْ ۜ رَاقٍ di Al-Qiyamah, dan بَلْ ۜ رَانَ di Al-Muthaffifin. Dua tempat terakhir sekaligus mencegah idgham yang akan mengaburkan kata, sehingga مَنْ رَاقٍ tidak dibaca mar-raaq dan بَلْ رَانَ tidak dibaca bar-raan.",
            "Yang kedua imalah: memiringkan bunyi fathah ke arah kasrah dan alif ke arah ya, hanya pada satu kata dalam riwayat Hafs, yaitu مَجْرَاهَا pada surah Hud ayat 41, dibaca majreehaa dengan e miring. Kata lain yang berakhiran alif maqsurah tidak diimalahkan dalam riwayat Hafs.",
            "Yang ketiga isymam: pada kata تَأْمَنَّا di surah Yusuf ayat 11, nun pertama yang mati dilebur ke nun kedua, dan bibir diberi isyarat membulat seperti hendak mengucapkan dhammah tanpa mengeluarkan bunyi, untuk menunjukkan harakat asalnya. Cara lain yang juga sah adalah rawm, menyisakan sepertiga bunyi dhammah nun pertama. Yang keempat tashil: hamzah kedua dilunakkan di antara hamzah dan alif pada kata أَأَعْجَمِيٌّ di surah Fushshilat ayat 44. Ketiganya adalah kehalusan bunyi yang hampir mustahil tepat tanpa mendengar contoh guru; dengarkan contoh ayatnya dan tirukan perlahan.",
            "Selain itu ada alif yang ditulis tetapi hanya dibaca saat berhenti dan gugur saat disambung, ditandai lingkaran kecil di atasnya, seperti سَلَاسِلَا di Al-Insan, قَوَارِيرَا, الظُّنُونَا di Al-Ahzab, dan أَنَا yang alifnya gugur saat disambung kecuali pada tempat-tempat tertentu. Sebaliknya, kata يَبْصُطُ dan بَصْطَةً dibaca dengan sin walaupun ditulis dengan shad kecil di atasnya, dan kata ضَعْفٍ di surah Ar-Rum boleh dibaca dengan fathah atau dhammah pada dhad-nya.",
            "Catatan penting: naql, yaitu memindahkan harakat hamzah ke huruf mati sebelumnya, adalah ciri riwayat Warsy, bukan Hafs, jadi jangan memindahkan cara baca itu ke bacaan Hafs. Bila mendengar qari membaca berbeda pada tempat-tempat ini, kemungkinan besar ia membaca riwayat lain yang juga sah; bacaan kita tetap mengikuti satu riwayat yang dipelajari dari guru."
        ),
        bodyEn = listOf(
            "A few places are read specially in Hafs and marked in the mushaf. Saktah is a brief pause without taking a new breath, about two beats. In the widely taught Shatibiyyah route there are four: عِوَجَا ۜ قَيِّمًا in Al-Kahf, مَرْقَدِنَا ۜ هَٰذَا in Yasin, مَنْ ۜ رَاقٍ in Al-Qiyamah, and بَلْ ۜ رَانَ in Al-Mutaffifin, the last two also preventing a merging that would blur the word.",
            "Imalah tilts fathah toward kasrah in one Hafs word only, مَجْرَاهَا in Hud 41. Isymam rounds the lips silently in تَأْمَنَّا in Yusuf 11, showing the original dhammah; rawm, keeping a third of that vowel, is also valid. Tashil softens the second hamzah in أَأَعْجَمِيٌّ in Fussilat 44. These subtleties need a teacher's example.",
            "Some written alifs are read only when stopping, as in سَلَاسِلَا and الظُّنُونَا. يَبْصُطُ and بَصْطَةً are read with sin. Naql, moving a hamzah's vowel to the letter before it, belongs to Warsh, not Hafs, so do not transfer it."
        ),
        letters = "س ع ن ب ل ر م ج ي ء",
        examples = listOf(
            TajwidExample("وَلَمْ يَجْعَل لَّهُ عِوَجَا ۜ", "عِوَجَا ۜ", "wa lam yaj'al lahuu 'iwajaa", 18, 1),
            TajwidExample("وَقِيلَ مَنْ ۜ رَاقٍ", "مَنْ ۜ رَاقٍ", "wa qiila man raaq", 75, 27),
            TajwidExample("كَلَّا بَلْ ۜ رَانَ عَلَىٰ قُلُوبِهِمْ", "بَلْ ۜ رَانَ", "kallaa bal raana 'alaa quluubihim", 83, 14),
            TajwidExample("بِسْمِ اللَّهِ مَجْرَاهَا وَمُرْسَاهَا", "مَجْرَاهَا", "bismillaahi majreehaa wa mursaahaa", 11, 41),
            TajwidExample("قَالُوا يَا أَبَانَا مَا لَكَ لَا تَأْمَنَّا عَلَىٰ يُوسُفَ", "تَأْمَنَّا", "qaaluu yaa abaanaa maa laka laa ta'mannaa 'alaa yuusuf", 12, 11),
            TajwidExample("أَأَعْجَمِيٌّ وَعَرَبِيٌّ", "أَأَعْجَمِيٌّ", "a-a'jamiyyuw-wa 'arabiyy", 41, 44)
        ),
        source = "Hirz al-Amani (asy-Syathibi, w. 590 H); an-Nasyr dan Thayyibat an-Nasyr (Ibn al-Jazari, w. 833 H); at-Taysir (ad-Dani, w. 444 H).",
        sourceEn = "Hirz al-Amani (ash-Shatibi, d. 590 AH); an-Nashr and Tayyibat an-Nashr (Ibn al-Jazari, d. 833 AH); at-Taysir (ad-Dani, d. 444 AH)."
    ),
    TajwidLesson(
        id = "latihan-baca", stage = 4,
        title = "Latihan Baca Bertahap",
        titleEn = "Step-by-Step Reading Practice",
        summary = "Rencana latihan harian: dengar, tirukan, rekam, dan periksa satu kaidah setiap sesi.",
        summaryEn = "A daily practice plan: listen, imitate, record, and check one rule per session.",
        body = listOf(
            "Latihan yang baik itu singkat, rutin, dan terarah. Sepuluh menit sehari membaca tartil satu halaman sambil memperhatikan satu kaidah saja jauh lebih bermanfaat daripada membaca banyak halaman terburu-buru. Susun sesi begini: dua menit mendengar contoh ayat pelajaran yang sedang dipelajari sambil mengikuti mushaf, lima menit membaca ayat yang sama dengan suara terdengar, dua menit membaca halaman lain dan menandai hukum yang sama, satu menit mencatat kata yang masih salah.",
            "Urutan latihan mengikuti tahap pelajaran. Tahap dasar: ucapkan huruf berharakat fathah satu per satu dan bandingkan pasangan mirip seperti س dan ص. Tahap pertemuan huruf: baca surah pendek dan berhenti sejenak setiap menemukan nun mati, tanwin, atau mim mati untuk menyebut hukumnya dalam hati sebelum melanjutkan. Tahap panjang dan tebal-tipis: pakai ketukan jari untuk mad dan baca pasangan kata tebal-tipis bergantian. Tahap berhenti: tandai tempat berhenti sebelum membaca satu halaman.",
            "Rekam bacaan sendiri seminggu sekali dan dengarkan kembali sambil memegang mushaf; kesalahan yang tidak terasa saat membaca sering terdengar jelas saat diputar ulang. Bandingkan dengan bacaan qari pada ayat yang sama, bukan untuk meniru lagunya, melainkan untuk memeriksa makhraj, panjang mad, dan tempat berhenti.",
            "Tanda kemajuan yang sehat: huruf yang dulu tertukar mulai berbeda bunyinya, mad yang sama panjangnya konsisten, berhenti tidak lagi memotong makna, dan kita mulai mengenali hukum bacaan sebelum membacanya. Bila satu kaidah masih sering salah setelah dua pekan, kembali ke pelajarannya dan latih contohnya saja, jangan memaksa lanjut.",
            "Jaga adab dan niat: berwudu bila mampu, membaca dengan tartil dan suara yang baik tanpa dibuat-buat, serta merenungi makna ayat. Tujuan latihan bukan cepat khatam atau memamerkan suara, melainkan bacaan yang benar dan hati yang hadir."
        ),
        bodyEn = listOf(
            "Good practice is short, regular, and focused. Ten minutes a day reading one page slowly while watching a single rule beats many rushed pages. A simple session: two minutes listening to the lesson examples while following the mushaf, five minutes reading aloud, two minutes finding the same rule on another page, one minute noting words still missed.",
            "Follow the lesson stages: pronounce letters and compare similar pairs; pause at every silent nun, tanwin, and mim to name its rule; tap a finger for mad lengths; and mark stopping places before reading a page.",
            "Record yourself weekly and listen back with the mushaf open. Healthy progress means letters stop swapping, mad lengths stay consistent, stops no longer cut meaning, and you recognize rules before reading them."
        ),
        letters = "ن م ا و ي ق ط ب ج د",
        examples = listOf(
            TajwidExample("قَدْ أَفْلَحَ الْمُؤْمِنُونَ", "قَدْ أَفْلَحَ", "qad aflahal-mu'minuun", 23, 1),
            TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1),
            TajwidExample("وَرَتِّلِ الْقُرْآنَ تَرْتِيلًا", "وَرَتِّلِ الْقُرْآنَ", "wa rattilil-qur'aana tartiilaa", 73, 4)
        ),
        source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); at-Tahdid (ad-Dani, w. 444 H). Rencana sesi disusun proyek dari kaidah-kaidah itu.",
        sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); at-Tahdid (ad-Dani, d. 444 AH). The session plan is the project's own arrangement of those rules."
    ),
    TajwidLesson(
        id = "latihan-talaqqi", stage = 4,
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
        ),
        source = "Muqaddimah al-Jazariyyah dan Munjid al-Muqri'in (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H).",
        sourceEn = "Muqaddimah al-Jazariyyah and Munjid al-Muqri'in (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH)."
    ),
    TajwidLesson(
        id = "glosarium", stage = 4,
        title = "Glosarium Istilah Tajwid",
        titleEn = "Tajwid Glossary",
        summary = "Arti istilah-istilah tajwid dengan bahasa awam, untuk dibuka kapan saja saat lupa.",
        summaryEn = "Plain-language meanings of tajwid terms, to open whenever one slips your mind.",
        body = listOf(
            "Halaman ini mengumpulkan istilah yang dipakai di semua pelajaran, dengan arti bahasa awam. Buka kembali kapan pun menemukan istilah yang lupa; tidak perlu dihafal sekaligus. Istilah diurutkan mengikuti urutan belajar: huruf dan bunyinya, pertemuan huruf, panjang bacaan, lalu berhenti.",
            "Setiap istilah disertai arti singkatnya. Bila ingin contoh ayatnya, cari istilah itu pada kolom pencarian daftar pelajaran; pelajaran yang membahasnya akan muncul.",
            "Mengenal nama hukum membantu saat bertanya kepada guru: sebutkan istilahnya dan contoh katanya, misalnya ikhfa pada أَنْزَلْنَاهُ, dan guru dapat langsung menunjukkan cara membacanya."
        ),
        bodyEn = listOf(
            "This page gathers the terms used across all lessons in plain language. Reopen it whenever a term slips your mind; there is no need to memorize it at once.",
            "Knowing a rule's name helps when asking a teacher: name the rule and its example word, and the teacher can show you the sound right away."
        ),
        letters = "ن م ا و ي ق ل ر",
        examples = listOf(
            TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1),
            TajwidExample("قُلْ هُوَ اللَّهُ أَحَدٌ", "قُلْ هُوَ اللَّهُ", "qul huwallaahu ahad", 112, 1)
        ),
        source = "Istilah dari Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H), Tuhfatul Athfal (al-Jamzuri), dan 'Ilal al-Wuquf (as-Sajawandi, w. 560 H); arti awam ditulis proyek.",
        sourceEn = "Terms from Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH), Tuhfatul Athfal (al-Jamzuri), and 'Ilal al-Wuquf (as-Sajawandi, d. 560 AH); plain meanings written by the project."
    )
)
