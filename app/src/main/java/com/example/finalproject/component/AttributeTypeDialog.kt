package com.example.finalproject.component

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChecklistRtl
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.R
import com.example.finalproject.ui.theme.GlassStyles

enum class AttributeType(@StringRes val labelRes: Int, val icon: ImageVector) {
    TEXT(R.string.attr_type_text, Icons.Default.TextFields),
    DATE(R.string.attr_type_date, Icons.Default.DateRange),
    STATUS(R.string.attr_type_status, Icons.Default.ChecklistRtl)
}

@Composable
fun AttributeTypeDialog(
    onDismissRequest: () -> Unit,
    onTypeSelected: (AttributeType) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(id = R.string.attr_dialog_add_tittle),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = stringResource(id = R.string.attr_dialog_select_type),
            fontSize = 14.sp,
            color = GlassStyles.TextSecondary
        )

        AttributeType.entries.forEach { type ->
            TypeOptionCard(
                type = type,
                onClick = {
                    onTypeSelected(type)
                    onDismissRequest()
                }
            )
        }
    }
}

@Composable
private fun TypeOptionCard(
    type: AttributeType,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val optionShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(optionShape)
            .background(GlassStyles.InputSurface)
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.24f), shape = optionShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = type.icon,
                contentDescription = stringResource(id = type.labelRes),
                tint = GlassStyles.CyanAccent,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = stringResource(id = type.labelRes).uppercase(),
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                letterSpacing = 0.5.sp,
                color = Color.White
            )
        }
    }
}