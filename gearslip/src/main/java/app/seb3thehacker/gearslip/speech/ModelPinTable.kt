package app.seb3thehacker.gearslip.speech

/** Hashes of the model files at the revisions below, taken from Hugging Face; see [ModelPins]. */
internal object ModelPinTable {
    /** The Hugging Face commit each download is pinned to (Parakeet small is pinned in [SpeechModels.Model]). */
    val REVISIONS: Map<String, String> = mapOf(
        "kroko-en" to "572aaf4e2e0c603c3fc2a574d096e755a178faa1",
        "canary-180m-en" to "9077164e0d3dd1d5353743e89ceaa1d3a770838c",
        "parakeet-0.6b-en" to "84b478d541cdbf0c296a7ab5f1e20a6f8f998114",
    )

    val PINS: Map<String, ModelPins.Pin> = mapOf(
        "kroko-en/encoder.onnx" to ModelPins.Pin("d4881c57449d581e0770fd53fa66c2fdc6cd167d92ece7c715e603defc96d9d4", 70092599L),
        "kroko-en/decoder.onnx" to ModelPins.Pin("455ba38466fce8d5a57e7db68a323b684079ca4d9e1dd93a740d9b2429aae3b1", 617488L),
        "kroko-en/joiner.onnx" to ModelPins.Pin("d406f616736350e2a7df3e39398b78eb2fc1a2ca6973a19d3853fa3227e25b52", 336817L),
        "kroko-en/tokens.txt" to ModelPins.Pin("396dbeb5f4858875690716084f54e90d339679d0ba3e6b5b584f3d7589254d2d", 6310L),
        "parakeet-110m-en/encoder.int8.onnx" to ModelPins.Pin("0f35509ddeb9b39002fb077d979a9fe74f06eb0bc4dd5c34f512f82e5111d657", 131113202L),
        "parakeet-110m-en/decoder.int8.onnx" to ModelPins.Pin("f7c331c5504c2e593c76ed22b728e3f554af6c4a383dde862e719ced08b1da19", 3955863L),
        "parakeet-110m-en/joiner.int8.onnx" to ModelPins.Pin("bf7dff69e9f2cdbe9943d70da358f38b361c115ba0105bae7e908e0d6ec782f6", 1411403L),
        "parakeet-110m-en/tokens.txt" to ModelPins.Pin("450e56bd2f036fe5b6aa821865838cc5aa9d8b0106134ce9a9ba0664abe6cd10", 9953L),
        "canary-180m-en/encoder.int8.onnx" to ModelPins.Pin("7a75b4e2a5857a6dcc0819503bbe3fad66943db4a3ccf21d3f27c633667d303f", 132678643L),
        "canary-180m-en/decoder.int8.onnx" to ModelPins.Pin("e41a2ab9c0c2fe81a1e8ade5a45fb02a74bc4db7d1f91b89a54a25e2cf79cba2", 74437848L),
        "canary-180m-en/tokens.txt" to ModelPins.Pin("2dae6fc7815f9640645e0c765522b278ee0cef49b482d91f6913e334628d3e77", 53555L),
        "parakeet-0.6b-en/encoder.int8.onnx" to ModelPins.Pin("92a10bd9c23936ea0566c29f963bc57c2a5df4261b6a8921c39abea66557ca8b", 652282309L),
        "parakeet-0.6b-en/decoder.int8.onnx" to ModelPins.Pin("4d097bae3bac5c96018d5293ba39f1b657296102b142affda40378f38b020f41", 7257753L),
        "parakeet-0.6b-en/joiner.int8.onnx" to ModelPins.Pin("77a29f3e5ac7d37074e0af465391b80f314015d5b97f0f90c6c7767f1d56f428", 1739080L),
        "parakeet-0.6b-en/tokens.txt" to ModelPins.Pin("ec182b70dd42113aff6c5372c75cac58c952443eb22322f57bbd7f53977d497d", 9384L),
    )
}
