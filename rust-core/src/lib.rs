//! Inti perhitungan aplikasi Qiblat & Jadwal Sholat.
//!
//! Semua perhitungan dilakukan offline di Rust:
//! - Jadwal sholat dengan algoritma posisi matahari (gaya PrayTimes).
//! - Parameter default mengikuti gaya Kemenag RI: sudut Subuh 20°,
//!   sudut Isya 18°, Ashar faktor bayangan 1 (Syafi'i), Maghrib saat
//!   matahari terbenam (sudut 0,833°).
//! - Ihtiyath (kehati-hatian) +2 menit untuk Subuh, Dzuhur, Ashar,
//!   Maghrib, Isya, lalu dibulatkan ke atas ke menit berikutnya.
//!   Untuk Syuruq (terbit) ihtiyath -2 menit dan dibulatkan ke bawah,
//!   karena Syuruq adalah batas akhir waktu Subuh.
//! - Sejak v0.5 parameter dapat diganti (metode MWL/ISNA/Mesir/Makkah/
//!   kustom, mazhab Ashar, ihtiyath per sholat) lewat
//!   [`prayer_times_with_params`]; [`prayer_times`] tetap memakai
//!   parameter Kemenag dan hasilnya identik dengan versi sebelumnya.
//! - Arah kiblat: bearing awal lingkaran besar (great-circle) ke Ka'bah
//!   (21,4225° LU, 39,8262° BT), dihitung dari utara searah jarum jam.
//! - Jarak ke Ka'bah: rumus haversine, jari-jari bumi 6371 km.

/// Koordinat Ka'bah di Makkah.
pub const KAABA_LAT: f64 = 21.4225;
pub const KAABA_LNG: f64 = 39.8262;

/// Sudut matahari di bawah ufuk untuk Subuh (Kemenag: 20°).
pub const FAJR_ANGLE: f64 = 20.0;
/// Sudut matahari di bawah ufuk untuk Isya (Kemenag: 18°).
pub const ISHA_ANGLE: f64 = 18.0;
/// Sudut terbenam/terbit matahari (refraksi + radius matahari).
pub const SUNSET_ANGLE: f64 = 0.833;
/// Faktor bayangan Ashar: 1 = Syafi'i, 2 = Hanafi.
pub const ASR_FACTOR: f64 = 1.0;
/// Ihtiyath dalam menit.
pub const IHTIYATH_MIN: f64 = 2.0;

/// Jadwal sholat satu hari, dalam menit sejak tengah malam waktu setempat.
#[derive(Debug, Clone, Copy, PartialEq, Eq)]
pub struct PrayerTimes {
    pub fajr: i32,    // Subuh
    pub sunrise: i32, // Syuruq
    pub dhuhr: i32,   // Dzuhur
    pub asr: i32,     // Ashar
    pub maghrib: i32, // Maghrib
    pub isha: i32,    // Isya
}

impl PrayerTimes {
    /// Urutan: [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya]
    pub fn as_array(&self) -> [i32; 6] {
        [
            self.fajr,
            self.sunrise,
            self.dhuhr,
            self.asr,
            self.maghrib,
            self.isha,
        ]
    }
}

/// Parameter metode perhitungan jadwal sholat (v0.5).
///
/// - `fajr_angle` / `isha_angle`: sudut matahari di bawah ufuk (derajat)
///   untuk Subuh / Isya.
/// - `isha_after_maghrib_min`: bila terisi (mis. Makkah Umm al-Qura = 90),
///   Isya dihitung dari waktu Maghrib mentah ditambah menit tersebut dan
///   `isha_angle` diabaikan.
/// - `asr_factor`: faktor bayangan Ashar, 1 = Syafi'i, 2 = Hanafi.
/// - `ihtiyath_min`: penyesuaian menit per sholat dengan urutan
///   [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya]. Syuruq dibulatkan
///   ke bawah (floor), sholat lain ke atas (ceil) setelah ihtiyath.
#[derive(Debug, Clone, Copy, PartialEq)]
pub struct PrayerParams {
    pub fajr_angle: f64,
    pub isha_angle: f64,
    pub isha_after_maghrib_min: Option<f64>,
    pub asr_factor: f64,
    pub ihtiyath_min: [f64; 6],
}

impl PrayerParams {
    /// Parameter Kemenag RI (bawaan aplikasi): Subuh 20°, Isya 18°,
    /// Ashar Syafi'i, ihtiyath [2, -2, 2, 2, 2, 2].
    pub const fn kemenag() -> Self {
        PrayerParams {
            fajr_angle: FAJR_ANGLE,
            isha_angle: ISHA_ANGLE,
            isha_after_maghrib_min: None,
            asr_factor: ASR_FACTOR,
            ihtiyath_min: [
                IHTIYATH_MIN,
                -IHTIYATH_MIN,
                IHTIYATH_MIN,
                IHTIYATH_MIN,
                IHTIYATH_MIN,
                IHTIYATH_MIN,
            ],
        }
    }
}

impl Default for PrayerParams {
    fn default() -> Self {
        Self::kemenag()
    }
}

fn fix_angle(a: f64) -> f64 {
    a - 360.0 * (a / 360.0).floor()
}

fn fix_hour(a: f64) -> f64 {
    a - 24.0 * (a / 24.0).floor()
}

fn julian_date(year: i32, month: i32, day: i32) -> f64 {
    let (mut y, mut m) = (year, month);
    if m <= 2 {
        y -= 1;
        m += 12;
    }
    let a = y / 100;
    let b = 2 - a + a / 4;
    (365.25 * (y + 4716) as f64).floor() + (30.6001 * (m + 1) as f64).floor() + day as f64 + b as f64
        - 1524.5
}

/// Deklinasi matahari (derajat) dan equation of time (jam) pada Julian date.
fn sun_position(jd: f64) -> (f64, f64) {
    let d = jd - 2451545.0;
    let g = fix_angle(357.529 + 0.98560028 * d);
    let q = fix_angle(280.459 + 0.98564736 * d);
    let l = fix_angle(q + 1.915 * g.to_radians().sin() + 0.020 * (2.0 * g).to_radians().sin());
    let e = 23.439 - 0.00000036 * d;
    let ra = fix_hour(
        (e.to_radians().cos() * l.to_radians().sin())
            .atan2(l.to_radians().cos())
            .to_degrees()
            / 15.0,
    );
    let decl = (e.to_radians().sin() * l.to_radians().sin()).asin().to_degrees();
    let eqt = q / 15.0 - ra;
    (decl, eqt)
}

/// Hitung jadwal sholat dengan parameter Kemenag RI (bawaan).
///
/// - `lat`, `lng`: koordinat derajat (selatan/barat negatif).
/// - `tz_hours`: offset zona waktu dari UTC dalam jam (WIB = 7, WITA = 8, WIT = 9).
///
/// Hasilnya identik dengan versi sebelum v0.5; implementasinya
/// memanggil [`prayer_times_with_params`] agar tidak ada duplikasi logika.
pub fn prayer_times(year: i32, month: i32, day: i32, lat: f64, lng: f64, tz_hours: f64) -> PrayerTimes {
    prayer_times_with_params(year, month, day, lat, lng, tz_hours, &PrayerParams::kemenag())
}

/// Hitung jadwal sholat dengan parameter metode tertentu (v0.5).
///
/// Argumen sama seperti [`prayer_times`], ditambah `params`:
/// sudut Subuh/Isya (atau Isya = Maghrib mentah + menit, gaya Makkah),
/// faktor bayangan Ashar, dan ihtiyath per sholat. Pembulatan:
/// Syuruq floor, sholat lain ceil, setelah ihtiyath ditambahkan.
pub fn prayer_times_with_params(
    year: i32,
    month: i32,
    day: i32,
    lat: f64,
    lng: f64,
    tz_hours: f64,
    params: &PrayerParams,
) -> PrayerTimes {
    // Julian date digeser ke bujur setempat, seperti algoritma PrayTimes.
    let jd = julian_date(year, month, day) - lng / (15.0 * 24.0);

    // Perkiraan awal (pecahan hari), lalu diiterasi agar posisi matahari
    // dievaluasi mendekati waktu masing-masing sholat.
    let mut t = [5.0 / 24.0, 6.0 / 24.0, 12.0 / 24.0, 13.0 / 24.0, 18.0 / 24.0, 18.0 / 24.0];

    for _ in 0..2 {
        let (_, eqt) = sun_position(jd + t[2]);
        let noon = fix_hour(12.0 + tz_hours - lng / 15.0 - eqt);

        let angle_time = |angle: f64, portion: f64, after_noon: bool| -> f64 {
            let (decl, _) = sun_position(jd + portion);
            let cos_h = (-angle.to_radians().sin() - decl.to_radians().sin() * lat.to_radians().sin())
                / (decl.to_radians().cos() * lat.to_radians().cos());
            let h = cos_h.clamp(-1.0, 1.0).acos().to_degrees() / 15.0;
            if after_noon {
                noon + h
            } else {
                noon - h
            }
        };

        let (decl_asr, _) = sun_position(jd + t[3]);
        let asr_angle =
            -(1.0 / (params.asr_factor + (lat - decl_asr).abs().to_radians().tan()))
                .atan()
                .to_degrees();

        let hours = [
            angle_time(params.fajr_angle, t[0], false),
            angle_time(SUNSET_ANGLE, t[1], false),
            noon,
            angle_time(asr_angle, t[3], true),
            angle_time(SUNSET_ANGLE, t[4], true),
            angle_time(params.isha_angle, t[5], true),
        ];
        t = hours.map(|h| fix_hour(h) / 24.0);
    }

    // Waktu mentah dalam menit sejak tengah malam, sebelum ihtiyath.
    let mut raw_min = t.map(|portion| portion * 24.0 * 60.0);
    // Gaya Makkah (Umm al-Qura): Isya = Maghrib mentah + menit tetap,
    // menggantikan perhitungan sudut Isya.
    if let Some(after_maghrib) = params.isha_after_maghrib_min {
        raw_min[5] = raw_min[4] + after_maghrib;
    }

    // Ihtiyath per sholat, lalu ceil; Syuruq floor karena ia batas
    // akhir waktu Subuh.
    let to_min = |index: usize| -> i32 {
        let adjusted = raw_min[index] + params.ihtiyath_min[index];
        if index == 1 {
            adjusted.floor() as i32
        } else {
            adjusted.ceil() as i32
        }
    };

    PrayerTimes {
        fajr: to_min(0),
        sunrise: to_min(1),
        dhuhr: to_min(2),
        asr: to_min(3),
        maghrib: to_min(4),
        isha: to_min(5),
    }
}

/// Bearing awal ke Ka'bah dari titik (lat, lng), derajat dari utara
/// searah jarum jam (0 = utara, 90 = timur).
pub fn qibla_bearing(lat: f64, lng: f64) -> f64 {
    let d_lng = (KAABA_LNG - lng).to_radians();
    let lat_r = lat.to_radians();
    let kaaba_lat_r = KAABA_LAT.to_radians();
    let y = d_lng.sin();
    let x = lat_r.cos() * kaaba_lat_r.tan() - lat_r.sin() * d_lng.cos();
    fix_angle(y.atan2(x).to_degrees())
}

/// Jarak lingkaran besar ke Ka'bah dalam kilometer.
pub fn distance_to_kaaba_km(lat: f64, lng: f64) -> f64 {
    const EARTH_RADIUS_KM: f64 = 6371.0;
    let d_lat = (KAABA_LAT - lat).to_radians();
    let d_lng = (KAABA_LNG - lng).to_radians();
    let a = (d_lat / 2.0).sin().powi(2)
        + lat.to_radians().cos() * KAABA_LAT.to_radians().cos() * (d_lng / 2.0).sin().powi(2);
    EARTH_RADIUS_KM * 2.0 * a.sqrt().atan2((1.0 - a).sqrt())
}

// ---------------------------------------------------------------------------
// Jembatan JNI ke Kotlin (hanya saat target Android).
// ---------------------------------------------------------------------------
#[cfg(target_os = "android")]
mod jni_bridge {
    use super::{
        distance_to_kaaba_km, prayer_times, prayer_times_with_params, qibla_bearing, PrayerParams,
    };
    use jni::objects::JClass;
    use jni::sys::{jdoubleArray, jint, jintArray};
    use jni::JNIEnv;

    /// RustBridge.prayerTimes(year, month, day, lat, lng, tzHours): IntArray
    /// Hasil: [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya] menit sejak 00:00.
    #[no_mangle]
    pub extern "system" fn Java_id_qiblatku_app_RustBridge_prayerTimes(
        env: JNIEnv,
        _class: JClass,
        year: jint,
        month: jint,
        day: jint,
        lat: f64,
        lng: f64,
        tz_hours: f64,
    ) -> jintArray {
        let times = prayer_times(year, month, day, lat, lng, tz_hours).as_array();
        let out = env.new_int_array(6).expect("alokasi IntArray gagal");
        env.set_int_array_region(&out, 0, &times)
            .expect("menulis IntArray gagal");
        out.into_raw()
    }

    /// RustBridge.prayerTimesParams(year, month, day, lat, lng, tzHours,
    /// fajrAngle, ishaAngle, ishaAfterMaghribMin, asrFactor,
    /// iht0..iht5): IntArray (v0.5).
    /// `ishaAfterMaghribMin` = -1 berarti Isya memakai sudut; nilai >= 0
    /// berarti Isya = Maghrib mentah + menit tersebut (gaya Makkah).
    /// Hasil: [Subuh, Syuruq, Dzuhur, Ashar, Maghrib, Isya] menit sejak 00:00.
    #[no_mangle]
    pub extern "system" fn Java_id_qiblatku_app_RustBridge_prayerTimesParams(
        env: JNIEnv,
        _class: JClass,
        year: jint,
        month: jint,
        day: jint,
        lat: f64,
        lng: f64,
        tz_hours: f64,
        fajr_angle: f64,
        isha_angle: f64,
        isha_after_maghrib_min: jint,
        asr_factor: f64,
        iht0: jint,
        iht1: jint,
        iht2: jint,
        iht3: jint,
        iht4: jint,
        iht5: jint,
    ) -> jintArray {
        let params = PrayerParams {
            fajr_angle,
            isha_angle,
            isha_after_maghrib_min: if isha_after_maghrib_min < 0 {
                None
            } else {
                Some(isha_after_maghrib_min as f64)
            },
            asr_factor,
            ihtiyath_min: [
                iht0 as f64,
                iht1 as f64,
                iht2 as f64,
                iht3 as f64,
                iht4 as f64,
                iht5 as f64,
            ],
        };
        let times =
            prayer_times_with_params(year, month, day, lat, lng, tz_hours, &params).as_array();
        let out = env.new_int_array(6).expect("alokasi IntArray gagal");
        env.set_int_array_region(&out, 0, &times)
            .expect("menulis IntArray gagal");
        out.into_raw()
    }

    /// RustBridge.qibla(lat, lng): DoubleArray -> [bearing derajat, jarak km]
    #[no_mangle]
    pub extern "system" fn Java_id_qiblatku_app_RustBridge_qibla(
        env: JNIEnv,
        _class: JClass,
        lat: f64,
        lng: f64,
    ) -> jdoubleArray {
        let values = [qibla_bearing(lat, lng), distance_to_kaaba_km(lat, lng)];
        let out = env.new_double_array(2).expect("alokasi DoubleArray gagal");
        env.set_double_array_region(&out, 0, &values)
            .expect("menulis DoubleArray gagal");
        out.into_raw()
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    fn hhmm(minutes: i32) -> String {
        format!("{:02}:{:02}", minutes / 60, minutes % 60)
    }

    /// Validasi terhadap tangkapan layar referensi pengguna:
    /// Ciledug, Kota Tangerang, Sabtu 26 Des 2026 (WIB):
    /// Subuh 04:16, Dzuhur 11:57, Ashar 15:24, Maghrib 18:12, Isya 19:27.
    /// Koordinat demo -6,23 / 106,72 hanya perkiraan, jadi toleransi
    /// beberapa menit wajar; hasil kita harus sangat dekat.
    #[test]
    fn ciledug_2026_12_26_matches_reference_within_minutes() {
        let t = prayer_times(2026, 12, 26, -6.23, 106.72, 7.0);
        let reference = [4 * 60 + 16, 11 * 60 + 57, 15 * 60 + 24, 18 * 60 + 12, 19 * 60 + 27];
        let ours = [t.fajr, t.dhuhr, t.asr, t.maghrib, t.isha];
        for (o, r) in ours.iter().zip(reference.iter()) {
            assert!(
                (o - r).abs() <= 2,
                "selisih terlalu besar: kita {} vs referensi {}",
                hhmm(*o),
                hhmm(*r)
            );
        }
        // Nilai persis hasil perhitungan saat ini (regresi).
        assert_eq!(hhmm(t.fajr), "04:16");
        assert_eq!(hhmm(t.dhuhr), "11:56");
        assert_eq!(hhmm(t.asr), "15:23");
        assert_eq!(hhmm(t.maghrib), "18:10");
        assert_eq!(hhmm(t.isha), "19:27");
    }

    #[test]
    fn prayer_order_is_sane() {
        let t = prayer_times(2026, 12, 26, -6.23, 106.72, 7.0);
        assert!(t.fajr < t.sunrise);
        assert!(t.sunrise < t.dhuhr);
        assert!(t.dhuhr < t.asr);
        assert!(t.asr < t.maghrib);
        assert!(t.maghrib < t.isha);
    }

    /// Parameter metode dengan ihtiyath nol (dasar perbandingan v0.5).
    fn params_nol(fajr_angle: f64, isha_angle: f64) -> PrayerParams {
        PrayerParams {
            fajr_angle,
            isha_angle,
            isha_after_maghrib_min: None,
            asr_factor: 1.0,
            ihtiyath_min: [0.0; 6],
        }
    }

    fn assert_urutan_masuk_akal(t: &PrayerTimes) {
        let a = t.as_array();
        for w in a.windows(2) {
            assert!(w[0] < w[1], "urutan tidak masuk akal: {a:?}");
        }
    }

    /// (a) Kemenag berparameter harus identik persis dengan prayer_times
    /// lama, agar pengguna bawaan tidak mengalami perubahan jadwal.
    #[test]
    fn kemenag_berparameter_identik_dengan_prayer_times_lama() {
        // Ciledug, 26 Des 2026, WIB.
        let lama = prayer_times(2026, 12, 26, -6.23, 106.72, 7.0);
        let baru = prayer_times_with_params(
            2026, 12, 26, -6.23, 106.72, 7.0,
            &PrayerParams::kemenag(),
        );
        assert_eq!(baru, lama);
        assert_eq!(baru.as_array(), [256, 337, 716, 923, 1090, 1167]);

        // Lokasi/tanggal lain: Surabaya, 15 Mar 2027, WIB.
        let lama2 = prayer_times(2027, 3, 15, -7.25, 112.75, 7.0);
        let baru2 = prayer_times_with_params(
            2027, 3, 15, -7.25, 112.75, 7.0,
            &PrayerParams::kemenag(),
        );
        assert_eq!(baru2, lama2);
        assert_eq!(baru2.as_array(), [259, 331, 701, 890, 1065, 1134]);
    }

    /// (b) Metode MWL/ISNA/Mesir/Makkah di Ciledug 2026-12-26 WIB,
    /// ihtiyath nol. Nilai persis dicatat sebagai regresi.
    #[test]
    fn metode_lain_ciledug_2026_12_26() {
        let hitung = |params: &PrayerParams| {
            prayer_times_with_params(2026, 12, 26, -6.23, 106.72, 7.0, params)
        };
        let kemenag_nol = hitung(&params_nol(20.0, 18.0));
        assert_eq!(kemenag_nol.as_array(), [254, 339, 714, 921, 1088, 1165]);

        // MWL: Subuh 18°, Isya 17°.
        let mwl = hitung(&params_nol(18.0, 17.0));
        assert_urutan_masuk_akal(&mwl);
        assert_eq!(mwl.as_array(), [263, 339, 714, 921, 1088, 1160]);
        assert!(mwl.fajr > kemenag_nol.fajr, "Subuh MWL harus lebih siang");
        assert!(mwl.isha < kemenag_nol.isha, "Isya MWL harus lebih awal");

        // ISNA: Subuh 15°, Isya 15°.
        let isna = hitung(&params_nol(15.0, 15.0));
        assert_urutan_masuk_akal(&isna);
        assert_eq!(isna.as_array(), [277, 339, 714, 921, 1088, 1151]);
        assert!(isna.fajr > kemenag_nol.fajr, "Subuh ISNA harus lebih siang");
        assert!(isna.fajr > mwl.fajr, "Subuh ISNA lebih siang dari MWL");

        // Mesir: Subuh 19,5°, Isya 17,5°.
        let mesir = hitung(&params_nol(19.5, 17.5));
        assert_urutan_masuk_akal(&mesir);
        assert_eq!(mesir.as_array(), [256, 339, 714, 921, 1088, 1163]);

        // Makkah (Umm al-Qura): Subuh 18,5°, Isya = Maghrib + 90 menit.
        let mut makkah_params = params_nol(18.5, 18.0);
        makkah_params.isha_after_maghrib_min = Some(90.0);
        let makkah = hitung(&makkah_params);
        assert_urutan_masuk_akal(&makkah);
        assert_eq!(makkah.as_array(), [261, 339, 714, 921, 1088, 1178]);
        assert_eq!(
            makkah.isha,
            makkah.maghrib + 90,
            "Isya Makkah harus tepat Maghrib+90 (ihtiyath nol)"
        );
    }

    /// (c) Ashar Hanafi (faktor 2) lebih sore dari Syafi'i (faktor 1),
    /// sholat lain tidak berubah.
    #[test]
    fn ashar_hanafi_lebih_sore_dari_syafii() {
        let syafii = prayer_times_with_params(
            2026, 12, 26, -6.23, 106.72, 7.0,
            &PrayerParams::kemenag(),
        );
        let mut hanafi_params = PrayerParams::kemenag();
        hanafi_params.asr_factor = 2.0;
        let hanafi = prayer_times_with_params(2026, 12, 26, -6.23, 106.72, 7.0, &hanafi_params);
        assert!(hanafi.asr > syafii.asr);
        assert_eq!(hhmm(syafii.asr), "15:23");
        assert_eq!(hhmm(hanafi.asr), "16:25");
        assert_eq!(hanafi.fajr, syafii.fajr);
        assert_eq!(hanafi.maghrib, syafii.maghrib);
        assert_eq!(hanafi.isha, syafii.isha);
    }

    /// (d) Ihtiyath kustom menggeser menit persis sesuai nilai:
    /// Subuh +5 vs 0 selisih 5; Syuruq -2 vs 0 selisih -2 (floor).
    #[test]
    fn ihtiyath_kustom_menggeser_sesuai_nilai() {
        let dasar = prayer_times_with_params(
            2026, 12, 26, -6.23, 106.72, 7.0,
            &params_nol(20.0, 18.0),
        );

        let mut subuh5 = params_nol(20.0, 18.0);
        subuh5.ihtiyath_min[0] = 5.0;
        let t = prayer_times_with_params(2026, 12, 26, -6.23, 106.72, 7.0, &subuh5);
        assert_eq!(t.fajr - dasar.fajr, 5);
        assert_eq!(t.sunrise, dasar.sunrise);
        assert_eq!(t.isha, dasar.isha);

        let mut syuruq_min2 = params_nol(20.0, 18.0);
        syuruq_min2.ihtiyath_min[1] = -2.0;
        let t2 = prayer_times_with_params(2026, 12, 26, -6.23, 106.72, 7.0, &syuruq_min2);
        assert_eq!(t2.sunrise - dasar.sunrise, -2);
        assert_eq!(t2.fajr, dasar.fajr);
    }

    /// (e) Sudut kustom: sudut Subuh lebih besar = Subuh lebih awal;
    /// sudut Isya lebih besar = Isya lebih akhir (dan sebaliknya).
    #[test]
    fn sudut_kustom_menggeser_searah_yang_benar() {
        let hitung = |fajr: f64, isha: f64| {
            prayer_times_with_params(
                2026, 12, 26, -6.23, 106.72, 7.0,
                &params_nol(fajr, isha),
            )
        };
        let kecil = hitung(16.0, 14.0);
        let tengah = hitung(20.0, 18.0);
        let besar = hitung(22.0, 20.0);
        assert_eq!(kecil.as_array(), [272, 339, 714, 921, 1088, 1147]);
        assert_eq!(besar.as_array(), [245, 339, 714, 921, 1088, 1174]);
        assert!(besar.fajr < tengah.fajr && tengah.fajr < kecil.fajr);
        assert!(kecil.isha < tengah.isha && tengah.isha < besar.isha);
        // Sudut Subuh/Isya tidak mengubah Dzuhur-Maghrib.
        assert_eq!(kecil.dhuhr, besar.dhuhr);
        assert_eq!(kecil.maghrib, besar.maghrib);
    }

    #[test]
    fn qibla_from_jakarta_area_about_295_degrees() {
        // Ciledug/Tangerang dan Jakarta sama-sama sekitar 295°.
        let b_ciledug = qibla_bearing(-6.23, 106.72);
        assert!((b_ciledug - 295.2).abs() < 0.5, "bearing Ciledug: {b_ciledug}");
        let b_jakarta = qibla_bearing(-6.2088, 106.8456);
        assert!((b_jakarta - 295.15).abs() < 0.5, "bearing Jakarta: {b_jakarta}");
    }

    #[test]
    fn distance_from_ciledug_to_kaaba() {
        let d = distance_to_kaaba_km(-6.23, 106.72);
        assert!((d - 7909.0).abs() < 60.0, "jarak: {d} km");
    }

    #[test]
    fn qibla_cardinal_sanity() {
        // Tepat di selatan Ka'bah pada bujur yang sama -> kiblat ke utara (0°).
        let b = qibla_bearing(0.0, KAABA_LNG);
        assert!(b < 0.01 || b > 359.99, "bearing: {b}");
        // Di Ka'bah sendiri jaraknya nol.
        assert!(distance_to_kaaba_km(KAABA_LAT, KAABA_LNG) < 0.01);
    }
}
