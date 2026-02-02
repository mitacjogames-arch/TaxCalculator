package com.example.taxcalculator

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import java.text.SimpleDateFormat

class TransactionAdapter(
    context: Context,
    private val items: List<Pair<Long, Double>>,
    private val formatter: SimpleDateFormat
) : ArrayAdapter<Pair<Long, Double>>(context, 0, items) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: View.inflate(context, R.layout.item_transaction, null)
        val text = view.findViewById<TextView>(R.id.textValue)

        val (time, value) = items[position]
        val date = formatter.format(time)

        text.text = "$date  •  ${"%.2f".format(value)} USD"
        text.setTextColor(
            if (value >= 0) context.getColor(R.color.blue_primary)
            else context.getColor(R.color.red_loss)
        )
        return view
    }
}
