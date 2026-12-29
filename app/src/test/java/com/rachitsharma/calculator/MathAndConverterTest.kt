package com.rachitsharma.calculator

import com.rachitsharma.calculator.engine.AngleUnit
import com.rachitsharma.calculator.engine.ConverterCategory
import com.rachitsharma.calculator.engine.EvalResult
import com.rachitsharma.calculator.engine.MathEngine
import com.rachitsharma.calculator.engine.NumberFormatStyle
import com.rachitsharma.calculator.engine.UnitConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MathAndConverterTest {

    private fun evalOk(expr: String, angle: AngleUnit = AngleUnit.DEG, fmt: NumberFormatStyle = NumberFormatStyle.NONE): String {
        val res = MathEngine.evaluate(expr, angle, fmt, 0)
        assertTrue("Expected success for '$expr', got $res", res is EvalResult.Success)
        return (res as EvalResult.Success).formatted
    }

    @Test
    fun basicArithmeticAndExactDecimals() {
        assertEquals("0.3", evalOk("0.1+0.2"))
        assertEquals("14", evalOk("2+3×4"))
        assertEquals("20", evalOk("(2+3)×4"))
        assertEquals("2.5", evalOk("5÷2"))
        assertEquals("-7", evalOk("3−10"))
        assertEquals("−7", evalOk("3−10", fmt = NumberFormatStyle.INTERNATIONAL))
    }

    @Test
    fun smartPercentage() {
        assertEquals("110", evalOk("100+10%"))
        assertEquals("150", evalOk("200−25%"))
        assertEquals("30", evalOk("200×15%"))
        assertEquals("0.5", evalOk("50%"))
    }

    @Test
    fun scientificAndInverseFunctions() {
        assertEquals("0.5", evalOk("sin(30)", AngleUnit.DEG))
        assertEquals("0", evalOk("cos(90)", AngleUnit.DEG))
        assertEquals("1", evalOk("tan(45)", AngleUnit.DEG))
        assertEquals("30", evalOk("sin⁻¹(0.5)", AngleUnit.DEG))
        assertEquals("60", evalOk("cos⁻¹(0.5)", AngleUnit.DEG))
        assertEquals("45", evalOk("tan⁻¹(1)", AngleUnit.DEG))
        assertEquals("1", evalOk("sin(π÷2)", AngleUnit.RAD))
        assertEquals("3", evalOk("log(1000)"))
        assertEquals("1000", evalOk("10^(3)"))
        assertEquals("12100", evalOk("110^2"))
        assertEquals("25", evalOk("5²"))
        assertEquals("120", evalOk("5!"))
        assertEquals("3", evalOk("√(9)"))
        assertEquals("6", evalOk("2(3)"))
        assertEquals("1.5", evalOk("3sin(30)", AngleUnit.DEG))
    }

    @Test
    fun errorsAndGrouping() {
        assertTrue(MathEngine.evaluate("5÷0") is EvalResult.Error)
        assertTrue(MathEngine.evaluate("√(−4)") is EvalResult.Error)
        assertTrue(MathEngine.evaluate("log(0)") is EvalResult.Error)
        assertTrue(MathEngine.evaluate("sin⁻¹(2)") is EvalResult.Error)
        assertEquals("1,234,567", evalOk("1234567", fmt = NumberFormatStyle.INTERNATIONAL))
        assertEquals("12,34,567", evalOk("1234567", fmt = NumberFormatStyle.INDIAN))
    }

    @Test
    fun unitConvertersAndNumberSystem() {
        assertEquals(100.0, UnitConverter.convert(ConverterCategory.LENGTH, 1.0, "m", "cm"), 1e-9)
        assertEquals(212.0, UnitConverter.convert(ConverterCategory.TEMPERATURE, 100.0, "c", "f"), 1e-9)
        assertEquals(273.15, UnitConverter.convert(ConverterCategory.TEMPERATURE, 0.0, "c", "k"), 1e-9)
        assertEquals(2.20462262, UnitConverter.convert(ConverterCategory.WEIGHT, 1.0, "kg", "lb"), 1e-5)

        val ns = UnitConverter.convertNumberSystem("255", 10)
        assertNotNull(ns)
        assertEquals("11111111", ns!!.bin)
        assertEquals("377", ns.oct)
        assertEquals("255", ns.dec)
        assertEquals("FF", ns.hex)

        assertNull(UnitConverter.convertNumberSystem("12", 2))
    }

    @Test
    fun updaterVersionComparison() {
        assertTrue(com.rachitsharma.calculator.data.AppUpdater.compareVersions("v1.0.1", "1.0.0") > 0)
        assertTrue(com.rachitsharma.calculator.data.AppUpdater.compareVersions("v1.1.0", "1.0.9") > 0)
        assertEquals(0, com.rachitsharma.calculator.data.AppUpdater.compareVersions("v1.0.0", "1.0.0"))
        assertTrue(com.rachitsharma.calculator.data.AppUpdater.compareVersions("v0.9.9", "1.0.0") < 0)
    }
}
