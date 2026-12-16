package com.lxy.videobasedemo.media

/**
 * 解码状态回调接口
 */
interface IDecoderStateListener {

    fun decoderPrepare(decoderJob: BaseDecoder?)
    fun decoderReady(decoderJob: BaseDecoder?)
    fun decoderRunning(decoderJob: BaseDecoder?)
    fun decoderPause(decoderJob: BaseDecoder?)
    fun decoderOneFrame(decoderJob: BaseDecoder?, frame: Frame)
    fun decoderFinish(decoderJob: BaseDecoder?)
    fun decoderDestroy(decoderJob: BaseDecoder?)
    fun decoderError(decoderJob: BaseDecoder?, msg: String)

}