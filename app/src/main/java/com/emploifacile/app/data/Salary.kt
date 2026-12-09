package com.emploifacile.app.data

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Transforme le texte de salaire d'une offre (ex : « Mensuel de 1800.00 Euros sur 12 mois »)
 * en salaire MENSUEL NET estimé, puis BRUT.
 *
 * Estimation : net ≈ brut × 0,78 (environ 22 % de cotisations salariales pour un
 * salarié non-cadre du privé). Le net affiché est avant impôt sur le revenu.
 */
data class Salary(
    val netMin: Int,
    val netMax: Int,
    val grossMin: Int,
    val grossMax: Int,
    /** Vrai si le salaire d'origine était horaire (converti sur 35 h/semaine). */
    val fromHourly: Boolean,
    /** Vrai si l'offre indiquait déjà un montant net. */
    val netGiven: Boolean,
) {
    val netText: String get() = "≈ ${range(netMin, netMax)} net / mois"
    val grossText: String get() = "${range(grossMin, grossMax)} brut / mois"
    val shortNet: String get() = "≈ ${range(netMin, netMax)} net/mois"

    companion object {
        const val NET_RATIO = 0.78
        private const val HOURS_PER_MONTH = 151.67 // 35 h × 52 semaines / 12

        private val fmt = NumberFormat.getIntegerInstance(Locale.FRANCE)
        private fun euros(v: Int) = fmt.format(v).replace(' ', ' ').replace(' ', ' ') + " €"
        private fun range(a: Int, b: Int) = if (a == b) euros(a) else "${euros(a)} à ${euros(b)}"

        fun parse(raw: String): Salary? {
            if (raw.isBlank()) return null
            val text = raw.lowercase(Locale.FRANCE)
                // « sur 12 mois » ne doit pas être lu comme un montant
                .replace(Regex("sur\\s*\\d+([.,]\\d+)?\\s*mois"), " ")
                // « 35 k€ » → 35000
                .replace(Regex("(\\d+)\\s*k\\s*€"), "$1000 €")

            val amounts = Regex("\\d[\\d\\s\\u00A0\\u202F]*(?:[.,]\\d{1,2})?")
                .findAll(text)
                .mapNotNull { m ->
                    m.value.replace(Regex("[\\s\\u00A0\\u202F]"), "").replace(',', '.').toDoubleOrNull()
                }
                .filter { it >= 1.0 }
                .toList()
            if (amounts.isEmpty()) return null

            val min = amounts.min()
            val max = amounts.max()
            val period = when {
                listOf("horaire", "heure", "/h", "par h").any { it in text } -> Period.HOUR
                listOf("annuel", "par an", "/an", "an brut", "an net", "année").any { it in text } -> Period.YEAR
                listOf("mensuel", "mois").any { it in text } -> Period.MONTH
                max < 100 -> Period.HOUR
                max < 12_000 -> Period.MONTH
                else -> Period.YEAR
            }
            fun toMonthly(v: Double) = when (period) {
                Period.HOUR -> v * HOURS_PER_MONTH
                Period.MONTH -> v
                Period.YEAR -> v / 12
            }

            val netGiven = Regex("\\bnet").containsMatchIn(text)
            val mMin = toMonthly(min)
            val mMax = toMonthly(max)
            // Montants farfelus (ex : un numéro mal lu) : on n'affiche pas d'estimation.
            if (mMax < 300 || mMax > 50_000) return null

            return if (netGiven) Salary(
                netMin = mMin.roundToInt(), netMax = mMax.roundToInt(),
                grossMin = (mMin / NET_RATIO).roundToInt(), grossMax = (mMax / NET_RATIO).roundToInt(),
                fromHourly = period == Period.HOUR, netGiven = true,
            ) else Salary(
                netMin = (mMin * NET_RATIO).roundToInt(), netMax = (mMax * NET_RATIO).roundToInt(),
                grossMin = mMin.roundToInt(), grossMax = mMax.roundToInt(),
                fromHourly = period == Period.HOUR, netGiven = false,
            )
        }
    }

    private enum class Period { HOUR, MONTH, YEAR }
}
