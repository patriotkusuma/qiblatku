package id.qiblatku.app

/**
 * Tumpukan riwayat navigasi (v2.1.1, aturan pemilik): tombol
 * kembali HP dan tombol kembali di aplikasi mengikuti halaman
 * sebelumnya dan tab tempat pengguna berada, bukan tebakan tetap
 * per layar. Contoh bug lama: dari mode Pemula membuka surah,
 * lalu kembali malah melompat ke daftar Al-Qur'an; sekarang
 * kembali ke Belajar mode Pemula persis seperti sebelumnya.
 *
 * Logika murni tanpa Android agar teruji JVM. [T] adalah potret
 * keadaan satu halaman (layar + konteksnya, misalnya kelompok
 * pengaturan, pelajaran tajwid dan halamannya, surah dan ayat
 * yang dibaca), sehingga kembali memulihkan halaman itu apa
 * adanya.
 */
class NavigationStack<T>(private val maxDepth: Int = 50) {

    private val entries = ArrayDeque<T>()

    val size: Int get() = entries.size

    fun isEmpty(): Boolean = entries.isEmpty()

    /**
     * Catat halaman [current] sebelum pindah ke halaman lain.
     * Pindah ke halaman yang sama persis (segarkan tampilan)
     * tidak dicatat, dan catatan berurutan yang sama tidak
     * digandakan, agar tombol kembali tidak berputar di tempat.
     */
    fun push(current: T, next: T) {
        if (current == next) return
        if (entries.lastOrNull() == current) return
        entries.addLast(current)
        while (entries.size > maxDepth) entries.removeFirst()
    }

    /** Catat halaman sekarang untuk pindah di dalam layar yang sama. */
    fun push(current: T) {
        if (entries.lastOrNull() == current) return
        entries.addLast(current)
        while (entries.size > maxDepth) entries.removeFirst()
    }

    /** Halaman sebelumnya, atau null bila sudah di halaman awal. */
    fun pop(): T? = if (entries.isEmpty()) null else entries.removeLast()

    fun peek(): T? = entries.lastOrNull()

    fun clear() = entries.clear()
}
