package team.themoment.axia.ui.feedback

import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip

@Composable
internal fun DialogAction(
    label: String,
    primary: Boolean = false,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = if (primary) ButtonDefaults.shape else ButtonDefaults.textShape
    val modifier = Modifier.clip(shape).indication(interaction, KeyPress)
    CompositionLocalProvider(LocalRippleConfiguration provides null) {
        if (primary) {
            Button(onClick, modifier, interactionSource = interaction) { Text(label) }
        } else {
            TextButton(onClick, modifier, interactionSource = interaction) { Text(label) }
        }
    }
}
