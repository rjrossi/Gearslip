package app.seb3thehacker.gearslip

import app.seb3thehacker.gearslip.speech.ModelPins
import app.seb3thehacker.gearslip.speech.SpeechModels
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class ModelPinsTest {
    private val model = SpeechModels.Model.KROKO
    private lateinit var file: File
    private lateinit var saved: Map<String, ModelPins.Pin>

    @Before fun setUp() {
        file = File.createTempFile("model", ".onnx").apply { writeText("pretend model") }
        saved = ModelPins.table
    }

    @After fun tearDown() {
        ModelPins.table = saved
        file.delete()
    }

    private fun pinFor(text: String) = ModelPins.Pin(ModelPins.sha256(text.byteInputStream()), text.length.toLong())

    @Test fun `a matching file passes`() {
        ModelPins.table = mapOf("${model.id}/encoder.onnx" to pinFor("pretend model"))
        ModelPins.verify(model, "encoder.onnx", file)
    }

    @Test fun `a changed file is refused`() {
        ModelPins.table = mapOf("${model.id}/encoder.onnx" to pinFor("pretend modeX"))
        val e = assertThrows(IllegalStateException::class.java) { ModelPins.verify(model, "encoder.onnx", file) }
        assertEquals(true, e.message!!.contains("SHA-256"))
    }

    @Test fun `a file of the wrong size is refused`() {
        ModelPins.table = mapOf("${model.id}/encoder.onnx" to pinFor("short"))
        assertThrows(IllegalStateException::class.java) { ModelPins.verify(model, "encoder.onnx", file) }
    }

    @Test fun `a file with no pin is refused`() {
        ModelPins.table = emptyMap()
        assertThrows(IllegalStateException::class.java) { ModelPins.verify(model, "encoder.onnx", file) }
    }

    @Test fun `every file of every model has a pin`() {
        for (m in SpeechModels.Model.entries) for (name in m.files) {
            assertEquals("${m.id}/$name", true, saved["${m.id}/$name"] != null)
        }
    }
}
