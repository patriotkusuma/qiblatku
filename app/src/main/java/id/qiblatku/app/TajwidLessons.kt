package id.qiblatku.app

/** Pelajaran tajwid tahap 1-2 (dasar huruf dan hukum pertemuan huruf).
 *  Sumber dan aturan isi: lihat TajwidData. */
internal val TAJWID_LESSONS_TAHAP_1_2: List<TajwidLesson> = listOf(
    TajwidLesson(
        id = "pengantar", stage = 1,
        title = "Pengantar Tajwid dan Riwayat Hafs",
        titleEn = "Introduction to Tajwid and the Hafs Reading",
        summary = "Apa itu tajwid, mengapa bacaan perlu dijaga, dan riwayat apa yang dipakai mushaf Indonesia.",
        summaryEn = "What tajwid is, why recitation is guarded, and which reading Indonesian mushafs use.",
        body = listOf(
            "Tajwid artinya membaguskan. Dalam membaca Al-Qur'an, tajwid adalah cara mengucapkan setiap huruf dari tempat keluarnya yang benar, memberi huruf itu sifat dan panjang-pendeknya yang semestinya, tanpa berlebihan dan tanpa mengurangi. Tujuannya sederhana: bacaan kita terdengar sebagaimana bacaan itu diterima dan diajarkan turun-temurun, bukan sekadar membaca tulisan Arab apa adanya.",
            "Al-Qur'an sampai kepada kita bukan hanya lewat tulisan, melainkan juga lewat bacaan yang didengar dan ditirukan dari guru ke murid, bersambung sampai kepada Nabi Muhammad shallallahu 'alaihi wa sallam. Karena itu ada beberapa riwayat bacaan yang sah. Yang paling luas dipakai di dunia, termasuk di Indonesia, adalah riwayat Hafs dari Imam 'Ashim. Mushaf cetakan Indonesia yang distandarkan Kementerian Agama RI memakai riwayat Hafs ini, jadi pelajaran di aplikasi ini mengikuti riwayat tersebut.",
            "Belajar tajwid tidak harus langsung menghafal istilah Arab yang banyak. Pelajaran di aplikasi ini disusun bertahap: dasar huruf, hukum pertemuan huruf, panjang dan tebal-tipis, lalu berhenti dan praktik. Selesaikan satu tahap sebelum beralih, dan tandai selesai setelah berlatih membaca contohnya dengan suara terdengar.",
            "Satu hal penting: tajwid adalah ilmu bunyi, bukan hanya ilmu tulisan. Aplikasi dapat menunjukkan kaidah dan contoh, tetapi telinga dan lidah tetap perlu dilatih di hadapan guru yang mendengar dan membetulkan bacaan kita (talaqqi). Anggap pelajaran ini peta jalannya, dan guru sebagai penunjuk jalan yang memastikan kita tidak salah arah.",
            "Dalam contoh-contoh di pelajaran ini, bagian ayat yang mengandung hukum akan disorot, dan setiap contoh disertai nomor surah dan ayatnya. Ketuk tombol dengar untuk mendengar ayat contohnya tanpa meninggalkan layar pelajaran. Biasakan juga membuka mushaf dan menemukan sendiri potongan itu; kebiasaan kecil ini membuat kaidah lebih mudah melekat."
        ),
        bodyEn = listOf(
            "Tajwid means to make something good. In Qur'an recitation it is the art of pronouncing every letter from its correct place of articulation, giving each letter its proper qualities and length, without exaggeration or neglect.",
            "The Qur'an reached us through recitation heard and imitated from teacher to student, not through writing alone, so several authentic readings exist. The most widespread, and the one used in Indonesian printed mushafs standardized by the Ministry of Religious Affairs, is the reading of Hafs from Imam 'Asim. These lessons follow that reading.",
            "The lessons are staged: letter basics, rules where letters meet, length and heaviness, then stopping and practice. An app can show the rules, but your ear and tongue still need a teacher who listens and corrects you (talaqqi)."
        ),
        letters = "ا ب ت ث ج ح خ د ذ ر ز س ش ص ض ط ظ ع غ ف ق ك ل م ن ه و ي",
        examples = listOf(
            TajwidExample("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "اللَّهِ", "bismillaahir-rahmaanir-rahiim", 1, 1),
            TajwidExample("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "رَبِّ", "alhamdu lillaahi rabbil-'aalamiin", 1, 2),
            TajwidExample("إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ", "أَنْزَلْنَاهُ", "innaa anzalnaahu fii lailatil-qadr", 97, 1)
        ),
        source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); Mushaf Standar Indonesia, KMA No. 25/1984 (rujukan silang).",
        sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); Indonesian Standard Mushaf, Ministerial Decree 25/1984 (cross-reference)."
    ),
    TajwidLesson(
        id = "makhraj", stage = 1,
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
        ),
        source = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki ibn Abi Thalib, w. 437 H); at-Tahdid (ad-Dani, w. 444 H).",
        sourceEn = "Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki ibn Abi Talib, d. 437 AH); at-Tahdid (ad-Dani, d. 444 AH)."
    ),
    TajwidLesson(
        id = "sifat-huruf", stage = 1,
        title = "Sifat Huruf: Watak Bunyi Setiap Huruf",
        titleEn = "Letter Qualities: Each Letter's Character",
        summary = "Hams dan jahr, syiddah dan rakhawah, serta sifat khusus seperti shafir, tafasyi, dan istithalah.",
        summaryEn = "Breath and voice, strength and softness, and special qualities such as whistling and spreading.",
        body = listOf(
            "Kalau makhraj adalah alamat huruf, sifat adalah wataknya: bagaimana bunyi huruf itu berperilaku saat diucapkan. Dua huruf bisa keluar dari tempat yang hampir sama tetapi terdengar berbeda karena sifatnya; misalnya ت dan ط sama-sama dari ujung lidah, tetapi ط tebal dan menekan, sedangkan ت tipis dan berdesis. Para ulama menyebut tujuh belas sifat, sebagian berpasangan berlawanan dan sebagian berdiri sendiri.",
            "Pasangan pertama: hams (berdesis, napas ikut mengalir) lawannya jahr (suara jelas, napas tertahan). Huruf hams ada sepuluh: ف ح ث هـ ش خ ص س ك ت. Rasakan desis napas pada س dan ث; huruf lain bersifat jahr. Pasangan kedua soal aliran suara: syiddah (suara tertahan kuat, hurufnya أَجِدْ قَطٍ بَكَتْ), rakhawah (suara mengalir lunak, seperti pada س dan خ), dan di tengahnya bainiyah untuk lima huruf ل ن ع م ر.",
            "Pasangan ketiga: isti'la (pangkal lidah terangkat, bunyi tebal) untuk tujuh huruf خ ص ض غ ط ق ظ, lawannya istifal (lidah menurun, bunyi tipis) untuk huruf selebihnya. Pasangan keempat: ithbaq (lidah menempel ke langit-langit, sangat tebal) untuk ص ض ط ظ, lawannya infitah. Pasangan kelima: idzlaq (ringan dan cepat keluar) untuk ف ر م ن ل ب, lawannya ishmat untuk huruf selebihnya.",
            "Sifat yang berdiri sendiri: shafir, desis siulan pada ص س ز; qalqalah, pantulan pada ق ط ب ج د yang mati; lin, kelembutan wau dan ya mati setelah fathah seperti pada قُرَيْشٍ; inhiraf, lidah menyimpang sedikit pada ل dan ر; takrir, getaran ujung lidah pada ر yang dijaga agar tidak bergetar berlebihan; tafasyi, udara menyebar di mulut pada ش; istithalah, bunyi ض yang memanjang di tepi lidah; dan ghunnah, dengung nun dan mim.",
            "Untuk pemula, tidak perlu menghafal semua daftar sekaligus. Cukup latih tiga rasa: desis hams pada س, ketebalan ithbaq pada ط dan ص, dan dengung ghunnah pada نّ dan مّ. Sifat-sifat inilah yang kelak menjelaskan mengapa ada huruf yang melebur, samar, atau tetap jelas ketika bertemu huruf lain."
        ),
        bodyEn = listOf(
            "If makhraj is a letter's address, its qualities (sifat) are its character: how its sound behaves. ت and ط share almost the same place, but ط is heavy and pressing while ت is light and breathy. Scholars list seventeen qualities, some in opposing pairs, some standing alone.",
            "The pairs: hams (breathy: ف ح ث ه ش خ ص س ك ت) versus jahr (voiced); syiddah (sound held firmly: أ ج د ق ط ب ك ت) versus rakhawah (sound flowing softly), with bainiyah in between for ل ن ع م ر; isti'la (heavy, back of tongue raised: خ ص ض غ ط ق ظ) versus istifal (light); ithbaq (tongue pressed to the palate: ص ض ط ظ) versus infitah; and idzlaq (light and quick: ف ر م ن ل ب) versus ishmat.",
            "Standing alone: shafir, the whistle of ص س ز; qalqalah, the echo of silent ق ط ب ج د; lin, the softness of silent waw and ya after fathah; inhiraf in ل and ر; takrir, the controlled trill of ر; tafasyi, the spread of air in ش; istithalah, the lengthened edge-of-tongue ض; and ghunnah, the hum of nun and mim."
        ),
        letters = "ف ح ث ه ش خ ص س ك ت أ ج د ق ط ب ض ظ غ ل ن ع م ر ز و ي",
        examples = listOf(
            TajwidExample("اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "الصِّرَاطَ", "ihdinash-shiraathal-mustaqiim", 1, 6),
            TajwidExample("إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ", "الْكَوْثَرَ", "innaa a'thainaakal-kautsar", 108, 1),
            TajwidExample("وَلَا الضَّالِّينَ", "الضَّالِّينَ", "wa lad-dhaalliin", 1, 7),
            TajwidExample("أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "نَشْرَحْ", "alam nasyrah laka shadrak", 94, 1)
        ),
        source = "Muqaddimah al-Jazariyyah dan at-Tamhid fi 'Ilm at-Tajwid (Ibn al-Jazari, w. 833 H); ar-Ri'ayah (Makki, w. 437 H); ad-Daqa'iq al-Muhkamah (Zakariya al-Anshari, w. 926 H).",
        sourceEn = "Muqaddimah al-Jazariyyah and at-Tamhid fi 'Ilm at-Tajwid (Ibn al-Jazari, d. 833 AH); ar-Ri'ayah (Makki, d. 437 AH); ad-Daqa'iq al-Muhkamah (Zakariya al-Ansari, d. 926 AH)."
    ),
    TajwidLesson(
        id = "nun-sakinah", stage = 2,
        title = "Nun Sakinah dan Tanwin",
        titleEn = "Silent Nun and Tanwin",
        summary = "Lima hukum nun mati dan tanwin: izhar, idgham bighunnah, idgham bilaghunnah, iqlab, dan ikhfa.",
        summaryEn = "The five rules of silent nun and tanwin: izhar, idgham with and without ghunnah, iqlab, and ikhfa.",
        body = listOf(
            "Nun sakinah adalah huruf nun yang mati (نْ), dan tanwin adalah bunyi nun di akhir kata yang ditandai harakat ganda (ً ٍ ٌ). Keduanya berperilaku sama: bunyinya berubah-ubah tergantung huruf sesudahnya. Ada lima hukum yang perlu dikenal, dan semuanya ditentukan oleh huruf yang datang setelah nun atau tanwin itu.",
            "Pertama, izhar (jelas): bila sesudahnya huruf tenggorokan yang enam, yaitu ء ه ع ح غ خ, bunyi nun diucapkan jelas apa adanya, tanpa dengung yang dipanjangkan. Contohnya أَنْعَمْتَ, nun dibaca terang sebelum ع. Kedua, idgham (melebur): nun dilebur ke huruf sesudahnya. Bila hurufnya ي ن م و, peleburan disertai dengung (ghunnah) sekitar dua harakat, disebut idgham bighunnah, seperti مَن يَقُولُ yang dibaca may-yaquul dengan dengung. Bila hurufnya ل atau ر, nun melebur tanpa dengung, disebut idgham bilaghunnah, seperti هُدًى لِّلْمُتَّقِينَ.",
            "Ketiga, iqlab (menukar): bila sesudahnya huruf ب, bunyi nun diganti menjadi bunyi mim yang samar disertai dengung, dan kedua bibir merapat ringan tanpa ditekan. Contohnya مِنْ بَعْدِ yang dibaca mim-ba'di dengan dengung. Di mushaf, hukum ini biasanya ditandai mim kecil di atas nun atau tanwin.",
            "Keempat, ikhfa (samar): bila sesudahnya salah satu dari lima belas huruf ص ذ ث ك ج ش ق س د ط ز ف ت ض ظ, bunyi nun disamarkan, tidak jelas dan tidak pula melebur penuh, sambil berdengung sekitar dua harakat dan lidah bersiap ke huruf berikutnya. Contohnya أَنْزَلْنَاهُ, nun sebelum ز dibaca samar berdengung. Kelima belas huruf ini adalah sisa huruf hijaiyah setelah dikurangi huruf izhar, idgham, dan iqlab. Perhatikan: bila nun dan huruf sesudahnya berada dalam satu kata yang sama, nun tetap dibaca jelas; hal itu dibahas pada pelajaran idgham sebagai izhar mutlaq.",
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
        ),
        source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H).",
        sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH)."
    ),
    TajwidLesson(
        id = "mim-sakinah", stage = 2,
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
        ),
        source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H).",
        sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH)."
    ),
    TajwidLesson(
        id = "idgham", stage = 2,
        title = "Idgham: Meleburkan Huruf yang Bertemu",
        titleEn = "Idgham: Merging Letters That Meet",
        summary = "Mutamatsilain, mutajanisain, dan mutaqaribain, plus izhar mutlaq yang tidak boleh dilebur.",
        summaryEn = "Identical, same-place, and near-place letters that merge, plus izhar mutlaq which must not merge.",
        body = listOf(
            "Idgham artinya memasukkan: huruf pertama yang mati dilebur ke huruf kedua sehingga keduanya dibaca sebagai satu huruf bertasydid. Pelajaran nun dan mim sudah memperkenalkan sebagian; pelajaran ini melengkapinya untuk pertemuan huruf-huruf lain. Ada tiga kelompok, dibedakan dari seberapa mirip kedua huruf itu.",
            "Pertama, idgham mutamatsilain: dua huruf yang sama persis, yang pertama mati. Contohnya اضْرِب بِّعَصَاكَ, ba mati melebur ke ba berikutnya; dan يُدْرِككُّمُ, kaf melebur ke kaf. Hukum mim bertemu mim pada pelajaran sebelumnya juga termasuk kelompok ini. Kedua, idgham mutajanisain: dua huruf yang tempat keluarnya sama tetapi sifatnya berbeda. Pasangan yang dilebur dalam riwayat Hafs antara lain د bertemu ت seperti قَد تَّبَيَّنَ, ت bertemu ط seperti وَقَالَت طَّائِفَةٌ, ط bertemu ت seperti بَسَطتَ (sifat tebal tha tetap dijaga), ذ bertemu ظ seperti إِذ ظَّلَمُوا, ث bertemu ذ seperti يَلْهَث ذَّٰلِكَ, dan ب bertemu م seperti ارْكَب مَّعَنَا.",
            "Ketiga, idgham mutaqaribain: dua huruf yang tempat keluarnya berdekatan. Dalam riwayat Hafs yang masyhur hanya dua pasangan: ل bertemu ر, seperti وَقُل رَّبِّ, dan ق bertemu ك, seperti أَلَمْ نَخْلُقكُّم, yang peleburan qaf-nya boleh sempurna atau menyisakan sedikit sifat qalqalah qaf. Pengecualian terkenal: بَلْ رَانَ tidak dilebur, melainkan dibaca dengan saktah, jeda napas sejenak tanpa mengambil napas baru; dibahas pada pelajaran bacaan khusus Hafs.",
            "Sebaliknya, ada pertemuan yang justru tidak boleh dilebur: izhar mutlaq. Bila nun mati bertemu و atau ي dalam satu kata yang sama, nun dibaca jelas, seperti الدُّنْيَا, بُنْيَانٌ, قِنْوَانٌ, dan صِنْوَانٌ. Alasannya, bila dilebur kata itu akan terdengar seperti kata lain dan maknanya kabur. Idgham hanya berlaku bila nun dan huruf berikutnya berada di dua kata berbeda, seperti مَن يَقُولُ.",
            "Catatan agar tidak tertukar: idgham kabir, yaitu melebur huruf berharakat dengan huruf berikutnya, adalah ciri riwayat lain (Abu 'Amr), bukan riwayat Hafs. Dalam bacaan Hafs, huruf berharakat selalu dibaca apa adanya."
        ),
        bodyEn = listOf(
            "Idgham means inserting: a silent first letter merges into the next, and both are read as one doubled letter. There are three groups, by how alike the two letters are.",
            "Mutamatsilain: two identical letters, as in اضْرِب بِّعَصَاكَ. Mutajanisain: same place of articulation, different qualities, such as د into ت in قَد تَّبَيَّنَ, ت into ط in وَقَالَت طَّائِفَةٌ, ذ into ظ in إِذ ظَّلَمُوا, and ب into م in ارْكَب مَّعَنَا. Mutaqaribain: nearby places; in Hafs only ل into ر, as in وَقُل رَّبِّ, and ق into ك, as in أَلَمْ نَخْلُقكُّم. The famous exception بَلْ رَانَ is not merged but read with a brief saktah pause.",
            "The opposite case is izhar mutlaq: a silent nun before و or ي inside one word stays clear, as in الدُّنْيَا and بُنْيَانٌ, so the word is not mistaken for another. Merging a vowelled letter (idgham kabir) belongs to another reading, not Hafs."
        ),
        letters = "ب ك د ت ط ذ ظ ث ل ر ق ن و ي م",
        examples = listOf(
            TajwidExample("فَقُلْنَا اضْرِب بِّعَصَاكَ الْحَجَرَ", "اضْرِب بِّعَصَاكَ", "faqulnaa idhrib-bi'ashaakal-hajar", 2, 60),
            TajwidExample("قَد تَّبَيَّنَ الرُّشْدُ مِنَ الْغَيِّ", "قَد تَّبَيَّنَ", "qat-tabayyanar-rusydu minal-ghayy", 2, 256),
            TajwidExample("وَقُل رَّبِّ ارْحَمْهُمَا", "وَقُل رَّبِّ", "wa qur-rabbir-hamhumaa", 17, 24),
            TajwidExample("أَلَمْ نَخْلُقكُّم مِّن مَّاءٍ مَّهِينٍ", "نَخْلُقكُّم", "alam nakhluqkum-mim-maa'im-mahiin", 77, 20),
            TajwidExample("وَمَا الْحَيَاةُ الدُّنْيَا إِلَّا لَعِبٌ وَلَهْوٌ", "الدُّنْيَا", "wa mal-hayaatud-dunyaa illaa la'ibuw-wa lahw", 6, 32)
        ),
        source = "Muqaddimah al-Jazariyyah dan an-Nasyr fi al-Qira'at al-'Asyr (Ibn al-Jazari, w. 833 H); Hirz al-Amani (asy-Syathibi, w. 590 H); Tuhfatul Athfal (al-Jamzuri).",
        sourceEn = "Muqaddimah al-Jazariyyah and an-Nashr fi al-Qira'at al-'Ashr (Ibn al-Jazari, d. 833 AH); Hirz al-Amani (ash-Shatibi, d. 590 AH); Tuhfatul Athfal (al-Jamzuri)."
    ),
    TajwidLesson(
        id = "hamzah-washal-lam", stage = 2,
        title = "Hamzah Washal dan Lam Ta'rif",
        titleEn = "Connecting Hamzah and the Definite Lam",
        summary = "Alif yang gugur saat disambung, cara memulai dengannya, dan lam qamariyah serta syamsiyah.",
        summaryEn = "The alif that drops when connecting, how to start with it, and moon versus sun lam.",
        body = listOf(
            "Hamzah washal adalah alif di awal kata yang hanya dibaca bila kita memulai bacaan dari kata itu, dan gugur bila kata sebelumnya disambung. Di mushaf ia ditulis dengan tanda seperti kepala shad kecil di atas alif. Contohnya الْحَمْدُ: bila dimulai dibaca alhamdu, tetapi pada بِسْمِ اللَّهِ الرَّحْمَٰنِ kata الرَّحْمَٰنِ disambung sehingga alifnya tidak dibaca, cukup ar-rahmaan. Hamzah washal muncul pada kata sandang al-, pada sejumlah kata benda seperti ابْن dan اسْم, dan pada kata kerja perintah serta bentuk-bentuk tertentu seperti اهْدِنَا dan اسْتَغْفِرْ.",
            "Bila memulai dari hamzah washal, harakatnya ditentukan begini: pada kata sandang al- selalu fathah (al-); pada kata benda selain itu kasrah, seperti اِبْن dan اِسْم; pada kata kerja, lihat huruf ketiga: bila dhammah, hamzah dibaca dhammah, seperti اُنْصُرْ dan اُدْعُ, selain itu kasrah, seperti اِهْدِنَا dan اِقْرَأْ. Ada pengecualian yang harakat ketiganya dhammah tetapi asalnya kasrah, seperti اِمْشُوا, اِقْضُوا, dan اِبْنُوا, yang tetap dimulai kasrah; ini rincian yang dibetulkan guru saat talaqqi.",
            "Lam ta'rif adalah lam pada kata sandang al-. Bila huruf sesudahnya termasuk huruf qamariyah yang empat belas, lam dibaca jelas; ini disebut izhar qamariyah, seperti الْقَمَرُ, الْكِتَابُ, dan الْحَمْدُ. Huruf qamariyah mudah diingat dari rangkaian bunyi ib ghi hajjaka wa khaf 'aqiimah: ا ب غ ح ج ك و خ ف ع ق ي م هـ.",
            "Bila huruf sesudah lam termasuk huruf syamsiyah yang empat belas, lam melebur ke huruf itu dan hurufnya bertasydid; ini disebut idgham syamsiyah, seperti الشَّمْسُ dibaca asy-syams dan النَّاسُ dibaca an-naas. Huruf syamsiyah adalah ت ث د ذ ر ز س ش ص ض ط ظ ل ن. Nama qamariyah dan syamsiyah diambil dari contoh الْقَمَرُ (bulan, lam jelas) dan الشَّمْسُ (matahari, lam melebur).",
            "Jangan tertukar dengan lam sukun pada kata kerja dan kata perintah, seperti قُلْ dan الْتَقَى: lam seperti itu dibaca jelas apa adanya, kecuali bila bertemu ل atau ر yang melebur, seperti قُل رَّبِّ pada pelajaran idgham."
        ),
        bodyEn = listOf(
            "Hamzah washal is an alif at a word's start that is pronounced only when you begin from that word, and drops when connected to the previous word, as in الرَّحْمَٰنِ read ar-rahmaan after بِسْمِ اللَّهِ. It appears in the definite article al-, in nouns like ابْن and اسْم, and in verb forms like اهْدِنَا.",
            "When starting with it: the article takes fathah (al-), other nouns take kasrah (اِبْن), and verbs follow their third letter: dhammah gives dhammah (اُنْصُرْ), otherwise kasrah (اِهْدِنَا, اِقْرَأْ), with a few exceptions such as اِمْشُوا that a teacher will correct.",
            "The lam of al- is read clearly before the fourteen moon letters (izhar qamariyah, as in الْقَمَرُ and الْكِتَابُ) and merges into the fourteen sun letters ت ث د ذ ر ز س ش ص ض ط ظ ل ن (idgham syamsiyah, as in الشَّمْسُ read asy-syams and النَّاسُ read an-naas)."
        ),
        letters = "ا ب غ ح ج ك و خ ف ع ق ي م ه ت ث د ذ ر ز س ش ص ض ط ظ ل ن",
        examples = listOf(
            TajwidExample("اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "اهْدِنَا", "ihdinash-shiraathal-mustaqiim", 1, 6),
            TajwidExample("اقْرَأْ بِاسْمِ رَبِّكَ الَّذِي خَلَقَ", "اقْرَأْ بِاسْمِ", "iqra' bismi rabbikal-ladzii khalaq", 96, 1),
            TajwidExample("اقْتَرَبَتِ السَّاعَةُ وَانشَقَّ الْقَمَرُ", "الْقَمَرُ", "iqtarabatis-saa'atu wansyaqqal-qamar", 54, 1),
            TajwidExample("وَالشَّمْسِ وَضُحَاهَا", "وَالشَّمْسِ", "wasy-syamsi wa dhuaahaa", 91, 1),
            TajwidExample("قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "النَّاسِ", "qul a'uudzu birabbin-naas", 114, 1)
        ),
        source = "Tuhfatul Athfal dan Fath al-Aqfal (al-Jamzuri, selesai 1198 H); Muqaddimah al-Jazariyyah (Ibn al-Jazari, w. 833 H); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, w. 1014 H).",
        sourceEn = "Tuhfatul Athfal and Fath al-Aqfal (al-Jamzuri, completed 1198 AH); Muqaddimah al-Jazariyyah (Ibn al-Jazari, d. 833 AH); al-Minah al-Fikriyyah (Mulla 'Ali al-Qari, d. 1014 AH)."
    ),
)
