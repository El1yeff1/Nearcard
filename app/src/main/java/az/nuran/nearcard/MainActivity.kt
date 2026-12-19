package az.nuran.nearcard

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.nfc.NfcAdapter
import android.nfc.cardemulation.CardEmulation
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import az.nuran.nearcard.data.CardLink
import az.nuran.nearcard.data.ProfileStore
import az.nuran.nearcard.nfc.CardService
import az.nuran.nearcard.nfc.TapEvents
import az.nuran.nearcard.ui.EditActions
import az.nuran.nearcard.ui.EditScreen
import az.nuran.nearcard.ui.HomeActions
import az.nuran.nearcard.ui.HomeScreen
import az.nuran.nearcard.ui.LinkEditorContent
import az.nuran.nearcard.ui.NfcHardware
import az.nuran.nearcard.ui.QrSheetContent
import az.nuran.nearcard.ui.TapConfirmation
import az.nuran.nearcard.ui.theme.Nearcard
import az.nuran.nearcard.ui.theme.NearcardTheme

class MainActivity : ComponentActivity() {

    private val nfcState = mutableStateOf(NfcHardware.UNSUPPORTED)

    private val nfcReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = refreshNfc()
    }

    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) runCatching { ProfileStore.get(this).setPhoto(uri) }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val store = ProfileStore.get(this)
        refreshNfc()

        setContent {
            NearcardTheme {
                val profile by store.profile.collectAsState()
                val photo = remember(profile.photoVersion) {
                    if (profile.hasPhoto) store.loadPhoto()?.asImageBitmap() else null
                }
                val nfc by nfcState
                var screen by rememberSaveable { mutableStateOf("home") }
                var showQr by remember { mutableStateOf(false) }
                var editing by remember { mutableStateOf<CardLink?>(null) }
                var adding by remember { mutableStateOf(false) }
                var tapKey by remember { mutableStateOf(0L) }
                val cardScale = remember { Animatable(1f) }

                LaunchedEffect(Unit) {
                    TapEvents.reads.collect { t ->
                        tapKey = t
                        cardScale.animateTo(0.96f, tween(90))
                        cardScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                    }
                }

                BackHandler(enabled = screen == "edit") { screen = "home" }

                Box(Modifier.fillMaxSize()) {
                    AnimatedContent(
                        targetState = screen,
                        transitionSpec = {
                            val dir = if (targetState == "edit") 1 else -1
                            (fadeIn(tween(220)) + slideInHorizontally(tween(280)) { it / 8 * dir }) togetherWith
                                (fadeOut(tween(160)) + slideOutHorizontally(tween(280)) { -it / 8 * dir })
                        },
                        label = "screen",
                    ) { s ->
                        if (s == "home") {
                            HomeScreen(
                                profile, photo, nfc,
                                HomeActions(
                                    onEdit = { screen = "edit" },
                                    onAddLink = { adding = true },
                                    onSelectLink = { l -> store.update { it.copy(activeId = l.id) } },
                                    onToggleSharing = { on -> store.update { it.copy(sharing = on) } },
                                    onOpenNfcSettings = ::openNfcSettings,
                                    onShowQr = { showQr = true },
                                ),
                                cardScale = cardScale.value,
                            )
                        } else {
                            EditScreen(
                                profile, photo,
                                EditActions(
                                    onBack = { screen = "home" },
                                    onName = { v -> store.update { it.copy(name = v.take(60)) } },
                                    onTitle = { v -> store.update { it.copy(title = v.take(60)) } },
                                    onCompany = { v -> store.update { it.copy(company = v.take(60)) } },
                                    onPickPhoto = {
                                        pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onRemovePhoto = { store.removePhoto() },
                                    onAddLink = { adding = true },
                                    onEditLink = { editing = it },
                                ),
                            )
                        }
                    }

                    if (tapKey != 0L) {
                        TapConfirmation(tapKey, onFinished = { tapKey = 0L })
                    }
                }

                if (showQr) {
                    ModalBottomSheet(
                        onDismissRequest = { showQr = false },
                        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                        containerColor = Nearcard.colors.surface,
                    ) { QrSheetContent(profile) }
                }

                if (adding || editing != null) {
                    val target = editing
                    val close = { adding = false; editing = null }
                    ModalBottomSheet(
                        onDismissRequest = close,
                        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                        containerColor = Nearcard.colors.surface,
                    ) {
                        LinkEditorContent(
                            initial = target,
                            onSave = { platform, url, label ->
                                store.update { p ->
                                    if (target == null) {
                                        val link = CardLink(store.newId(), platform, url, label)
                                        p.copy(links = p.links + link, activeId = p.activeId ?: link.id)
                                    } else {
                                        p.copy(links = p.links.map {
                                            if (it.id == target.id) it.copy(platform = platform, url = url, label = label) else it
                                        })
                                    }
                                }
                                close()
                            },
                            onDelete = target?.let {
                                {
                                    store.update { p ->
                                        val rest = p.links.filterNot { l -> l.id == it.id }
                                        p.copy(links = rest, activeId = if (p.activeId == it.id) rest.firstOrNull()?.id else p.activeId)
                                    }
                                    close()
                                }
                            },
                            onCancel = close,
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshNfc()
        ContextCompat.registerReceiver(
            this, nfcReceiver, IntentFilter(NfcAdapter.ACTION_ADAPTER_STATE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        cardEmulation()?.let { runCatching { it.setPreferredService(this, ComponentName(this, CardService::class.java)) } }
    }

    override fun onPause() {
        cardEmulation()?.let { runCatching { it.unsetPreferredService(this) } }
        runCatching { unregisterReceiver(nfcReceiver) }
        super.onPause()
    }

    private fun cardEmulation(): CardEmulation? {
        val adapter = NfcAdapter.getDefaultAdapter(this) ?: return null
        if (!packageManager.hasSystemFeature(PackageManager.FEATURE_NFC_HOST_CARD_EMULATION)) return null
        return runCatching { CardEmulation.getInstance(adapter) }.getOrNull()
    }

    private fun refreshNfc() {
        val adapter = NfcAdapter.getDefaultAdapter(this)
        val hce = packageManager.hasSystemFeature(PackageManager.FEATURE_NFC_HOST_CARD_EMULATION)
        nfcState.value = when {
            adapter == null || !hce -> NfcHardware.UNSUPPORTED
            !adapter.isEnabled -> NfcHardware.OFF
            else -> NfcHardware.READY
        }
    }

    private fun openNfcSettings() {
        val intents = listOf(Intent(Settings.ACTION_NFC_SETTINGS), Intent(Settings.ACTION_WIRELESS_SETTINGS))
        for (i in intents) {
            if (runCatching { startActivity(i) }.isSuccess) return
        }
    }
}

