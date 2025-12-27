# Phone-to-Watch AI Stream

Stream AI/LLM output from Android phone to Wear OS watch using Kotlin coroutines.

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)

## Overview

This library makes it easy to stream data from your Android phone app to a Wear OS watch app using the Wear Data Layer. It's designed for streaming on-device AI output (TTS audio, LLM text, etc.) but works for any data type.

### Architecture Philosophy

- **Phone** = AI compute hub (leverages powerful phone chips)
- **Watch** = thin client (receives and displays/plays data)
- **Future-proof**: Better phone chips = better output with no code changes

## Features

- Generic `<T>` type support for streaming any data
- Kotlin Flow-based API
- Auto-reconnection on stale streams
- Built-in serializers for bytes and strings
- Easy custom serializer support
- Proper lifecycle management and cleanup

## Installation

Add the JitPack repository to your settings.gradle.kts:

```kotlin
dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://jitpack.io") }
    }
}
```

Add dependencies to your modules:

```kotlin
// Phone app
dependencies {
    implementation("com.github.elliptic1.Phone-to-watch-ai-stream:phone-stream:1.0.0")
}

// Watch app
dependencies {
    implementation("com.github.elliptic1.Phone-to-watch-ai-stream:watch-stream:1.0.0")
}
```

## Quick Start

### 1. Define Your Stream Paths

Create a shared object defining the channel and message paths:

```kotlin
// In shared/common code accessible to both apps
object MyAIPaths : WearStreamPaths {
    override val channelPath = "/my_ai/stream"
    override val startPath = "/my_ai/start"
    override val stopPath = "/my_ai/stop"
}
```

### 2. Phone Side (Transmitter)

Set up a service to handle streaming when the watch requests it:

```kotlin
class MyStreamService : Service() {
    private lateinit var transmitter: WearStreamTransmitter<String>
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    override fun onCreate() {
        super.onCreate()
        transmitter = WearStreamTransmitter(
            paths = MyAIPaths,
            channelClient = Wearable.getChannelClient(this),
            scope = serviceScope,
            serializer = StringSerializer,
        )

        // Listen for start/stop messages from watch
        Wearable.getMessageClient(this).addListener { event ->
            when (event.path) {
                MyAIPaths.startPath -> startStreaming(event.sourceNodeId)
                MyAIPaths.stopPath -> transmitter.stopStream(event.sourceNodeId)
            }
        }
    }

    private fun startStreaming(nodeId: String) {
        serviceScope.launch {
            val aiOutputFlow = generateAIContent() // Your AI generation logic
            transmitter.startStream(nodeId, aiOutputFlow)
        }
    }

    override fun onDestroy() {
        transmitter.stopAll()
        super.onDestroy()
    }
}
```

### 3. Watch Side (Client)

Collect the data stream in your watch app:

```kotlin
class MyWatchViewModel(context: Context) : ViewModel() {
    private val client = WearStreamClient<String>(
        context = context,
        paths = MyAIPaths,
        serializer = StringSerializer,
    )

    val aiOutput = client.dataStream()
        .catch { e ->
            if (e is WearStreamException) {
                // Handle no phone connected
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(), "")
}
```

## Use Cases

### Stream LLM Text Responses

```kotlin
// Phone: Stream text chunks from on-device LLM
val llmFlow = flow {
    llm.generate(prompt).collect { chunk ->
        emit(chunk.text)
    }
}
transmitter.startStream(nodeId, llmFlow)

// Watch: Display streaming text
client.dataStream().collect { chunk ->
    textBuilder.append(chunk)
    updateUI(textBuilder.toString())
}
```

### Stream TTS Audio

```kotlin
// Phone: Stream audio chunks from TTS engine
val audioFlow = flow {
    ttsEngine.synthesize(text).collect { audioChunk ->
        emit(audioChunk) // ByteArray
    }
}
val transmitter = WearStreamTransmitter(paths, channelClient, scope, ByteArraySerializer)
transmitter.startStream(nodeId, audioFlow)

// Watch: Play audio chunks
val client = WearStreamClient(context, paths, ByteArraySerializer)
client.dataStream().collect { audioChunk ->
    audioPlayer.playChunk(audioChunk)
}
```

### Custom Data Types

```kotlin
// Define a custom serializer
object MyDataSerializer : StreamSerializer<MyData> {
    override fun serialize(item: MyData): ByteArray {
        return Json.encodeToString(item).toByteArray(Charsets.UTF_8)
    }

    override fun deserialize(bytes: ByteArray): MyData {
        return Json.decodeFromString(bytes.toString(Charsets.UTF_8))
    }
}

// Use with transmitter/client
val transmitter = WearStreamTransmitter(paths, channelClient, scope, MyDataSerializer)
val client = WearStreamClient(context, paths, MyDataSerializer)
```

## API Reference

### WearStreamPaths

Interface for defining channel and message paths:

```kotlin
interface WearStreamPaths {
    val channelPath: String  // For streaming data
    val startPath: String    // Watch → Phone: start streaming
    val stopPath: String     // Watch → Phone: stop streaming
}
```

### WearStreamTransmitter (Phone)

```kotlin
class WearStreamTransmitter<T>(
    paths: WearStreamPaths,
    channelClient: ChannelClient,
    scope: CoroutineScope,
    serializer: StreamSerializer<T>,
) {
    suspend fun startStream(nodeId: String, dataFlow: Flow<T>)
    fun stopStream(nodeId: String)
    fun stopAll()
    fun isStreaming(nodeId: String): Boolean
}
```

### WearStreamClient (Watch)

```kotlin
class WearStreamClient<T>(
    context: Context,
    paths: WearStreamPaths,
    serializer: StreamSerializer<T>,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    fun dataStream(): Flow<T>
}
```

### Built-in Serializers

- `ByteArraySerializer` - Pass-through for binary data
- `StringSerializer` - UTF-8 text encoding

## Requirements

- Android SDK 21+ (phone)
- Android SDK 26+ (watch / Wear OS)
- Kotlin 1.9+
- Coroutines 1.7+

## License

```
Copyright 2024 TBSE

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```
