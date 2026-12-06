package y2026.d05

import kotlin.test.assertEquals
import org.junit.jupiter.api.Test

class OperationTest {
    @Test
    fun `append replaces zero and appends to a nonzero display`() {
        val button = Operation.Append(3)
        assertEquals(3, button.apply(0))
        assertEquals(33, button.apply(3))
    }

    @Test
    fun `multiply leaves zero unchanged and multiplies a nonzero display`() {
        val button = Operation.Multiply(11)
        assertEquals(0, button.apply(0))
        assertEquals(1353, button.apply(123))
    }

    @Test
    fun `divide rounds down`() {
        val button = Operation.Divide(7)
        assertEquals(16, button.apply(118))
        assertEquals(2, button.apply(16))
    }

    @Test
    fun `replace changes every matching digit including a lone zero`() {
        assertEquals(808, Operation.Replace('1', '8').apply(101))
        assertEquals(8, Operation.Replace('0', '8').apply(0))
    }

    @Test
    fun `oct displays the octal digits of the current value`() {
        assertEquals(173, Operation.Oct.apply(123))
        assertEquals(255, Operation.Oct.apply(173))
    }

    @Test
    fun `backspace removes the last digit and leaves zero unchanged`() {
        assertEquals(2, Operation.Bksp.apply(26))
        assertEquals(0, Operation.Bksp.apply(2))
        assertEquals(0, Operation.Bksp.apply(0))
    }
}
