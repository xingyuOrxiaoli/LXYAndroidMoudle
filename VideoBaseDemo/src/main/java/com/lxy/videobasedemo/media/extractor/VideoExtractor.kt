package com.lxy.videobasedemo.media.extractor

import android.content.Context
import android.media.MediaFormat
import android.net.Uri
import com.lxy.videobasedemo.media.IExtractor
import java.nio.ByteBuffer

/**
 * 视频数据提取器
 */
class VideoExtractor(context: Context, mediaVideoFilePath: Uri) : IExtractor {

    private val mediaExtractor = MMExtractor(context,mediaVideoFilePath)

    override fun getFormat(): MediaFormat? {
        return mediaExtractor.getVideoFormat()
    }

    override fun readBuffer(byteBuffer: ByteBuffer): Int {
        return mediaExtractor.readBuffer(byteBuffer)
    }

    override fun getCurrentTimeStamp(): Long {
        return mediaExtractor.mediaCurSampleTime
    }

    override fun getSampleFlag(): Int {
        return mediaExtractor.mediaCurSampleFlag
    }

    override fun seek(pos: Long): Long {
        return mediaExtractor.seek(pos)
    }

    override fun seekStartPos(pos: Long): Long {
        mediaExtractor.mediaStartPos = pos
        return mediaExtractor.mediaStartPos
    }

    override fun stop() {
        mediaExtractor.stop()
    }


}