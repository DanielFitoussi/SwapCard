package com.danielfitoussi.swapcard.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.danielfitoussi.swapcard.R
import com.danielfitoussi.swapcard.domain.Password
import com.danielfitoussi.swapcard.ui.PreviewSurface
import com.danielfitoussi.swapcard.ui.theme.ThemePreviews
import com.danielfitoussi.swapcard.ui.theme.spacing

// A made-up password for the previews.
private const val PREVIEW_PASSWORD_LENGTH = 8
internal val PREVIEW_PASSWORD = Password("x".repeat(PREVIEW_PASSWORD_LENGTH))

@Composable
internal fun NameField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = stringResource(R.string.profile_name_label)) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentType = ContentType.PersonFullName }
    )
}

@Composable
internal fun EmailField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = stringResource(R.string.account_email_label)) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentType = ContentType.EmailAddress }
    )
}

// Whether the password shows is not saved: a rotation hides it again.
@Composable
internal fun PasswordField(
    input: PasswordInput,
    onValueChange: (Password) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isShown by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = input.value.value,
        onValueChange = { onValueChange(Password(it)) },
        label = { Text(text = stringResource(R.string.account_password_label)) },
        enabled = input.isEnabled,
        singleLine = true,
        visualTransformation = if (isShown) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        trailingIcon = {
            IconButton(onClick = { isShown = !isShown }, enabled = input.isEnabled) {
                Icon(
                    painter = painterResource(if (isShown) R.drawable.ic_visibility_off else R.drawable.ic_visibility),
                    contentDescription = stringResource(
                        if (isShown) R.string.action_hide_password else R.string.action_show_password
                    )
                )
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentType = if (input.isNew) ContentType.NewPassword else ContentType.Password }
    )
}

@ThemePreviews
@Composable
private fun AccountFieldsPreview() {
    PreviewSurface {
        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.m)) {
            NameField("Alex Rivera", onValueChange = {}, enabled = true)
            EmailField("alex@example.com", onValueChange = {}, enabled = true)
            PasswordField(
                PasswordInput(PREVIEW_PASSWORD, isEnabled = true, isNew = false),
                onValueChange = {},
                onDone = {}
            )
        }
    }
}
