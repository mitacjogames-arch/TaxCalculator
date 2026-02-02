package com.example.taxcalculator

import android.content.Intent
import android.os.Bundle
import android.widget.*
import com.google.android.material.snackbar.Snackbar
import java.util.*

class MainActivity : BaseActivity() {

    private lateinit var spinnerMonth: Spinner
    private lateinit var editProfit: EditText
    private lateinit var editLoss: EditText
    private lateinit var listView: ListView

    private val transactions = mutableListOf<Double>()

    private val monthsPl = listOf(
        "Cały rok",
        "Styczeń", "Luty", "Marzec", "Kwiecień",
        "Maj", "Czerwiec", "Lipiec", "Sierpień",
        "Wrzesień", "Październik", "Listopad", "Grudzień"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        spinnerMonth = findViewById(R.id.spinnerMonth)
        editProfit = findViewById(R.id.editProfit)
        editLoss = findViewById(R.id.editLoss)
        listView = findViewById(R.id.listViewHistory)

        // 🔽 Spinner miesięcy
        spinnerMonth.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            monthsPl
        )

        spinnerMonth.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>, view: android.view.View?,
                    position: Int, id: Long
                ) {
                    loadCurrentView()
                }

                override fun onNothingSelected(parent: AdapterView<*>) {}
            }

        // ➕ DODAJ
        findViewById<Button>(R.id.buttonAdd).setOnClickListener {
            addTransaction()
        }

        // 📊 DASHBOARD
        findViewById<Button>(R.id.buttonDashboard).setOnClickListener {
            startActivity(
                Intent(this, DashboardActivity::class.java)
                    .putExtra("MONTH", selectedMonthKey())
            )
        }

        // 🧮 PODATEK
        findViewById<Button>(R.id.buttonCalculate).setOnClickListener {
            startActivity(
                Intent(this, StatsActivity::class.java)
                    .putExtra("MONTH", selectedMonthKey())
            )
        }

        loadCurrentView()
    }

    // ➕ Dodaj transakcję do aktualnego kontekstu
    private fun addTransaction() {
        val profit = editProfit.text.toString().toDoubleOrNull()
        val loss = editLoss.text.toString().toDoubleOrNull()
        if (profit == null && loss == null) return

        profit?.takeIf { it != 0.0 }?.let { transactions.add(it) }
        loss?.takeIf { it != 0.0 }?.let { transactions.add(-it) }

        editProfit.text.clear()
        editLoss.text.clear()

        saveCurrentView()
        refreshList()

        Snackbar.make(listView, "Dodano transakcję", Snackbar.LENGTH_SHORT).show()
    }

    // 🔄 Wczytaj dane dla wybranego miesiąca / roku
    private fun loadCurrentView() {
        transactions.clear()

        val key = selectedMonthKey()

        getSharedPreferences("tax_data", MODE_PRIVATE)
            .getString("ALL", "")
            ?.split(";")
            ?.forEach {
                val p = it.split("|")
                if (p.size == 2) {
                    val month = p[0]
                    val value = p[1].toDoubleOrNull()

                    if (value != null && (key == null || month == key)) {
                        transactions.add(value)
                    }
                }
            }

        refreshList()
    }

    // 💾 Zapis danych
    private fun saveCurrentView() {
        val prefs = getSharedPreferences("tax_data", MODE_PRIVATE)
        val key = selectedMonthKey()

        val existing = prefs.getString("ALL", "")
            ?.split(";")
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        val filtered = if (key == null) {
            existing
        } else {
            existing.filterNot { it.startsWith("$key|") }
        }

        val updated = if (key == null) {
            filtered
        } else {
            filtered + transactions.map { "$key|$it" }
        }

        prefs.edit()
            .putString("ALL", updated.joinToString(";"))
            .apply()
    }

    // 📃 Lista HISTORIA
    private fun refreshList() {
        listView.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            transactions.map { "%.2f USD".format(it) }
        )

        listView.setOnItemLongClickListener { _, _, position, _ ->
            val removed = transactions.removeAt(position)
            saveCurrentView()
            refreshList()

            Snackbar.make(listView, "Usunięto", Snackbar.LENGTH_LONG)
                .setAction("COFNIJ") {
                    transactions.add(position, removed)
                    saveCurrentView()
                    refreshList()
                }
                .show()

            true
        }
    }

    // 🔑 Mapowanie spinnera → klucz danych
    // null = CAŁY ROK
    private fun selectedMonthKey(): String? {
        val pos = spinnerMonth.selectedItemPosition
        if (pos == 0) return null

        val year = Calendar.getInstance().get(Calendar.YEAR)
        return String.format("%d-%02d", year, pos)
    }
}
