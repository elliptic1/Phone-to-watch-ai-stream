package com.tbse.ai.stream.watch.common

/**
 * Defines the Wear Data Layer paths for a streaming channel.
 *
 * Each streaming feature should define its own paths to avoid conflicts.
 * The phone uses [channelPath] to stream data, while the watch uses
 * [startPath] and [stopPath] to control the stream.
 *
 * ## Example
 * ```kotlin
 * object MyStreamPaths : WearStreamPaths {
 *     override val channelPath = "/my_feature/stream"
 *     override val startPath = "/my_feature/start"
 *     override val stopPath = "/my_feature/stop"
 * }
 * ```
 *
 * ## Architecture
 * - **Phone** → opens channel on [channelPath], streams data
 * - **Watch** → sends messages on [startPath]/[stopPath] to control stream
 */
interface WearStreamPaths {
    /**
     * The channel path for streaming data from phone to watch.
     *
     * Example: "/my_feature/stream"
     */
    val channelPath: String

    /**
     * Message path for watch to request stream start.
     *
     * Example: "/my_feature/start"
     */
    val startPath: String

    /**
     * Message path for watch to request stream stop.
     *
     * Example: "/my_feature/stop"
     */
    val stopPath: String
}
