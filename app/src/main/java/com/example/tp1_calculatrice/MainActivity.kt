package com.example.tp1_calculatrice

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

private lateinit var viewModel: CalculatorViewModel

class MainActivity : AppCompatActivity() {
    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this).get(CalculatorViewModel::class.java)

        val screen = findViewById<TextView>(R.id.tvScreen)

        viewModel.display.observe(this) { value ->
            screen.text = value
        }

        // les boutons chiffres
        val digits = listOf(
            R.id.btn0 to "0",
            R.id.btn1 to "1",
            R.id.btn2 to "2",
            R.id.btn3 to "3",
            R.id.btn4 to "4",
            R.id.btn5 to "5",
            R.id.btn6 to "6",
            R.id.btn7 to "7",
            R.id.btn8 to "8",
            R.id.btn9 to "9"
        )

        digits.forEach { (id, digit) ->
            findViewById<Button>(id).setOnClickListener {
                viewModel.onDigit(digit)
            }
        }

        // Boutons opérateurs
        findViewById<Button>(R.id.btnPlus).setOnClickListener { viewModel.onOperator('+') }
        findViewById<Button>(R.id.btnMinus).setOnClickListener { viewModel.onOperator('-') }
        findViewById<Button>(R.id.btnMul).setOnClickListener { viewModel.onOperator('*') }
        findViewById<Button>(R.id.btnDiv).setOnClickListener { viewModel.onOperator('/') }
        findViewById<Button>(R.id.btnMod).setOnClickListener { viewModel.onOperator('%') }

        // Boutons spéciaux
        findViewById<Button>(R.id.btnEquals).setOnClickListener { viewModel.onEquals() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { viewModel.onClear() }

        // Bouton virgule
        findViewById<Button>(R.id.btnDot).setOnClickListener {
            viewModel.onDigit(".")
        }

        // Bouton negation +/-
        findViewById<Button>(R.id.btnNeg).setOnClickListener {
            viewModel.onNegate()
        }

        // Bouton Delete (Backspace)
        findViewById<Button>(R.id.btnDel).setOnClickListener {
            viewModel.onDelete()
        }

        // Bouton Copy
        val btnCopy = findViewById<ImageButton>(R.id.btnCopy)
        btnCopy?.setOnClickListener {
             copyToClipboard(screen.text.toString())
        }

        // on s'appuie sur le clic long sur l'écran
        screen.setOnLongClickListener {
            copyToClipboard(screen.text.toString())
            true
        }
        // On garde aussi un clic simple pour copier pour faciliter l'usage si l'utilisateur ne devine pas le long press
        screen.setOnClickListener {
             copyToClipboard(screen.text.toString())
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Calculator Result", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(this, "Copié dans le presse-papiers", Toast.LENGTH_SHORT).show()
    }
}