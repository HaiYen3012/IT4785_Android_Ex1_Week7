package com.example.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var displayTextView: TextView
    private lateinit var historyTextView: TextView

    private var currentNumber = "0"
    private var firstOperand = 0.0
    private var operation: String? = null
    private var newNumber = true
    private var lastOperand = 0.0
    private var lastOperation: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        displayTextView = findViewById(R.id.display)
        historyTextView = findViewById(R.id.history)

        setupNumberButtons()
        setupFunctionButtons()
        setupOperatorButtons()

        updateDisplay()
    }

    private fun setupNumberButtons() {
        val numberButtons = listOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2",
            R.id.btn3 to "3", R.id.btn4 to "4", R.id.btn5 to "5",
            R.id.btn6 to "6", R.id.btn7 to "7", R.id.btn8 to "8",
            R.id.btn9 to "9"
        )

        numberButtons.forEach { (id, number) ->
            findViewById<Button>(id).setOnClickListener { onNumberClick(number) }
        }
    }

    private fun setupFunctionButtons() {
        findViewById<Button>(R.id.btnBS).setOnClickListener { onBackspaceClick() }
        findViewById<Button>(R.id.btnCE).setOnClickListener { onCEClick() }
        findViewById<Button>(R.id.btnC).setOnClickListener { onCClick() }
        findViewById<Button>(R.id.btnDot).setOnClickListener { onDecimalClick() }
        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { onPlusMinusClick() }
    }

    private fun setupOperatorButtons() {
        val operators = listOf(
            R.id.btnPlus to "+",
            R.id.btnMinus to "-",
            R.id.btnMultiply to "×",
            R.id.btnDivide to "/"
        )

        operators.forEach { (id, op) ->
            findViewById<Button>(id).setOnClickListener { onOperatorClick(op) }
        }

        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualsClick() }
    }

    private fun onNumberClick(number: String) {
        if (newNumber) {
            currentNumber = number
            newNumber = false
        } else {
            currentNumber = if (currentNumber == "0") number else currentNumber + number
        }
        updateDisplay()
    }

    private fun onDecimalClick() {
        if (newNumber) {
            currentNumber = "0."
            newNumber = false
        } else if (!currentNumber.contains(".")) {
            currentNumber += "."
        }
        updateDisplay()
    }

    private fun onPlusMinusClick() {
        if (currentNumber != "0") {
            currentNumber = if (currentNumber.startsWith("-")) {
                currentNumber.substring(1)
            } else {
                "-$currentNumber"
            }
        }
        updateDisplay()
    }

    private fun onBackspaceClick() {
        if (currentNumber.length > 1) {
            currentNumber = currentNumber.dropLast(1)
            if (currentNumber == "-") {
                currentNumber = "0"
            }
        } else {
            currentNumber = "0"
        }
        updateDisplay()
    }

    private fun onCEClick() {
        currentNumber = "0"
        newNumber = true
        updateDisplay()
    }

    private fun onCClick() {
        currentNumber = "0"
        firstOperand = 0.0
        operation = null
        newNumber = true
        lastOperand = 0.0
        lastOperation = null
        updateDisplay()
        updateHistory()
    }

    private fun onOperatorClick(op: String) {
        if (!newNumber) {
            calculateResult()
        }
        firstOperand = currentNumber.toDouble()
        operation = op
        newNumber = true
        updateHistory()
    }

    private fun onEqualsClick() {
        if (operation != null) {
            val secondOperand = currentNumber.toDouble()
            updateHistory(showEquals = true)
            calculateResult()
            lastOperation = operation
            lastOperand = secondOperand
            operation = null
        } else if (lastOperation != null) {
            firstOperand = currentNumber.toDouble()
            operation = lastOperation
            currentNumber = lastOperand.toString()
            updateHistory(showEquals = true)
            calculateResult()
        }
    }

    private fun calculateResult() {
        val secondOperand = currentNumber.toDouble()
        val result = when (operation) {
            "+" -> firstOperand + secondOperand
            "-" -> firstOperand - secondOperand
            "×" -> firstOperand * secondOperand
            "/" -> if (secondOperand != 0.0) firstOperand / secondOperand else Double.NaN
            else -> secondOperand
        }
        currentNumber = formatResult(result)
        firstOperand = result
        newNumber = true
        updateDisplay()
    }

    private fun formatResult(number: Double): String {
        return when {
            number.isNaN() || number.isInfinite() -> "Error"
            number % 1.0 == 0.0 -> number.toLong().toString()
            else -> number.toString()
        }
    }

    private fun updateDisplay() {
        displayTextView.text = currentNumber
    }

    private fun updateHistory(showEquals: Boolean = false) {
        val history = when {
            operation != null && !showEquals -> {
                "${formatResult(firstOperand)} $operation"
            }
            operation != null && showEquals -> {
                "${formatResult(firstOperand)} $operation $currentNumber ="
            }
            else -> ""
        }
        historyTextView.text = history
    }
}
