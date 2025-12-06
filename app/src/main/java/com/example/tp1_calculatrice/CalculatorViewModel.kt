package com.example.tp1_calculatrice

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class CalculatorViewModel : ViewModel() {
    private val _display = MutableLiveData("")
    val display: LiveData<String> = _display

    // Variables d'état
    private var operand1: Double? = null
    private var operator: String? = null
    private var currentInput: String = ""

    init {
        updateDisplay()
    }

    // Ajout d'un chiffre
    fun onDigit(digit: String) {
        // Si on a déjà un résultat affiché , c'est un nouveau calcul
        if (operand1 != null && operator == null && currentInput.isEmpty()) {
             operand1 = null
        }

        // Gestion du point décimal
        if (digit == ".") {
            if (currentInput.contains(".")) return
            if (currentInput.isEmpty()) currentInput = "0"
        }

        currentInput += digit
        updateDisplay()
    }

    // Gestion des opérations
    fun onOperator(op: Char) {
        val opStr = op.toString()
        
        if (currentInput.isNotEmpty()) {
            val inputVal = currentInput.toDoubleOrNull()
            if (inputVal != null) {
                if (operand1 == null) {
                    operand1 = inputVal
                    operator = opStr
                    currentInput = ""
                } else if (operator != null) {
                    // Si on a déjà une opération en attente, on la calcule
                    // Si la ligne contient déjà une opération, cette opération est effectuée
                    val res = calculate(operand1!!, operator!!, inputVal)
                    operand1 = res
                    operator = opStr
                    currentInput = ""
                } else {
                    // operand1 existe, pas d'opérateur
                    operator = opStr
                    currentInput = ""
                }
            }
        } else {
            // Pas d'entrée courante
            if (operand1 != null) {
                operator = opStr
            }
        }
        updateDisplay()
    }

    // Évaluation (=)
    fun onEquals() {
        if (operand1 != null && operator != null && currentInput.isNotEmpty()) {
            val inputVal = currentInput.toDoubleOrNull() ?: return
            val res = calculate(operand1!!, operator!!, inputVal)
            
            // affiche le résultat sinon rien n’est modifié
            // Le résultat devient le premier opérande pour la suite, ou juste affiché
            operand1 = res
            operator = null
            currentInput = "" // Le résultat est dans operand1
        }
        updateDisplay()
    }

    // Négation
    fun onNegate() {
        if (currentInput.isNotEmpty()) {
            if (currentInput.startsWith("-")) {
                currentInput = currentInput.substring(1)
            } else {
                currentInput = "-$currentInput"
            }
        } else if (operand1 != null && operator == null) {
             // Cas où on veut nier le résultat précédent
             operand1 = -operand1!!
        }
        updateDisplay()
    }

    // Effacer dernier caractère (⌫)
    fun onDelete() {
        if (currentInput.isNotEmpty()) {
            // "Pour les nombres négatifs, on efface le signe “moins” en même temps que le seul chiffre"
            if (isNegativeSingleDigit(currentInput)) {
                currentInput = ""
            } else {
                currentInput = currentInput.dropLast(1)
            }
        } else if (operator != null) {
            // efface le dernier caractère que ce soit un chiffre ou une opération
            operator = null
            // On remet l'opérande 1 dans l'input courant pour pouvoir le modifier
            if (operand1 != null) {
                currentInput = formatResult(operand1!!)
                operand1 = null
            }
        } else if (operand1 != null && currentInput.isEmpty()) {
            // Cas où on a un résultat affiché (operand1) et on veut l'effacer chiffre par chiffre
            // Ce n'était pas explicite dans le précédent code, mais c'est un comportement logique attendu.
            // Si l'input est vide, l'opérateur est null, mais operand1 existe (ex: après =)
            
            // On convertit operand1 en string pour l'éditer
            currentInput = formatResult(operand1!!)
            operand1 = null
            
            // Puis on applique la suppression
            if (isNegativeSingleDigit(currentInput)) {
                currentInput = ""
            } else {
                currentInput = currentInput.dropLast(1)
            }
        }
        updateDisplay()
    }

    // Tout effacer (Reset/C)
    fun onClear() {
        operand1 = null
        operator = null
        currentInput = ""
        updateDisplay()
    }

    private fun calculate(a: Double, op: String, b: Double): Double {
        return when (op) {
            "+" -> a + b
            "-" -> a - b
            "*" -> a * b
            "/" -> if (b != 0.0) a / b else Double.NaN
            "%" -> if (b != 0.0) a % b else Double.NaN
            else -> 0.0
        }
    }

    private fun updateDisplay() {
        val sb = StringBuilder()
        if (operand1 != null) {
            sb.append(formatResult(operand1!!))
        }
        if (operator != null) {
            if (sb.isNotEmpty()) sb.append(" ")
            sb.append(operator)
            sb.append(" ")
        }
        sb.append(currentInput)
        
        _display.value = sb.toString()
    }

    private fun formatResult(d: Double): String {
        if (d.isNaN()) return "NaN"
        if (d == d.toLong().toDouble()) {
            return d.toLong().toString()
        }
        return d.toString()
    }

    private fun isNegativeSingleDigit(s: String): Boolean {
        // Ex: "-5" -> true, "-12" -> false, "5" -> false
        return s.startsWith("-") && s.length <= 2 // -d or -
    }
}