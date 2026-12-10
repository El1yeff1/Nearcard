package az.nuran.nearcard.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import az.nuran.nearcard.R
import az.nuran.nearcard.data.CardLink
import az.nuran.nearcard.data.Profile
import az.nuran.nearcard.ui.components.PlatformMark
import az.nuran.nearcard.ui.theme.Nearcard
import az.nuran.nearcard.ui.theme.TextStyles

class EditActions(
    val onBack: () -> Unit = {},
    val onName: (String) -> Unit = {},
    val onTitle: (String) -> Unit = {},
    val onCompany: (String) -> Unit = {},
    val onPickPhoto: () -> Unit = {},
    val onRemovePhoto: () -> Unit = {},
    val onAddLink: () -> Unit = {},
    val onEditLink: (CardLink) -> Unit = {},
)

@Composable
fun EditScreen(profile: Profile, photo: ImageBitmap?, actions: EditActions) {
    val c = Nearcard.colors
    Column(
        Modifier
            .fillMaxSize()
            .background(c.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(actions.onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back), tint = c.ink)
            }
            Text(stringResource(R.string.profile), style = TextStyles.wordmark, color = c.ink, modifier = Modifier.weight(1f))
            QuietButton(stringResource(R.string.done), actions.onBack)
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
        ) {
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(76.dp)
                        .border(1.dp, c.accent.copy(alpha = 0.5f), CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(c.surfaceRaised)
                        .clickable(onClick = actions.onPickPhoto),
                    contentAlignment = Alignment.Center,
                ) {
                    if (photo != null) {
                        Image(photo, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Text(
                            profile.initials.ifBlank { "+" },
                            style = TextStyles.wordmark.copy(fontSize = 24.sp),
                            color = c.accent,
                        )
                    }
                }
                Spacer(Modifier.width(18.dp))
                Column {
                    GhostButton(actions.onPickPhoto) {
                        Text(stringResource(if (photo != null) R.string.photo_change else R.string.photo_add), style = TextStyles.bodyMedium)
                    }
                    if (photo != null) QuietButton(stringResource(R.string.photo_remove), actions.onRemovePhoto)
                }
            }
            Spacer(Modifier.height(26.dp))
            NearcardField(profile.name, actions.onName, stringResource(R.string.field_name), Modifier.fillMaxWidth(), capitalize = true)
            Spacer(Modifier.height(10.dp))
            NearcardField(profile.title, actions.onTitle, stringResource(R.string.field_title), Modifier.fillMaxWidth(), capitalize = true)
            Spacer(Modifier.height(10.dp))
            NearcardField(profile.company, actions.onCompany, stringResource(R.string.field_company), Modifier.fillMaxWidth(), capitalize = true)

            Spacer(Modifier.height(32.dp))
            Text(stringResource(R.string.links_header), style = TextStyles.overline, color = c.inkMuted)
            Spacer(Modifier.height(12.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.surface)
                    .border(1.dp, c.hairline, RoundedCornerShape(22.dp)),
            ) {
                profile.links.forEachIndexed { i, link ->
                    if (i > 0) Box(Modifier.padding(start = 72.dp).fillMaxWidth().height(1.dp).background(c.hairline))
                    Row(
                        Modifier.fillMaxWidth().clickable { actions.onEditLink(link) }.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PlatformMark(link.platform, c.surfaceRaised, c.ink)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(link.title, style = TextStyles.bodyMedium, color = c.ink)
                            Text(link.display, style = TextStyles.small, color = c.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.inkFaint)
                    }
                }
                if (profile.links.isNotEmpty()) Box(Modifier.fillMaxWidth().height(1.dp).background(c.hairline))
                Row(
                    Modifier.fillMaxWidth().clickable(onClick = actions.onAddLink).padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(40.dp).border(1.dp, c.hairline, CircleShape), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Add, null, tint = c.accent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Text(stringResource(R.string.new_link), style = TextStyles.bodyMedium, color = c.accent)
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}
