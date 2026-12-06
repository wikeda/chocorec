package dev.zebrafinch.chocorec.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvUtilTest {

    @Test
    fun nullAndEmpty() {
        assertEquals("", CsvUtil.escape(null))
        assertEquals("", CsvUtil.escape(""))
    }

    @Test
    fun normalValuesUnchanged() {
        assertEquals("ベンチプレス", CsvUtil.escape("ベンチプレス"))
        assertEquals("2024-05-01", CsvUtil.escape("2024-05-01"))
        assertEquals("  ベンチプレス", CsvUtil.escape("  ベンチプレス"))
    }

    @Test
    fun safeNegativeNumbersUnchanged() {
        assertEquals("-10", CsvUtil.escape("-10"))
        assertEquals("-12.5", CsvUtil.escape("-12.5"))
        assertEquals("-0.25", CsvUtil.escape("-0.25"))
    }

    @Test
    fun formulaTriggersEscaped() {
        assertEquals("'=1+1", CsvUtil.escape("=1+1"))
        assertEquals("'+1+1", CsvUtil.escape("+1+1"))
        assertEquals("'-1+1", CsvUtil.escape("-1+1"))
        assertEquals("'@SUM(1+1)", CsvUtil.escape("@SUM(1+1)"))
        assertEquals("'=cmd|'/C calc'!A0", CsvUtil.escape("=cmd|'/C calc'!A0"))
    }

    @Test
    fun triggersAfterWhitespaceEscaped() {
        assertEquals("'  =1+1", CsvUtil.escape("  =1+1"))
        assertEquals("'\t=1+1", CsvUtil.escape("\t=1+1"))
        assertEquals("' \t -cmd", CsvUtil.escape(" \t -cmd"))
        assertEquals("'  -10", CsvUtil.escape("  -10"))
        assertEquals("'\tベンチプレス", CsvUtil.escape("\tベンチプレス"))
        assertEquals("\"'\r=1+1\"", CsvUtil.escape("\r=1+1"))
    }

    @Test
    fun ambiguousNegativesEscaped() {
        assertEquals("'--10", CsvUtil.escape("--10"))
        assertEquals("'-10.", CsvUtil.escape("-10."))
        assertEquals("'-", CsvUtil.escape("-"))
        assertEquals("'+10", CsvUtil.escape("+10"))
    }

    @Test
    fun quotingStillApplies() {
        assertEquals("\"'=SUM(A1,A2)\"", CsvUtil.escape("=SUM(A1,A2)"))
        assertEquals("\"'=CONCAT(\"\"a\"\",\"\"b\"\")\"", CsvUtil.escape("=CONCAT(\"a\",\"b\")"))
        assertEquals("\"'=1+1\n=2+2\"", CsvUtil.escape("=1+1\n=2+2"))
        assertEquals("\"ベンチ,プレス\"", CsvUtil.escape("ベンチ,プレス"))
        assertEquals("\"\"\"=1+1\"", CsvUtil.escape("\"=1+1"))
    }
}
