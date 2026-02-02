package com.example.taxcalculator

import android.os.Bundle
import android.text.SpannableString
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class StatsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stats)

        val textStats = findViewById<TextView>(R.id.textStats)
        val textStatus = findViewById<TextView>(R.id.textStatus)
        val textWarning = findViewById<TextView>(R.id.textWarning)
        val buttonBack = findViewById<Button>(R.id.buttonBack)

        buttonBack.setOnClickListener { finish() }

        val list = getSharedPreferences("tax_data", MODE_PRIVATE)
            .getString("ALL", "")
            ?.split(";")
            ?.mapNotNull {
                it.split("|").getOrNull(1)?.toDoubleOrNull()
            } ?: emptyList()

        if (list.isEmpty()) {
            textStats.text = "Brak transakcji"
            return
        }

        val realizedUsd = list.sum()
        val dateFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

        UsdPlnRate.fetch { rate ->
            runOnUiThread {
                val pln = realizedUsd * rate
                val tax = pln * 0.19

                textStatus.text = "🟢 LIVE • ${dateFmt.format(Date())}"
                textStats.text = """
                    Realized USD: ${"%.2f".format(realizedUsd)} USD
                    Kurs USD → PLN: ${"%.4f".format(rate)}

                    Realized PLN: ${"%.2f".format(pln)} PLN
                    Podatek 19%: ${"%.2f".format(tax)} PLN
                """.trimIndent()

                textWarning.text =
                    "⚠️ Podatek liczony wg stawki 19%. " +
                            "Aplikacja nie uwzględnia ulg ani strat z lat ubiegłych."
            }
        }
    }
}
