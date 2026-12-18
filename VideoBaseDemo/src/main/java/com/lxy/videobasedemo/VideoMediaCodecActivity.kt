package com.lxy.videobasedemo

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.lxy.videobasedemo.activity.SimplePlayerActivity
import java.time.Instant

class VideoMediaCodecActivity : AppCompatActivity(), View.OnClickListener {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_video_media_codec)

        findViewById<Button>(R.id.simplePlayer).setOnClickListener(this)
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.simplePlayer -> {
                startActivity(Intent(this, SimplePlayerActivity::class.java))
            }

            else -> {}
        }
    }
}