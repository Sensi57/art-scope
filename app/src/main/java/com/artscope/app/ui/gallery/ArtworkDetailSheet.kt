package com.artscope.app.ui.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.artscope.app.domain.model.Artwork
import com.artscope.app.ui.theme.ArtColors

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun ArtworkDetailSheet(
    artwork: Artwork,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = ArtColors.Surface,
        contentColor = ArtColors.Ivory,
        dragHandle = { BottomSheetDefaults.DragHandle(color = ArtColors.Outline) },
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(bottom = 28.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(artwork.fullUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = artwork.altText ?: artwork.title,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 460.dp)
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(ArtColors.SurfaceHigh),
            )

            Column(Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(20.dp))
                Text(
                    text = artwork.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ArtColors.Ivory,
                )
                artwork.artist?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ArtColors.Gold,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                artwork.artistInfo?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ArtColors.Muted,
                    )
                }

                val tags = listOfNotNull(artwork.date, artwork.origin, artwork.style)
                if (tags.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        tags.forEach { Tag(it) }
                    }
                }

                artwork.description?.let {
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ArtColors.Ivory.copy(alpha = 0.85f),
                    )
                }

                val facts = listOfNotNull(
                    artwork.medium?.let { "Medium" to it },
                    artwork.dimensions?.let { "Dimensions" to it },
                    artwork.department?.let { "Department" to it },
                    artwork.creditLine?.let { "Credit" to it },
                )
                if (facts.isNotEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        facts.forEach { (label, value) -> FactRow(label, value) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Tag(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = ArtColors.Gold,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(ArtColors.SurfaceHigh)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
private fun FactRow(label: String, value: String) {
    Row {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = ArtColors.Muted,
            modifier = Modifier
                .width(104.dp)
                .padding(top = 3.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = ArtColors.Ivory,
            modifier = Modifier.weight(1f),
        )
    }
}
