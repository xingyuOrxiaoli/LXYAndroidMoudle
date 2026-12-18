package com.lxy.videobasedemo.activity

import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.view.SurfaceView
import android.view.View
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.lxy.videobasedemo.R
import com.lxy.videobasedemo.media.decoder.AudioDecoder
import com.lxy.videobasedemo.media.decoder.VideoDecoder
import com.lxy.videobasedemo.media.muxer.MP4Repack
import java.io.File
import java.util.concurrent.Executors
import androidx.core.net.toUri

class SimplePlayerActivity : AppCompatActivity(), View.OnClickListener {

    private val path = "移动.mp4"
    private lateinit var uri: Uri
    private lateinit var videoDecoder: VideoDecoder
    private lateinit var audioDecoder: AudioDecoder

    private lateinit var simplePlayerSurfaceView: SurfaceView

    private val requestPerm = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            initPlayer()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simple_player)

        this.simplePlayerSurfaceView = findViewById<SurfaceView>(R.id.simplePlayerSurfaceView)
        findViewById<Button>(R.id.simplePlayerSurfaceViewRepackButton).setOnClickListener(this)

        if (checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO) != PackageManager
                .PERMISSION_GRANTED
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestPerm.launch(Manifest.permission.READ_MEDIA_VIDEO)
            }
        } else {
            initPlayer()
        }
    }

    private fun initPlayer() {
//        val queryVideoUri = queryVideoUri(path)
//        if (queryVideoUri != null) {
//            uri = queryVideoUri
//        } else {
//            uri = Uri.fromFile(File(getExternalFilesDir(null), path))
//        }
        uri = Uri.fromFile(File(getExternalFilesDir(null), path))
        uri.let { it ->
            val threadPool = Executors.newFixedThreadPool(10)
            this.videoDecoder = VideoDecoder(this, it, simplePlayerSurfaceView, null)
            this.audioDecoder = AudioDecoder(this, it)

            threadPool.execute(videoDecoder)
            threadPool.execute(audioDecoder)

            videoDecoder.goOn()
            audioDecoder.goOn()
        }
    }

    private fun repack() {
        uri.let { it ->
            val repack = MP4Repack(this, it)
            repack.start()
        }
    }

    override fun onDestroy() {
        videoDecoder.stop()
        audioDecoder.stop()
        super.onDestroy()
    }


    private fun queryVideoUri(name: String): Uri? {
        val cursor = contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Video.Media._ID),
            null,
            null,
            null
        )
        cursor?.use {
            if (it.moveToFirst()) {
                val id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                Log.d(TAG, "queryVideoUri: 查到视频 id=$id")
                return ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id
                )
            }
        }
        return null
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.simplePlayerSurfaceViewRepackButton -> {
                repack()
                Toast.makeText(this, "重新打包", Toast.LENGTH_LONG).show()
            }

            else -> {}
        }
    }

    companion object {
        private const val TAG = "SimplePlayerActivity"
    }
}