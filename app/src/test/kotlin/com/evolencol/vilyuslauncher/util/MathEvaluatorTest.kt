package com.evolencol.vilyuslauncher.util

import com.evolencol.vilyuslauncher.data.LauncherRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MathEvaluatorTest {

    @Test
    fun evaluatesBasicExpressions() {
        assertEquals("14", MathEvaluator.evaluate("2+3*4"))
        assertEquals("20", MathEvaluator.evaluate("(2+3)*4"))
        assertEquals("2.5", MathEvaluator.evaluate("5÷2"))
        assertEquals("8", MathEvaluator.evaluate("2^3"))
        assertEquals("15", MathEvaluator.evaluate("3×5"))
    }

    @Test
    fun ignoresNonMathQueries() {
        assertNull(MathEvaluator.evaluate("WhatsApp"))
        assertNull(MathEvaluator.evaluate("42"))
        assertNull(MathEvaluator.evaluate("2++"))
    }

    @Test
    fun normalizesIconKeysCorrectly() {
        assertEquals("com.whatsapp", LauncherRepository.normalizeIconKey("com.whatsapp"))
        assertEquals("apple_music", LauncherRepository.normalizeIconKey("Apple Music!"))
    }
}
