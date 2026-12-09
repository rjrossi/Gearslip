package app.seb3thehacker.gearslip.speech

import java.io.File
import java.io.InputStream
import java.security.MessageDigest

/**
 * The exact files each speech model is made of: a SHA-256 and a size per file. A model file is
 * parsed by native code (sherpa-onnx), so nothing is used unless it matches, whether it was
 * downloaded or copied in from the phone's storage. A file with no entry here is refused.
 */
object ModelPins {
    class Pin(val sha256: String, val bytes: Long)

    /** Keyed "<model id>/<file name>". */
    internal var table: Map<String, Pin> = ModelPinTable.PINS

    fun pin(model: SpeechModels.Model, file: String): Pin? = table["${model.id}/$file"]

    /** Hex SHA-256 of [input], read to the end. */
    fun sha256(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(256 * 1024)
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            digest.update(buffer, 0, n)
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** Throws a readable message unless [file] is exactly the pinned [name] of [model]. */
    fun verify(model: SpeechModels.Model, name: String, file: File) {
        val pin = pin(model, name) ?: throw IllegalStateException("$name of ${model.label} has no pinned hash, so it is refused")
        check(file.length() == pin.bytes) { "$name is not the expected model file (wrong size)" }
        val actual = file.inputStream().use { sha256(it) }
        check(actual == pin.sha256) { "$name is not the expected model file (its SHA-256 does not match)" }
    }
}
