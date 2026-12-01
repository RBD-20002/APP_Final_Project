package com.example.finalproject.component

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.R
import com.example.finalproject.ui.theme.GlassStyles

@Composable
fun DeleteConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = stringResource(id = R.string.dialog_delete_title),
    description: String? = stringResource(id = R.string.dialog_delete_description)
) {
    GlassDialog(
        onDismissRequest = onDismiss,
        title = title,
        modifier = modifier
    ) {
        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                fontSize = 14.sp,
                color = GlassStyles.TextSecondary
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        ActionButtons(
            cancelText = stringResource(id = R.string.btn_cancel),
            submitText = stringResource(id = R.string.btn_delete),
            onCancel = onDismiss,
            onSubmit = onConfirm,
            modifier = Modifier.fillMaxWidth()
        )
    }
}