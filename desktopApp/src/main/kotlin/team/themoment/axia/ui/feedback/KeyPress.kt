package team.themoment.axia.ui.feedback

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal data object KeyPress : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = KeyPressNode(interactionSource)
}

/** 누르는 순간 키 안쪽만 내려앉고, 놓으면 짧게 복귀한다. 레이아웃과 클릭 영역은 고정한다. */
private class KeyPressNode(
    private val interactions: InteractionSource,
) : Modifier.Node(),
    DrawModifierNode {
    private val presses = mutableSetOf<PressInteraction.Press>()
    private var travel by mutableFloatStateOf(0f)
    private var focused by mutableStateOf(false)
    private var hovered by mutableStateOf(false)
    private var rebound: Job? = null

    override fun onAttach() {
        coroutineScope.launch(start = CoroutineStart.UNDISPATCHED) {
            interactions.interactions.collect { event ->
                when (event) {
                    is PressInteraction.Press -> {
                        presses.add(event)
                        rebound?.cancel()
                        travel = 1f
                    }

                    is PressInteraction.Release -> {
                        if (presses.remove(event.press) && presses.isEmpty()) {
                            rebound =
                                launch {
                                    animate(1f, 0f, animationSpec = tween(60)) { value, _ -> travel = value }
                                }
                        }
                    }

                    is PressInteraction.Cancel -> {
                        if (presses.remove(event.press) && presses.isEmpty()) travel = 0f
                    }

                    is FocusInteraction.Focus -> {
                        focused = true
                    }

                    is FocusInteraction.Unfocus -> {
                        focused = false
                    }

                    is HoverInteraction.Enter -> {
                        hovered = true
                    }

                    is HoverInteraction.Exit -> {
                        hovered = false
                    }
                }
            }
        }
    }

    override fun onDetach() {
        rebound?.cancel()
        presses.clear()
        travel = 0f
        focused = false
        hovered = false
    }

    override fun ContentDrawScope.draw() {
        if (travel > 0f) {
            val offset = 1.5.dp.toPx() * travel
            clipRect {
                translate(top = offset) { this@draw.drawContent() }
                drawRect(Color.Black.copy(alpha = 0.09f * travel))
                drawRect(Color.Black.copy(alpha = 0.38f * travel), size = Size(size.width, offset))
                drawRect(
                    Color.White.copy(alpha = 0.28f * travel),
                    topLeft = Offset(0f, size.height - offset),
                    size = Size(size.width, offset),
                )
            }
        } else {
            drawContent()
            if (hovered) drawRect(Color(0x107F765F))
        }
        if (focused) {
            val stroke = 1.dp.toPx()
            drawRect(
                Color(0xFF967547),
                topLeft = Offset(stroke / 2, stroke / 2),
                size = Size((size.width - stroke).coerceAtLeast(0f), (size.height - stroke).coerceAtLeast(0f)),
                style = Stroke(stroke),
            )
        }
    }
}
