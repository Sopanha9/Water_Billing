package com.example.thungterk

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.thungterk.databinding.ActivitySignInBinding

class SignInActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignInBinding
    private lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignInBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences(SignUpActivity.PREFS_NAME, Context.MODE_PRIVATE)

        binding.btnSignIn.setOnClickListener { handleSignIn() }
        binding.tvGoSignUp.setOnClickListener {
            startActivity(Intent(this, SignUpActivity::class.java))
            finish()
        }
    }

    private fun handleSignIn() {
        val identifier = binding.etUserOrEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()

        if (identifier.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_empty_fields, Toast.LENGTH_SHORT).show()
            return
        }

        val savedUsername = prefs.getString(SignUpActivity.KEY_USERNAME, null)
        val savedEmail = prefs.getString(SignUpActivity.KEY_EMAIL, null)
        val savedPassword = prefs.getString(SignUpActivity.KEY_PASSWORD, null)

        if (savedUsername.isNullOrEmpty() || savedPassword.isNullOrEmpty()) {
            Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show()
            return
        }

        val identifierMatches = identifier == savedUsername || identifier == savedEmail
        if (identifierMatches && password == savedPassword) {
            val intent = Intent(this, CalculatorActivity::class.java)
            intent.putExtra(CalculatorActivity.EXTRA_USERNAME, savedUsername)
            startActivity(intent)
            finish()
        } else {
            Toast.makeText(this, R.string.error_invalid_credentials, Toast.LENGTH_SHORT).show()
        }
    }
}
