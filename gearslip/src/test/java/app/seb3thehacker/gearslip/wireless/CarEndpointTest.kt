package app.seb3thehacker.gearslip.wireless

import org.junit.Assert.*
import org.junit.Test

class CarEndpointTest {
    @Test fun `private ipv4 literals are a car's address`() {
        for (ip in listOf("192.168.43.1", "10.0.0.5", "172.16.1.1", "172.31.255.254")) assertTrue(ip, CarEndpoint.isCarAddress(ip))
    }

    @Test fun `public loopback link-local and malformed addresses are refused`() {
        val refused = listOf(
            "8.8.8.8", "127.0.0.1", "169.254.1.1", "0.0.0.0", "224.0.0.1", "255.255.255.255", "172.15.0.1", "172.32.0.1",
            "10", "10.0", "192.168.1", "192.168.1.1.1", "192.168.1.256", "192.168.1.-1", "192.168.1.01x", "",
            "010.1.1.1", "192.168.01.1", "192.168.1.00", "example.com", "::1", "fe80::1", " 192.168.1.1", "192.168.1.1 ", "1927.168.1.1", "192.168.1.1\n",
        )
        for (ip in refused) assertFalse("'$ip'", CarEndpoint.isCarAddress(ip))
    }

    @Test fun `ports are ordinary and never truncated`() {
        assertTrue(CarEndpoint.isCarPort(5277))
        assertTrue(CarEndpoint.isCarPort(1024))
        assertTrue(CarEndpoint.isCarPort(65535))
        for (port in listOf(0L, 1L, 80L, 1023L, 65536L, -1L, 0x1_0000_1435L)) assertFalse("$port", CarEndpoint.isCarPort(port))
    }

    @Test fun `subnet membership follows the prefix length`() {
        assertTrue(CarEndpoint.inSubnet("192.168.43.1", "192.168.43.77", 24))
        assertFalse(CarEndpoint.inSubnet("192.168.1.1", "192.168.43.77", 24))
        // The home network is not the car's just because both are 192.168.x.x.
        assertFalse(CarEndpoint.inSubnet("192.168.1.9", "192.168.2.9", 24))
        assertTrue(CarEndpoint.inSubnet("192.168.1.9", "192.168.2.9", 16))
        assertTrue(CarEndpoint.inSubnet("10.20.30.40", "10.99.99.99", 8))
        assertFalse(CarEndpoint.inSubnet("10.20.30.40", "11.20.30.40", 8))
        assertTrue(CarEndpoint.inSubnet("1.2.3.4", "200.1.1.1", 0))
        assertTrue(CarEndpoint.inSubnet("1.2.3.4", "1.2.3.4", 32))
        assertFalse(CarEndpoint.inSubnet("1.2.3.4", "1.2.3.5", 32))
        assertFalse(CarEndpoint.inSubnet("10", "10.0.0.1", 8))
        assertFalse(CarEndpoint.inSubnet("10.0.0.1", "10.0.0.1", 33))
    }

    @Test fun `ssid and passphrase lengths match what Android accepts`() {
        assertTrue(CarEndpoint.isSsid("Car"))
        assertTrue(CarEndpoint.isSsid("x".repeat(32)))
        assertFalse(CarEndpoint.isSsid(""))
        assertFalse(CarEndpoint.isSsid("x".repeat(33)))
        assertFalse(CarEndpoint.isSsid("é".repeat(17))) // 34 bytes
        assertTrue(CarEndpoint.isPassphrase("12345678"))
        assertTrue(CarEndpoint.isPassphrase("x".repeat(63)))
        assertFalse(CarEndpoint.isPassphrase(""))
        assertFalse(CarEndpoint.isPassphrase("1234567"))
        assertFalse(CarEndpoint.isPassphrase("x".repeat(64)))
    }

    @Test fun `hardware addresses`() {
        assertTrue(CarEndpoint.isMacAddress("AA:BB:CC:DD:EE:FF"))
        assertTrue(CarEndpoint.isMacAddress("aa:bb:cc:00:11:22"))
        for (bad in listOf("", "AA:BB:CC:DD:EE", "AA-BB-CC-DD-EE-FF", "GG:BB:CC:DD:EE:FF", "AA:BB:CC:DD:EE:FF:00")) assertFalse(bad, CarEndpoint.isMacAddress(bad))
    }

    @Test fun `the connecting device must be the chosen one`() {
        assertTrue(CarEndpoint.sameDevice("AA:BB:CC:DD:EE:FF", "aa:bb:cc:dd:ee:ff"))
        assertFalse(CarEndpoint.sameDevice("AA:BB:CC:DD:EE:FF", "AA:BB:CC:DD:EE:00"))
        assertFalse(CarEndpoint.sameDevice(null, "AA:BB:CC:DD:EE:FF"))
        assertFalse(CarEndpoint.sameDevice(null, null))
    }
}
