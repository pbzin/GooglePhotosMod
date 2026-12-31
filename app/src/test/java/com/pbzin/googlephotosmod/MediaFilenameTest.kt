package com.pbzin.googlephotosmod

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaFilenameTest {
    @Test fun photoFormats() {
        for (name in listOf("IMG_123.jpg", "Álbum 1.PNG", "photo.HEIC", "DSC0001.DNG", "picture.webp")) {
            assertEquals(name, MediaFilename.validated(name, false))
        }
    }

    @Test fun previousVideoFormats() {
        for (extension in listOf("mp4", "mkv", "avi", "mov", "webm", "m4v", "3gp", "ts")) {
            val name = "episode.01.$extension"
            assertEquals(name, MediaFilename.validated(name, true))
            assertNull(MediaFilename.validated(name, false))
        }
        assertNull(MediaFilename.validated("IMG_001.jpg", true))
    }

    @Test fun missingAndUnrelatedMetadata() {
        for (name in listOf(null, "", "no title", ".jpg", "name.jpg\nother", "not-an-image.txt", "a".repeat(261) + ".jpg")) {
            assertNull(MediaFilename.validated(name, false))
        }
        assertEquals("photo.jpg", MediaFilename.validated(" photo.jpg ", false))
    }
}
