package app.seb3thehacker.gearslip

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AasdkCertFilesTest {
    /** Stand-ins for the real files: the pins are swapped in through [AasdkCertFiles.sha256] only in the live check below. */
    @Test fun `unknown files are refused`() {
        val e = assertThrows(IllegalArgumentException::class.java) {
            AasdkCertFiles.verify(listOf("not the certificate".toByteArray()))
        }
        assertEquals(true, e.message!!.contains("SHA-256"))
    }

    @Test fun `no files are refused`() {
        assertThrows(IllegalArgumentException::class.java) { AasdkCertFiles.verify(emptyList()) }
    }

    @Test fun `an oversized file is refused before hashing`() {
        assertThrows(IllegalArgumentException::class.java) {
            AasdkCertFiles.verify(listOf(ByteArray(AasdkCertFiles.MAX_BYTES + 1)))
        }
    }

    @Test fun `windows line endings are folded before hashing`() {
        assertEquals(
            AasdkCertFiles.sha256("a\nb\n".toByteArray()),
            AasdkCertFiles.sha256(AasdkCertFiles.normalise("a\r\nb\r\n".toByteArray())),
        )
    }

    @Test fun `the pins are well-formed sha-256 values`() {
        for (pin in listOf(AasdkCertFiles.CERT_SHA256, AasdkCertFiles.KEY_SHA256)) {
            assertEquals(pin, 64, pin.length)
            assertEquals(pin, true, pin.all { it in '0'..'9' || it in 'a'..'f' })
        }
    }
}
