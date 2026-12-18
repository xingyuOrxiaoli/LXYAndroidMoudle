package com.lxy.videobasedemo.media.muxer

import android.media.MediaCodec
import android.media.MediaFormat
import android.media.MediaMuxer
import android.os.Environment
import android.util.Log
import java.io.File
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Date

class MMuxer(private val repackFile: File) {

    private lateinit var mediaFilePath: String

    private var mediaMuxer: MediaMuxer? = null

    private var mediaAudioTrackIndex = -1
    private var mediaVideoTrackIndex = -1

    private var mediaIsAudioTrackAdd = false
    private var mediaIsVideoTrackAdd = false

    private var mediaIsAudioEnd = false
    private var mediaIsVideoEnd = false

    private var mediaIsStart = false

    private var mediaStartListener: IMuxerStateListener? = null

    init {
        val mediaRepackFillName =
            "repack_" + repackFile.name + "_" + SimpleDateFormat("yyyyMMdd_HHmmss").format(Date()) + ".mp4"

        mediaFilePath = File(repackFile.parent, mediaRepackFillName).absolutePath
        mediaMuxer = MediaMuxer(mediaFilePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
    }

    fun addVideoTrack(mediaFormat: MediaFormat) {
        if (mediaIsVideoTrackAdd) {
            return
        }
        mediaMuxer?.let { it ->
            mediaVideoTrackIndex = try {
                it.addTrack(mediaFormat)
            } catch (e: Exception) {
                e.printStackTrace()
                return
            }

            Log.i(TAG, "addVideoTrack: 添加视频轨道")
            mediaIsVideoTrackAdd = true
            startMuxer()
        }
    }

    fun addAudioTrack(mediaFormat: MediaFormat) {
        if (mediaIsAudioTrackAdd) {
            return
        }
        mediaMuxer?.let { it ->
            mediaAudioTrackIndex = try {
                it.addTrack(mediaFormat)
            } catch (e: Exception) {
                e.printStackTrace()
                return
            }
            Log.i(TAG, "addVideoTrack: 添加音频轨道")
            mediaIsAudioTrackAdd = true
            startMuxer()
        }
    }

    private fun startMuxer() {
        if (mediaIsAudioTrackAdd && mediaIsVideoTrackAdd) {
            mediaMuxer?.start()
            mediaIsStart = true
            mediaStartListener?.onMuxerStart()
            Log.i(TAG, "startMuxer: 启动封装类")
        }
    }

    fun setNoAudio() {
        if (mediaIsAudioTrackAdd) {
            return
        }
        mediaIsAudioTrackAdd = true
        mediaIsAudioEnd = true
        startMuxer()
    }

    fun setNoVideo() {
        if (mediaIsVideoTrackAdd) {
            return
        }
        mediaIsVideoTrackAdd = true
        mediaIsVideoEnd = true
        startMuxer()
    }

    fun writeAudioData(buffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo) {
        if (mediaIsStart) {
            mediaMuxer?.let { it ->
                it.writeSampleData(mediaAudioTrackIndex, buffer, bufferInfo)
            }
        }
    }

    fun writeVideoData(buffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo) {
        if (mediaIsStart) {
            mediaMuxer?.let { it ->
                it.writeSampleData(mediaVideoTrackIndex, buffer, bufferInfo)
            }
        }
    }

    fun releaseAudioTrack() {
        mediaIsAudioEnd = true
        release()
    }

    fun releaseVideoTrack() {
        mediaIsVideoEnd = true
        release()
    }

    private fun release() {
        if (mediaIsAudioEnd && mediaIsVideoEnd) {
            mediaIsAudioTrackAdd = false
            mediaIsVideoTrackAdd = false

            try {
                mediaMuxer?.stop()
                mediaMuxer?.release()
                Log.i(TAG, "release: 退出封装器")
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                mediaStartListener?.onMuxerFinish()
            }
        }

    }

    fun setStateListener(listener: IMuxerStateListener) {
        this.mediaStartListener = listener
    }

    interface IMuxerStateListener {
        fun onMuxerStart() {}
        fun onMuxerFinish() {}
    }

    companion object {
        private const val TAG = "MMuxer"
    }
}