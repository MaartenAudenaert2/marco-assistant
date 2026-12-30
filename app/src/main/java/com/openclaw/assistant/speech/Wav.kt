package com.openclaw.assistant.speech

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** 16-bit mono PCM as a WAV file. */
fun wavOf(samples: ShortArray, sampleRate: Int): ByteArray {
    val data = samples.size * 2
    val out = ByteBuffer.allocate(44 + data).order(ByteOrder.LITTLE_ENDIAN)
    out.put("RIFF".toByteArray()).putInt(36 + data).put("WAVE".toByteArray())
    out.put("fmt ".toByteArray()).putInt(16).putShort(1).putShort(1)
    out.putInt(sampleRate).putInt(sampleRate * 2).putShort(2).putShort(16)
    out.put("data".toByteArray()).putInt(data)
    for (sample in samples) out.putShort(sample)
    return out.array()
}
