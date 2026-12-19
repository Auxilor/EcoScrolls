package wiki.ecohub.ecoscrolls

import wiki.ecohub.ecoscrolls.inscription.model.UNLIMITED
import wiki.ecohub.ecoscrolls.inscription.model.addedBonus
import wiki.ecohub.ecoscrolls.inscription.model.baseLimit
import wiki.ecohub.ecoscrolls.inscription.model.exceedsLimit
import wiki.ecohub.ecoscrolls.inscription.model.freeLimit
import wiki.ecohub.ecoscrolls.inscription.model.totalLimit
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ScrollLimitsTest {
    @Test
    fun `stored limit wins`() {
        assertEquals(7, baseLimit(stored = 7, targetLimits = listOf(2), global = 1))
    }

    @Test
    fun `lowest of targets and global`() {
        assertEquals(2, baseLimit(stored = null, targetLimits = listOf(4, 2), global = 3))
        assertEquals(3, baseLimit(stored = null, targetLimits = listOf(4, 5), global = 3))
    }

    @Test
    fun `no limits is unlimited`() {
        assertEquals(UNLIMITED, baseLimit(stored = null, targetLimits = emptyList(), global = UNLIMITED))
    }

    @Test
    fun `total adds the bonus`() {
        assertEquals(5, totalLimit(base = 3, bonus = 2))
        assertEquals(0, totalLimit(base = 3, bonus = -9))
        assertEquals(UNLIMITED, totalLimit(base = UNLIMITED, bonus = -9))
        assertEquals(UNLIMITED, totalLimit(base = UNLIMITED - 1, bonus = 9))
    }

    @Test
    fun `free never below zero`() {
        assertEquals(2, freeLimit(limit = 5, used = 3))
        assertEquals(0, freeLimit(limit = 2, used = 3))
    }

    @Test
    fun `exceeds when over the limit`() {
        assertTrue(exceedsLimit(addedCost = 1, limit = 3, used = 3))
        assertFalse(exceedsLimit(addedCost = 1, limit = 3, used = 2))
    }

    @Test
    fun `free costs never exceed`() {
        assertFalse(exceedsLimit(addedCost = 0, limit = 0, used = 5))
        assertFalse(exceedsLimit(addedCost = 4, limit = UNLIMITED, used = UNLIMITED - 1))
    }

    @Test
    fun `bonus adds the amount`() {
        assertEquals(3, addedBonus(current = 1, amount = 2.0, base = 5))
        assertEquals(-1, addedBonus(current = 1, amount = -2.7, base = 5))
    }

    @Test
    fun `bonus keeps total above zero`() {
        assertEquals(-5, addedBonus(current = 0, amount = -100.0, base = 5))
    }

    @Test
    fun `bonus clamps huge amounts`() {
        assertEquals(UNLIMITED, addedBonus(current = 10, amount = 1e300, base = 5))
    }
}
