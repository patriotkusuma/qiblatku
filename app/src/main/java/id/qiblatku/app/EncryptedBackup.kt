package id.qiblatku.app

import java.nio.charset.StandardCharsets
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Enkripsi cadangan dengan kata sandi pengguna sebagai logika murni:
 * tanpa dependensi Android, agar dapat diuji di JVM.
 *
 * Format berkas teks:
 * ```
 * QIBLATKU-CADANGAN-TERENKRIPSI-1
 * <Base64 dari salt (16 byte) + IV (12 byte) + ciphertext, dibungkus per baris>
 * ```
 *
 * Kunci AES-256 diturunkan dari kata sandi dengan PBKDF2-HMAC-SHA256;
 * isi dienkripsi AES-GCM sehingga kata sandi salah maupun berkas yang
 * diubah sama-sama terdeteksi dan ditolak. Salt dan IV dibuat acak
 * untuk setiap berkas, jadi dua cadangan dari isi yang sama tidak
 * menghasilkan berkas yang sama.
 */
object EncryptedBackup {

    /** Baris kepala penanda berkas cadangan terenkripsi. */
    const val HEADER = "QIBLATKU-CADANGAN-TERENKRIPSI-1"

    /** Panjang kata sandi paling pendek yang diterima saat mengenkripsi. */
    const val MIN_PASSWORD_LENGTH = 6

    private const val ITERATIONS = 120_000
    private const val SALT_LENGTH = 16
    private const val IV_LENGTH = 12
    private const val KEY_LENGTH_BITS = 256
    private const val TAG_LENGTH_BITS = 128
    private const val BASE64_LINE_LENGTH = 64

    private const val PESAN_GAGAL_DIBUKA =
        "Cadangan tidak dapat dibuka. Kata sandi mungkin salah atau berkas rusak."

    private val secureRandom = SecureRandom()

    /** Benar bila [text] adalah berkas cadangan terenkripsi Qiblatku. */
    fun isEncrypted(text: String): Boolean {
        val barisPertama = text.lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?: return false
        return barisPertama.trim().trimStart('\uFEFF').trim() == HEADER
    }

    /**
     * Enkripsi [plain] dengan [password] dan kembalikan teks berkasnya.
     *
     * Kata sandi pemanggil tidak diubah; salinan internal dibersihkan
     * setelah dipakai.
     *
     * @throws IllegalArgumentException bila kata sandi kurang dari
     * [MIN_PASSWORD_LENGTH] karakter.
     */
    fun encrypt(plain: String, password: CharArray): String {
        require(password.size >= MIN_PASSWORD_LENGTH) {
            "Kata sandi minimal $MIN_PASSWORD_LENGTH karakter."
        }
        val salt = ByteArray(SALT_LENGTH).also { secureRandom.nextBytes(it) }
        val iv = ByteArray(IV_LENGTH).also { secureRandom.nextBytes(it) }
        val plainBytes = plain.toByteArray(StandardCharsets.UTF_8)
        try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.ENCRYPT_MODE,
                deriveKey(password, salt),
                GCMParameterSpec(TAG_LENGTH_BITS, iv)
            )
            cipher.updateAAD(HEADER.toByteArray(StandardCharsets.UTF_8))
            val cipherBytes = cipher.doFinal(plainBytes)
            val combined = ByteArray(salt.size + iv.size + cipherBytes.size)
            salt.copyInto(combined, 0)
            iv.copyInto(combined, salt.size)
            cipherBytes.copyInto(combined, salt.size + iv.size)
            val encoded = Base64.getMimeEncoder(
                BASE64_LINE_LENGTH, "\n".toByteArray(StandardCharsets.UTF_8)
            ).encodeToString(combined)
            combined.fill(0)
            cipherBytes.fill(0)
            return "$HEADER\n$encoded\n"
        } catch (e: GeneralSecurityException) {
            throw IllegalStateException("Cadangan tidak dapat dienkripsi. Coba lagi.", e)
        } finally {
            plainBytes.fill(0)
        }
    }

    /**
     * Dekripsi berkas cadangan terenkripsi [text] dengan [password].
     *
     * Kata sandi pemanggil tidak diubah; salinan internal dibersihkan
     * setelah dipakai.
     *
     * @throws IllegalArgumentException dengan pesan awam bila berkas
     * bukan cadangan terenkripsi, kata sandi salah, atau berkas rusak.
     */
    fun decrypt(text: String, password: CharArray): String {
        if (!isEncrypted(text)) {
            throw IllegalArgumentException(
                "Berkas ini bukan cadangan terenkripsi Qiblatku."
            )
        }
        // Buang baris kepala, lalu semua spasi/baris baru di sisa berkas.
        val payload = text.substringAfter(HEADER)
            .filterNot { it.isWhitespace() }
        val combined = try {
            Base64.getDecoder().decode(payload)
        } catch (e: IllegalArgumentException) {
            throw IllegalArgumentException(PESAN_GAGAL_DIBUKA)
        }
        try {
            val minLength = SALT_LENGTH + IV_LENGTH + TAG_LENGTH_BITS / 8
            if (combined.size < minLength) {
                throw IllegalArgumentException(PESAN_GAGAL_DIBUKA)
            }
            val salt = combined.copyOfRange(0, SALT_LENGTH)
            val iv = combined.copyOfRange(SALT_LENGTH, SALT_LENGTH + IV_LENGTH)
            val cipherBytes = combined.copyOfRange(
                SALT_LENGTH + IV_LENGTH, combined.size
            )
            try {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(
                    Cipher.DECRYPT_MODE,
                    deriveKey(password, salt),
                    GCMParameterSpec(TAG_LENGTH_BITS, iv)
                )
                cipher.updateAAD(HEADER.toByteArray(StandardCharsets.UTF_8))
                val plainBytes = cipher.doFinal(cipherBytes)
                try {
                    return String(plainBytes, StandardCharsets.UTF_8)
                } finally {
                    plainBytes.fill(0)
                }
            } catch (e: GeneralSecurityException) {
                // Kata sandi salah dan berkas yang diubah tidak
                // dibedakan, dan detail teknis tidak ditampilkan.
                throw IllegalArgumentException(PESAN_GAGAL_DIBUKA)
            } catch (e: IllegalArgumentException) {
                // Mis. kata sandi kosong ditolak penurun kunci.
                throw IllegalArgumentException(PESAN_GAGAL_DIBUKA)
            } finally {
                salt.fill(0)
                iv.fill(0)
                cipherBytes.fill(0)
            }
        } finally {
            combined.fill(0)
        }
    }

    /**
     * Turunkan kunci AES-256 dari kata sandi dan [salt].
     * Salinan kata sandi dan byte kunci dibersihkan setelah dipakai;
     * kata sandi milik pemanggil tidak disentuh.
     */
    private fun deriveKey(password: CharArray, salt: ByteArray): SecretKeySpec {
        val passwordCopy = password.copyOf()
        val spec = PBEKeySpec(passwordCopy, salt, ITERATIONS, KEY_LENGTH_BITS)
        try {
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            val keyBytes = factory.generateSecret(spec).encoded
                ?: throw GeneralSecurityException("Kunci tidak dapat dibuat.")
            try {
                return SecretKeySpec(keyBytes, "AES")
            } finally {
                keyBytes.fill(0)
            }
        } finally {
            spec.clearPassword()
            passwordCopy.fill('\u0000')
        }
    }
}
