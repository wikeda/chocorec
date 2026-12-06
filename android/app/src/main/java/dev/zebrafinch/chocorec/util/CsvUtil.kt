package dev.zebrafinch.chocorec.util

object CsvUtil {
    private val FORMULA_TRIGGERS = setOf('=', '+', '-', '@')
    private val SAFE_NEGATIVE_NUMBER_REGEX = Regex("""^-[0-9]+(\.[0-9]+)?$""")

    fun escape(value: String?): String {
        if (value == null) return ""

        val sanitized = if (needsFormulaEscape(value)) {
            "'$value"
        } else {
            value
        }

        val needsQuote = sanitized.contains(',') ||
            sanitized.contains('"') ||
            sanitized.contains('\n') ||
            sanitized.contains('\r')

        return if (needsQuote) {
            "\"${sanitized.replace("\"", "\"\"")}\""
        } else {
            sanitized
        }
    }

    private fun needsFormulaEscape(value: String): Boolean {
        if (value.isEmpty()) return false
        if (SAFE_NEGATIVE_NUMBER_REGEX.matches(value)) return false

        // OWASP対策: タブ・CRで始まる値も数式インジェクションの起点になり得るためエスケープする
        if (value[0] == '\t' || value[0] == '\r') return true

        val trimmed = value.trimStart()
        return trimmed.isNotEmpty() && trimmed[0] in FORMULA_TRIGGERS
    }
}
