package com.example.taxcalculator

import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

object UsdPlnRate {

    fun fetch(callback: (Double) -> Unit) {
        val request = Request.Builder()
            .url("https://api.nbp.pl/api/exchangerates/rates/A/USD/?format=json")
            .build()

        OkHttpClient().newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: java.io.IOException) {
                callback(4.0)
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                val json = JSONObject(response.body!!.string())
                val rate = json.getJSONArray("rates")
                    .getJSONObject(0)
                    .getDouble("mid")
                callback(rate)
            }
        })
    }
}
