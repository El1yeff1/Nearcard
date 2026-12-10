package az.nuran.nearcard.data

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import az.nuran.nearcard.nfc.NdefUri
import az.nuran.nearcard.nfc.Type4Tag
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/** Local-only storage. Nothing leaves the device. */
class ProfileStore private constructor(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("card", Context.MODE_PRIVATE)

    private val state = MutableStateFlow(load())
    val profile: StateFlow<Profile> = state

    fun update(transform: (Profile) -> Profile) {
        val next = transform(state.value)
        save(next)
        state.value = next
    }

    fun newId(): String = UUID.randomUUID().toString()

    /** The NDEF message the card currently shares, or null if sharing is off. */
    fun activeMessage(): ByteArray? {
        val p = state.value
        if (!p.sharing) return null
        val url = p.activeLink?.url ?: return null
        val msg = NdefUri.message(url)
        return if (msg.size <= Type4Tag.MAX_MESSAGE_SIZE) msg else null
    }

    val photoFile: File get() = File(context.filesDir, "photo.jpg")

    fun loadPhoto(): Bitmap? =
        if (photoFile.exists()) BitmapFactory.decodeFile(photoFile.path) else null

    fun setPhoto(uri: Uri): Boolean {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return false
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= 512 && bounds.outHeight / (sample * 2) >= 512) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val src = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return false
        val side = minOf(src.width, src.height)
        val square = Bitmap.createBitmap(src, (src.width - side) / 2, (src.height - side) / 2, side, side)
        val scaled = if (side > 512) Bitmap.createScaledBitmap(square, 512, 512, true) else square
        photoFile.outputStream().use { scaled.compress(Bitmap.CompressFormat.JPEG, 88, it) }
        update { it.copy(photoVersion = System.currentTimeMillis()) }
        return true
    }

    fun removePhoto() {
        photoFile.delete()
        update { it.copy(photoVersion = 0) }
    }

    private fun load(): Profile {
        val links = runCatching {
            val arr = JSONArray(prefs.getString(KEY_LINKS, "[]"))
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                CardLink(
                    id = o.getString("id"),
                    platform = Platform.fromKey(o.optString("platform")),
                    url = o.getString("url"),
                    label = o.optString("label"),
                )
            }
        }.getOrDefault(emptyList())
        return Profile(
            name = prefs.getString(KEY_NAME, "") ?: "",
            title = prefs.getString(KEY_TITLE, "") ?: "",
            company = prefs.getString(KEY_COMPANY, "") ?: "",
            photoVersion = prefs.getLong(KEY_PHOTO, 0),
            links = links,
            activeId = prefs.getString(KEY_ACTIVE, null),
            sharing = prefs.getBoolean(KEY_SHARING, true),
        )
    }

    private fun save(p: Profile) {
        val arr = JSONArray()
        p.links.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("platform", it.platform.key)
                    .put("url", it.url)
                    .put("label", it.label),
            )
        }
        prefs.edit()
            .putString(KEY_NAME, p.name)
            .putString(KEY_TITLE, p.title)
            .putString(KEY_COMPANY, p.company)
            .putLong(KEY_PHOTO, p.photoVersion)
            .putString(KEY_LINKS, arr.toString())
            .putString(KEY_ACTIVE, p.activeId)
            .putBoolean(KEY_SHARING, p.sharing)
            .apply()
    }

    companion object {
        private const val KEY_NAME = "name"
        private const val KEY_TITLE = "title"
        private const val KEY_COMPANY = "company"
        private const val KEY_PHOTO = "photo"
        private const val KEY_LINKS = "links"
        private const val KEY_ACTIVE = "active"
        private const val KEY_SHARING = "sharing"

        @Volatile
        private var instance: ProfileStore? = null

        fun get(context: Context): ProfileStore =
            instance ?: synchronized(this) {
                instance ?: ProfileStore(context.applicationContext).also { instance = it }
            }
    }
}
