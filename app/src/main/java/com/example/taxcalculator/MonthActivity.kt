package com.example.taxcalculator

import android.os.Bundle
import android.widget.*
import com.google.android.material.snackbar.Snackbar

class MonthActivity : BaseActivity() {

    private lateinit var listView: ListView
    private lateinit var editProfit: EditText
    private lateinit var editLoss: EditText
    private lateinit var month: String

    private val transactions = mutableListOf<Double>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_month)

        month = intent.getStringExtra("MONTH") ?: return

        findViewById<TextView>(R.id.textMonth).text = month

        editProfit = findViewById(R.id.editProfit)
        editLoss = findViewById(R.id.editLoss)
        listView = findViewById(R.id.listView)

        findViewById<Button>(R.id.buttonAdd).setOnClickListener { addTransaction() }
        findViewById<Button>(R.id.buttonBack).setOnClickListener { finish() }

        loadData()
        refreshList()
    }

    private fun addTransaction() {
        val profit = editProfit.text.toString().toDoubleOrNull()
        val loss = editLoss.text.toString().toDoubleOrNull()
        if (profit == null && loss == null) return

        profit?.takeIf { it != 0.0 }?.let { transactions.add(it) }
        loss?.takeIf { it != 0.0 }?.let { transactions.add(-it) }

        editProfit.text.clear()
        editLoss.text.clear()

        saveData()
        refreshList()

        Snackbar.make(listView, "Dodano transakcję", Snackbar.LENGTH_SHORT).show()
    }

    private fun refreshList() {
        listView.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            transactions.map { "%.2f USD".format(it) }
        )

        listView.setOnItemLongClickListener { _, _, position, _ ->
            val removed = transactions.removeAt(position)
            saveData()
            refreshList()

            Snackbar.make(listView, "Usunięto", Snackbar.LENGTH_LONG)
                .setAction("COFNIJ") {
                    transactions.add(position, removed)
                    saveData()
                    refreshList()
                }
                .show()

            true
        }
    }

    private fun saveData() {
        val prefs = getSharedPreferences("tax_data", MODE_PRIVATE)

        val others = prefs.getString("ALL", "")
            ?.split(";")
            ?.filterNot { it.startsWith("$month|") }
            ?: emptyList()

        val updated = others + transactions.map { "$month|$it" }

        prefs.edit()
            .putString("ALL", updated.joinToString(";"))
            .apply()
    }

    private fun loadData() {
        transactions.clear()
        getSharedPreferences("tax_data", MODE_PRIVATE)
            .getString("ALL", "")
            ?.split(";")
            ?.forEach {
                val p = it.split("|")
                if (p.size == 2 && p[0] == month) {
                    p[1].toDoubleOrNull()?.let { v -> transactions.add(v) }
                }
            }
    }
}
