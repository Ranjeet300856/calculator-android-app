package com.example.calculator

import android.R.attr.text
import android.inputmethodservice.Keyboard
import android.os.Bundle
import android.service.autofill.OnClickAction
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CheckboxDefaults.colors
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.semantics.SemanticsActions.OnClick
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.espresso.base.Default
import com.example.calculator.ui.theme.CalculatorTheme
import kotlin.math.exp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(scrim = Color.Transparent.toArgb())
        )
        setContent {
            CalculatorTheme {
                Scaffold(containerColor = Color.Black, modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun RowButton(digit: String, fontWeight: FontWeight, color: ButtonColors, onButtonClick: (String) -> Unit) {
    Button(
        onClick = {
            onButtonClick(digit)
        },
        shape = CircleShape,
        modifier = Modifier.size(95.dp).padding(2.dp),
        colors = ButtonDefaults.buttonColors(color.containerColor, color.contentColor)
    ) {
        Text(digit, fontWeight = fontWeight, fontSize = 33.sp)
    }
}

@Composable
fun KeyboardRow(digit: List<String>, fontWeight: List<FontWeight>, color: List<ButtonColors>, onButtonClick: (String) -> Unit) {
    Row(
        modifier = Modifier.wrapContentHeight()
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RowButton(digit[0], fontWeight[0], color[0], onButtonClick)
        RowButton(digit[1], fontWeight[1], color[1], onButtonClick)
        RowButton(digit[2], fontWeight[2], color[2], onButtonClick)
        RowButton(digit[3], fontWeight[3], color[3], onButtonClick)
    }
    Spacer(modifier = Modifier.height(5.dp))
}

fun calculateExpression(expression: String): String {
    class Parser(private val input: String) {
        private var position = 0
        private fun skipSpaces() {
            while (position < input.length && input[position].isWhitespace()) {
                position++
            }
        }
        private fun match(char: Char): Boolean {
            skipSpaces()
            if (position < input.length && input[position] == char) {
                position++
                return true
            }
            return false
        }
        private fun parseNumber(): Double {
            skipSpaces()
            val start = position
            while (
                position < input.length &&
                (input[position].isDigit() || input[position] == '.')
            ) {
                position++
            }

            if (start == position) throw IllegalArgumentException("Number expected")

            val numberText = input.substring(start, position)
            if (numberText.count { it == '.' } > 1) throw IllegalArgumentException("Invalid number")
            return numberText.toDouble()
        }
        private fun parseFactor(): Pair<Double, Boolean> {
            skipSpaces()
            val value: Double
            if (match('(')) {
                val result = parseExpression()
                if (!match(')')) throw IllegalArgumentException("Missing )")
                value = result.first
            }
            else if (match('-')) value = -parseFactor().first
            else value = parseNumber()

            if (match('%')) return Pair(value / 100.0, true)
            return Pair(value, false)
        }
        private fun parseTerm(): Pair<Double, Boolean> {
            var left = parseFactor()
            while (true) {
                skipSpaces()
                when {
                    match('x') -> {
                        val right = parseFactor()
                        left = Pair(
                            left.first * right.first,
                            false
                        )
                    }

                    match('/') -> {
                        val right = parseFactor()
                        if (right.first == 0.0) {
                            throw ArithmeticException("Division by zero")
                        }
                        left = Pair(
                            left.first / right.first,
                            false
                        )
                    }
                    else -> break
                }
            }
            return left
        }
        fun parseExpression(): Pair<Double, Boolean> {
            var left = parseTerm()
            while (true) {
                skipSpaces()
                when {
                    match('+') -> {
                        val right = parseTerm()
                        val value = if (right.second) left.first + (left.first * right.first)
                        else left.first + right.first
                        left = Pair(value, false)
                    }

                    match('-') -> {
                        val right = parseTerm()
                        val value = if (right.second) {
                            left.first - (left.first * right.first)
                        }
                        else {
                            left.first - right.first
                        }
                        left = Pair(value, false)
                    }

                    else -> break
                }
            }
            return left
        }

        fun parse(): Double {
            val result = parseExpression()
            skipSpaces()
            if (position != input.length) {
                throw IllegalArgumentException("Invalid expression")
            }
            return result.first
        }
    }

    return try {
        val cleanExpression = expression
            .replace("×", "x")
            .replace("/", "/")
            .replace(" ", "")

        if (cleanExpression.isEmpty()) {
            return ""
        }
        val finalResult = Parser(cleanExpression).parse()

        if (finalResult.isNaN() || finalResult.isInfinite()) {
            return "Error"
        }

        if (finalResult == finalResult.toInt().toDouble()) {
            finalResult.toInt().toString()
        }
        else {
            finalResult.toString()
        }

    } catch (e: ArithmeticException) {
        "Error"
    } catch (e: Exception) {
        "Error"
    }
}

fun formatExpression(expression: String): String {

    return expression
        .replace("+", " + ")
        .replace("-", " - ")
        .replace("x", " x ")
        .replace("/", " / ")
        .replace("%", " % ")
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var expression by remember {
        mutableStateOf("")
    }

    val scrollState = rememberScrollState()

    var result by remember {
        mutableStateOf("")
    }

    var isResultDisplayed by remember {
        mutableStateOf(false)
    }

    val customButtonColors = ButtonDefaults.buttonColors(
        containerColor = Color(0xFF5F5F61),
        contentColor = Color(0xFFFFFFFF)
    )
    val customButtonColors2 = ButtonDefaults.buttonColors(
        containerColor = Color(0xFFFF9800),
        Color.White
    )
    val customButtonColors3 = ButtonDefaults.buttonColors(
        containerColor = Color(0xFF333333),
        Color.White
    )

    val list1  = listOf("AC", "()", "%", "/")
    val list2  = listOf<FontWeight>(FontWeight.Normal, FontWeight.Bold, FontWeight.Bold, FontWeight.Bold)
    val list3  = listOf(customButtonColors, customButtonColors, customButtonColors, customButtonColors2)
    val list4  = listOf("7", "8", "9", "x")
    val list5  = listOf<FontWeight>(FontWeight.Normal, FontWeight.Normal, FontWeight.Normal, FontWeight.Bold)
    val list6  = listOf(customButtonColors3, customButtonColors3, customButtonColors3, customButtonColors2)
    val list7  = listOf("4", "5", "6", "-")
    val list8  = listOf<FontWeight>(FontWeight.Normal, FontWeight.Normal, FontWeight.Normal, FontWeight.Bold)
    val list9  = listOf(customButtonColors3, customButtonColors3, customButtonColors3, customButtonColors2)
    val list10 = listOf("1", "2", "3", "+")
    val list11 = listOf<FontWeight>(FontWeight.Normal, FontWeight.Normal, FontWeight.Normal, FontWeight.Bold)
    val list12 = listOf(customButtonColors3, customButtonColors3, customButtonColors3, customButtonColors2)
    val list13 = listOf("DE", "0", ".", "=")
    val list14 = listOf<FontWeight>(FontWeight.Normal, FontWeight.Normal, FontWeight.Normal, FontWeight.Bold)
    val list15 = listOf(customButtonColors3, customButtonColors3, customButtonColors3, customButtonColors2)

    val onButtonClick = {
            digit: String ->
        if (digit in "0".."9") {
            if (isResultDisplayed) {
                expression = digit
                result = ""
                isResultDisplayed = false
            }
            else {
                val lastChar = expression.lastOrNull()
                when {
                    lastChar == ')' -> expression += "x$digit"
                    lastChar == '%' -> {} // % के बाद directly digit allowed नहीं
                    else -> expression += digit
                }
            }
        }

        else if (digit == "()") {
            if (isResultDisplayed) {
                expression = result + "x("
                result = ""
                isResultDisplayed = false
            }
            else {
                val openBrackets = expression.count { it == '(' }
                val closeBrackets = expression.count { it == ')' }
                val lastChar = expression.lastOrNull()
                when {
                    lastChar == null -> expression += "("
                    lastChar in listOf('+', '-', 'x', '/') -> expression += "("
                    lastChar == '(' -> expression += "("

                    openBrackets > closeBrackets &&
                            (lastChar.isDigit() || lastChar == ')') -> {
                        expression += ")"
                    }

                    lastChar.isDigit() || lastChar == ')' -> expression += "x("
                }
            }
        }

        else if (digit == "%") {
            if (isResultDisplayed && result != "Error") {
                expression = result
                result = ""
                isResultDisplayed = false
                expression += "%"
            }
            else if (expression.isNotEmpty() && (expression.last().isDigit() || expression.last() == ')')) {
                expression += "%"
            }
        }

        else if(digit in listOf("+", "x", "/", "-")) {
            if(isResultDisplayed) {
                expression = result + digit
                result = ""
                isResultDisplayed = false
            }
            else if(expression.isNotEmpty() &&
                expression.last() !in listOf('+', '-', 'x', '/')) {
                expression += digit
            }
        }

        else if (digit == ".") {
            val lastChar = expression.lastOrNull()
            if (lastChar == ')') //Nothing
            else {
                val currentNumber = expression.takeLastWhile { it !in listOf('+', '-', 'x', '/', '%', '(', ')') }
                if ("." !in currentNumber) {
                    expression += if (
                        currentNumber.isEmpty() ||
                        lastChar in listOf('+', '-', 'x', '/', '(')
                    ) "0."
                    else "."
                }
            }
        }

        else if(digit == "AC") {
            expression = ""
            result = ""
            isResultDisplayed = false
        }

        else if (digit == "DE") {
            if (expression.isNotEmpty()) {
                expression = expression.dropLast(1)
                result = ""
                isResultDisplayed = false
            }
        }

        else if (digit == "=") {
            if (
                expression.isNotEmpty() &&
                expression.last() !in listOf('+', '-', 'x', '/', '(')
            ) {
                result = calculateExpression(expression)
                isResultDisplayed = true
            }
        }
    }

    LaunchedEffect(expression) {
        scrollState.animateScrollTo(
            scrollState.maxValue
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(start = 8.dp, end = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .weight(0.40f)
                .padding(10.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ) {
            Text(
                text = formatExpression(expression),
                modifier = Modifier.horizontalScroll(scrollState),
                fontSize = if(isResultDisplayed) 30.sp else 70.sp,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = result,
                fontSize =  70.sp,
                color = Color.White
            )
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier.fillMaxWidth()
                .weight(0.60f)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceAround
            ) {
                KeyboardRow(list1, list2, list3, onButtonClick)
                KeyboardRow(list4, list5, list6, onButtonClick)
                KeyboardRow(list7, list8, list9, onButtonClick)
                KeyboardRow(list10, list11, list12, onButtonClick)
                KeyboardRow(list13, list14, list15, onButtonClick)
            }
        }
    }
}