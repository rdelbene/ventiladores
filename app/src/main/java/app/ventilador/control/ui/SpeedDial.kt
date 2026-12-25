package app.ventilador.control.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ventilador.control.Command
import app.ventilador.control.R
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * La rueda del control: seis velocidades alrededor del botón que apaga el ventilador.
 * Se lee como una perilla, de abajo a la izquierda (1) a abajo a la derecha (6).
 */
@Composable
fun SpeedDial(last: Command?, onCommand: (Command) -> Unit, diameter: Dp, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    Box(modifier.size(diameter), contentAlignment = Alignment.Center) {
        Command.speeds.forEachIndexed { index, command ->
            val sector = remember(diameter, density, index) {
                with(density) {
                    Sector(
                        radius = diameter.toPx() / 2,
                        innerRadius = diameter.toPx() / 2 * 0.47f,
                        startDegrees = 90f + 60f * index,
                        gap = 8.dp.toPx(),
                        corner = 12.dp.toPx(),
                    )
                }
            }
            val bounds = sector.bounds
            Key(
                command = command,
                onCommand = onCommand,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset { IntOffset(bounds.left.roundToInt(), bounds.top.roundToInt()) }
                    .size(with(density) { bounds.width.toDp() }, with(density) { bounds.height.toDp() }),
                shape = sector,
            ) {
                val label = sector.labelOffset
                Text(
                    text = "${index + 1}",
                    modifier = Modifier.offset { IntOffset(label.x.roundToInt(), label.y.roundToInt()) },
                    color = legendColor(last == command),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        Key(Command.FAN_OFF, onCommand, Modifier.size(diameter * 0.40f), CircleShape) {
            val tint = legendColor(last == Command.FAN_OFF)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                KeyIcon(R.drawable.ic_power, tint, size = 28)
                Text("Apagar", color = tint, fontSize = 14.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

/** Porción de 60° de la rueda, con esquinas redondeadas. También define la zona que responde al toque. */
private class Sector(
    private val radius: Float,
    private val innerRadius: Float,
    startDegrees: Float,
    private val gap: Float,
    private val corner: Float,
) : Shape {
    private val start = startDegrees * PI.toFloat() / 180
    private val end = start + PI.toFloat() / 3
    private val path = buildPath()
    val bounds: Rect = path.getBounds()

    /** Del centro de [bounds] al centro visual de la porción. */
    val labelOffset: Offset = point((radius + innerRadius) / 2, (start + end) / 2) - bounds.center

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(Path().apply { addPath(path, Offset(-bounds.left, -bounds.top)) })

    private fun point(r: Float, angle: Float) = Offset(radius + r * cos(angle), radius + r * sin(angle))

    /** Ángulo que deja la misma separación entre porciones a cualquier radio. */
    private fun inset(r: Float) = asin(gap / 2 / r)

    private fun buildPath() = Path().apply {
        val outerFrom = start + inset(radius)
        val outerTo = end - inset(radius)
        val innerFrom = start + inset(innerRadius)
        val innerTo = end - inset(innerRadius)
        val outerCorner = corner / radius
        val innerCorner = corner / 2 / innerRadius
        val outerSide = radius - corner
        val innerSide = innerRadius + corner / 2

        moveTo(point(radius, outerFrom + outerCorner))
        arc(radius, outerFrom + outerCorner, outerTo - outerCorner)
        curve(point(radius, outerTo), point(outerSide, end - inset(outerSide)))
        lineTo(point(innerSide, end - inset(innerSide)))
        curve(point(innerRadius, innerTo), point(innerRadius, innerTo - innerCorner))
        arc(innerRadius, innerTo - innerCorner, innerFrom + innerCorner)
        curve(point(innerRadius, innerFrom), point(innerSide, start + inset(innerSide)))
        lineTo(point(outerSide, start + inset(outerSide)))
        curve(point(radius, outerFrom), point(radius, outerFrom + outerCorner))
        close()
    }

    private fun Path.moveTo(p: Offset) = moveTo(p.x, p.y)
    private fun Path.lineTo(p: Offset) = lineTo(p.x, p.y)
    private fun Path.curve(control: Offset, to: Offset) = quadraticTo(control.x, control.y, to.x, to.y)
    private fun Path.arc(r: Float, from: Float, to: Float) =
        arcToRad(Rect(Offset(radius, radius), r), from, to - from, forceMoveTo = false)
}
