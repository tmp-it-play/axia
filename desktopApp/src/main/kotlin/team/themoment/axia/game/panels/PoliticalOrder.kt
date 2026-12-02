package team.themoment.axia.game.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import team.themoment.axia.game.ConsoleGlyph
import team.themoment.axia.game.NationalMetric
import team.themoment.axia.theme.DossierColors
import team.themoment.axia.theme.DossierType
import team.themoment.axia.ui.dossier.controlTooltip
import team.themoment.axia.ui.feedback.KeyPress
import kotlin.math.ceil

/** 명령 오른쪽에 상단 계기판과 같은 정치 자본 기호를 인쇄한다. */
@Composable
internal fun PoliticalOrder(
    label: String,
    cost: Double,
    capital: Double,
    detail: String = "",
    blocked: String? = null,
    onClick: () -> Unit,
) {
    val reason = blocked ?: if (capital < cost) "정치 자본 ${ceil(cost - capital).toInt()} 부족" else null
    val enabled = reason == null
    val costText = if (cost > 0) "정치 자본 ${cost.toInt()} · 보유 ${capital.toInt()}" else null
    val tip = listOfNotNull(reason, detail.takeIf { it.isNotBlank() }, costText).joinToString("\n")
    val interaction = remember { MutableInteractionSource() }
    val hover by interaction.collectIsHoveredAsState()
    val focus by interaction.collectIsFocusedAsState()
    val pressed by interaction.collectIsPressedAsState()
    val ink = if (enabled) DossierColors.blueInk else DossierColors.inkMuted
    val surface =
        when {
            pressed -> DossierColors.folder
            hover || focus -> DossierColors.paperShade
            else -> Color.Transparent
        }
    Row(
        Modifier
            .fillMaxWidth()
            .background(surface)
            .then(if (tip.isNotEmpty()) Modifier.controlTooltip(label, tip) else Modifier)
            .then(if (enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .then(if (!enabled) Modifier.hoverable(interaction) else Modifier)
            .clickable(interactionSource = interaction, indication = KeyPress, enabled = enabled, role = Role.Button, onClick = onClick)
            .then(if (!enabled) Modifier.focusable(interactionSource = interaction) else Modifier)
            .semantics { if (tip.isNotEmpty()) stateDescription = tip }
            .heightIn(min = 30.dp)
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, Modifier.weight(1f), style = DossierType.title(14.sp), color = ink)
        if (cost > 0) {
            Row(
                Modifier
                    .widthIn(min = 43.dp)
                    .background(DossierColors.paperShade)
                    .border(1.dp, DossierColors.folderEdge.copy(alpha = 0.45f))
                    .padding(horizontal = 5.dp, vertical = 1.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val symbol = NationalMetric.POLITICAL_CAPITAL.symbol
                ConsoleGlyph(symbol, Modifier.size(16.dp), if (enabled) symbol.metal else ink)
                Text(
                    cost.toInt().toString(),
                    Modifier.padding(start = 4.dp),
                    style = DossierType.number(13.sp),
                    color = if (capital < cost) DossierColors.negative else ink,
                )
            }
        }
    }
    HorizontalDivider(color = DossierColors.folderEdge.copy(alpha = 0.3f))
}
