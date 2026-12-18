package com.lxy.videobasedemo.media.decoder

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaFormat
import android.net.Uri
import com.lxy.videobasedemo.media.BaseDecoder
import com.lxy.videobasedemo.media.IDecoderProgressListener
import com.lxy.videobasedemo.media.IExtractor
import com.lxy.videobasedemo.media.extractor.AudioExtractor
import com.lxy.videobasedemo.media.extractor.MMExtractor
import java.nio.ByteBuffer
import java.nio.ShortBuffer
import kotlin.math.min

class AudioDecoder(val context: Context, mediaAudioFilePath: Uri) : BaseDecoder
    (context,mediaAudioFilePath) {

    // 采样率
    private var mediaSampleRate = -1

    // 声音通道数量
    private var mediaChannels = 1

    // PCM采样位数
    private var mediaPCMEncodeBit = AudioFormat.ENCODING_PCM_16BIT

    // 音频播放器
    private var mediaAudioTrack: AudioTrack? = null

    // 音频输缓存
    private var mediaAudioOutTempBuf: ShortArray? = null

    override fun check(): Boolean {
        return true
    }

    override fun initExtractor(path: Uri): IExtractor {
        return AudioExtractor(context, path)
    }

    override fun initSpecParams(format: MediaFormat) {
        try {
            mediaChannels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            mediaSampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)

            mediaPCMEncodeBit = if (format.containsKey(MediaFormat.KEY_PCM_ENCODING)) {
                format.getInteger(MediaFormat.KEY_PCM_ENCODING)
            } else {
                // 没有这个参数，默认使用16位采样
                AudioFormat.ENCODING_PCM_16BIT
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun initRender(): Boolean {
        var channel = if (mediaChannels == 1) {
            // 单通道
            AudioFormat.CHANNEL_OUT_MONO
        } else {
            // 双通道
            AudioFormat.CHANNEL_OUT_STEREO
        }

        // 最小缓存区
        val minBufferSize = AudioTrack.getMinBufferSize(mediaSampleRate, channel, mediaPCMEncodeBit)
        mediaAudioOutTempBuf = ShortArray(minBufferSize / 2)

        mediaAudioTrack = AudioTrack(
            AudioManager.STREAM_MUSIC,//播放类型：音乐
            mediaSampleRate, //采样率
            channel, //通道
            mediaPCMEncodeBit, //采样位数
            minBufferSize, //缓冲区大小
            AudioTrack.MODE_STREAM
        ) //播放模式：数据流动态写入，另一种是一次性写入
        mediaAudioTrack?.apply { play() }
        return true
    }

    override fun configCodec(
        codec: MediaCodec, format: MediaFormat
    ): Boolean {
        codec.configure(format, null, null, 0)
        return true
    }

    override fun render(
        outputBuffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo
    ) {
        mediaAudioOutTempBuf?.size?.let {
            if (it < bufferInfo.size / 2) {
                mediaAudioOutTempBuf = ShortArray(bufferInfo.size / 2)
            }
        }
        outputBuffer.position(0)
        outputBuffer.asShortBuffer().get(mediaAudioOutTempBuf, 0, bufferInfo.size / 2)
        mediaAudioOutTempBuf?.let { it ->
            mediaAudioTrack?.apply {
                write(it, 0, bufferInfo.size / 2)
            }
        }
    }

    override fun doneDecode() {
        mediaAudioTrack?.apply {
            stop()
            release()
        }
    }

    override fun setProgressListener(listener: IDecoderProgressListener) {
        TODO("Not yet implemented")
    }

    companion object {
        private const val TAG = "AudioDecoder"
    }
}