package com.example.finalproject.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.R
import com.example.finalproject.ui.theme.GlassStyles

@Composable
fun AttributeTitleDialog(
    onDismissRequest: () -> Unit,
    onConfirmTitle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var attributeTitle by remember { mutableStateOf("") }

    GlassDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(id = R.string.attr_dialog_new_title),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = stringResource(id = R.string.attr_dialog_new_desc),
            fontSize = 14.sp,
            color = GlassStyles.TextSecondary
        )

        CustomInputField(
            value = attributeTitle,
            onValueChange = { attributeTitle = it },
            placeholder = stringResource(id = R.string.attr_dialog_placeholder_ej),
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Icono lápiz",
                    tint = GlassStyles.CyanAccent
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        ActionButtons(
            cancelText = stringResource(R.string.btn_cancel),
            submitText = stringResource(R.string.btn_create),
            onCancel = onDismissRequest,
            onSubmit = {
                if (attributeTitle.isNotBlank()) {
                    onConfirmTitle(attributeTitle.trim())
                    onDismissRequest()
                }
            },
            isSubmitEnabled = attributeTitle.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}