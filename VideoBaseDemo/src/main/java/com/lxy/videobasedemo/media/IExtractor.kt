package com.lxy.videobasedemo.media

import android.media.MediaFormat
import java.nio.ByteBuffer

interface IExtractor {

    fun getFormat(): MediaFormat?

    fun readBuffer(byteBuffer: ByteBuffer): Int

    /**
     * 获取当前帧时间
     */
    fun getCurrentTimeStamp(): Long

    fun getSampleFlag(): Int

    fun seek(pos: Long): Long

    fun seekStartPos(pos: Long): Long

    fun stop()
}