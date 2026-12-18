package com.lxy.videobasedemo.media.muxer

import android.content.Context
import android.media.MediaCodec
import android.net.Uri
import android.util.Log
import com.lxy.videobasedemo.media.extractor.AudioExtractor
import com.lxy.videobasedemo.media.extractor.VideoExtractor
import java.io.File
import java.nio.ByteBuffer


class MP4Repack(context: Context, mediaFilePath: Uri) {

    private val mediaVideoExtractor = VideoExtractor(context, mediaFilePath)
    private val mediaAudioExtractor = AudioExtractor(context, mediaFilePath)
    private val mediaMuxer = MMuxer(File(mediaFilePath.path))

    fun start() {
        val mediaAudioFormat = mediaAudioExtractor.getFormat()
        val mediaVideoFormat = mediaVideoExtractor.getFormat()
        if (mediaAudioFormat != null) {
            mediaMuxer.addAudioTrack(mediaAudioFormat)
        } else {
            mediaMuxer.setNoAudio()
        }

        if (mediaVideoFormat != null) {
            mediaMuxer.addVideoTrack(mediaVideoFormat)
        } else {
            mediaMuxer.setNoVideo()
        }

        Thread {
            val buffer = ByteBuffer.allocate(500 * 1024)
            val bufferInfo = MediaCodec.BufferInfo()

            mediaAudioFormat?.let { it ->
                var size = mediaAudioExtractor.readBuffer(buffer)
                while (size > 0) {
                    bufferInfo.set(
                        0, size, mediaAudioExtractor.getCurrentTimeStamp(),
                        mediaAudioExtractor.getSampleFlag()
                    )
                    mediaMuxer.writeAudioData(buffer, bufferInfo)
                    size = mediaAudioExtractor.readBuffer(buffer)
                }
            }

            mediaVideoFormat?.let { it ->
                var size = mediaVideoExtractor.readBuffer(buffer)
                while (size > 0) {
                    bufferInfo.set(
                        0, size, mediaVideoExtractor.getCurrentTimeStamp(),
                        mediaVideoExtractor.getSampleFlag()
                    )
                    mediaMuxer.writeVideoData(buffer, bufferInfo)
                    size = mediaVideoExtractor.readBuffer(buffer)
                }
            }

            mediaAudioExtractor.stop()
            mediaVideoExtractor.stop()
            mediaMuxer.releaseAudioTrack()
            mediaMuxer.releaseVideoTrack()
            Log.i(TAG, "start: MP4重打包完成")
        }.start()
    }

    companion object {
        private const val TAG = "MP4Repack"
    }
}