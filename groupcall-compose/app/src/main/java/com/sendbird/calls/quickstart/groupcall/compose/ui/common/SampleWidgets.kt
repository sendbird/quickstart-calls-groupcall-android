package com.sendbird.calls.quickstart.groupcall.compose.ui.common

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Background200
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnDark01
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight01
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight02
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight03
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.OnLight04
import com.sendbird.calls.quickstart.groupcall.compose.ui.theme.Purple

/** The gray text field with rounded corners of the root sample (a filled `TextInputLayout`). */
@Composable
fun SampleTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    onFocusChange: (Boolean) -> Unit = {},
    isPassword: Boolean = false,
) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        textStyle = TextStyle(fontSize = 16.sp),
        shape = RoundedCornerShape(4.dp),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
            imeAction = ImeAction.Done,
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Background200,
            unfocusedContainerColor = Background200,
            focusedLabelColor = Purple,
            unfocusedLabelColor = OnLight03,
            focusedIndicatorColor = Purple,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Purple,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .onFocusChanged { onFocusChange(it.isFocused) },
    )
}

/** The purple button of the root sample (a `MaterialButton`), e.g. "Sign in" and "Create". */
@Composable
fun PurpleButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    letterSpacing: TextUnit = 0.0892857.em,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Purple, contentColor = OnDark01),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        Text(text, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = letterSpacing)
    }
}

/** An image that works as a button without a ripple, like a clickable `ImageView`. */
@Composable
fun ImageButton(
    @DrawableRes image: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(image),
        contentDescription = contentDescription,
        modifier = modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
            role = Role.Button,
            onClick = onClick,
        ),
    )
}

/** A user's profile image in a circle, or the default avatar when the user has none. */
@Composable
fun ProfileImage(profileUrl: String?, size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size)) {
        Image(painterResource(R.drawable.icon_avatar), contentDescription = null, modifier = Modifier.matchParentSize())
        if (!profileUrl.isNullOrEmpty()) {
            AsyncImage(
                model = profileUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .clip(CircleShape),
            )
        }
    }
}

/**
 * The white header of the sub screens (preview, application information, room information and participants):
 * an icon on the left, a title and a divider below.
 */
@Composable
fun SubScreenHeader(
    title: String,
    @DrawableRes icon: Int,
    iconContentDescription: String,
    onIconClick: () -> Unit,
) {
    Column(Modifier.background(Color.White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.width(16.dp))
            ImageButton(icon, iconContentDescription, onIconClick, Modifier.size(24.dp))
            Text(
                text = title,
                color = OnLight01,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 28.dp),
            )
        }
        HorizontalLine()
    }
}

/** A 1dp line in the divider color of the root sample. */
@Composable
fun HorizontalLine(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(OnLight04)
    )
}

/** A label and a value, e.g. "Room ID" and the ID, followed by a divider. */
@Composable
fun ColumnScope.InformationItem(title: String, value: String) {
    Text(
        text = title,
        color = OnLight02,
        fontSize = 12.sp,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp),
    )
    Text(
        text = value,
        color = OnLight01,
        fontSize = 14.sp,
        modifier = Modifier.padding(start = 16.dp, top = 6.dp, bottom = 16.dp),
    )
    HorizontalLine(Modifier.padding(horizontal = 16.dp))
}

/** A row of the settings screen: an icon, a title and an optional icon on the right. */
@Composable
fun SettingsRow(
    @DrawableRes icon: Int,
    title: String,
    onClick: () -> Unit,
    @DrawableRes trailingIcon: Int? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(24.dp))
        Text(
            text = title,
            color = OnLight01,
            fontSize = 16.sp,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
        )
        if (trailingIcon != null) Image(painterResource(trailingIcon), contentDescription = null, modifier = Modifier.size(24.dp))
    }
}
