package app.seb3thehacker.gearslip.wireless

/**
 * Checks on what a car tells the phone during wireless start-up (its address, port and Wi-Fi
 * details). The car is not trusted: these values decide which network the phone joins and which
 * host and port it then connects to, so each is checked before it is used. Plain Kotlin, no
 * Android types, so the checks run in unit tests.
 */
object CarEndpoint {

    /** Lowest port taken: a car's projection port is never a privileged one. */
    const val MIN_PORT = 1024L
    const val MAX_PORT = 65535L

    /** The four bytes of a dotted IPv4 literal such as "192.168.43.1", or null for anything else (names, IPv6, short forms, leading zeros). */
    fun parseIpv4(text: String): IntArray? {
        val parts = text.split('.')
        if (parts.size != 4) return null
        val out = IntArray(4)
        for ((i, part) in parts.withIndex()) {
            if (part.isEmpty() || part.length > 3 || !part.all { it in '0'..'9' }) return null
            // "010" is 10 to some resolvers and 8 (octal) to others, so a leading zero is refused.
            if (part.length > 1 && part[0] == '0') return null
            val value = part.toInt()
            if (value > 255) return null
            out[i] = value
        }
        return out
    }

    /**
     * Whether [ip] may be a car's address: an IPv4 literal in the private ranges a car's own
     * network uses. Loopback, link-local, multicast, the unspecified address and public
     * addresses are refused, so a car cannot point the phone at the internet.
     */
    fun isCarAddress(ip: String): Boolean {
        val b = parseIpv4(ip) ?: return false
        return when {
            b[0] == 10 -> true
            b[0] == 172 && b[1] in 16..31 -> true
            b[0] == 192 && b[1] == 168 -> true
            else -> false
        }
    }

    /** A port a car may name. Taken as a [Long] so a varint too big for an Int is refused, not truncated. */
    fun isCarPort(port: Long): Boolean = port in MIN_PORT..MAX_PORT

    /** Whether [ip] and [network] share their first [prefixLength] bits. Both must be IPv4 literals. */
    fun inSubnet(ip: String, network: String, prefixLength: Int): Boolean {
        if (prefixLength !in 0..32) return false
        val a = parseIpv4(ip) ?: return false
        val n = parseIpv4(network) ?: return false
        val mask = if (prefixLength == 0) 0L else (0xFFFFFFFFL shl (32 - prefixLength)) and 0xFFFFFFFFL
        return (pack(a) and mask) == (pack(n) and mask)
    }

    private fun pack(b: IntArray): Long =
        (b[0].toLong() shl 24) or (b[1].toLong() shl 16) or (b[2].toLong() shl 8) or b[3].toLong()

    /** An SSID is 1 to 32 bytes. */
    fun isSsid(ssid: String): Boolean = ssid.isNotEmpty() && ssid.toByteArray(Charsets.UTF_8).size <= 32

    /** WPA2 takes 8 to 63 characters; empty means an open network, which the car's own network never is. */
    fun isPassphrase(password: String): Boolean = password.length in 8..63

    /** A Bluetooth or Wi-Fi hardware address such as "AA:BB:CC:DD:EE:FF". */
    fun isMacAddress(text: String): Boolean =
        text.length == 17 && text.withIndex().all { (i, c) ->
            if (i % 3 == 2) c == ':' else c in '0'..'9' || c in 'a'..'f' || c in 'A'..'F'
        }

    /** Whether two Bluetooth addresses are the same device. A missing one never matches. */
    fun sameDevice(a: String?, b: String?): Boolean = a != null && b != null && a.equals(b, ignoreCase = true)
}
