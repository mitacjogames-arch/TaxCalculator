package com.example.taxcalculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog

class DashboardActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val textSummary = findViewById<TextView>(R.id.textSummary)
        val buttonBack = findViewById<Button>(R.id.buttonBack)
        val buttonReset = findViewById<Button>(R.id.buttonReset)

        buttonBack.setOnClickListener { finish() }

        val selectedMonth = intent.getStringExtra("MONTH") // null = cały rok

        val all = getSharedPreferences("tax_data", MODE_PRIVATE)
            .getString("ALL", "")
            ?.split(";")
            ?.mapNotNull {
                val p = it.split("|")
                if (p.size == 2)
                    p[0] to p[1].toDoubleOrNull()
                else null
            }
            ?.filter { it.second != null }
            ?.map { it.first to it.second!! }
            ?: emptyList()

        val filtered = if (selectedMonth == null) {
            all
        } else {
            all.filter { it.first == selectedMonth }
        }

        if (filtered.isEmpty()) {
            textSummary.text = "Brak transakcji"
        } else {
            val profit = filtered.filter { it.second > 0 }.sumOf { it.second }
            val loss = filtered.filter { it.second < 0 }.sumOf { it.second }
            val realized = profit + loss

            textSummary.text = """
                ${selectedMonth ?: "CAŁY ROK"}

                Transakcje: ${filtered.size}

                Profit: ${"%.2f".format(profit)} USD
                Loss: ${"%.2f".format(-loss)} USD

                ZREALIZOWANY WYNIK:
                ${"%.2f".format(realized)} USD
            """.trimIndent()
        }

        // 🔥 NOWY ROK
        buttonReset.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Nowy rok")
                .setMessage("Wszystkie dane zostaną usunięte.")
                .setNegativeButton("ANULUJ", null)
                .setPositiveButton("USUŃ") { _, _ ->
                    getSharedPreferences("tax_data", MODE_PRIVATE)
                        .edit().clear().apply()
                    finish()
                }
                .show()
        }
    }
}
