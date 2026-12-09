package com.example.ternakku.util

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    private val rupiahFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }

    fun formatRupiah(amount: Long): String {
        return rupiahFormatter.format(amount).replace("Rp", "Rp ")
    }

    fun formatTanggal(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "Belum diisi"
        val clean = isoDate.take(10)
        val parts = clean.split("-")
        if (parts.size != 3) return clean
        val bulan = when (parts[1]) {
            "01" -> "Jan"
            "02" -> "Feb"
            "03" -> "Mar"
            "04" -> "Apr"
            "05" -> "Mei"
            "06" -> "Jun"
            "07" -> "Jul"
            "08" -> "Agu"
            "09" -> "Sep"
            "10" -> "Okt"
            "11" -> "Nov"
            "12" -> "Des"
            else -> parts[1]
        }
        return "${parts[2]} $bulan ${parts[0]}"
    }
}
