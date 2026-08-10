package com.neelam.calculator

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var sessionManager: SessionManager

    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView

    // Tokens already "committed": alternating numbers and operators, e.g. ["12", "+", "8"]
    private val tokens = mutableListOf<String>()

    // The number currently being typed (not yet committed to tokens).
    private var currentNumber = StringBuilder()

    // True right after "=" was pressed; typing a digit next should start fresh.
    private var justEvaluated = false

    // True if the last action produced an error (e.g. divide by zero).
    private var hasError = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionManager = SessionManager(this)

        // Guard: only reachable if logged in.
        if (!sessionManager.isLoggedIn) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)

        setupButtons()
        renderDisplay()
    }

    private fun setupButtons() {
        val digitIds = mapOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2", R.id.btn3 to "3",
            R.id.btn4 to "4", R.id.btn5 to "5", R.id.btn6 to "6", R.id.btn7 to "7",
            R.id.btn8 to "8", R.id.btn9 to "9"
        )
        for ((id, digit) in digitIds) {
            findViewById<TextView>(id).setOnClickListener { onDigit(digit) }
        }

        findViewById<TextView>(R.id.btnDot).setOnClickListener { onDecimal() }
        findViewById<TextView>(R.id.btnClear).setOnClickListener { onClear() }
        findViewById<TextView>(R.id.btnBackspace).setOnClickListener { onBackspace() }
        findViewById<TextView>(R.id.btnPercent).setOnClickListener { onPercent() }
        findViewById<TextView>(R.id.btnEquals).setOnClickListener { onEquals() }

        findViewById<TextView>(R.id.btnPlus).setOnClickListener { onOperator("+") }
        findViewById<TextView>(R.id.btnMinus).setOnClickListener { onOperator("−") }
        findViewById<TextView>(R.id.btnMultiply).setOnClickListener { onOperator("×") }
        findViewById<TextView>(R.id.btnDivide).setOnClickListener { onOperator("÷") }

        findViewById<ImageButton>(R.id.btnLogout).setOnClickListener { confirmLogout() }
    }

    // ---------------------------------------------------------------------
    // Input handling
    // ---------------------------------------------------------------------

    private fun onDigit(digit: String) {
        if (hasError) onClear()
        if (justEvaluated) {
            // Start a brand new calculation after pressing "="
            tokens.clear()
            currentNumber = StringBuilder()
            justEvaluated = false
        }
        // Avoid a string of leading zeros like "007"
        if (currentNumber.toString() == "0") {
            currentNumber = StringBuilder()
        }
        currentNumber.append(digit)
        renderDisplay()
    }

    private fun onDecimal() {
        if (hasError) onClear()
        if (justEvaluated) {
            tokens.clear()
            currentNumber = StringBuilder()
            justEvaluated = false
        }
        if (currentNumber.isEmpty()) {
            currentNumber.append("0")
        }
        if (!currentNumber.contains(".")) {
            currentNumber.append(".")
        }
        renderDisplay()
    }

    private fun onOperator(op: String) {
        if (hasError) return
        justEvaluated = false

        if (currentNumber.isNotEmpty()) {
            tokens.add(currentNumber.toString())
            currentNumber = StringBuilder()
        } else if (tokens.isNotEmpty() && isOperator(tokens.last())) {
            // Replace the previous operator if the user changes their mind,
            // e.g. "12 +" then taps "×" -> "12 ×"
            tokens[tokens.size - 1] = op
            renderDisplay()
            return
        } else if (tokens.isEmpty()) {
            // No number typed yet; ignore leading operator (except implicit 0 case not needed)
            return
        }

        tokens.add(op)
        renderDisplay()
    }

    private fun onPercent() {
        if (hasError) return
        if (currentNumber.isEmpty()) return
        val value = currentNumber.toString().toDoubleOrNull() ?: return
        currentNumber = StringBuilder(formatNumber(value / 100.0))
        renderDisplay()
    }

    private fun onBackspace() {
        if (hasError) {
            onClear()
            return
        }
        if (currentNumber.isNotEmpty()) {
            currentNumber.deleteCharAt(currentNumber.length - 1)
        } else if (tokens.isNotEmpty()) {
            val last = tokens.removeAt(tokens.size - 1)
            if (!isOperator(last)) {
                currentNumber = StringBuilder(last).also { it.deleteCharAt(it.length - 1) }
            }
        }
        renderDisplay()
    }

    private fun onClear() {
        tokens.clear()
        currentNumber = StringBuilder()
        justEvaluated = false
        hasError = false
        renderDisplay()
    }

    private fun onEquals() {
        if (hasError) return

        val expressionTokens = tokens.toMutableList()
        if (currentNumber.isNotEmpty()) {
            expressionTokens.add(currentNumber.toString())
        }

        if (expressionTokens.isEmpty()) return
        // Trailing operator with nothing after it -> just ignore the trailing operator.
        if (isOperator(expressionTokens.last())) {
            expressionTokens.removeAt(expressionTokens.size - 1)
        }
        if (expressionTokens.isEmpty()) return

        val fullExpressionText = expressionTokens.joinToString(" ")

        val result = evaluate(expressionTokens)
        if (result == null || result.isNaN() || result.isInfinite()) {
            tvExpression.text = fullExpressionText
            tvResult.text = "Error"
            hasError = true
            tokens.clear()
            currentNumber = StringBuilder()
            justEvaluated = true
            return
        }

        tvExpression.text = "$fullExpressionText ="
        tvResult.text = formatNumber(result)

        tokens.clear()
        currentNumber = StringBuilder(formatNumber(result))
        justEvaluated = true
    }

    // ---------------------------------------------------------------------
    // Evaluation with standard operator precedence (× ÷ before + −)
    // ---------------------------------------------------------------------

    private fun evaluate(rawTokens: List<String>): Double? {
        if (rawTokens.isEmpty()) return null

        // Pass 1: resolve × and ÷ left to right.
        val pass1 = mutableListOf<String>()
        var i = 0
        while (i < rawTokens.size) {
            val tok = rawTokens[i]
            if (tok == "×" || tok == "÷") {
                val left = pass1.removeAt(pass1.size - 1).toDoubleOrNull() ?: return null
                val rightTok = rawTokens.getOrNull(i + 1) ?: return null
                val right = rightTok.toDoubleOrNull() ?: return null
                val value = if (tok == "×") left * right else {
                    if (right == 0.0) return Double.NaN
                    left / right
                }
                pass1.add(formatForMath(value))
                i += 2
            } else {
                pass1.add(tok)
                i += 1
            }
        }

        // Pass 2: resolve + and − left to right.
        if (pass1.isEmpty()) return null
        var acc = pass1[0].toDoubleOrNull() ?: return null
        var j = 1
        while (j < pass1.size - 1) {
            val op = pass1[j]
            val right = pass1.getOrNull(j + 1)?.toDoubleOrNull() ?: return null
            acc = when (op) {
                "+" -> acc + right
                "−" -> acc - right
                else -> return null
            }
            j += 2
        }
        return acc
    }

    // Keep full precision between passes (not user-facing formatting).
    private fun formatForMath(value: Double): String = value.toString()

    // ---------------------------------------------------------------------
    // Display helpers
    // ---------------------------------------------------------------------

    private fun renderDisplay() {
        val expressionText = (tokens + if (currentNumber.isNotEmpty()) listOf(currentNumber.toString()) else emptyList())
            .joinToString(" ")
        tvExpression.text = expressionText

        tvResult.text = when {
            currentNumber.isNotEmpty() -> currentNumber.toString()
            tokens.isNotEmpty() && !isOperator(tokens.last()) -> tokens.last()
            tokens.isNotEmpty() -> ""
            else -> "0"
        }
    }

    private fun isOperator(token: String): Boolean =
        token == "+" || token == "−" || token == "×" || token == "÷"

    private fun formatNumber(value: Double): String {
        if (value == value.toLong().toDouble() && kotlin.math.abs(value) < 1e15) {
            return value.toLong().toString()
        }
        val df = DecimalFormat("0.##########")
        return df.format(value)
    }

    // ---------------------------------------------------------------------
    // Logout
    // ---------------------------------------------------------------------

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle(R.string.logout_confirm_title)
            .setMessage(R.string.logout_confirm_message)
            .setPositiveButton(R.string.action_yes) { _, _ ->
                sessionManager.logout()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .setNegativeButton(R.string.action_cancel, null)
            .show()
    }
}
