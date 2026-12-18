package com.lxy.videobasedemo.media

import android.content.Context
import android.media.MediaCodec
import android.media.MediaFormat
import android.net.Uri
import android.util.Log
import java.io.File
import java.nio.ByteBuffer

abstract class BaseDecoder(private val context: Context, private val mediaFilePath: Uri) :
    IDecoder {

    // 解码是否在运行
    private var mediaIsRunning = true

    // 线程等待锁
    private val mediaLock = Object()

    // 是否可以进入解码
    private var mediaReadyForDecode = false

    // 音视频解码器
    private var mediaCodec: MediaCodec? = null

    // 音视频数据读取器
    private var mediaExtractor: IExtractor? = null

    // 解码输入缓存区
    private var mediaInputBuffers: Array<ByteBuffer>? = null

    //解码输出缓存区
    private var mediaOutputBuffers: Array<ByteBuffer>? = null

    // 解码数据信息
    private var mediaBufferInfo = MediaCodec.BufferInfo()

    private var mediaState = DecodeState.STOP

    protected var mediaStateListener: IDecoderStateListener? = null

    private var mediaIsEOS = false

    protected var mediaVideoWidth = 0

    protected var mediaVideoHeight = 0

    private var mediaDuration: Long = 0

    private var mediaStartPos: Long = 0

    private var mediaEndPos: Long = 0

    // 开始解码时间，用于音视频同步校准时间
    private var mediaStartTimeForSync = -1L

    // 是否需要音视频渲染同步
    private var mediaSyncRender = true

    private fun init(): Boolean {
        Log.i(TAG, "init: 开始初始化")
        try {
            context.contentResolver.openAssetFileDescriptor(mediaFilePath, "r")?.close()
        } catch (e: Exception) {
            mediaStateListener?.decoderError(this, "文件无法打开")
            Log.w(TAG, "init: 无法解析文件 , ${mediaFilePath.toString()}")
            e.printStackTrace()
            return false
        }
//        if (mediaFilePath.path == null || mediaFilePath.path?.isEmpty() == true || !File(
//                mediaFilePath.path
//            ).exists()
//        ) {
//            Log.w(TAG, "init: 文件路径为空")
//            mediaStateListener?.decoderError(this, "文件路径为空")
//            return false
//        }

        if (!check()) {
            return false
        }

        // 初始化数据提取器
        this.mediaExtractor = initExtractor(mediaFilePath)
        if (mediaExtractor == null || mediaExtractor?.getFormat() == null) {
            Log.w(TAG, "init: 无法解析文件")
            return false
        }

        // 初始化参数
        if (!initParams()) {
            return false
        }
        // 初始化渲染器
        if (!initRender()) {
            return false
        }

        // 初始化解码器
        if (!initCodec()) {
            return false
        }

        return true
    }

    /**
     * 检查子类参数
     */
    abstract fun check(): Boolean

    /**
     * 初始化数据提取器
     */
    abstract fun initExtractor(path: Uri): IExtractor

    private fun initParams(): Boolean {
        try {
            val format = mediaExtractor?.getFormat()
            // 毫秒转换成秒
            format?.let { this.mediaDuration = it.getLong(MediaFormat.KEY_DURATION) / 1000 }
            if (mediaEndPos == 0L) {
                mediaEndPos = mediaDuration
            }
            mediaExtractor?.getFormat()?.let { initSpecParams(it) }
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
        return true
    }

    /**
     * 初始化子类自己特有的参数
     */
    abstract fun initSpecParams(format: MediaFormat)


    /**
     * 初始化渲染器
     */
    abstract fun initRender(): Boolean

    private fun initCodec(): Boolean {
        try {
            val type = mediaExtractor?.getFormat()?.getString(MediaFormat.KEY_MIME)
            this.mediaCodec = type?.let { MediaCodec.createDecoderByType(it) }
            mediaExtractor?.getFormat()?.let { format ->
                this.mediaCodec?.let { codec ->
                    if (!configCodec(codec, format)) {
                        waitDecode()
                    }
                }
            }
            mediaCodec?.start()

            mediaInputBuffers = mediaCodec?.inputBuffers
            mediaOutputBuffers = mediaCodec?.outputBuffers
        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
        return true
    }

    /**
     * 配置解码器
     */
    abstract fun configCodec(codec: MediaCodec, format: MediaFormat): Boolean

    private fun waitDecode() {
        try {
            if (mediaState == DecodeState.PAUSE) {
                mediaStateListener?.decoderPause(this)
            }
            synchronized(mediaLock) {
                mediaLock.wait()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun run() {
        if (mediaState == DecodeState.STOP) {
            // 循环开始新的解码
            mediaState = DecodeState.START
        }
        mediaStateListener?.decoderPrepare(this)

        // 1. 初始化，并启动解码器
        if (!init()) {
            return
        }
        Log.i(TAG, "已完成初始化，解码器已启动。开始解码！！！")
        try {
            while (mediaIsRunning) {
                if (mediaState != DecodeState.START && mediaState != DecodeState.DECODING && mediaState != DecodeState.SEEKING) {
                    Log.i(TAG, "run: 进入等待: $mediaState")
                    waitDecode()

                    // 同步时间矫正 ： 恢复同步的其实时间，去除等待的时间
                    mediaStartTimeForSync = System.currentTimeMillis() - getCurTimeStamp()
                }
                if (!mediaIsRunning || mediaState == DecodeState.STOP) {
                    mediaIsRunning = false
                    break
                }

                if (mediaStartTimeForSync == -1L) {
                    mediaStartTimeForSync = System.currentTimeMillis()
                }

                // 数据没有解码完毕，数据推入解码器解码
                if (!mediaIsEOS) {
                    Log.i(TAG, "run: 解码步骤：2. 见数据压入解码器输入缓冲")
                    mediaIsEOS = pushBufferToDecoder()
                }

                Log.i(TAG, "run: 解码步骤：3. 将解码好的数据从缓冲区拉取出来")
                val index = pullBufferFromDecoder()
                if (index >= 0) {
                    Log.i(TAG, "run: 音视频同步")
                    if (mediaSyncRender && mediaState == DecodeState.DECODING) {
                        sleepRender()
                    }
                    Log.i(TAG, "run: 解码步骤：4. 渲染")
                    if (mediaSyncRender) {
                        mediaOutputBuffers?.get(index)?.let { render(it, mediaBufferInfo) }
                    }

                    val frame = Frame()
                    frame.buffer = mediaOutputBuffers?.get(index)
                    frame.setBufferInfo(mediaBufferInfo)
                    mediaStateListener?.decoderOneFrame(this, frame)

                    Log.i(TAG, "run: 解码步骤：5. 释放输出缓冲")
                    mediaCodec?.releaseOutputBuffer(index, true)
                    if (mediaState == DecodeState.START) {
                        mediaState = DecodeState.PAUSE
                    }
                }
                Log.i(TAG, "run: 解码步骤：6. 判断解码是否完成")
                if (mediaBufferInfo.flags == MediaCodec.BUFFER_FLAG_END_OF_STREAM) {
                    Log.i(TAG, "run: 解码结束")
                    mediaState = DecodeState.FINISH
                    mediaStateListener?.decoderFinish(this)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            doneDecode()
            release()
        }
    }

    private fun pushBufferToDecoder(): Boolean {
        // 1秒的数据
        var inputBufferIndex = 0
        mediaCodec?.let { inputBufferIndex = it.dequeueInputBuffer(1000) }
        var isEndOfStream = false

        if (inputBufferIndex >= 0) {
            val inputBuffer = mediaInputBuffers?.get(inputBufferIndex)
            var sampleSize = -1
            mediaExtractor?.let { it ->
                inputBuffer?.let { byteBuffer ->
                    sampleSize = it.readBuffer(byteBuffer)
                }
            }

            if (sampleSize < 0) {
                //如果数据已经取完，压入数据结束标志：MediaCodec.BUFFER_FLAG_END_OF_STREAM
                mediaCodec?.queueInputBuffer(
                    inputBufferIndex, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                )
                isEndOfStream = true
            } else {
                mediaExtractor?.let {
                    mediaCodec?.queueInputBuffer(
                        inputBufferIndex, 0, sampleSize, it.getCurrentTimeStamp(), 0
                    )
                }
            }
        }
        return isEndOfStream
    }

    private fun pullBufferFromDecoder(): Int {
        // 查询是否有解码完成的数据，index >=0 时，表示数据有效，并且index为缓冲区索引
        var index = -1
        mediaCodec?.let { index = it.dequeueOutputBuffer(mediaBufferInfo, 1000) }

        when (index) {
            MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {}
            MediaCodec.INFO_TRY_AGAIN_LATER -> {}
            MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED -> {
                mediaOutputBuffers = mediaCodec?.outputBuffers
            }

            else -> {
                return index
            }
        }
        return -1
    }

    private fun sleepRender() {
        val passTime = System.currentTimeMillis() - mediaStartTimeForSync
        val curTime = getCurTimeStamp()
        if (curTime > passTime) {
            Thread.sleep(curTime - passTime)
        }
    }

    /**
     * 渲染
     */
    abstract fun render(
        outputBuffer: ByteBuffer, bufferInfo: MediaCodec.BufferInfo
    )

    /**
     * 结束解码
     */
    abstract fun doneDecode()

    private fun release() {
        try {
            Log.i(TAG, "release: 解码停止，释放解码器")
            mediaState = DecodeState.STOP
            mediaIsEOS = false
            mediaExtractor?.stop()
            mediaCodec?.stop()
            mediaCodec?.release()
            mediaStateListener?.decoderDestroy(this)

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun pause() {
        this.mediaState = DecodeState.DECODING
    }

    override fun goOn() {
        mediaState = DecodeState.DECODING
        notifyDecode()
    }

    /**
     * 通知解码线程继续运行
     */
    protected fun notifyDecode() {
        synchronized(mediaLock) {
            mediaLock.notifyAll()
        }
        if (mediaState == DecodeState.DECODING) {
            mediaStateListener?.decoderRunning(this)
        }
    }

    override fun seekTo(pos: Long): Long {
        return 0
    }

    override fun seekAndPlay(pos: Long): Long {
        return 0
    }

    override fun stop() {
        mediaState = DecodeState.STOP
        mediaIsRunning = false
        notifyDecode()
    }

    override fun isDecoding(): Boolean {
        return mediaState == DecodeState.DECODING
    }

    override fun isSeeking(): Boolean {
        return mediaState == DecodeState.SEEKING
    }

    override fun isStop(): Boolean {
        return mediaState == DecodeState.STOP
    }

    override fun setSizeListener(listener: IDecoderSizeListener) {
        // not doing thing
    }

    override fun setStateListener(listener: IDecoderStateListener) {
        this.mediaStateListener = listener
    }

    override fun getWidth(): Int {
        return mediaVideoWidth
    }

    override fun getHeight(): Int {
        return mediaVideoHeight
    }

    override fun getDuration(): Long {
        return mediaDuration
    }

    override fun getCurTimeStamp(): Long {
        return mediaBufferInfo.presentationTimeUs / 1000
    }

    override fun getRotationAngle(): Int {
        return 0
    }

    override fun getMediaFormat(): MediaFormat {
        if (mediaExtractor == null) {
            throw Exception("mediaExtractor is null")
        }
        if (mediaExtractor?.getFormat() == null) {
            throw Exception("mediaExtractor.getFormat() is null")
        }
        mediaExtractor?.let { extractor ->
            extractor.getFormat()?.let { format ->
                return format
            }
        }
        return MediaFormat()
    }

    override fun getTrack(): Int {
        return 0
    }

    override fun getFilePath(): String {
        return mediaFilePath.path.toString()
    }

    override fun withoutSync(): IDecoder {
        mediaSyncRender = false
        return this
    }

    companion object {
        private const val TAG = "BaseDecoder"
    }
}