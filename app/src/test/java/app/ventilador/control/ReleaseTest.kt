package app.ventilador.control

import app.ventilador.control.update.parseRelease
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ReleaseTest {
    private fun json(tag: String, asset: String) =
        """{"tag_name":"$tag","body":"Cambios\n","assets":[{"name":"$asset",
           "browser_download_url":"https://example.com/a.apk","digest":"sha256:abc"}]}"""

    @Test
    fun `lee la version publicada`() {
        val release = parseRelease(json("v1.0.12", "ventilador-1.0.12.apk"))!!
        assertEquals(12, release.build)
        assertEquals("1.0.12", release.name)
        assertEquals("Cambios", release.notes)
        assertEquals("abc", release.sha256)
    }

    @Test
    fun `ignora publicaciones sin apk o con otra numeracion`() {
        assertNull(parseRelease(json("v1.0.12", "notas.txt")))
        assertNull(parseRelease(json("prueba", "ventilador.apk")))
    }
}
