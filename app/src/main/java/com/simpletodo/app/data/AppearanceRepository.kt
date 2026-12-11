package com.simpletodo.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class AppThemeMode(val label: String) {
    LIGHT("Apple Light"),
    DARK("Apple Dark"),
    SYSTEM("System")
}

data class AppearanceSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val backgroundPath: String? = null,
    val backgroundDim: Float = 0.45f,
    val backgroundVersion: Long = 0L
)

class AppearanceRepository private constructor(private val appContext: Context) {

    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val backgroundFile = File(appContext.filesDir, BACKGROUND_FILENAME)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppearanceSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppearanceSettings {
        val modeName = prefs.getString(KEY_THEME_MODE, AppThemeMode.LIGHT.name)
        val themeMode = runCatching {
            AppThemeMode.valueOf(modeName ?: AppThemeMode.LIGHT.name)
        }.getOrDefault(AppThemeMode.LIGHT)

        val savedPath = prefs.getString(KEY_BG_PATH, null)
        val validPath = if (savedPath != null && File(savedPath).exists()) savedPath else null
        val dim = prefs.getFloat(KEY_BG_DIM, 0.45f).coerceIn(0.10f, 0.85f)
        val version = prefs.getLong(KEY_BG_VERSION, 0L)

        return AppearanceSettings(
            themeMode = themeMode,
            backgroundPath = validPath,
            backgroundDim = dim,
            backgroundVersion = version
        )
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setBackgroundDim(dim: Float) {
        val clamped = dim.coerceIn(0.10f, 0.85f)
        prefs.edit().putFloat(KEY_BG_DIM, clamped).apply()
        _settings.value = _settings.value.copy(backgroundDim = clamped)
    }

    /**
     * Copies the picked URI once to a private temp file before decoding so OEM Gallery
     * ContentProviders that only allow single-read streams never fail.
     */
    suspend fun saveBackgroundFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val rawTempFile = File(appContext.filesDir, "raw_bg_upload.tmp")
        val outTempFile = File(appContext.filesDir, "$BACKGROUND_FILENAME.tmp")
        try {
            val copied = appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(rawTempFile).use { output ->
                    input.copyTo(output)
                }
                true
            } ?: false

            if (!copied || !rawTempFile.exists() || rawTempFile.length() <= 0L) {
                return@withContext false
            }

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(rawTempFile.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return@withContext false
            }

            val rotationDegrees = runCatching {
                val exif = ExifInterface(rawTempFile.absolutePath)
                when (
                    exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                ) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            }.getOrDefault(0f)

            val sampleSize = calculateInSampleSize(
                bounds.outWidth,
                bounds.outHeight,
                MAX_DIM_PX,
                MAX_DIM_PX
            )
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeFile(rawTempFile.absolutePath, decodeOpts)
                ?: return@withContext false

            val finalBitmap = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(
                    decoded,
                    0,
                    0,
                    decoded.width,
                    decoded.height,
                    matrix,
                    true
                ).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            FileOutputStream(outTempFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            finalBitmap.recycle()

            if (backgroundFile.exists()) {
                backgroundFile.delete()
            }
            if (!outTempFile.renameTo(backgroundFile)) {
                outTempFile.copyTo(backgroundFile, overwrite = true)
            }

            val nextVersion = System.currentTimeMillis()
            prefs.edit()
                .putString(KEY_BG_PATH, backgroundFile.absolutePath)
                .putLong(KEY_BG_VERSION, nextVersion)
                .apply()

            _settings.value = _settings.value.copy(
                backgroundPath = backgroundFile.absolutePath,
                backgroundVersion = nextVersion
            )
            true
        } catch (_: Throwable) {
            false
        } finally {
            rawTempFile.delete()
            outTempFile.delete()
        }
    }

    suspend fun clearBackground() = withContext(Dispatchers.IO) {
        if (backgroundFile.exists()) {
            backgroundFile.delete()
        }
        val nextVersion = System.currentTimeMillis()
        prefs.edit()
            .remove(KEY_BG_PATH)
            .putLong(KEY_BG_VERSION, nextVersion)
            .apply()
        _settings.value = _settings.value.copy(
            backgroundPath = null,
            backgroundVersion = nextVersion
        )
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    companion object {
        private const val PREFS_NAME = "nikola_appearance_v2"
        private const val BACKGROUND_FILENAME = "custom_background.jpg"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_BG_PATH = "background_path"
        private const val KEY_BG_DIM = "background_dim"
        private const val KEY_BG_VERSION = "background_version"
        private const val MAX_DIM_PX = 1600

        @Volatile
        private var instance: AppearanceRepository? = null

        fun getInstance(context: Context): AppearanceRepository {
            return instance ?: synchronized(this) {
                instance ?: AppearanceRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
