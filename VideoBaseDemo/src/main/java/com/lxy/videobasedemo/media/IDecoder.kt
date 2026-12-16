package com.lxy.videobasedemo.media

import android.media.MediaFormat

/**
 * 解码器
 */
interface IDecoder : Runnable {

    /**
     * 暂停解码
     */
    fun pause()

    /**
     * 继续解码
     */
    fun goOn()

    /**
     * 停止解码
     */
    fun stop()

    /**
     * 跳转到指定的位置
     * 并返回实际帧的时间
     */
    fun seekTo(pos: Long): Long

    /**
     * 跳转制定位置并播放
     * 返回实际帧的时间
     */
    fun seekAndPlay(pos: Long): Long

    /**
     * 是否在跳转
     */
    fun isSeeking(): Boolean

    /**
     * 是否在编码
     */
    fun isDecoding(): Boolean

    /**
     * 是否停止解码
     */
    fun isStop(): Boolean

    /**
     * 设置尺寸监听器
     */
    fun setSizeListener(listener: IDecoderSizeListener)

    /**
     * 设置状态监听器
     */
    fun setStateListener(listener: IDecoderStateListener)


    /**
     * 设置状态监听器
     */
    fun setProgressListener(listener: IDecoderProgressListener)

    fun getWidth(): Int

    fun getHeight(): Int

    /**
     * 视频长度
     */
    fun getDuration(): Long

    /**
     * 当前帧的时间
     */
    fun getCurTimeStamp(): Long

    /**
     * 获取视频旋转角度
     */
    fun getRotationAngle(): Int

    /**
     * 获取音视频对应的格式参数
     */
    fun getMediaFormat(): MediaFormat

    /**
     * 获取音视频对应的媒体轨道
     */
    fun getTrack(): Int

    /**
     * 获取解码的文件路径
     */
    fun getFilePath(): String


    /**
     * 无需音视频同步
     */
    fun withoutSync(): IDecoder


}