package com.lxy.videobasedemo.media.extractor

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import android.util.Log
import java.nio.ByteBuffer

/**
 * 音视频分离器
 */
class MMExtractor(context: Context, val mediaFilePath: Uri) {

    // 音视频分离器
    private var mediaExtractor: MediaExtractor? = null

    // 音频通道索引
   var mediaAudioTrack = -1
        private set

    // 视频通道索引
    var mediaVideoTrack = -1
        private set

    // 当前帧时间戳
    var mediaCurSampleTime: Long = 0
        private set

    // 当前帧标志
    var mediaCurSampleFlag: Int = 0
        private set

    // 开始解码时间点
    var mediaStartPos: Long = 0

    init {
        mediaExtractor = MediaExtractor()
        mediaExtractor?.setDataSource(context,mediaFilePath,null)
    }

    /**
     * 获取视频格式参数
     */
    fun getVideoFormat(): MediaFormat? {
        mediaExtractor?.let {
            Log.d(TAG, "getVideoFormat: trackCount=${it.trackCount}  uri=$mediaFilePath")
            for (i in 0 until it.trackCount) {
                val mediaTrackFormat = mediaExtractor?.getTrackFormat(i)
                val mine = mediaTrackFormat?.getString(MediaFormat.KEY_MIME)
                mine?.let { it1 ->
                    if (it1.startsWith("video/")) {
                        mediaVideoTrack = i
                    }
                }
                if (mediaVideoTrack != -1) {
                    break
                }
            }
        }
        return mediaExtractor?.getTrackFormat(mediaVideoTrack)
    }

    /**
     * 获取音频格式参数
     */
    fun getAudioFormat(): MediaFormat? {

        mediaExtractor?.let {
            Log.d(TAG, "getAudioFormat: trackCount=${it.trackCount}  uri=$mediaFilePath")
            for (i in 0 until it.trackCount) {
                val mediaTrackFormat = mediaExtractor?.getTrackFormat(i)
                val mine = mediaTrackFormat?.getString(MediaFormat.KEY_MIME)
                mine?.let { it1 ->
                    if (it1.startsWith("audio/")) {
                        mediaAudioTrack = i
                    }
                }
                if (mediaAudioTrack != -1) {
                    break
                }
            }
        }
        return mediaExtractor?.getTrackFormat(mediaAudioTrack)
    }

    /**
     * 读取视频数据
     */
    fun readBuffer(byteBuffer: ByteBuffer): Int {
        byteBuffer.clear()
        selectSourceTrack()
        val readSampleCount = mediaExtractor?.readSampleData(byteBuffer, 0)
        if (readSampleCount == null || readSampleCount < 0) {
            return -1
        }
        mediaExtractor?.let { it ->
            mediaCurSampleTime = it.sampleTime
            mediaCurSampleFlag = it.sampleFlags
            it.advance()
        }
        return readSampleCount
    }

    /**
     * 选择通道
     */
    private fun selectSourceTrack() {
        mediaExtractor?.let { it ->
            if (mediaVideoTrack >= 0) {
                it.selectTrack(mediaVideoTrack)
            } else if (mediaAudioTrack >= 0) {
                it.selectTrack(mediaAudioTrack)
            }
        }
    }

    /**
     * Seek到指定位置,并返回实际帧的时间戳
     */
    fun seek(pos: Long): Long {
        mediaExtractor?.seekTo(pos, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)
        mediaExtractor?.let { it ->
            return it.sampleTime
        }
        return -1
    }

    /**
     * 停止读取数据
     */
    fun stop() {
        mediaExtractor?.release()
        mediaExtractor = null
    }


    companion object {
        private const val TAG = "MMExtractor"
    }


}