package com.example.thungterk

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.thungterk.databinding.ActivityCalculatorBinding
import java.text.NumberFormat
import java.util.Locale

class CalculatorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCalculatorBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCalculatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val username = intent.getStringExtra(EXTRA_USERNAME) ?: getString(R.string.welcome_label)
        binding.tvWelcome.text = getString(R.string.welcome_label) + ", " + username
        binding.tvCustomerName.text = username

        binding.btnCalculate.setOnClickListener { calculate() }
    }

    private fun calculate() {
        val oldStr = binding.etOldMeter.text?.toString()?.trim().orEmpty()
        val newStr = binding.etNewMeter.text?.toString()?.trim().orEmpty()

        if (oldStr.isEmpty() || newStr.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return
        }

        val oldReading = oldStr.toDoubleOrNull()
        val newReading = newStr.toDoubleOrNull()
        if (oldReading == null || newReading == null) {
            Toast.makeText(this, R.string.error_invalid_number, Toast.LENGTH_SHORT).show()
            return
        }
        if (newReading < oldReading) {
            Toast.makeText(this, R.string.error_meter_reading, Toast.LENGTH_SHORT).show()
            return
        }

        val totalKw = newReading - oldReading
        val totalPrice = computeTieredPrice(totalKw)

        binding.tvTotalKw.text = formatNumber(totalKw) + " kW"
        binding.tvTotalPrice.text = formatNumber(totalPrice) + " ៛"
    }

    private fun computeTieredPrice(kw: Double): Double {
        // Flat-rate-by-tier: the total kW determines the single rate applied to the whole amount.
        val rate = when {
            kw <= 50.0 -> 610.0
            kw <= 80.0 -> 750.0
            kw <= 150.0 -> 850.0
            else -> 950.0
        }
        return kw * rate
    }

    private fun formatNumber(value: Double): String {
        val nf = NumberFormat.getNumberInstance(Locale("km", "KH"))
        nf.maximumFractionDigits = if (value % 1.0 == 0.0) 0 else 2
        nf.minimumFractionDigits = 0
        return nf.format(value)
    }

    companion object {
        const val EXTRA_USERNAME = "extra_username"
    }
}
