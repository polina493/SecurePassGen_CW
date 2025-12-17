package com.example.securepassgen

object PasswordGenerator {
    private const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
    private const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val NUMBERS = "0123456789"
    private const val SYMBOLS = "!@#$%^&*()_+-=[]{}|;:,.<>?"

    fun generate(length: Int, includeUpper: Boolean, includeNumbers: Boolean, includeSymbols: Boolean): String {
        var charPool = LOWERCASE // Малі літери є завжди

        if (includeUpper) charPool += UPPERCASE
        if (includeNumbers) charPool += NUMBERS
        if (includeSymbols) charPool += SYMBOLS

        if (charPool.isEmpty()) return ""

        // Генерація
        return (1..length)
            .map { charPool.random() }
            .joinToString("")
    }
}