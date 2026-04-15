package com.alphard.miniplayer

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import java.io.File

class RecorderFragment : Fragment() {
    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private lateinit var outputFile: String
    private var isRecording = false

    private lateinit var tvStatus: TextView
    private lateinit var btnRekam: Button

    companion object {
        const val REQUEST_MIC = 101
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_recorder, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Simpan ke external cache agar tidak perlu izin WRITE_EXTERNAL_STORAGE
        outputFile = "${requireContext().externalCacheDir?.absolutePath}/rekaman_memo.mp4"

        tvStatus = view.findViewById(R.id.tvStatus)
        btnRekam = view.findViewById(R.id.btnRekam)
        val btnPutar = view.findViewById<Button>(R.id.btnPutar)

        btnRekam.setOnClickListener {
            // Cek izin secara runtime saat tombol ditekan
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), REQUEST_MIC)
            } else {
                if (!isRecording) {
                    mulaiRekam()
                } else {
                    hentiRekam()
                }
            }
        }

        btnPutar.setOnClickListener {
            if (File(outputFile).exists()) {
                putarHasilRekaman()
            } else {
                Toast.makeText(requireContext(), "Belum ada rekaman.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun mulaiRekam() {
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC) // Urutan konfigurasi harus tepat
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setOutputFile(outputFile)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioSamplingRate(44100)
            setAudioEncodingBitRate(128000)
            prepare()
            start()
        }
        isRecording = true
        tvStatus.text = "Sedang merekam..."
        btnRekam.text = "Stop Rekam"
    }

    private fun hentiRekam() {
        recorder?.apply {
            stop()
            release()
        }
        recorder = null
        isRecording = false
        tvStatus.text = "Rekaman selesai. Tekan Putar."
        btnRekam.text = "Mulai Rekam"
    }

    private fun putarHasilRekaman() {
        player?.release()
        player = MediaPlayer().apply {
            setDataSource(outputFile)
            prepare()
            start()
            setOnCompletionListener {
                release()
                tvStatus.text = "Selesai diputar."
            }
        }
        tvStatus.text = "Memutar rekaman..."
    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        if (requestCode == REQUEST_MIC && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(requireContext(), "Izin diberikan, silakan tekan rekam.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Izin mikrofon ditolak.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        recorder?.release()
        player?.release()
    }
}