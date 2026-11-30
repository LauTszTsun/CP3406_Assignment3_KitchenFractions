package com.example.kitchenfractions.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

val Pine = Color(0xFF214D40)
val Cream = Color(0xFFFBF7EE)
private val palette = lightColorScheme(primary = Pine, onPrimary = Color.White,
    primaryContainer = Color(0xFFCEE7D3), onPrimaryContainer = Color(0xFF14392D),
    secondary = Color(0xFF8C4027), secondaryContainer = Color(0xFFF5DCCB),
    onSecondaryContainer = Color(0xFF4D271B), background = Cream, surface = Cream,
    onBackground = Color(0xFF282A23), onSurface = Color(0xFF282A23),
    surfaceVariant = Color(0xFFEDEADF), onSurfaceVariant = Color(0xFF50584E),
    outline = Color(0xFF71796D), outlineVariant = Color(0xFFD9D8CA))

@Composable fun KitchenTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = palette, content = content)

@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content)
    }
}

@Composable
fun PageTitle(text: String) {
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge,
        fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = Pine)
}

@Composable
fun Section(text: String) {
    Text(text, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
}

@Composable
fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = Color(0xFFFFFDF7),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

/** Measuring jug with the liquid line level with the three-quarter mark. */
@Composable
fun MeasuringJug(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val u = minOf(size.width / 110, size.height / 95)
        val x = (size.width - 110 * u) / 2
        val y = (size.height - 95 * u) / 2
        fun path(vararg points: Pair<Int, Int>): Path = Path().apply {
            points.forEachIndexed { i, (a, b) ->
                if (i == 0) moveTo(x + a*u, y + b*u) else lineTo(x + a*u, y + b*u)
            }
            close()
        }
        val ink = Color(0xFFFFEAC4)
        drawPath(path(80 to 22, 102 to 22, 97 to 48, 77 to 54), ink, style = Stroke(3*u))
        drawPath(path(8 to 12, 82 to 12, 75 to 85, 27 to 85, 19 to 24), ink, style = Stroke(3*u))
        drawPath(path(23 to 31, 78 to 31, 73 to 81, 29 to 81), Color(0xFFE7B677))
        listOf(31, 48, 65).forEach { h ->
            drawLine(Pine, Offset(x+60*u,y+h*u), Offset(x+72*u,y+h*u), 2*u)
        }
    }
}
