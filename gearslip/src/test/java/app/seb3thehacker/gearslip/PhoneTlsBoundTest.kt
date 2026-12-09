package app.seb3thehacker.gearslip

import javax.net.ssl.SSLException
import org.junit.Assert.*
import org.junit.Test

class PhoneTlsBoundTest {
    private fun tls(): PhoneTls {
        val identity = SelfSignedCert.generate(commonName = "Bound test")
        return PhoneTls(identity.keyStore, SelfSignedCert.PASSWORD)
    }

    @Test fun `handshake data beyond the limit ends the handshake`() {
        val tls = tls()
        assertThrows(SSLException::class.java) { tls.pumpHandshake(ByteArray(70_000)) }
    }
}
