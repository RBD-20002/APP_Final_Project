package com.example.finalproject.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalproject.R
import com.example.finalproject.ui.theme.GlassStyles

@Composable
fun FileActionButtons(
    onImportClick: () -> Unit,
    onExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonShape = RoundedCornerShape(12.dp)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedButton(
            onClick = onImportClick,
            modifier = Modifier
                .weight(1f)
                .height(46.dp),
            shape = buttonShape,
            border = BorderStroke(1.2.dp, GlassStyles.ImportButtonBorder),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = GlassStyles.ImportButtonSurface,
                contentColor = GlassStyles.ImportButtonText
            )
        ) {
            Text(
                text = stringResource(id = R.string.btn_import).uppercase(),
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                letterSpacing = 0.5.sp
            )
        }

        OutlinedButton(
            onClick = onExportClick,
            modifier = Modifier
                .weight(1f)
                .height(46.dp),
            shape = buttonShape,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = GlassStyles.ExportButtonSurface,
                contentColor = Color.White
            )
        ) {
            Text(
                text = stringResource(id = R.string.btn_export).uppercase(),
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}