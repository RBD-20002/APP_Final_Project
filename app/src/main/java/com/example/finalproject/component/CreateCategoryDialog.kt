package com.example.finalproject.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.finalproject.R
import com.example.finalproject.ui.theme.GlassStyles

data class CategoryIconOption(
    val id: String,
    val icon: ImageVector
)

@Composable
fun CreateCategoryDialog(
    onDismissRequest: () -> Unit,
    onConfirmation: (name: String, iconKey: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var categoryName by remember { mutableStateOf("") }

    val iconOptions = remember {
        listOf(
            CategoryIconOption("Clothing", Icons.Default.Checkroom),
            CategoryIconOption("Food", Icons.Default.Restaurant),
            CategoryIconOption("Tools", Icons.Default.Build),
            CategoryIconOption("Electronics", Icons.Default.Devices),
            CategoryIconOption("Health", Icons.Default.LocalHospital),
            CategoryIconOption("General", Icons.Default.Category)
        )
    }

    var selectedIcon by remember { mutableStateOf(iconOptions.first()) }
    val iconShape = RoundedCornerShape(12.dp)

    GlassDialog(
        onDismissRequest = onDismissRequest,
        title = stringResource(id = R.string.category_dialog_title),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            iconOptions.forEach { option ->
                val isSelected = option.id == selectedIcon.id
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(1f)
                        .clip(iconShape)
                        .background(
                            if (isSelected) GlassStyles.SelectedChipSurface else GlassStyles.InputSurface
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) GlassStyles.CyanAccent else Color.White.copy(alpha = 0.24f),
                            shape = iconShape
                        )
                        .clickable { selectedIcon = option },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = option.id,
                        modifier = Modifier.size(22.dp),
                        tint = if (isSelected) GlassStyles.MintTint else GlassStyles.TextMuted
                    )
                }
            }
        }

        CustomInputField(
            value = categoryName,
            onValueChange = { categoryName = it },
            placeholder = stringResource(id = R.string.category_dialog_name_title),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(2.dp))

        ActionButtons(
            onCancel = onDismissRequest,
            onSubmit = {
                if (categoryName.isNotBlank()) {
                    onConfirmation(categoryName.trim(), selectedIcon.id)
                }
            },
            cancelText = stringResource(id = R.string.btn_cancel),
            submitText = stringResource(id = R.string.btn_create),
            isSubmitEnabled = categoryName.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}