package com.example.calculatorapp.ui.theme

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.mariuszgromada.math.mxparser.Expression
import kotlin.math.exp
import kotlin.random.Random

class CalculatorViewModel: ViewModel() {

    private val _state: MutableStateFlow<CalculatorState> =MutableStateFlow(
        CalculatorState.Initial
    )
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    private var expression=""
    fun processCommand(command: CalculatorCommand){
        when(command){
            CalculatorCommand.Clear->{
                expression=""
                _state.value=CalculatorState.Initial
            }
            CalculatorCommand.Evaluate->{
                val result:String?= evaluate()
                _state.value=if( result !=null )
                {
                    CalculatorState.Success(result=result)
                }else{
                    CalculatorState.Error(expression=expression)
                }
            }
            is CalculatorCommand.Input->{
                val symbol: String= if (command.symbol!=Symbol.PARENTHESIS){
                    command.symbol.value
                }else{
                    getCorrectParenthesis()
                }
                expression+=symbol

                _state.value= CalculatorState.Input(
                    expression = expression,
                    result = evaluate()?:""
                )
            }
        }

    }
    private fun evaluate():String?{
        return expression.replace(oldChar = 'x', newChar = '*')
            .replace(oldChar = ',', newChar = '.')
            .let { Expression(it) }
            .calculate()
            .takeIf { it.isFinite() }?.toString()
    }

    private fun getCorrectParenthesis(): String {
        val openCount:Int = expression.count { it == '(' }
        val closeCount = expression.count { it == ')' }

        return when {
            expression.isEmpty() -> "("
            expression.last().let { !it.isDigit() && it != ')' && it != 'π' } -> "("
            openCount > closeCount -> ")"
            else -> "("
        }
    }
}

sealed interface CalculatorState{
    data object Initial: CalculatorState
    data class Input(val expression: String, val result: String):CalculatorState
    data class Success(val result: String):CalculatorState
    data class Error(val expression: String):CalculatorState
}

sealed interface CalculatorCommand{
    data object Clear:CalculatorCommand
    data object Evaluate:CalculatorCommand
    data class Input(val symbol:Symbol): CalculatorCommand
}


enum class Symbol(val value:String){
    DIGIT_0(value = "0"),
    DIGIT_1(value = "1"),
    DIGIT_2(value = "2"),
    DIGIT_3(value = "3"),
    DIGIT_4(value = "4"),
    DIGIT_5(value = "5"),
    DIGIT_6(value = "6"),
    DIGIT_7(value = "7"),
    DIGIT_8(value = "8"),
    DIGIT_9(value = "9"),
    DOT(value = "."),
    ADD(value = "+"),
    SUBTRACT(value = "-"),
    MULTIPLY(value = "*"),
    DIVIDE(value = "/"),
    PERCENT(value = "%"),
    POWER(value = "^"),
    FACTORIAL(value = "!"),
    SQRT(value = "√"),
    PI(value = "π"),
    PARENTHESIS(value = "()")



}




data class Display(
    val expression: String,
    val result: String,
)