package com.neelam.calculator

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var tvError: TextView
    private lateinit var btnLogin: TextView
    private lateinit var btnTogglePassword: ImageButton

    private var passwordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)

        // If already logged in, skip straight to the calculator.
        if (sessionManager.isLoggedIn) {
            goToCalculator()
            return
        }

        setContentView(R.layout.activity_login)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        tvError = findViewById(R.id.tvError)
        btnLogin = findViewById(R.id.btnLogin)
        btnTogglePassword = findViewById(R.id.btnTogglePassword)

        btnTogglePassword.setOnClickListener { togglePasswordVisibility() }
        btnLogin.setOnClickListener { attemptLogin() }
    }

    private fun togglePasswordVisibility() {
        passwordVisible = !passwordVisible
        val cursorPos = etPassword.selectionStart
        if (passwordVisible) {
            etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            btnTogglePassword.setImageResource(R.drawable.ic_eye_on)
        } else {
            etPassword.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            btnTogglePassword.setImageResource(R.drawable.ic_eye_off)
        }
        etPassword.setSelection(cursorPos.coerceIn(0, etPassword.text.length))
    }

    private fun attemptLogin() {
        val id = etUsername.text.toString().trim()
        val password = etPassword.text.toString()

        if (id.isEmpty() || password.isEmpty()) {
            showError(getString(R.string.error_empty_fields))
            return
        }

        // Exact-match check against the fixed credentials only.
        if (id == SessionManager.VALID_USER_ID && password == SessionManager.VALID_PASSWORD) {
            hideError()
            sessionManager.isLoggedIn = true
            goToCalculator()
        } else {
            showError(getString(R.string.error_invalid_credentials))
        }
    }

    private fun showError(message: String) {
        tvError.text = message
        tvError.visibility = View.VISIBLE
    }

    private fun hideError() {
        tvError.visibility = View.GONE
    }

    private fun goToCalculator() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
