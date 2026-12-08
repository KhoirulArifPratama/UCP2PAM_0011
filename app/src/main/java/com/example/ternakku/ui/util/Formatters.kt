package com.example.ternakku.ui.util

import java.text.SimpleDateFormat
import java.util.Locale

private val localeIndonesia = Locale.forLanguageTag("id-ID")

/** 1500000 -> "Rp 1.500.000" */
fun Long.toRupiah(): String {
    val digits = toString()
    val grouped = digits.reversed().chunked(3).joinToString(".").reversed()
    return "Rp $grouped"
}

/** "2019-05-01" -> "01 Mei 2019" (menerima juga ISO datetime). */
fun String?.toTanggalTampil(): String {
    if (this.isNullOrBlank()) return "Tidak dicatat"

    val polaInput = listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd")
    val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    inputFormat.isLenient = false

    val tanggal = polaInput.firstNotNullOfOrNull { pola ->
        runCatching { SimpleDateFormat(pola, Locale.US).parse(this) }.getOrNull()
    } ?: return this

    return SimpleDateFormat("dd MMMM yyyy", localeIndonesia).format(tanggal)
}

/** Format input agar user selalu mengetik YYYY-MM-DD. */
fun String.toTanggalInput(): String {
    val digits = filter { it.isDigit() }.take(8)
    return buildString {
        append(digits.take(4))
        if (digits.length > 4) append("-").append(digits.substring(4, minOf(6, digits.length)))
        if (digits.length > 6) append("-").append(digits.substring(6, minOf(8, digits.length)))
    }
}
