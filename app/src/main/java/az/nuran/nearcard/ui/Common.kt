package az.nuran.nearcard.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import az.nuran.nearcard.ui.theme.Nearcard
import az.nuran.nearcard.ui.theme.TextStyles

val PillShape = RoundedCornerShape(50)

@Composable
fun PrimaryButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, content: @Composable RowScope.() -> Unit) {
    val c = Nearcard.colors
    Button(
        onClick = onClick, modifier = modifier, enabled = enabled, shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = c.ink, contentColor = c.background,
            disabledContainerColor = c.hairline, disabledContentColor = c.inkFaint,
        ),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 13.dp),
        content = content,
    )
}

@Composable
fun GhostButton(onClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val c = Nearcard.colors
    OutlinedButton(
        onClick = onClick, modifier = modifier, shape = PillShape,
        border = BorderStroke(1.dp, c.hairline),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.ink),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 11.dp),
        content = content,
    )
}

@Composable
fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Nearcard.colors
    TextButton(onClick = onClick, modifier = modifier, colors = ButtonDefaults.textButtonColors(contentColor = c.accent)) {
        Text(text, style = TextStyles.bodyMedium)
    }
}

@Composable
fun NearcardSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = Nearcard.colors
    Switch(
        checked = checked, onCheckedChange = onChange,
        colors = SwitchDefaults.colors(
            checkedThumbColor = c.background, checkedTrackColor = c.accent, checkedBorderColor = c.accent,
            uncheckedThumbColor = c.inkFaint, uncheckedTrackColor = c.surfaceRaised, uncheckedBorderColor = c.hairline,
        ),
    )
}

@Composable
fun NearcardField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supporting: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    capitalize: Boolean = false,
) {
    val c = Nearcard.colors
    OutlinedTextField(
        value = value, onValueChange = onChange, modifier = modifier,
        label = { Text(label) }, singleLine = true, isError = isError,
        supportingText = supporting?.let { { Text(it, style = TextStyles.small) } },
        shape = RoundedCornerShape(16.dp),
        textStyle = TextStyles.body.copy(fontSize = 16.sp, color = c.ink),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType, imeAction = ImeAction.Next,
            capitalization = if (capitalize) KeyboardCapitalization.Words else KeyboardCapitalization.None,
            autoCorrectEnabled = false,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = c.accent, unfocusedBorderColor = c.hairline,
            focusedLabelColor = c.accent, unfocusedLabelColor = c.inkMuted,
            cursorColor = c.accent, focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
            errorBorderColor = c.caution, errorLabelColor = c.caution, errorSupportingTextColor = c.caution,
            errorContainerColor = Color.Transparent, errorCursorColor = c.caution,
        ),
    )
}
