package com.lxy.videobasedemo.media.decoder

import android.content.Context
import android.media.MediaCodec
import android.media.MediaFormat
import android.net.Uri
import android.util.Log
import android.view.Surface
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.lxy.videobasedemo.media.BaseDecoder
import com.lxy.videobasedemo.media.IDecoderProgressListener
import com.lxy.videobasedemo.media.IExtractor
import com.lxy.videobasedemo.media.extractor.VideoExtractor
import java.nio.ByteBuffer

class VideoDecoder(
    val context: Context, mediaVideoFilePath: Uri, surfaceView: SurfaceView?, surface: Surface?
) : BaseDecoder(context,mediaVideoFilePath) {

    private val mediaVideoSurfaceView = surfaceView

    private var mediaVideoSurface = surface

    override fun check(): Boolean {
        if (mediaVideoSurfaceView == null && mediaVideoSurface == null) {
            Log.w(TAG, "check: SurfaceView和Surface都为空，至少需要一个不为空")
            mediaStateListener?.decoderError(this, "显示器为空")
            return false
        }
        return true
    }

    override fun initExtractor(path: Uri): IExtractor {
        return VideoExtractor(context ,path)
    }

    override fun initSpecParams(format: MediaFormat) {
        // todo not doing thing
    }

    override fun initRender(): Boolean {
        return true
    }

    override fun configCodec(
        codec: MediaCodec,
        format: MediaFormat
    ): Boolean {
        if (mediaVideoSurface != null) {
            val configure = codec.configure(
                format,
                mediaVideoSurface,
                null,
                0
            )
            notifyDecode()
        } else if (mediaVideoSurfaceView?.holder?.surface != null) {
            this.mediaVideoSurface = mediaVideoSurfaceView.holder?.surface
            configCodec(codec, format)
        } else {
            mediaVideoSurfaceView?.holder?.addCallback(object : SurfaceHolder.Callback2 {
                override fun surfaceRedrawNeeded(holder: SurfaceHolder) {
                    // todo not doing thing
                }

                override fun surfaceChanged(
                    holder: SurfaceHolder,
                    format: Int,
                    width: Int,
                    height: Int
                ) {
                    // todo not doing thing
                }

                override fun surfaceCreated(holder: SurfaceHolder) {
                    mediaVideoSurface = holder.surface
                    configCodec(codec,format)
                }

                override fun surfaceDestroyed(holder: SurfaceHolder) {
                    // todo not doing thing
                }
            })
            return false
        }
        return true
    }

    override fun render(
        outputBuffer: ByteBuffer,
        bufferInfo: MediaCodec.BufferInfo
    ) {
        // todo not doing thing
    }

    override fun doneDecode() {
        // not doing thing
    }

    override fun setProgressListener(listener: IDecoderProgressListener) {
        // not doing thing
    }

    companion object {
        private const val TAG = "VideoDecoder"
    }
}