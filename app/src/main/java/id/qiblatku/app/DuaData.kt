package id.qiblatku.app

/**
 * Data do'a harian Qiblatku (v0.3), terbundel offline.
 *
 * Pendekatan sumber (dicatat juga di CREDITS.md): teks Arab adalah do'a
 * klasik yang masyhur dari Al-Qur'an dan hadits; transliterasi dan
 * terjemahan Bahasa Indonesia ditulis sendiri untuk proyek ini, tidak
 * menyalin kompilasi/terjemahan berhak cipta dari aplikasi atau situs
 * lain. Setiap do'a mencantumkan rujukan (surah/ayat atau perawi)
 * agar dapat ditelusuri. Bila menemukan kekeliruan teks, perbaiki di
 * sini dan catat di PRD/README.
 */
data class Dua(
    val id: String,
    val title: String,
    val category: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val source: String,
    val note: String? = null
)

object DuaData {

    val CATEGORIES = listOf(
        "Semua", "Favorit", "Pagi & Petang", "Setelah Sholat",
        "Makan & Minum", "Tidur & Bangun", "Masjid & Safar",
        "Kebaikan Dunia-Akhirat"
    )

    val ALL: List<Dua> = listOf(
        // ---------------- Pagi & Petang ----------------
        Dua(
            "sayyidul-istighfar", "Sayyidul Istighfar", "Pagi & Petang",
            "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي فَاغْفِرْ لِي، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ",
            "Allahumma anta rabbii laa ilaaha illaa anta, khalaqtanii wa anaa 'abduka, wa anaa 'alaa 'ahdika wa wa'dika mastatha'tu, a'uudzu bika min syarri maa shana'tu, abuu-u laka bi ni'matika 'alayya, wa abuu-u laka bi dzanbii faghfir lii, fa innahu laa yaghfirudz dzunuuba illaa anta.",
            "Ya Allah, Engkau Rabbku, tidak ada tuhan selain Engkau. Engkau menciptakanku dan aku hamba-Mu. Aku berada di atas janji-Mu semampuku. Aku berlindung kepada-Mu dari keburukan perbuatanku. Aku mengakui nikmat-Mu kepadaku dan mengakui dosaku, maka ampunilah aku. Sesungguhnya tidak ada yang mengampuni dosa selain Engkau.",
            "HR. Bukhari no. 6306",
            "Dibaca pagi dan petang; disebut penghulu istighfar."
        ),
        Dua(
            "radhitu-billah", "Ridha kepada Allah", "Pagi & Petang",
            "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا",
            "Radhiitu billaahi rabban, wa bil islaami diinan, wa bi Muhammadin shallallaahu 'alaihi wa sallama nabiyyan.",
            "Aku ridha Allah sebagai Rabb, Islam sebagai agama, dan Muhammad shallallahu 'alaihi wa sallam sebagai nabi.",
            "HR. Abu Dawud no. 1529; Tirmidzi no. 3389",
            "Dibaca tiga kali pagi dan petang."
        ),
        Dua(
            "bismillahilladzi", "Perlindungan dari Bahaya", "Pagi & Petang",
            "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ، وَهُوَ السَّمِيعُ الْعَلِيمُ",
            "Bismillaahil ladzii laa yadhurru ma'asmihii syai-un fil ardhi wa laa fis samaa-i, wa huwas samii'ul 'aliim.",
            "Dengan nama Allah, yang bersama nama-Nya tidak ada sesuatu pun di bumi dan di langit yang membahayakan. Dialah Yang Maha Mendengar lagi Maha Mengetahui.",
            "HR. Abu Dawud no. 5088; Tirmidzi no. 3388",
            "Dibaca tiga kali pagi dan petang."
        ),
        Dua(
            "hasbiyallah", "Cukuplah Allah Bagiku", "Pagi & Petang",
            "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ، عَلَيْهِ تَوَكَّلْتُ، وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            "Hasbiyallaahu laa ilaaha illaa huwa, 'alaihi tawakkaltu, wa huwa rabbul 'arsyil 'azhiim.",
            "Cukuplah Allah bagiku, tidak ada tuhan selain Dia. Kepada-Nya aku bertawakal, dan Dialah Rabb 'Arsy yang agung.",
            "QS. At-Taubah: 129; dibaca pagi-petang dalam riwayat Abu Dawud no. 5081",
            "Dibaca tujuh kali pagi dan petang."
        ),
        Dua(
            "ilmu-rezeki-amal", "Ilmu, Rezeki, dan Amal", "Pagi & Petang",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            "Allahumma innii as-aluka 'ilman naafi'an, wa rizqan thayyiban, wa 'amalan mutaqabbalan.",
            "Ya Allah, aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang baik, dan amal yang diterima.",
            "HR. Ibnu Majah no. 925",
            "Dibaca pada pagi hari setelah salam sholat Subuh."
        ),
        Dua(
            "ashbahna", "Memasuki Pagi dan Petang", "Pagi & Petang",
            "اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ",
            "Allahumma bika ashbahnaa, wa bika amsainaa, wa bika nahyaa, wa bika namuutu, wa ilaikan nusyuur.",
            "Ya Allah, karena-Mu kami memasuki pagi, karena-Mu kami memasuki petang, karena-Mu kami hidup, karena-Mu kami mati, dan kepada-Mu kami dibangkitkan.",
            "HR. Tirmidzi no. 3391; Abu Dawud no. 5068",
            "Pada petang, akhir do'a diganti: wa ilaikal mashiir (dan kepada-Mu tempat kembali)."
        ),
        Dua(
            "ayat-kursi", "Ayat Kursi", "Pagi & Petang",
            "اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ، لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ، لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ، مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ، يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ، وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ، وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ، وَلَا يَئُودُهُ حِفْظُهُمَا، وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            "Allaahu laa ilaaha illaa huwal hayyul qayyuum, laa ta-khudzuhuu sinatuw wa laa naum, lahuu maa fis samaawaati wa maa fil ardh, man dzal ladzii yasyfa'u 'indahuu illaa bi idznih, ya'lamu maa baina aidiihim wa maa khalfahum, wa laa yuhiithuuna bi syai-im min 'ilmihii illaa bi maa syaa-a, wasi'a kursiyyuhus samaawaati wal ardh, wa laa ya-uuduhuu hifzhuhumaa, wa huwal 'aliyyul 'azhiim.",
            "Allah, tidak ada tuhan selain Dia, Yang Maha Hidup lagi Maha Mengurus makhluk-Nya. Dia tidak mengantuk dan tidak tidur. Milik-Nya apa yang di langit dan di bumi. Tidak ada yang dapat memberi syafaat di sisi-Nya kecuali dengan izin-Nya. Dia mengetahui apa yang di hadapan mereka dan di belakang mereka, dan mereka tidak mengetahui apa pun dari ilmu-Nya kecuali yang Dia kehendaki. Kursi-Nya meliputi langit dan bumi, dan Dia tidak berat memelihara keduanya. Dialah Yang Maha Tinggi lagi Maha Agung.",
            "QS. Al-Baqarah: 255",
            "Dibaca pagi, petang, dan sebelum tidur."
        ),

        // ---------------- Setelah Sholat ----------------
        Dua(
            "antas-salam", "Setelah Salam", "Setelah Sholat",
            "أَسْتَغْفِرُ اللَّهَ (ثَلَاثًا)، اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            "Astaghfirullaah (tiga kali). Allahumma antas salaam wa minkas salaam, tabaarakta yaa dzal jalaali wal ikraam.",
            "Aku memohon ampun kepada Allah (tiga kali). Ya Allah, Engkau As-Salam dan dari-Mu keselamatan. Mahaberkah Engkau, wahai Pemilik keagungan dan kemuliaan.",
            "HR. Muslim no. 591"
        ),
        Dua(
            "ainni-ala-dzikrika", "Memohon Bantuan Berdzikir", "Setelah Sholat",
            "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
            "Allahumma a'innii 'alaa dzikrika wa syukrika wa husni 'ibaadatik.",
            "Ya Allah, tolonglah aku untuk mengingat-Mu, bersyukur kepada-Mu, dan beribadah kepada-Mu dengan baik.",
            "HR. Abu Dawud no. 1522; An-Nasa'i no. 1303",
            "Dianjurkan dibaca setiap selesai sholat."
        ),
        Dua(
            "la-ilaha-wahdahu", "Tauhid Setelah Sholat", "Setelah Sholat",
            "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ، وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ",
            "Laa ilaaha illallaahu wahdahuu laa syariika lah, lahul mulku wa lahul hamdu, wa huwa 'alaa kulli syai-in qadiir. Allahumma laa maani'a limaa a'thaita, wa laa mu'thiya limaa mana'ta, wa laa yanfa'u dzal jaddi minkal jadd.",
            "Tidak ada tuhan selain Allah semata, tidak ada sekutu bagi-Nya. Milik-Nya kerajaan dan pujian, dan Dia Mahakuasa atas segala sesuatu. Ya Allah, tidak ada yang dapat menolak apa yang Engkau beri, tidak ada yang dapat memberi apa yang Engkau tahan, dan kekayaan orang kaya tidak bermanfaat baginya di hadapan-Mu.",
            "HR. Bukhari no. 844; Muslim no. 593"
        ),
        Dua(
            "ighfirli-dzanbi", "Memohon Ampun Segala Dosa", "Setelah Sholat",
            "اللَّهُمَّ اغْفِرْ لِي ذَنْبِي كُلَّهُ، دِقَّهُ وَجِلَّهُ، وَأَوَّلَهُ وَآخِرَهُ، وَعَلَانِيَتَهُ وَسِرَّهُ",
            "Allahummaghfir lii dzanbii kullahuu, diqqahuu wa jillahuu, wa awwalahuu wa aakhirahuu, wa 'alaaniyatahuu wa sirrahuu.",
            "Ya Allah, ampunilah seluruh dosaku: yang kecil dan yang besar, yang awal dan yang akhir, yang terang-terangan dan yang tersembunyi.",
            "HR. Muslim no. 483",
            "Dibaca dalam sujud dan setelah sholat."
        ),

        // ---------------- Makan & Minum ----------------
        Dua(
            "sebelum-makan", "Sebelum Makan", "Makan & Minum",
            "بِسْمِ اللَّهِ",
            "Bismillaah.",
            "Dengan nama Allah.",
            "HR. Bukhari no. 5376; Muslim no. 2022"
        ),
        Dua(
            "lupa-bismillah", "Lupa Membaca Bismillah", "Makan & Minum",
            "بِسْمِ اللَّهِ أَوَّلَهُ وَآخِرَهُ",
            "Bismillaahi awwalahuu wa aakhirahuu.",
            "Dengan nama Allah pada awal dan akhirnya.",
            "HR. Abu Dawud no. 3767; Tirmidzi no. 1858",
            "Dibaca bila teringat di tengah makan."
        ),
        Dua(
            "sesudah-makan", "Sesudah Makan", "Makan & Minum",
            "الْحَمْدُ لِلَّهِ الَّذِي أَطْعَمَنِي هَذَا وَرَزَقَنِيهِ مِنْ غَيْرِ حَوْلٍ مِنِّي وَلَا قُوَّةٍ",
            "Alhamdu lillaahil ladzii ath'amanii haadzaa wa razaqaniihi min ghairi haulin minnii wa laa quwwah.",
            "Segala puji bagi Allah yang telah memberiku makanan ini dan merezekikannya kepadaku tanpa daya dan kekuatan dariku.",
            "HR. Abu Dawud no. 4023; Tirmidzi no. 3458"
        ),
        Dua(
            "berbuka-puasa", "Berbuka Puasa", "Makan & Minum",
            "ذَهَبَ الظَّمَأُ، وَابْتَلَّتِ الْعُرُوقُ، وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللَّهُ",
            "Dzahabazh zhama-u, wabtallatil 'uruuqu, wa tsabatal ajru in syaa-allaah.",
            "Telah hilang rasa haus, urat-urat telah basah, dan pahala telah tetap, insya Allah.",
            "HR. Abu Dawud no. 2357"
        ),
        Dua(
            "tuan-rumah", "Untuk Tuan Rumah", "Makan & Minum",
            "اللَّهُمَّ بَارِكْ لَهُمْ فِيمَا رَزَقْتَهُمْ، وَاغْفِرْ لَهُمْ وَارْحَمْهُمْ",
            "Allahumma baarik lahum fiimaa razaqtahum, waghfir lahum warhamhum.",
            "Ya Allah, berkahilah mereka pada rezeki yang Engkau berikan kepada mereka, ampunilah mereka, dan rahmatilah mereka.",
            "HR. Muslim no. 2042",
            "Dibaca setelah makan/minum di rumah orang yang menjamu."
        ),

        // ---------------- Tidur & Bangun ----------------
        Dua(
            "bangun-tidur", "Bangun Tidur", "Tidur & Bangun",
            "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا، وَإِلَيْهِ النُّشُورُ",
            "Alhamdu lillaahil ladzii ahyaanaa ba'da maa amaatanaa, wa ilaihin nusyuur.",
            "Segala puji bagi Allah yang menghidupkan kami setelah mematikan kami, dan kepada-Nya kami dibangkitkan.",
            "HR. Bukhari no. 6324"
        ),
        Dua(
            "sebelum-tidur", "Sebelum Tidur", "Tidur & Bangun",
            "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            "Bismikallaahumma amuutu wa ahyaa.",
            "Dengan nama-Mu, ya Allah, aku mati dan aku hidup.",
            "HR. Bukhari no. 6324"
        ),
        Dua(
            "aslamtu-nafsi", "Menyerahkan Diri Sebelum Tidur", "Tidur & Bangun",
            "اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ، رَغْبَةً وَرَهْبَةً إِلَيْكَ، لَا مَلْجَأَ وَلَا مَنْجَا مِنْكَ إِلَّا إِلَيْكَ، آمَنْتُ بِكِتَابِكَ الَّذِي أَنْزَلْتَ، وَبِنَبِيِّكَ الَّذِي أَرْسَلْتَ",
            "Allahumma aslamtu nafsii ilaika, wa fawwadhtu amrii ilaika, wa wajjahtu wajhii ilaika, wa alja-tu zhahrii ilaika, raghbatan wa rahbatan ilaika, laa malja-a wa laa manjaa minka illaa ilaika, aamantu bi kitaabikal ladzii anzalta, wa bi nabiyyikal ladzii arsalta.",
            "Ya Allah, aku serahkan diriku kepada-Mu, aku pasrahkan urusanku kepada-Mu, aku hadapkan wajahku kepada-Mu, dan aku sandarkan punggungku kepada-Mu, dengan penuh harap dan takut kepada-Mu. Tidak ada tempat berlindung dan menyelamatkan diri dari-Mu selain kepada-Mu. Aku beriman kepada Kitab-Mu yang Engkau turunkan dan kepada Nabi-Mu yang Engkau utus.",
            "HR. Bukhari no. 247; Muslim no. 2710",
            "Dibaca sebagai do'a terakhir sebelum tidur."
        ),
        Dua(
            "masuk-kamar-mandi", "Masuk Kamar Mandi", "Tidur & Bangun",
            "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            "Allahumma innii a'uudzu bika minal khubutsi wal khabaa-its.",
            "Ya Allah, aku berlindung kepada-Mu dari setan laki-laki dan setan perempuan.",
            "HR. Bukhari no. 142; Muslim no. 375"
        ),
        Dua(
            "keluar-kamar-mandi", "Keluar Kamar Mandi", "Tidur & Bangun",
            "غُفْرَانَكَ",
            "Ghufraanaka.",
            "Aku memohon ampunan-Mu.",
            "HR. Abu Dawud no. 30; Tirmidzi no. 7"
        ),

        // ---------------- Masjid & Safar ----------------
        Dua(
            "masuk-masjid", "Masuk Masjid", "Masjid & Safar",
            "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            "Allahummaftah lii abwaaba rahmatik.",
            "Ya Allah, bukakanlah untukku pintu-pintu rahmat-Mu.",
            "HR. Muslim no. 713",
            "Didahului membaca bismillah dan shalawat."
        ),
        Dua(
            "keluar-masjid", "Keluar Masjid", "Masjid & Safar",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ مِنْ فَضْلِكَ",
            "Allahumma innii as-aluka min fadhlik.",
            "Ya Allah, aku memohon kepada-Mu sebagian karunia-Mu.",
            "HR. Muslim no. 713"
        ),
        Dua(
            "naik-kendaraan", "Naik Kendaraan", "Masjid & Safar",
            "سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ",
            "Subhaanal ladzii sakhkhara lanaa haadzaa wa maa kunnaa lahuu muqriniin, wa innaa ilaa rabbinaa lamunqalibuun.",
            "Mahasuci Allah yang telah menundukkan kendaraan ini untuk kami, padahal kami tidak mampu menguasainya. Dan sesungguhnya kami akan kembali kepada Rabb kami.",
            "QS. Az-Zukhruf: 13-14; HR. Muslim no. 1342",
            "Didahului bismillah dan takbir tiga kali."
        ),
        Dua(
            "doa-safar", "Do'a Safar", "Masjid & Safar",
            "اللَّهُمَّ إِنَّا نَسْأَلُكَ فِي سَفَرِنَا هَذَا الْبِرَّ وَالتَّقْوَى، وَمِنَ الْعَمَلِ مَا تَرْضَى، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَذَا وَاطْوِ عَنَّا بُعْدَهُ، اللَّهُمَّ أَنْتَ الصَّاحِبُ فِي السَّفَرِ، وَالْخَلِيفَةُ فِي الْأَهْلِ، اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنْ وَعْثَاءِ السَّفَرِ، وَكَآبَةِ الْمَنْظَرِ، وَسُوءِ الْمُنْقَلَبِ فِي الْمَالِ وَالْأَهْلِ",
            "Allahumma innaa nas-aluka fii safarinaa haadzal birra wat taqwaa, wa minal 'amali maa tardhaa. Allahumma hawwin 'alainaa safaranaa haadzaa wathwi 'annaa bu'dahu. Allahumma antash shaahibu fis safari, wal khaliifatu fil ahli. Allahumma innii a'uudzu bika min wa'tsaa-is safari, wa ka-aabatil manzhari, wa suu-il munqalabi fil maali wal ahli.",
            "Ya Allah, kami memohon kepada-Mu dalam perjalanan ini kebaikan dan ketakwaan, serta amal yang Engkau ridhai. Ya Allah, mudahkanlah perjalanan kami ini dan dekatkanlah jaraknya bagi kami. Ya Allah, Engkaulah pendamping dalam perjalanan dan penjaga keluarga yang ditinggalkan. Ya Allah, aku berlindung kepada-Mu dari kesulitan perjalanan, pemandangan yang menyedihkan, dan kepulangan yang buruk pada harta dan keluarga.",
            "HR. Muslim no. 1342"
        ),
        Dua(
            "pulang-safar", "Pulang dari Safar", "Masjid & Safar",
            "آيِبُونَ تَائِبُونَ عَابِدُونَ لِرَبِّنَا حَامِدُونَ",
            "Aayibuuna taa-ibuuna 'aabiduuna li rabbinaa haamiduun.",
            "Kami kembali, bertobat, beribadah, dan memuji Rabb kami.",
            "HR. Muslim no. 1342",
            "Dibaca saat kembali dari perjalanan."
        ),
        Dua(
            "masuk-rumah", "Masuk Rumah", "Masjid & Safar",
            "بِسْمِ اللَّهِ وَلَجْنَا، وَبِسْمِ اللَّهِ خَرَجْنَا، وَعَلَى رَبِّنَا تَوَكَّلْنَا",
            "Bismillaahi walajnaa, wa bismillaahi kharajnaa, wa 'alaa rabbinaa tawakkalnaa.",
            "Dengan nama Allah kami masuk, dengan nama Allah kami keluar, dan kepada Rabb kami, kami bertawakal.",
            "HR. Abu Dawud no. 5096"
        ),

        // ---------------- Kebaikan Dunia-Akhirat ----------------
        Dua(
            "rabbana-atina", "Kebaikan Dunia dan Akhirat", "Kebaikan Dunia-Akhirat",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Rabbanaa aatinaa fid dunyaa hasanatan wa fil aakhirati hasanatan wa qinaa 'adzaaban naar.",
            "Ya Rabb kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, dan lindungilah kami dari azab neraka.",
            "QS. Al-Baqarah: 201"
        ),
        Dua(
            "rabbana-hablana", "Keluarga Penyejuk Hati", "Kebaikan Dunia-Akhirat",
            "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِينَ إِمَامًا",
            "Rabbanaa hab lanaa min azwaajinaa wa dzurriyyaatinaa qurrata a'yunin waj'alnaa lil muttaqiina imaamaa.",
            "Ya Rabb kami, anugerahkanlah kepada kami pasangan dan keturunan yang menyejukkan pandangan mata, dan jadikanlah kami pemimpin bagi orang-orang yang bertakwa.",
            "QS. Al-Furqan: 74"
        ),
        Dua(
            "rabbi-zidni-ilma", "Memohon Tambahan Ilmu", "Kebaikan Dunia-Akhirat",
            "رَبِّ زِدْنِي عِلْمًا",
            "Rabbi zidnii 'ilmaa.",
            "Ya Rabbku, tambahkanlah ilmu kepadaku.",
            "QS. Thaha: 114"
        ),
        Dua(
            "afwa-afiyah", "Memohon Maaf dan Keselamatan", "Kebaikan Dunia-Akhirat",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي دِينِي وَدُنْيَايَ وَأَهْلِي وَمَالِي",
            "Allahumma innii as-alukal 'afwa wal 'aafiyata fid dunyaa wal aakhirah. Allahumma innii as-alukal 'afwa wal 'aafiyata fii diinii wa dunyaaya wa ahlii wa maalii.",
            "Ya Allah, aku memohon kepada-Mu maaf dan keselamatan di dunia dan akhirat. Ya Allah, aku memohon kepada-Mu maaf dan keselamatan dalam agamaku, duniaku, keluargaku, dan hartaku.",
            "HR. Abu Dawud no. 5074; Ibnu Majah no. 3871",
            "Bagian awal do'a pagi dan petang."
        ),
        Dua(
            "ahsin-aqibatana", "Akhir yang Baik", "Kebaikan Dunia-Akhirat",
            "اللَّهُمَّ أَحْسِنْ عَاقِبَتَنَا فِي الْأُمُورِ كُلِّهَا، وَأَجِرْنَا مِنْ خِزْيِ الدُّنْيَا وَعَذَابِ الْآخِرَةِ",
            "Allahumma ahsin 'aaqibatanaa fil umuuri kullihaa, wa ajirnaa min khizyid dunyaa wa 'adzaabil aakhirah.",
            "Ya Allah, jadikanlah akhir segala urusan kami baik, dan lindungilah kami dari kehinaan dunia dan azab akhirat.",
            "HR. Ahmad no. 17628"
        ),
        Dua(
            "doa-yunus", "Do'a Nabi Yunus", "Kebaikan Dunia-Akhirat",
            "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
            "Laa ilaaha illaa anta subhaanaka innii kuntu minazh zhaalimiin.",
            "Tidak ada tuhan selain Engkau, Mahasuci Engkau. Sesungguhnya aku termasuk orang-orang yang zalim.",
            "QS. Al-Anbiya: 87",
            "Do'a saat dalam kesulitan."
        ),
        Dua(
            "hasbunallah", "Hasbunallah wa Ni'mal Wakil", "Kebaikan Dunia-Akhirat",
            "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            "Hasbunallaahu wa ni'mal wakiil.",
            "Cukuplah Allah bagi kami, dan Dia sebaik-baik pelindung.",
            "QS. Ali 'Imran: 173"
        ),
        Dua(
            "hammi-wal-hazan", "Perlindungan dari Kesedihan", "Kebaikan Dunia-Akhirat",
            "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ",
            "Allahumma innii a'uudzu bika minal hammi wal hazani, wal 'ajzi wal kasali, wal bukhli wal jubni, wa dhala'id daini wa ghalabatir rijaal.",
            "Ya Allah, aku berlindung kepada-Mu dari kegelisahan dan kesedihan, kelemahan dan kemalasan, kekikiran dan kepengecutan, lilitan utang, dan penindasan orang lain.",
            "HR. Bukhari no. 6363"
        )
    )

    fun byId(id: String): Dua? = ALL.firstOrNull { it.id == id }

    /**
     * Saring do'a menurut kategori dan kata kunci. Pencarian tidak peka
     * huruf besar/kecil dan tanda apostrof, mencocokkan judul, kategori,
     * transliterasi, terjemahan, dan rujukan. Kategori "Favorit" memakai
     * himpunan id favorit yang diberikan pemanggil.
     */
    fun search(
        query: String,
        category: String,
        favoriteIds: Set<String> = emptySet()
    ): List<Dua> {
        val inCategory = when (category) {
            "Semua" -> ALL
            "Favorit" -> ALL.filter { it.id in favoriteIds }
            else -> ALL.filter { it.category == category }
        }
        val q = normalize(query)
        if (q.isEmpty()) return inCategory
        return inCategory.filter { dua ->
            listOf(
                dua.title, dua.category, dua.transliteration,
                dua.translation, dua.source
            ).any { normalize(it).contains(q) }
        }
    }

    private fun normalize(value: String): String {
        // Samakan ejaan panjang/pendek transliterasi (aa=a, ii=i, uu=u)
        // agar pencarian "astaghfirullah" menemukan "Astaghfirullaah".
        var result = value.lowercase().replace("'", "").replace("`", "")
        for (pair in listOf("aa" to "a", "ii" to "i", "uu" to "u")) {
            while (result.contains(pair.first)) {
                result = result.replace(pair.first, pair.second)
            }
        }
        return result.trim()
    }
}
