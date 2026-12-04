package com.example.crypto

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        val spinnerCrypto = findViewById<Spinner>(R.id.spinnerCrypto)
        val spinnerFiat = findViewById<Spinner>(R.id.spinnerFiat)
        val tvCurrentRate = findViewById<TextView>(R.id.tvCurrentRate)
        val btnRefresh = findViewById<Button>(R.id.btnRefresh)
        val etInterval = findViewById<EditText>(R.id.etInterval)
        val switchTimer = findViewById<SwitchCompat>(R.id.switchTimer)
        val listHistory = findViewById<ListView>(R.id.listHistory)

        val cryptos = listOf("BTC", "ETH", "LTC", "TON", "SOL")
        val fiats = listOf("USD", "EUR", "RUB", "JPY")

        spinnerCrypto.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, cryptos)
        spinnerFiat.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, fiats)

        val historyAdapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        listHistory.adapter = historyAdapter

        viewModel.currentRate.observe(this) { rateText ->
            tvCurrentRate.text = rateText
        }

        viewModel.history.observe(this) { list ->
            historyAdapter.clear()
            historyAdapter.addAll(list)
            historyAdapter.notifyDataSetChanged()
        }

        btnRefresh.setOnClickListener {
            val crypto = spinnerCrypto.selectedItem.toString()
            val fiat = spinnerFiat.selectedItem.toString()
            viewModel.fetchRate(crypto, fiat)
        }

        switchTimer.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                val interval = etInterval.text.toString().toLongOrNull() ?: 5L
                viewModel.startTimer(interval) {
                    spinnerCrypto.selectedItem.toString() to spinnerFiat.selectedItem.toString()
                }
            } else {
                viewModel.stopTimer()
            }
        }
    }
}