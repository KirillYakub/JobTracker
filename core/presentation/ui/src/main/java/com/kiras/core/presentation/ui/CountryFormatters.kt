package com.kiras.core.presentation.ui

import java.util.IllformedLocaleException
import java.util.Locale

fun countryFlag(code: String): String {
    val upperCode = code.uppercase(Locale.ROOT)
    if (upperCode.length != 2 || !upperCode.all { it in 'A'..'Z' }) return ""
    return upperCode.map { 0x1F1E6 + (it - 'A') }
        .joinToString(separator = "") { String(Character.toChars(it)) }
}

fun countryName(code: String): String {
    return try {
        Locale.Builder().setRegion(code).build().getDisplayCountry(Locale.ENGLISH).ifBlank { code }
    } catch (e: IllformedLocaleException) {
        code
    }
}

fun countryUi(code: String): CountryUi {
    return CountryUi(
        code = code,
        flag = countryFlag(code),
        name = countryName(code)
    )
}

fun allCountryUis(): List<CountryUi> {
    return Locale.getISOCountries()
        .map(::countryUi)
        .sortedBy { it.name }
}
