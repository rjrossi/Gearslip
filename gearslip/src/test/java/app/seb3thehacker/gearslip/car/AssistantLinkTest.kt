package app.seb3thehacker.gearslip.car

import org.junit.Assert.*
import org.junit.Test

class AssistantLinkTest {
    @Test fun `the first command is always taken`() {
        assertTrue(AssistantLink.spaced(0L, 5L))
    }

    @Test fun `commands closer than the gap are refused`() {
        assertFalse(AssistantLink.spaced(1_000L, 1_000L + AssistantLink.MIN_GAP_MS - 1))
        assertTrue(AssistantLink.spaced(1_000L, 1_000L + AssistantLink.MIN_GAP_MS))
    }
}
