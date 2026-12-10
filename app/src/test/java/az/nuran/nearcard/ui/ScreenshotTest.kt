package az.nuran.nearcard.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import az.nuran.nearcard.R
import az.nuran.nearcard.data.CardLink
import az.nuran.nearcard.data.Platform
import az.nuran.nearcard.data.Profile
import az.nuran.nearcard.ui.theme.Nearcard
import az.nuran.nearcard.ui.theme.NearcardTheme
import az.nuran.nearcard.ui.theme.TextStyles
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "az-w393dp-h852dp-xxhdpi")
class ScreenshotTest {

    @get:Rule
    val rule = createComposeRule()

    private val sample = Profile(
        name = "Nuran Əliyev",
        title = "Founder",
        company = "Compensafe",
        links = listOf(
            CardLink("1", Platform.LINKEDIN, "https://www.linkedin.com/in/nuran-eliyev"),
            CardLink("2", Platform.INSTAGRAM, "https://www.instagram.com/nuran.eliyev"),
            CardLink("3", Platform.GITHUB, "https://github.com/El1yeff1"),
            CardLink("4", Platform.WEBSITE, "https://linktr.ee/nuraneliyev", "Linktree"),
        ),
        activeId = "1",
    )

    private fun shot(name: String, dark: Boolean, content: @Composable () -> Unit) {
        rule.mainClock.autoAdvance = false
        rule.setContent { NearcardTheme(dark = dark) { content() } }
        rule.mainClock.advanceTimeBy(1200)
        rule.onRoot().captureRoboImage("../docs/screenshots/$name.png")
    }

    @Test fun homeDark() = shot("01_home_dark", true) {
        HomeScreen(sample, null, NfcHardware.READY, HomeActions(), glyphPhase = 0.32f)
    }

    @Test fun homeLight() = shot("02_home_light", false) {
        HomeScreen(sample, null, NfcHardware.READY, HomeActions(), glyphPhase = 0.32f)
    }

    @Test fun nfcOff() = shot("03_nfc_off", true) {
        HomeScreen(sample, null, NfcHardware.OFF, HomeActions())
    }

    @Test fun firstRun() = shot("04_first_run", false) {
        HomeScreen(Profile(), null, NfcHardware.READY, HomeActions())
    }

    @Test fun edit() = shot("05_edit_profile", true) {
        EditScreen(sample, null, EditActions())
    }

    @Test fun linkEditor() = shot("06_edit_link", true) {
        SheetFrame { LinkEditorContent(sample.links[0], { _, _, _ -> }, {}, {}) }
    }

    @Test fun qr() = shot("07_qr_code", true) {
        SheetFrame { QrSheetContent(sample) }
    }

    @Test fun tapped() = shot("08_card_shared", true) {
        Box {
            HomeScreen(sample, null, NfcHardware.READY, HomeActions(), glyphPhase = 0.32f)
            TapConfirmation(1L, {}, staticProgress = 1f)
        }
    }

    @Test fun exportLogo() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val d = ContextCompat.getDrawable(ctx, R.mipmap.ic_launcher)!!
        val full = 1296
        val src = Bitmap.createBitmap(full, full, Bitmap.Config.ARGB_8888)
        d.setBounds(0, 0, full, full)
        d.draw(Canvas(src))
        // Keep the central 72 of 108 units (the launcher safe area) and round the corners.
        val side = full * 2 / 3
        val crop = Bitmap.createBitmap(src, full / 6, full / 6, side, side)
        val out = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
        canvas.drawRoundRect(0f, 0f, side.toFloat(), side.toFloat(), side * 0.225f, side * 0.225f, paint)
        paint.xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(crop, 0f, 0f, paint)
        val target = java.io.File("../docs/assets/logo.png")
        target.parentFile?.mkdirs()
        target.outputStream().use { out.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun icon() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val d = ContextCompat.getDrawable(ctx, R.mipmap.ic_launcher)!!
        val px = 432
        val bmp = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        d.setBounds(0, 0, px, px)
        d.draw(Canvas(bmp))
        // Launchers show the central 72 of 108 units.
        val img = Bitmap.createBitmap(bmp, px / 6, px / 6, px * 2 / 3, px * 2 / 3).asImageBitmap()
        shot("09_app_icon", false) {
            Column(
                Modifier.fillMaxSize().background(Nearcard.colors.background).padding(40.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(28.dp), verticalAlignment = Alignment.CenterVertically) {
                    Image(img, null, Modifier.size(132.dp).clip(CircleShape))
                    Image(img, null, Modifier.size(132.dp).clip(RoundedCornerShape(34.dp)))
                }
                Spacer(Modifier.height(28.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    listOf(72, 56, 40).forEach { s -> Image(img, null, Modifier.size(s.dp).clip(CircleShape)) }
                }
                Spacer(Modifier.height(24.dp))
                Text("Nearcard", style = TextStyles.wordmark, color = Nearcard.colors.ink)
            }
        }
    }
}

@Composable
private fun SheetFrame(content: @Composable () -> Unit) {
    val c = Nearcard.colors
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)), contentAlignment = Alignment.BottomCenter) {
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(c.surface),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.padding(vertical = 14.dp).size(36.dp, 4.dp).clip(CircleShape).background(c.hairline))
            content()
        }
    }
}
