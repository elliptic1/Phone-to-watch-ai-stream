package com.tbse.ai.stream.watch.common

/**
 * Serializer for converting data items to/from bytes for streaming.
 *
 * Implement this interface to stream custom data types between phone and watch.
 *
 * ## Example
 * ```kotlin
 * object MyDataSerializer : StreamSerializer<MyData> {
 *     override fun serialize(item: MyData): ByteArray {
 *         return Json.encodeToString(item).toByteArray(Charsets.UTF_8)
 *     }
 *     override fun deserialize(bytes: ByteArray): MyData {
 *         return Json.decodeFromString(bytes.toString(Charsets.UTF_8))
 *     }
 * }
 * ```
 *
 * @param T The type of data to serialize/deserialize
 */
interface StreamSerializer<T> {
    /**
     * Convert a data item to bytes for transmission.
     */
    fun serialize(item: T): ByteArray

    /**
     * Convert received bytes back to a data item.
     */
    fun deserialize(bytes: ByteArray): T
}

/**
 * Serializer for raw byte arrays (pass-through).
 *
 * Use this for streaming binary data like audio chunks or images.
 */
object ByteArraySerializer : StreamSerializer<ByteArray> {
    override fun serialize(item: ByteArray): ByteArray = item
    override fun deserialize(bytes: ByteArray): ByteArray = bytes
}

/**
 * Serializer for text strings (UTF-8 encoding).
 *
 * Use this for streaming text data like chat messages or LLM responses.
 */
object StringSerializer : StreamSerializer<String> {
    override fun serialize(item: String): ByteArray = item.toByteArray(Charsets.UTF_8)
    override fun deserialize(bytes: ByteArray): String = bytes.toString(Charsets.UTF_8)
}
