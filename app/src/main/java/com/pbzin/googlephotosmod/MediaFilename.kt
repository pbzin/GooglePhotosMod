package com.pbzin.googlephotosmod

/** Accept only a filename of the expected media type from Photos' filename feature. */
internal object MediaFilename {
    private val videoExtensions = setOf("mp4", "mkv", "avi", "mov", "webm", "m4v", "3gp", "ts")
    private val imageExtensions = setOf(
        "jpg", "jpeg", "jpe", "png", "webp", "gif", "heic", "heif", "avif",
        "bmp", "tif", "tiff", "dng", "raw", "arw", "cr2", "cr3", "nef", "nrw",
        "orf", "raf", "rw2", "pef", "srw"
    )

    fun validated(value: String?, isVideo: Boolean): String? {
        val name = value?.trim() ?: return null
        if (name.isEmpty() || name.length > 260 || name.contains('\n') || name.contains('\r')) return null
        val dot = name.lastIndexOf('.')
        if (dot <= 0 || dot == name.lastIndex) return null
        val extension = name.substring(dot + 1).lowercase(java.util.Locale.ROOT)
        val allowed = if (isVideo) videoExtensions else imageExtensions
        return name.takeIf { extension in allowed }
    }
}
