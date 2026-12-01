package com.sendbird.calls.quickstart.groupcall.compose.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sendbird.calls.quickstart.groupcall.compose.R

// The platform AlertDialog of groupcall-kotlin: black text at 87% and purple buttons.
private val DialogText = Color(0xDE000000)
private val DialogButton = Color(0xFF6200EE)

/** A dialog with a title, a message and an OK button, like `AlertDialog.Builder` in groupcall-kotlin. */
@Composable
fun SampleAlertDialog(title: String, message: String, onDismiss: () -> Unit) {
    SampleDialog(onDismiss) {
        DialogTitle(title)
        Text(
            text = message,
            color = DialogText,
            fontSize = 16.sp,
            modifier = Modifier.padding(start = 24.dp, top = 8.dp, end = 24.dp),
        )
        DialogButtons(onConfirm = onDismiss)
    }
}

/** A dialog that lets the user pick one of [items], with OK and Cancel buttons. */
@Composable
fun <T> SingleChoiceDialog(
    title: String,
    items: List<T>,
    selected: T?,
    itemText: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedIndex by remember { mutableIntStateOf(items.indexOf(selected).coerceAtLeast(0)) }
    SampleDialog(onDismiss) {
        DialogTitle(title)
        Column(Modifier.padding(top = 8.dp)) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .selectable(selected = index == selectedIndex, role = Role.RadioButton) { selectedIndex = index }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(
                        selected = index == selectedIndex,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(selectedColor = DialogButton),
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                    Text(itemText(item), color = DialogText, fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp))
                }
            }
        }
        DialogButtons(
            onConfirm = {
                items.getOrNull(selectedIndex)?.takeIf { it != selected }?.let(onSelect)
                onDismiss()
            },
            onCancel = onDismiss,
        )
    }
}

/**
 * The white window of the dialogs. It is as wide as a platform AlertDialog: 95% of the screen width in portrait
 * (65% in landscape) minus 16dp on each side.
 */
@Composable
fun SampleDialog(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val windowSize = LocalWindowInfo.current.containerSize
    val widthFraction = if (windowSize.width > windowSize.height) 0.65f else 0.95f
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxWidth(widthFraction)
                .padding(horizontal = 16.dp)
                .background(Color.White, RoundedCornerShape(2.dp)),
            content = content,
        )
    }
}

@Composable
private fun DialogTitle(title: String) {
    Text(
        text = title,
        color = DialogText,
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 24.dp, top = 18.dp, end = 24.dp),
    )
}

/** OK, and Cancel when [onCancel] is set, at the bottom right. */
@Composable
private fun DialogButtons(onConfirm: () -> Unit, onCancel: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 26.dp, end = 12.dp)
            .height(56.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onCancel != null) DialogButton(stringResource(R.string.cancel), onCancel)
        DialogButton(stringResource(R.string.ok), onConfirm)
    }
}

@Composable
private fun DialogButton(text: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .widthIn(min = 64.dp)
            .height(36.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text.uppercase(), color = DialogButton, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}
