package com.example.finalproject.component

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.R
import com.example.finalproject.model.DynamicAttributeItem
import com.example.finalproject.ui.theme.GlassStyles
import java.util.Calendar

@Composable
fun DynamicAttributeGrid(
    item: DynamicAttributeItem,
    onValueChange: (String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = item.key.uppercase(),
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp,
            color = Color(0xFFCBD5E1)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (item.type) {
                    AttributeType.TEXT -> {
                        OutlinedTextField(
                            value = item.value,
                            onValueChange = onValueChange,
                            placeholder = {
                                Text(
                                    text = stringResource(id = R.string.form_attr_value_placeholder),
                                    fontSize = 15.sp
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = GlassStyles.inputColors()
                        )
                    }

                    AttributeType.DATE -> {
                        val calendar = Calendar.getInstance()
                        val dateDialog = remember {
                            DatePickerDialog(
                                context,
                                { _, year, month, dayOfMonth ->
                                    val formattedDate = String.format("%02d/%02d/%d", dayOfMonth, month + 1, year)
                                    onValueChange(formattedDate)
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            )
                        }

                        OutlinedTextField(
                            value = item.value.ifBlank { "" },
                            onValueChange = {},
                            readOnly = true,
                            placeholder = {
                                Text(
                                    text = stringResource(id = R.string.form_attr_date_placeholder),
                                    fontSize = 15.sp
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                IconButton(onClick = { dateDialog.show() }) {
                                    Icon(
                                        imageVector = Icons.Default.DateRange,
                                        contentDescription = "FECHA",
                                        tint = Color(0xFF2EE6D6)
                                    )
                                }
                            },
                            colors = GlassStyles.inputColors()
                        )
                    }

                    AttributeType.STATUS -> {
                        StatusDropdownSelector(
                            selectedStatus = item.value.ifBlank { stringResource(id = R.string.status_none) },
                            onStatusSelected = { newStatus ->
                                onValueChange(newStatus)
                            },
                            options = listOf(
                                stringResource(id = R.string.status_none),
                                stringResource(id = R.string.status_saved),
                                stringResource(id = R.string.status_borrowed)
                            )
                        )
                    }
                }
            }
            ButtomDelete(
                onClick = onDelete
            )
        }
    }
}