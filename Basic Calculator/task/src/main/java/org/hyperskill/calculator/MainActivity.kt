package org.hyperskill.calculator

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import java.math.BigDecimal

class MainActivity : AppCompatActivity() {

    private lateinit var displayEditText: EditText

    private var firstTerm: BigDecimal? = null
    private var secondTerm: BigDecimal? = null
    private var currentOperation: String? = null
    private var isTypingNewNumber = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        displayEditText = findViewById(R.id.displayEditText)
        displayEditText.inputType = 0

        val buttons = listOf(
            R.id.button0, R.id.button1, R.id.button2, R.id.button3, R.id.button4,
            R.id.button5, R.id.button6, R.id.button7, R.id.button8, R.id.button9, R.id.dotButton
        )

        buttons.forEach { buttonId ->
            findViewById<Button>(buttonId).setOnClickListener { view ->
                onNumberButtonClick(view as Button)
            }
        }

        val opButtons = listOf(
            R.id.addButton, R.id.subtractButton, R.id.multiplyButton, R.id.divideButton
        )
        opButtons.forEach { buttonId ->
            findViewById<Button>(buttonId).setOnClickListener { view ->
                onOperatorButtonClick(view as Button)
            }
        }

        findViewById<Button>(R.id.equalButton).setOnClickListener {
            onEqualsClick()
        }

        findViewById<Button>(R.id.clearButton).setOnClickListener {
            onClearClick()
        }
    }

    private fun onNumberButtonClick(button: Button) {
        val buttonText = button.text.toString()
        val currentText = displayEditText.text.toString()

        if (isTypingNewNumber) {
            displayEditText.text.clear()
            isTypingNewNumber = false
        }

        if (currentText == "0" && buttonText != ".") {
            displayEditText.setText(buttonText)
        } else if (currentText == "-0" && buttonText != ".") {
            displayEditText.setText("-" + buttonText)
        } else if (buttonText == "." && currentText.contains(".")) {
            // Do nothing if dot is already present
        } else if (buttonText == "." && (currentText.isEmpty() || currentText == "-")) {
            displayEditText.append("0.")
        } else {
            displayEditText.append(buttonText)
        }
    }

    private fun onOperatorButtonClick(button: Button) {
        val operator = button.text.toString()
        val currentText = displayEditText.text.toString()

        // Handle unary minus for the first term
        if (operator == "-" && firstTerm == null && currentText.isEmpty()) {
            displayEditText.setText("-")
            isTypingNewNumber = false
            return
        }

        // Handle unary minus for the second term
        if (currentOperation != null && operator == "-") {
            if (currentText.isEmpty()) {
                displayEditText.append("-")
            }
            return
        }

        // This is the key logic for chained operations
        if (firstTerm != null && currentOperation != null) {
            if (currentText.isNotEmpty() && currentText != "-") {
                val secondTermValue = BigDecimal(currentText)
                val result = performCalculation(firstTerm!!, secondTermValue, currentOperation!!)
                firstTerm = result
                displayEditText.hint = formatResult(result)
            }
        } else {
            val termString = if (currentText.isEmpty() || currentText == "-") {
                displayEditText.hint.toString()
            } else {
                currentText
            }

            if (termString.isNotEmpty() && termString != "-") {
                firstTerm = BigDecimal(termString)
                displayEditText.hint = formatResult(firstTerm)
            }
        }
        currentOperation = operator
        displayEditText.text.clear()
        isTypingNewNumber = true
        secondTerm = null
    }

    private fun onEqualsClick() {
        val currentText = displayEditText.text.toString()
        val secondTermValue: BigDecimal

        if (firstTerm == null || currentOperation == null) {
            return
        }

        if (currentText.isNotEmpty() && currentText != "-") {
            secondTermValue = BigDecimal(currentText)
            secondTerm = secondTermValue
        } else if (secondTerm != null) {
            secondTermValue = secondTerm!!
        } else {
            secondTermValue = firstTerm!!
            secondTerm = secondTermValue
        }

        val result = performCalculation(firstTerm!!, secondTermValue, currentOperation!!)

        displayEditText.text.clear()
        displayEditText.hint = formatResult(result)

        firstTerm = result
        isTypingNewNumber = true
        currentOperation = null
    }

    private fun onClearClick() {
        displayEditText.text.clear()
        displayEditText.hint = "0"
        firstTerm = null
        secondTerm = null
        currentOperation = null
        isTypingNewNumber = false
    }

    private fun performCalculation(term1: BigDecimal, term2: BigDecimal, operator: String): BigDecimal? {
        return when (operator) {
            "+" -> term1.add(term2)
            "-" -> term1.subtract(term2)
            "*" -> term1.multiply(term2)
            "/" -> {
                if (term2 == BigDecimal.ZERO) {
                    null
                } else {
                    term1.divide(term2, 10, BigDecimal.ROUND_HALF_UP)
                }
            }
            else -> null
        }
    }

    private fun formatResult(result: BigDecimal?): String {
        return if (result != null) {
            result.stripTrailingZeros().toPlainString()
        } else {
            "Error"
        }
    }
}