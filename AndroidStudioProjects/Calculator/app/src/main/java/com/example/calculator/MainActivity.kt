package com.example.calculator

import android.inputmethodservice.Keyboard
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.espresso.base.Default
import com.example.calculator.ui.theme.CalculatorTheme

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
fun RowButton(digit: String, fontWeight: FontWeight, color: ButtonColors) {
    Button(
        onClick = {},
        shape = CircleShape,
        modifier = Modifier.size(95.dp).padding(2.dp),
        colors = ButtonDefaults.buttonColors(color.containerColor, color.contentColor)
    ) {
        Text(digit, fontWeight = fontWeight, fontSize = 33.sp)
    }
}

@Composable
fun KeyboardRow(digit: List<String>, fontWeight: List<FontWeight>, color: List<ButtonColors>) {
    Row(
        modifier = Modifier.wrapContentHeight()
            .fillMaxWidth()
            .border(2.dp, color = Color.Black),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        RowButton(digit[0], fontWeight[0], color[0])
        RowButton(digit[1], fontWeight[1], color[1])
        RowButton(digit[2], fontWeight[2], color[2])
        RowButton(digit[3], fontWeight[3], color[3])
    }

    Spacer(modifier = Modifier.height(5.dp))
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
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

    val list1 = listOf("AC", "()", "%", "/")
    val list2 = listOf<FontWeight>(FontWeight.Normal, FontWeight.Bold, FontWeight.Bold, FontWeight.Bold)
    val list3 = listOf(customButtonColors, customButtonColors, customButtonColors, customButtonColors2)
    val list4 = listOf("7", "8", "9", "X")
    val list5 = listOf<FontWeight>(FontWeight.Normal, FontWeight.Normal, FontWeight.Normal, FontWeight.Bold)
    val list6 = listOf(customButtonColors3, customButtonColors3, customButtonColors3, customButtonColors2)
    val list7 = listOf("4", "5", "6", "-")
    val list8 = listOf<FontWeight>(FontWeight.Normal, FontWeight.Normal, FontWeight.Normal, FontWeight.Bold)
    val list9 = listOf(customButtonColors3, customButtonColors3, customButtonColors3, customButtonColors2)
    val list10 = listOf("1", "2", "3", "+")
    val list11 = listOf<FontWeight>(FontWeight.Normal, FontWeight.Normal, FontWeight.Normal, FontWeight.Bold)
    val list12 = listOf(customButtonColors3, customButtonColors3, customButtonColors3, customButtonColors2)
    val list13 = listOf("x", "0", ".", "=")
    val list14 = listOf<FontWeight>(FontWeight.Normal, FontWeight.Normal, FontWeight.Normal, FontWeight.Bold)
    val list15 = listOf(customButtonColors3, customButtonColors3, customButtonColors3, customButtonColors2)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .border(2.dp, color = Color.Black)
            .padding(start = 8.dp, end = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .weight(0.40f)
                .border(2.dp, color = Color.Black)
                .padding(10.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ) {
            Text("Expression", fontSize = 25.sp, color = Color.White)
            Spacer(modifier = Modifier.height(10.dp))
            Text("Result", fontSize = 25.sp, color = Color.White)
        }

        Spacer(Modifier.height(10.dp))

        Column(
            modifier = Modifier.fillMaxWidth()
                .weight(0.60f)
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceAround
            ) {
                KeyboardRow(list1, list2, list3)
                KeyboardRow(list4, list5, list6)
                KeyboardRow(list7, list8, list9)
                KeyboardRow(list10, list11, list12)
                KeyboardRow(list13, list14, list15)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    CalculatorTheme {
        CalculatorScreen()
    }
}