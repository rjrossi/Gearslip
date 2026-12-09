package app.seb3thehacker.gearslip

import java.security.MessageDigest

/**
 * Checks the two files of the aasdk head unit certificate (`headunit.crt`, `headunit.key`) that
 * the user picks from their own storage. The app never fetches them: it only accepts files whose
 * SHA-256 matches the values pinned here, so a swapped or tampered file is refused.
 *
 * The hashes are of the files as published in opencardev/aasdk `cert/`, with Windows line
 * endings folded to Unix ones first (a git checkout on Windows may add them).
 */
object AasdkCertFiles {
    const val CERT_SHA256 = "85b5043a09b1ba9464f745e6917bdbaa2bc582fe48cb727a7787c1a832a773e4"
    const val KEY_SHA256 = "9e837a172a1eef5b05cda9df9d086753639648a17f76c2c939bcbd094aa972f2"

    /** Real files are about 1 to 2 KB; anything larger is not one of them. */
    const val MAX_BYTES = 16 * 1024

    class Files(val certificatePem: String, val privateKeyPem: String)

    /** Finds the certificate and the key among [files], by hash. Throws a readable message if either is missing or wrong. */
    fun verify(files: List<ByteArray>): Files {
        require(files.isNotEmpty()) { "no files were selected" }
        var cert: String? = null
        var key: String? = null
        for (bytes in files) {
            require(bytes.size <= MAX_BYTES) { "a selected file is too large to be the aasdk certificate or key" }
            when (sha256(normalise(bytes))) {
                CERT_SHA256 -> cert = String(normalise(bytes), Charsets.UTF_8)
                KEY_SHA256 -> key = String(normalise(bytes), Charsets.UTF_8)
                else -> throw IllegalArgumentException(
                    "a selected file is not the aasdk certificate or key (its SHA-256 does not match)",
                )
            }
        }
        return Files(
            cert ?: throw IllegalArgumentException("headunit.crt is missing: select both headunit.crt and headunit.key"),
            key ?: throw IllegalArgumentException("headunit.key is missing: select both headunit.crt and headunit.key"),
        )
    }

    internal fun normalise(bytes: ByteArray): ByteArray {
        val out = java.io.ByteArrayOutputStream(bytes.size)
        for (i in bytes.indices) {
            if (bytes[i] == '\r'.code.toByte() && i + 1 < bytes.size && bytes[i + 1] == '\n'.code.toByte()) continue
            out.write(bytes[i].toInt())
        }
        return out.toByteArray()
    }

    internal fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }
}
