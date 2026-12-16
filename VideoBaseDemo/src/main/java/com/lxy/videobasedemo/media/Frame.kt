package com.lxy.videobasedemo.media

import android.media.MediaCodec
import java.nio.ByteBuffer

class Frame {

    var buffer: ByteBuffer? = null

    var bufferInfo = MediaCodec.BufferInfo()
        private set

    fun setBufferInfo(info: MediaCodec.BufferInfo) {
        // TODO 参数含义，以及debug案例
        this.bufferInfo.set(info.offset,info.size,info.presentationTimeUs,info.flags)
    }

}