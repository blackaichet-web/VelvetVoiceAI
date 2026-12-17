package com.velvetvoice.ai

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.view.Gravity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.io.File

class MainActivity : Activity() {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private lateinit var output: File
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        output = File(cacheDir, "my_voice.m4a")
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
        }
        status = TextView(this).apply {
            text = "Velvet Voice\n\nЗапишите голос, затем прослушайте запись."
            textSize = 20f
            gravity = Gravity.CENTER
        }
        val record = Button(this).apply { text = "Начать запись"; setOnClickListener { startRecording() } }
        val stop = Button(this).apply { text = "Остановить запись"; setOnClickListener { stopRecording() } }
        val play = Button(this).apply { text = "Прослушать"; setOnClickListener { playRecording() } }
        layout.addView(status)
        layout.addView(record)
        layout.addView(stop)
        layout.addView(play)
        setContentView(layout)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 10)
        }
    }

    private fun startRecording() {
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Разрешите доступ к микрофону", Toast.LENGTH_LONG).show()
                return
            }
            player?.release(); player = null
            recorder?.release()
            recorder = MediaRecorder(this).apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(128000)
                setAudioSamplingRate(44100)
                setOutputFile(output.absolutePath)
                prepare()
                start()
            }
            status.text = "Идёт запись…"
        } catch (e: Exception) {
            status.text = "Не удалось начать запись: ${e.localizedMessage}"
        }
    }

    private fun stopRecording() {
        try {
            recorder?.apply { stop(); release() }
            recorder = null
            status.text = "Запись сохранена. Можно прослушать."
        } catch (e: Exception) {
            status.text = "Запись не получилась. Попробуйте ещё раз."
            recorder?.release(); recorder = null
        }
    }

    private fun playRecording() {
        if (!output.exists()) {
            Toast.makeText(this, "Сначала сделайте запись", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            player?.release()
            player = MediaPlayer().apply {
                setDataSource(output.absolutePath)
                setOnCompletionListener { it.release(); player = null }
                prepare()
                start()
            }
            status.text = "Воспроизведение записи…"
        } catch (e: Exception) {
            status.text = "Не удалось воспроизвести запись."
        }
    }

    override fun onDestroy() {
        recorder?.release()
        player?.release()
        super.onDestroy()
    }
}
