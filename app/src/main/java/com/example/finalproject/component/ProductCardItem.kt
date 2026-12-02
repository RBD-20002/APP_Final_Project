package com.example.finalproject.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.finalproject.R
import com.example.finalproject.ui.theme.GlassStyles

@Composable
fun ProductCardItem(
    title: String,
    quantity: Int,
    location: String,
    price: Double,
    status: String?,
    imageUrl: String?,
    attributes: Map<String, String>,
    onClick: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(GlassStyles.Background)
            .border(width = 1.dp, brush = GlassStyles.Border, shape = cardShape)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(GlassStyles.ThumbnailSurface),
                contentAlignment = Alignment.Center
            ) {
                if (!imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = stringResource(id = R.string.content_descrip_image),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = stringResource(id = R.string.content_descrip_image),
                        tint = GlassStyles.PlaceholderIconTint,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title.uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Text(
                        text = stringResource(id = R.string.card_quantity_format, quantity),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = GlassStyles.TextSecondary,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }

                Text(
                    text = stringResource(id = R.string.card_location_format, location.uppercase()),
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = GlassStyles.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = stringResource(id = R.string.card_price_format, price.toString()),
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = GlassStyles.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val validStatus =
                    status?.takeIf { it.isNotBlank() && it != "NONE" && it != "NINGUNO" }
                val firstAttr = attributes.entries.firstOrNull()
                val bottomText = when {
                    validStatus != null -> stringResource(
                        id = R.string.card_status_format,
                        validStatus.uppercase()
                    )
                    firstAttr != null -> stringResource(
                        id = R.string.card_attr_format,
                        firstAttr.key.uppercase(),
                        firstAttr.value.uppercase()
                    )
                    else -> null
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {
                        if (bottomText != null) {
                            Text(
                                text = bottomText,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                color = GlassStyles.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    CounterButtons(
                        onDecrease = onDecrease,
                        onIncrease = onIncrease,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}